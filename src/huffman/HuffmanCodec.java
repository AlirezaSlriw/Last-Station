package huffman;

public class HuffmanCodec {
    private int[] frequency = new int[6];
    private HuffmanNode root;
    private HuffmanNode[] pool = new HuffmanNode[6];
    private int poolSize = 0;
    private int nextOrder = 1;
    private String[] codes = new String[6];
    private StringBuilder mergeLog = new StringBuilder();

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
        mergeLog.setLength(0);

        for(int i = 0; i <= 5; i++){
            if(frequency[i] > 0){
                HuffmanNode leaf = new HuffmanNode((char)('A' + i), frequency[i], nextOrder, null, null);
                nextOrder++;

                addToPool(leaf);
            }
        }

    }

    private boolean isLess(HuffmanNode a, HuffmanNode b){
        int freqA = a.getFreq();
        int freqB = b.getFreq();
        return (freqA != freqB) ? (freqA < freqB) : (a.getOrder() < b.getOrder());
    }

    public HuffmanNode extractMin(){
        if(poolSize == 0){
            return null;
        }

        int minIndex = 0;
        for(int i = 1; i < poolSize; i++){
            if(isLess(pool[i], pool[minIndex])){
                minIndex = i;
            }
        }
        HuffmanNode min = pool[minIndex];
        pool[minIndex] = pool[poolSize - 1];
        pool[poolSize - 1] = null;
        poolSize--;

        return min;
    }

    private void addToPool(HuffmanNode node){
        pool[poolSize] = node;
        poolSize++;
    }

    public void buildTree(){
        if(poolSize == 0){
            root = null;
            return;
        }

        int step = 1;
        while (poolSize > 1){
            HuffmanNode left = extractMin();
            HuffmanNode right = extractMin();

            HuffmanNode parent = new HuffmanNode('\0', left.getFreq() + right.getFreq(), nextOrder, left, right);
            nextOrder++;

            addToPool(parent);


            mergeLog.append("Step ").append(step).append(": ")
                    .append(label(left)).append(" + ").append(label(right))
                    .append(" -> ").append(label(parent))
                    .append(" | remaining trees: ").append(poolSize).append("\n");
            step++;
        }

        root = extractMin();
    }

    // Used for testing and later for encode/decode
    public HuffmanNode getRoot(){
        return root;
    }

    private void constructCode(HuffmanNode node, String path){
        if(node == null) return;

        if (node.isLeaf()){
            codes[node.getSymbol() - 'A'] = path;
        }
        else{
            constructCode(node.getLeft(), path + '0');
            constructCode(node.getRight(), path + '1');
        }
    }

    public void buildCodes(){
        codes = new String[6];
        if(root == null){
            return;
        }
        else if(root.isLeaf()){
            codes[root.getSymbol() - 'A'] = "0";
        }
        else{
            constructCode(root, "");
        }
    }

    public String getCode(char c){
        if(c < 'A' || c > 'F'){
            return null;
        }
        return codes[c - 'A'];
    }


    //encode must be called with the same string that was used to build the tree
    //Characters without a code (outside ['A', 'F'] or absent from the tree) are skipped
    public String encode(String s){
        if(s == null) return "";
        StringBuilder sb = new StringBuilder();

        for(char c : s.toCharArray()){
            String code = getCode(c);
            if(code != null){
                sb.append(code);
            }
        }

        return sb.toString();
    }

    //decode returns null for invalid inputs
    public String decode(String bits){
        if(bits == null || bits.equals("")) return "";
        if(root == null) return null;

        StringBuilder sb = new StringBuilder();
        HuffmanNode current = root;

        if(root.isLeaf()){
            for(char c : bits.toCharArray()){
                if(c == '0'){
                    sb.append(root.getSymbol());
                }
                else{
                    return null;
                }

            }
            return sb.toString();
        }

        for(char c : bits.toCharArray()){
            if(c == '0'){
                current = current.getLeft();
            }
            else if(c == '1'){
                current = current.getRight();

            }
            else{
                return null;
            }

            if(current.isLeaf()){
                sb.append(current.getSymbol());
                current = root;
            }
        }

        if(current != root){
            return null;
        }
        return sb.toString();
    }

    public int getTotalSymbols(){
        int sum = 0;
        for(int x : frequency){
            sum += x;
        }
        return sum;
    }

    //Call buildCodes() first, on the tree built from the same frequencies
    public int getEncodedBitCount(){
        int sum = 0;
        for(int i = 0; i < 6; i++){
            if(codes[i] != null){
                sum += codes[i].length() * frequency[i];
            }
        }
        return sum;
    }

    //Call buildCodes() first, on the tree built from the same frequencies
    //Returns -1.0 when L = 0 (not computable)
    public double getRatio(){
        int L = getTotalSymbols();
        if (L == 0) return -1.0;

        int B = getEncodedBitCount();
        return B / (3.0 * L);
    }

    //Returns -1.0 when the ratio is not computable (L = 0).
    public double getReduction(){
        double ratio = getRatio();
        if (ratio < 0) return -1.0;

        return 100 * (1 - ratio);
    }

    public boolean verifyRoundTrip(String s){
        if(s == null){
            s = "";
        }

        String decoded = decode(encode(s));
        if(decoded == null){
            return false;
        }

        return decoded.equals(s);
    }

    //Leaf -> "C(1)", internal node -> "N7(2)" (N + creation order then frequency)
    private String label(HuffmanNode node){
        if(node.isLeaf()){
            return node.getSymbol() + "(" + node.getFreq() + ")";
        }
        return "N" + node.getOrder() + "(" + node.getFreq() + ")";
    }

    public String getMergeLog(){
        return mergeLog.toString();
    }
}