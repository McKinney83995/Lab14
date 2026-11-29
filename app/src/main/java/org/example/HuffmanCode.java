package org.example;

import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import java.util.HashMap;
import java.util.PriorityQueue;
import java.util.Stack;

public class HuffmanCode {
    private class Node implements Comparable<Node> {
        char charac; // idk how else to abbreivate character besides char and im not typing the full
                     // thing out every time
        int freq;
        Node LChild, RChild;
        String binaryCode; // hold the binary code for ease of access

        Node(String binary) { // constructor for an interior leaf
            binaryCode = binary;
            charac = '\0';
            freq = 0;
        }

        Node(int frequency, char character) { // just a normal constructor
            freq = frequency;
            charac = character;
        }

        Node(Node Left, Node Right) { // contructor for an interior leaf with know children
            charac = '\0';
            LChild = Left;
            RChild = Right;
            freq = LChild.freq + RChild.freq;
        }

        @Override
        public int compareTo(Node otherNode) { //
            return Integer.compare(this.freq, otherNode.freq);
        }
    }

    Node treeHead;
    Stack<String> tableOutputStack;
    HashMap<Character, Node> nodeHashMap; 

    // file path to write table to
    String filePath = Files.isDirectory(Paths.get("app", "src", "main", "java", "org", "example"))
            ? "app\\src\\main\\java\\org\\example\\HuffmanTable.txt"
            : "src\\main\\java\\org\\example\\HuffmanTable.txt"; // all this mess so that the gradle test will compile
                                                                 // and so will the main

    public String compressionize(String input) {
        if (input.isEmpty())
            return "";

        tableOutputStack = new Stack<>(); // stack to keep hold of all the table entries

        treeHead = treeify(input); // call the function to construct the binary tree
        
        //call the function to determine the binary code for each char based on tree position
        binaryStringifimaker(treeHead, (treeHead.LChild == null && treeHead.RChild == null) ? "0" : "");  //checking for edge case -- if root is the only character
        
        try (FileWriter fileWriter = new FileWriter(filePath)) { // first open file in normal mode for the sake of
                                                                 // trumping prexisting content
            fileWriter.write("Character:\tFrequency:\tCode:");
            fileWriter.close();
        } catch (IOException e) {
            System.err.println("idk something went wrong with the writer " + e.getMessage());
        }

        try (FileWriter fileWriter = new FileWriter(filePath, true)) { // open file in append node
            while (!tableOutputStack.isEmpty()) // pop all the strings from the stack
                fileWriter.write(tableOutputStack.pop()); // write them to the file

            fileWriter.close();
        } catch (IOException e) {
            System.err.println("idk something went wrong with the writer in append mode " + e.getMessage());
        }

        return binaryStringification(input); //returns the text input converted to binary
    }

    public Node treeify(String input) { //function to take the input string and create a binary tree based on char and freq
        PriorityQueue<Node> minHeap; // min heap for ordering nodes by frequency
        nodeHashMap = new HashMap<>(); // hash map to hold the nodes and characters

        for (int i = 0; i < input.length(); ++i) { // LESS THAN OR EQUAL TO???
            Node temp;
            if ((temp = nodeHashMap.get(input.charAt(i))) != null) // character is already in hashmap
                ++temp.freq;
            else
                nodeHashMap.put(input.charAt(i), new Node(1, input.charAt(i)));
        }

        minHeap = new PriorityQueue<>();
        for (Node temp : nodeHashMap.values()) // iterate through all the nodes in the table
            minHeap.add(temp); // add them to the heap

        while (minHeap.size() > 1)
            minHeap.add(new Node(minHeap.poll(), minHeap.poll()));

        return minHeap.poll(); // final poll to get the head
    }

