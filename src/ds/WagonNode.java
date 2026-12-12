package ds;

public class WagonNode {

    private int id;
    private int weight;
    private WagonNode next;

    // O(1)
    public WagonNode(int id, int weight){
        this.id = id;
        this.weight = weight;
        this.next = null;
    }

    // O(1)
    public int getId(){
        return this.id;
    }

    // O(1)
    public int getWeight(){
        return this.weight;
    }

    // O(1)
    public WagonNode getNext(){
        return this.next;
    }

    // O(1)
    public void setNext(WagonNode next){
        this.next = next;
    }
}
