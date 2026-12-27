# Huffman compression

[Compress text and download a .hc archive in your browser](https://saudox.github.io/Huffman/)

This Java compressor treats a block of `n` bytes as one symbol. With `n = 1` it counts individual bytes. With `n = 2` it counts pairs, which can capture repeated patterns at the cost of a larger tree.

## Round trip

Run from the repository root with JDK 21.

```sh
javac -d out src/*.java src/tree/*.java
java -cp out Main c README.md 2
java -cp out Main d 2.README.md.hc
cmp README.md extracted.2.README.md
```

The archive and extracted file go next to the input. The last command on Linux or macOS prints nothing when both files match.

## File format

The header stores the symbol size, number of complete symbols, number of trailing bytes and the Huffman tree. The encoded bits follow. If the file length isn't a multiple of the symbol size, the last few bytes are stored verbatim.

The reported percentage is the archive size divided by the input size, including the header. A small file can easily end up above 100%.