    private void binaryStringifimaker(Node someNode, String prevBinaryCode) { //creates the binary codes for characters and processes nodes for outputting to the table
        if (someNode == null)
            return;

        someNode.binaryCode = prevBinaryCode;

        if (someNode.charac != '\0') { //if its not an internal node
            addToTableStack(someNode); 
            return;
        }

        binaryStringifimaker(someNode.LChild, someNode.binaryCode + "0"); //add zero for left
        binaryStringifimaker(someNode.RChild, someNode.binaryCode + "1"); //add 1 for right

        return;
    }

    private String binaryStringification(String input) { //replaces each char with its binary code
        String binaryInput = "";
        for (int i = 0; i < input.length(); ++i) { //goes through each char in the string
            binaryInput += nodeHashMap.get(input.charAt(i)).binaryCode;  //appends the chars binary code to string
        }

        return binaryInput;
    }

    private void addToTableStack(Node someNode) {
        tableOutputStack.push("\n" + someNode.charac + "\t" + someNode.freq + "\t"
                +  someNode.binaryCode);
        return;
    }

    public String decompressionize(String onesAndZeroes) { // string of ones and zeroes pass as arguements
        if (onesAndZeroes.isEmpty())
            return "";

        treeHead = new Node(""); //reintialize the tree head node

        processTable(); //read through the table and recreate the binary tree

        return textify(onesAndZeroes); 
    }

    private void processTable() {
        Node currentNode;

        try (BufferedReader fileReader = Files.newBufferedReader(Paths.get(filePath))) { // table accessed as file
            String fileLine = fileReader.readLine(); // throwaway for the headings
            String[] lineWords;

            while ((fileLine = fileReader.readLine()) != null) { // iterates through the file line by line
                if (fileLine.isBlank())
                    continue;

                lineWords = fileLine.split("\t"); //splits the line up by tabs

                if (lineWords.length == 3) { //incase theres an issue
                    currentNode = new Node(Integer.parseInt(lineWords[1]), lineWords[0].charAt(0));
                    currentNode.binaryCode = lineWords[2]; //set binary code of node
                    insertNode(currentNode); //call the insert node function to add new node to larger tree
                } else {
                    System.out.print(
                            "ERROR -- Number of words: " + lineWords.length + "  Words: ");
                    for (String word : lineWords)
                        System.out.print("\t" + word);
                }

            }

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("idk something went wrong with the reader " + e.getMessage());
        }

    }

    private void insertNode(Node someNode) {
        Node currentNode = treeHead;

        if (someNode.binaryCode == null) {
            System.out.println("Non-binary code detected");
            return;
        }

        for (int i = 0; i < someNode.binaryCode.length(); ++i) { //for each character in the binary string

            if (someNode.binaryCode.charAt(i) != '0' && someNode.binaryCode.charAt(i) != '1') {
                System.out.println("Not valid binary character detected -- " + someNode.binaryCode.charAt(i));
                return;
            }


            boolean left = (someNode.binaryCode.charAt(i) == '0' ? true : false); //if the binary is 0 -- were moving left
            Node child = left ? currentNode.LChild : currentNode.RChild;

            if (i == someNode.binaryCode.length() - 1) { //incase were at the end of the binary code
                if (left)
                    currentNode.LChild = someNode;
                else
                    currentNode.RChild = someNode;

            } else {
                if (child == null)
                    child = new Node(currentNode.binaryCode + (left ? '0' : '1'));

                if (left)
                    currentNode.LChild = child;
                else
                    currentNode.RChild = child;
            }
            currentNode = child;
        }

        return;
    }

    private String textify(String onesAndZeroes) { //goes through the ones and zeroes string moving accordingly until a character is reached
        Node currentNode = treeHead;
        String output = "";

        for (int i = 0; i < onesAndZeroes.length(); ++i) { //for each char in the binary string array

            currentNode = onesAndZeroes.charAt(i) == '0' ? currentNode.LChild : currentNode.RChild;
            
            if (currentNode.charac != '\0') { //were not at an internal leaf
                output += currentNode.charac; //add character to string of what was the inp
                currentNode = treeHead; //reset the current node to the beginning
            }
        }

        return output;
    }

}