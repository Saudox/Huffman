import tree.Code;
import tree.HuffmanTree;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;

public class HuffmanCompressor {

    private final static int BUFFSIZE = 1024 * 64;

    public static void saveFileToDisk(String inFilePath, String outFilePath, int n) throws IOException {
        byte[] inBuffer = new byte[BUFFSIZE];
        byte[] outBuffer = new byte[BUFFSIZE];

        HashMap<Long, Long>  freqMap = FileImport.getByteFreq(inFilePath, n);
        HuffmanTree huffmanTree = new HuffmanTree(freqMap);
        HashMap<Long, Code> codes = huffmanTree.getCode();

        try (FileInputStream inFileStream = new  FileInputStream(inFilePath);FileOutputStream outFileStream = new FileOutputStream(outFilePath)) {
            int bytesRead;
            long packedByte=0;
            int curCntInPackedByte = 0;
            int curPosOfOutBuffer = 0;
            while( (bytesRead = inFileStream.readNBytes(inBuffer, 0, BUFFSIZE)) != 0){
                for(int i = 0; i+n <= bytesRead;){ // will save leftovers as they are
                    long unsignedPacking=0L;
                    for(int j=0;j<n;j++){
                        unsignedPacking = (unsignedPacking << 8) | (inBuffer[i] & 0xFFL);
                        i++;
                    }
                    Code c = codes.get(unsignedPacking);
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
            }
            if (curCntInPackedByte > 0) {
                outBuffer[curPosOfOutBuffer] = (byte) (packedByte << (8 - curCntInPackedByte));
                curPosOfOutBuffer++;
            }

            if (curPosOfOutBuffer > 0) {
                outFileStream.write(outBuffer, 0, curPosOfOutBuffer);
            }
        }
    }


}
