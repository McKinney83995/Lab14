package org.example;

public class App {
    public static void main(String[] args) {
        HuffmanCode huffman = new HuffmanCode();
        String input = "hhhh", output;
        System.out.println(output = huffman.compressionize(input));
        System.out.println(huffman.decompressionize(output));

    }
}
