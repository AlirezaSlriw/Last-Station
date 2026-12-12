package huffman;

public class HuffmanNode {
    //symbol = '\0' means this node doesn't have a symbol.
    private final char symbol;
    private final int freq;
    private final int order;
    private final HuffmanNode left;
    private final HuffmanNode right;

    public HuffmanNode(char symbol, int freq, int order, HuffmanNode left, HuffmanNode right){
        this.symbol = symbol;
        this.freq = freq;
        this.order = order;
        this.left = left;
        this.right = right;
    }

    public char getSymbol(){
        return this.symbol;
    }

    public int getFreq(){
        return this.freq;
    }

    public int getOrder(){
        return this.order;
    }

    public HuffmanNode getLeft(){
        return this.left;
    }

    public HuffmanNode getRight(){
        return this.right;
    }

    public boolean isLeaf(){
        return (this.left == null && this.right == null);
    }
}
