import tree.Code;
import tree.HuffmanTree;
import tree.Node;
import java.io.*;
import java.util.HashMap;
import java.nio.ByteBuffer;

public class HuffmanCompressor {

    private final static int BUFFSIZE = 1024 * 64;

    public static void saveFileToDisk(String inFilePath, String outFilePath, int n) throws IOException {
        long totalFileLen = new File(inFilePath).length();
        long totalSymbols = totalFileLen / n;
        int leftOverCount = (int) (totalFileLen % n);

        if (totalSymbols == 0) {
            try (FileInputStream in = new FileInputStream(inFilePath);
                 DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(outFilePath), BUFFSIZE))) {
                writeHeader(out, n, 0, leftOverCount, null);
                byte[] buf = new byte[BUFFSIZE];
                int bytesRead;
                while ((bytesRead = in.read(buf)) != -1) {
                    out.write(buf, 0, bytesRead);
                }
            }
            return;
        }

        HashMap<ByteBuffer, Long>  freqMap = FileImport.getByteFreq(inFilePath, n);
        HuffmanTree huffmanTree = new HuffmanTree(freqMap);
        HashMap<ByteBuffer, Code> codes = huffmanTree.getCode();

        int inBufSize = Math.max(BUFFSIZE, n);
        int readLimit = (inBufSize / n) * n;
        byte[] inBuffer = new byte[inBufSize];
        ByteBuffer view = ByteBuffer.wrap(inBuffer);
        byte[] outBuffer = new byte[BUFFSIZE];

        byte[] leftOverBuffer = new byte[leftOverCount];

        try (FileInputStream inFileStream = new  FileInputStream(inFilePath);DataOutputStream outFileStream = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(outFilePath), BUFFSIZE))) {
            int bytesRead;
            long packedByte=0;
            int curCntInPackedByte = 0;
            int curPosOfOutBuffer = 0;

            writeHeader(outFileStream, n, totalSymbols, leftOverCount, huffmanTree.getRoot());

            while( (bytesRead = inFileStream.readNBytes(inBuffer, 0, readLimit)) != 0){
                int i=0;
                for(; i+n <= bytesRead; i += n){ // will save leftovers as they are
                    view.clear().position(i).limit(i + n);
                    Code c = codes.get(view);

                    packedByte = (packedByte << c.len() ) | c.bits();
                    curCntInPackedByte += c.len();
                    while(curCntInPackedByte >= 8){
                        curCntInPackedByte -= 8;
                        outBuffer[curPosOfOutBuffer] = (byte) ((packedByte >> curCntInPackedByte) & 0xFFL);
                        curPosOfOutBuffer++;
                        if(curPosOfOutBuffer == BUFFSIZE){
                            outFileStream.write(outBuffer, 0, BUFFSIZE);
                            curPosOfOutBuffer = 0;
                        }
                    }
                }

                if (i < bytesRead) {
                    System.arraycopy(inBuffer, i, leftOverBuffer, 0, bytesRead - i);
                }

            }
            if (curCntInPackedByte > 0) {
                outBuffer[curPosOfOutBuffer] = (byte) (packedByte << (8 - curCntInPackedByte));
                curPosOfOutBuffer++;
            }

            if (curPosOfOutBuffer > 0) {
                outFileStream.write(outBuffer, 0, curPosOfOutBuffer);
            }

            if(leftOverCount > 0){
                outFileStream.write(leftOverBuffer);
            }

        }
    }


    public static void writeHeader(DataOutputStream outFileStream, int n, long totalSymbols, int leftOverCount, Node root) throws IOException {
        outFileStream.writeInt(n);
        outFileStream.writeLong(totalSymbols);
        outFileStream.writeInt(leftOverCount);

        // for files less than n bytes long
        if(root==null){
            return;
        }

        writeTree(root,outFileStream);
    }

    private static void writeTree(Node node, DataOutputStream out) throws IOException {
        if (node.isLeaf()) {
            out.writeByte(1);
            out.write(node.getSymbol().array());
            return;
        }
        out.writeByte(0);
        writeTree(node.getLeft(), out);
        writeTree(node.getRight(), out);
    }
}
