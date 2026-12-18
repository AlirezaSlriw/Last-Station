package huffman;

public class HuffmanNode {
    //symbol = '\0' means this node doesn't have a symbol.
    private final char symbol;
    private final int freq;
    private final int order;
    private final HuffmanNode left;
    private final HuffmanNode right;

    // O(1)
    public HuffmanNode(char symbol, int freq, int order, HuffmanNode left, HuffmanNode right){
        this.symbol = symbol;
        this.freq = freq;
        this.order = order;
        this.left = left;
        this.right = right;
    }

    // O(1)
    public char getSymbol(){
        return this.symbol;
    }

    // O(1)
    public int getFreq(){
        return this.freq;
    }

    // O(1)
    public int getOrder(){
        return this.order;
    }

    // O(1)
    public HuffmanNode getLeft(){
        return this.left;
    }

    // O(1)
    public HuffmanNode getRight(){
        return this.right;
    }

    // O(1)
    public boolean isLeaf(){
        return (this.left == null && this.right == null);
    }
}