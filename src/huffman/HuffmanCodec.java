package huffman;

public class HuffmanCodec {
    private int[] frequency = new int[6];
    private HuffmanNode root;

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
}