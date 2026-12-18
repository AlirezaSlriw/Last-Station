package ds;

public class Stack {

    private int currentWeight = 0;
    private final int maxCount;  //m
    private final int maxWeight; //W

    private LinkedList list = new LinkedList();

    //O(1)
    public Stack(int maxCount, int maxWeight){
        this.maxCount = maxCount;
        this.maxWeight = maxWeight;
    }

    //O(1)
    public int size(){
        return list.size();
    }

    //O(1)
    public int getCurrentWeight() {
        return currentWeight;
    }

    //O(1)
    public boolean wouldExceedWeight(int weight){
        return currentWeight + weight > maxWeight;
    }


    //O(1)
    public boolean isEmpty(){
        return list.isEmpty();
    }

    //O(1)
    public boolean isFull(){
        return list.size() >= maxCount;
    }

    //O(1)
    public WagonNode peek(){
            return list.peekFirst();
    }

    //O(1)
    public void push(WagonNode node) {
        if (node == null || isFull() || wouldExceedWeight(node.getWeight())) {
            return;
        }
        else{
            list.addFirst(node);
            currentWeight += node.getWeight();
        }
    }

    //O(1)
    public WagonNode pop(){
        WagonNode removed = list.removeFirst();
        if(removed != null){
            currentWeight -= removed.getWeight();
        }
        return removed;
    }

    //O(n)
    public void clear(){
        list.clear();
    }
}