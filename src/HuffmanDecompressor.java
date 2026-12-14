import tree.Node;
import java.io.*;
import java.nio.ByteBuffer;

public class HuffmanDecompressor {

    private final static int BUFFSIZE = 1024 * 64;

    public static void readToDecompress(String inFilePath, String outFilePath) throws IOException {
        byte[] outBuffer = new byte[BUFFSIZE];
        int curPos = 0;

        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(inFilePath), BUFFSIZE)); FileOutputStream out = new FileOutputStream(outFilePath)) {
            int n = in.readInt();
            long totalSymbols = in.readLong();
            int leftOverCount =  in.readInt();
            if(totalSymbols>0){
                Node root = readTree(in, n);

                if (root.isLeaf()) {
                    // the root is leaf , we have only one unique symbol so we write it repeatedly without reading
                    byte[] symbol = root.getSymbol().array();
                    for (long i = 0; i < totalSymbols; i++) {
                        curPos = writeSymbol(symbol, outBuffer, curPos, out);
                    }
                    // skip to leftovers
                    if (leftOverCount > 0) {
                        in.skipNBytes((totalSymbols + 7) / 8);
                    }
                } else {
                    Node curr = root;
                    long decodedSymbols = 0;
                    while (decodedSymbols < totalSymbols) {
                        int b = in.readUnsignedByte();

                        for (int bit = 7; bit >= 0; bit--) {
                            curr = (((b >> bit) & 1) == 0) ? curr.getLeft() : curr.getRight();
                            if (curr.isLeaf()) {
                                curPos = writeSymbol(curr.getSymbol().array(), outBuffer, curPos, out);
                                curr = root;
                                decodedSymbols++;
                                if (decodedSymbols == totalSymbols) {
                                    break;
                                }
                            }
                        }


                    }
                }
            }
            if (curPos > 0) {
                out.write(outBuffer, 0, curPos);
            }
            if (leftOverCount > 0) {
                byte[] buf = new byte[BUFFSIZE];
                int bytesRead;
                while ((bytesRead = in.read(buf)) != -1) {
                    out.write(buf, 0, bytesRead);
                }
            }
        }

    }


    private static Node readTree(DataInputStream in, int n) throws IOException {
        if (in.readUnsignedByte() == 1) {
            byte[] sym = new byte[n];
            in.readFully(sym);
            return new Node(ByteBuffer.wrap(sym), 0);
        }
        return new Node(readTree(in, n), readTree(in, n));
    }

    private static int writeSymbol(byte[] sym, byte[] outBuffer, int outPos, OutputStream out) throws IOException {
        if (sym.length > outBuffer.length) {
            if (outPos > 0) out.write(outBuffer, 0, outPos);
            out.write(sym);
            return 0;
        }
        if (outPos + sym.length > outBuffer.length) {
            out.write(outBuffer, 0, outPos);
            outPos = 0;
        }
        System.arraycopy(sym, 0, outBuffer, outPos, sym.length);
        return outPos + sym.length;
    }
}
