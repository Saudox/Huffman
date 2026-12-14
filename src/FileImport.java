import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.nio.ByteBuffer;

public class FileImport {
    // custom in-memory buffer size instead of the 8KB default buffer to save sys calls on large files
    private final static int BUFFSIZE = 1024 * 64;

    public static HashMap<ByteBuffer, Long> getByteFreq(String filePath, int n) throws IOException {
        HashMap<ByteBuffer, Long> hashMap = new HashMap<>();
        long fileLen = new File(filePath).length();
        // file doesn't even have one symbol to hash, all bytes are leftovers
        if (fileLen < n) return hashMap;
        // to handle if n is bigger than the BUFFSIZE declared above 
        int bufferSize = Math.max(BUFFSIZE, n);
        int readLimit = (bufferSize / n) * n;
        byte[] buffer = new byte[bufferSize];

        if (n <= 3) {
            long[] freq = new long[1 << (n * 8)];
            try (FileInputStream fileStream = new FileInputStream(filePath)) {
                int bytesRead;
                while ((bytesRead = fileStream.readNBytes(buffer, 0, readLimit)) != 0) {
                    for (int i = 0; i + n <= bytesRead; ) {
                        int unsignedPacking = 0;
                        for (int j = 0; j < n; j++) {
                            unsignedPacking = (unsignedPacking << 8) | (buffer[i++] & 0xFF);
                        }
                        freq[unsignedPacking]++;
                    }
                }
            }
            for (int i = 0; i < freq.length; i++) {
                if (freq[i] > 0) {
                    byte[] sym = new byte[n];
                    for (int j = 0; j < n; j++) {
                        sym[j] = (byte) ((i >>> ((n - 1 - j) * 8)) & 0xFF);
                    }
                    hashMap.put(ByteBuffer.wrap(sym), freq[i]);
                }
            }
        } else {
            ByteBuffer view = ByteBuffer.wrap(buffer);
            try (FileInputStream fileStream = new FileInputStream(filePath)) {
                int bytesRead;
                while ((bytesRead = fileStream.readNBytes(buffer, 0, readLimit)) != 0) {
                    for (int i = 0; i + n <= bytesRead; i += n) {
                        view.clear().position(i).limit(i + n);
                        Long count = hashMap.get(view);
                        if (count != null) {
                            hashMap.replace(view, count + 1);
                        } else {
                            hashMap.put(ByteBuffer.wrap(Arrays.copyOfRange(buffer, i, i + n)), 1L);
                        }
                    }
                }
            }
        }

        return hashMap;
    }
}