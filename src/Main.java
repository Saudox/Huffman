import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length < 2) {
            System.out.println("Usage:");
            System.out.println("  Compress:   java -cp out Main c <file_path> <n>");
            System.out.println("  Decompress: java -cp out Main d <file_path>");
            return;
        }

        String mode = args[0];
        Path inputPath = Path.of(args[1]).toAbsolutePath();
        Path parentDir = inputPath.getParent();
        String fileName = inputPath.getFileName().toString();

        if (mode.equals("c")) {
            if (args.length < 3) {
                System.out.println("Specify the number of bytes per symbol.");
                return;
            }
            int n;
            try {
                n = Integer.parseInt(args[2]);
                if (n < 1) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                System.err.println("Symbol size must be a positive integer.");
                return;
            }
            Path outPath = parentDir.resolve(n + "." + fileName + ".hc");

            long start = System.nanoTime();
            HuffmanCompressor.saveFileToDisk(inputPath.toString(), outPath.toString(), n);
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;

            long origSize = Files.size(inputPath);
            long compSize = Files.size(outPath);
            double ratio = (origSize == 0) ? 0.0 : (compSize * 100.0) / origSize;

            System.out.printf("Compression Ratio: %.2f%%%n", ratio);
            System.out.printf("Compression Time: %d ms%n", elapsedMs);

        } else if (mode.equals("d")) {
            String baseName = fileName.endsWith(".hc")
                    ? fileName.substring(0, fileName.length() - 3)
                    : fileName;
            Path outPath = parentDir.resolve("extracted." + baseName);

            long start = System.nanoTime();
            HuffmanDecompressor.readToDecompress(inputPath.toString(), outPath.toString());
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;

            System.out.printf("Decompression Time: %d ms%n", elapsedMs);

        } else {
            System.out.println("Use 'c' to compress or 'd' to decompress.");
        }
    }
}
