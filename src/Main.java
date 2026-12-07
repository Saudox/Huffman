import tree.Code;
import tree.HuffmanTree;

public static void main(String[] args) throws IOException {

    long start = System.nanoTime();
    HashMap<Long, Long>  hashMap = FileImport.getByteFreq("gbbct10_old.seq", 2);
    HuffmanTree huffmanTree = new HuffmanTree(hashMap);
    HashMap<Long, Code> codes = huffmanTree.getCode();
    long elapsedMs = (System.nanoTime() - start) / 1_000_000;

    System.out.println("Unique symbols: " + hashMap.size());
    System.out.println("Time taken: " + elapsedMs + " ms");

    long totalSymbols=0;
    long totalBits=0;
    for (Map.Entry<Long, Long> entry : hashMap.entrySet()) {
        long symbol = entry.getKey();
        long freq = entry.getValue();

        Code codeword = codes.get(symbol);
        //System.out.printf("Symbol %d -> freq: %d | code: %s%n", symbol, freq, codeword);
        totalSymbols += freq;
        totalBits += freq * codeword.len();
    }

    System.out.println("Total symbols read: " + totalSymbols);
    System.out.println("Total compressed bits: " + totalBits);

}
