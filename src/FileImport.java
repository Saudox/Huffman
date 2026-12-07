import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class FileImport{
    // custom in-memory buffer size instead of the 8KB default buffer to save sys calls on large files
    private final static int BUFFSIZE = 1024 * 64;

    public static HashMap<Long, Long> getByteFreq(String filePath, int n) throws IOException {
        HashMap<Long, Long> hashMap = new HashMap<>();

        long[] freq = new long[(1<<(n*8))];
        byte[] buffer = new byte[BUFFSIZE];
        try (FileInputStream fileStream = new  FileInputStream(filePath)){
            int bytesRead;
            while( (bytesRead = fileStream.readNBytes(buffer, 0, BUFFSIZE)) != 0){
                for(int i = 0; i+n <= bytesRead;){ // still need to decide what to do with leftover bytes
                    int unsignedPacking=0;
                    for(int j=0;j<n;j++){
                        unsignedPacking = (unsignedPacking << 8) | (buffer[i] & 0xFF);
                        i++;
                    }
                    freq[unsignedPacking]++;
                }
            }
        }

        for(int i=0;i<freq.length;i++){
            if(freq[i]>0){
                hashMap.put((long)i,freq[i]);
            }
        }

        return hashMap;
    }


    public static void main(String[] args) throws IOException {
        HashMap<Long, Long>  hashMap = getByteFreq("test.txt", 2);
        long tot=0;
        for (Map.Entry<Long, Long> entry : hashMap.entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
            tot+=entry.getValue();
        }
        System.out.println("Total bytes read "+tot);
    }


}