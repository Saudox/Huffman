# Huffman Compressor (Java)

## Done So Far
- `FileImport`: frequency counter over 64 KB `FileInputStream` chunks (array fast-path for `n = 1, 2`), but larget n values are not handled yet ( next phase ).
- `Node` / `Code`: Tree node (`long` symbol + frequency) and immutable `Code(long bits, int len)` code.
- `HuffmanTree`: `PriorityQueue` tree builder (handles single-symbol input) and recursive code generator.
- `HuffmanCompressor`: buffered 64 KB bit-packer writing headerless payload to disk.
- Tested on the DNA file (with no headers to decompress yet) (496.6 MB):
  - `n = 1`: `251,609,154` bytes (`2,012,873,225` bits)
  - `n = 2`: `208,457,732` bytes (`1,667,661,856` bits)


## What's Left
- Part 1.
- Handle n>2.
- Save header data.
