package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Assertions;

class HuffmanTest {
    @Test void huffmanCompressAndDecompress() {
        HuffmanCode huffman = new HuffmanCode();
      String input = "hhhhhhhh";
      Assertions.assertEquals(huffman.compressionize(huffman.decompressionize(input)), huffman.decompressionize(input));
    }
}
