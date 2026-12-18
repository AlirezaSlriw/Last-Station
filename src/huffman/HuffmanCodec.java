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
    // O(n)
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

    // O(1)
    public int[] getFrequency(){
        return frequency.clone();
    }

    // O(1)
    public void buildLeaves(){
        pool = new HuffmanNode[6];
        poolSize = 0;
        nextOrder = 1;
        root = null;
        codes = new String[6];
        mergeLog.setLength(0);


        for(int i = 0; i <= 5; i++){
            if(frequency[i] > 0){
                HuffmanNode leaf = new HuffmanNode((char)('A' + i), frequency[i], nextOrder, null, null);
                nextOrder++;

                addToPool(leaf);
            }
        }

    }

    // O(1)
    private boolean isLess(HuffmanNode a, HuffmanNode b){
        int freqA = a.getFreq();
        int freqB = b.getFreq();
        return (freqA != freqB) ? (freqA < freqB) : (a.getOrder() < b.getOrder());
    }

    // O(k)
    HuffmanNode extractMin(){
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

    // O(1)
    private void addToPool(HuffmanNode node){
        pool[poolSize] = node;
        poolSize++;
    }

    // O(k^2)
    public void buildTree(){
        if(poolSize == 0){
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
    // O(1)
    HuffmanNode getRoot(){
        return root;
    }

    // O(k)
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

    // O(k)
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

    // O(1)
    public String getCode(char c){
        if(c < 'A' || c > 'F'){
            return null;
        }
        return codes[c - 'A'];
    }


    //encode must be called with the same string that was used to build the tree
    //Characters without a code (outside ['A', 'F'] or absent from the tree) are skipped
    // O(n)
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
    // O(m)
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

    // O(1)
    public int getTotalSymbols(){
        int sum = 0;
        for(int x : frequency){
            sum += x;
        }
        return sum;
    }

    //Call buildCodes() first, on the tree built from the same frequencies
    // O(1)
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
    // O(1)
    public double getRatio(){
        int L = getTotalSymbols();
        if (L == 0) return -1.0;

        int B = getEncodedBitCount();
        return B / (3.0 * L);
    }

    //Returns -1.0 when the ratio is not computable (L = 0).
    // O(1)
    public double getReduction(){
        double ratio = getRatio();
        if (ratio < 0) return -1.0;

        return 100 * (1 - ratio);
    }

    // O(n + m)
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
    // O(1)
    private String label(HuffmanNode node){
        if(node.isLeaf()){
            return node.getSymbol() + "(" + node.getFreq() + ")";
        }
        return "N" + node.getOrder() + "(" + node.getFreq() + ")";
    }

    // O(k)
    public String getMergeLog(){
        return mergeLog.toString();
    }

    //Draws the final tree as indented text (0 = left child, 1 = right child)
    //Returns an empty string when there is no tree
    // O(k)
    public String getTreeText(){
        StringBuilder out = new StringBuilder();
        appendTree(root, "", "", out);
        return out.toString();
    }

    // O(k)
    private void appendTree(HuffmanNode node, String indent, String edge, StringBuilder out){
        if(node == null) return;

        out.append(indent).append(edge).append(label(node)).append("\n");
        appendTree(node.getLeft(), indent + "  ", "0: ", out);
        appendTree(node.getRight(), indent + "  ", "1: ", out);
    }

    //Runs the whole process on s and returns a full text report
    //Null input is treated as an empty string
    // O(n + k^2)
    public String compress(String s){
        if(s == null){
            s = "";
        }

        calculateFrequency(s);
        buildLeaves();
        buildTree();
        buildCodes();

        StringBuilder sb = new StringBuilder();
        int L = getTotalSymbols();

        sb.append("=== Huffman Report ===\n");

        //L = 0: nothing to compress, ratio is not computable
        if(L == 0){
            sb.append("Report is empty (L = 0): compression ratio is not computable.\n");
            return sb.toString();
        }

        sb.append("Events: ").append(s).append("\n");
        sb.append("L = ").append(L).append("\n\n");

        //Frequencies (only symbols that appear)
        sb.append("Frequencies:\n");
        int[] freq = getFrequency();
        int distinct = 0;
        for(int i = 0; i < 6; i++){
            if(freq[i] > 0){
                sb.append((char) ('A' + i)).append(": ").append(freq[i]).append("\n");
                distinct++;
            }
        }
        sb.append("\n");

        //Merge steps
        sb.append("Merge steps:\n");
        String log = getMergeLog();
        if(log.isEmpty()){
            sb.append("(none)\n");
        }
        else{
            sb.append(log);
        }
        sb.append("\n");

        //Final tree
        sb.append("Final tree:\n");
        sb.append(getTreeText());
        sb.append("\n");

        //Codes
        sb.append("Codes:\n");
        for(char c = 'A'; c <= 'F'; c++){
            String code = getCode(c);
            if(code != null){
                sb.append(c).append(" = ").append(code).append("\n");
            }
        }
        if(distinct == 1){
            sb.append("Note: only one distinct symbol, so its code is 0 and no merge is needed.\n");
        }
        sb.append("\n");

        //Encoded string and statistics
        sb.append("Encoded: ").append(encode(s)).append("\n");
        sb.append("B = ").append(getEncodedBitCount()).append(" bits, 3 * L = ")
                .append(3 * L).append(" bits\n");
        sb.append(String.format("Ratio = %.4f\n", getRatio()));
        sb.append(String.format("Reduction = %.2f%%\n", getReduction()));

        //Round-trip check
        sb.append("Decode(Encode(S)) == S: ")
                .append(verifyRoundTrip(s) ? "OK" : "FAILED").append("\n\n");

        //Complexity note required by the project statement
        sb.append("Complexity: the two minimum nodes are chosen by a linear scan over the pool, ")
                .append("O(k) per selection. It is done 2(k-1) times, so tree construction is O(k^2). ")
                .append("Since k <= 6, this is effectively constant.\n");

        return sb.toString();
    }
}