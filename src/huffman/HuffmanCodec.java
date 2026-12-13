package huffman;

public class HuffmanCodec {
    private int[] frequency = new int[6];
    private HuffmanNode root;
    private HuffmanNode[] pool = new HuffmanNode[6];
    private int poolSize = 0;
    private int nextOrder = 1;

    //Null input is treated as an empty string
    //Characters outside ['A','F'] are ignored
    public void calculateFrequency(String s){
        frequency = new int[6];
        if(s != null){
            for(char c : s.toCharArray()){
                if ('A' <= c && c <= 'F'){
                    frequency[c - 'A'] += 1;
                }
            }
        }
    }

    public int[] getFrequency(){
        return frequency.clone();
    }

    public void buildLeaves(){
        pool = new HuffmanNode[6];
        poolSize = 0;
        nextOrder = 1;
        root = null;

        for(int i = 0; i <= 5; i++){
            if(frequency[i] > 0){
                HuffmanNode leaf = new HuffmanNode((char)('A' + i), frequency[i], nextOrder, null, null);
                nextOrder++;

                pool[poolSize] = leaf;
                poolSize++;
            }
        }

    }

    public int getPoolSize(){
        return poolSize;
    }
}