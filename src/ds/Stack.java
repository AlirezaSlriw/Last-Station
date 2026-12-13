package ds;

public class Stack {

    private WagonNode top = null;
    private int size = 0;
    private int currentWeight = 0;
    private int maxCount;  //m
    private int maxWeight; //W

    //O(1)
    public Stack(int maxCount, int maxWeight){
        this.maxCount = maxCount;
        this.maxWeight = maxWeight;
    }

    //O(1)
    public int getSize(){
        return size;
    }

    //O(1)
    public int getCurrentWeight() {
        return currentWeight;
    }

    //O(1)
    public boolean isEmpty(){
        return size == 0;
    }

    //O(1)
    public WagonNode peek(){
        if(isEmpty()){
            return null;
        }
            return top;
    }

    //O(1)
    public void push(WagonNode node) {
        if (node == null) {
            return;
        }
        if (size + 1 > maxCount || currentWeight + node.getWeight() > maxWeight) {
            return;
        }
        node.setNext(top);
        top = node;
        size++;
        currentWeight += node.getWeight();
    }

    //O(1)
    public WagonNode pop(){
        if(isEmpty()){
            return null;
        }
        WagonNode removed = top;
        top = top.getNext();
        removed.setNext(null);
        size--;
        currentWeight -= removed.getWeight();
        return removed;
    }
}