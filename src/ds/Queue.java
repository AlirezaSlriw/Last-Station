package ds;

public class Queue {

    private LinkedList list = new LinkedList();

    //O(1)
    public void enqueue(WagonNode node){
        list.addLast(node);
    }

    //O(1)
    public WagonNode dequeue(){
        return list.removeFirst();
    }

    //O(1)
    public WagonNode peek(){
        return list.peekFirst();
    }

    //O(1)
    public boolean isEmpty(){
        return list.isEmpty();
    }

    //O(1)
    public int size(){
        return list.size();
    }

    //O(n)
    public void clear(){
        list.clear();
    }

}
