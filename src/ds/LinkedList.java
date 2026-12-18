package ds;

public class LinkedList {
    private int size = 0;
    private WagonNode head = null;
    private WagonNode tail = null;

    // O(1)
    public void addFirst(WagonNode node){
        if (node == null) return;

        node.setNext(head);
        head = node;

        if (size == 0){
            tail = node;
        }
        size++;
    }

    // O(1)
    public WagonNode removeFirst(){
        if (size == 0) return null;

        WagonNode oldHead = head;
        head = head.getNext();
        oldHead.setNext(null);
        size--;

        if (size == 0){
            tail = null;
        }

        return oldHead;
    }

    // O(1)
    public void addLast(WagonNode node){
        if (node == null) return;

        node.setNext(null);

        if(size == 0){
            head = node;
        }
        else{
            tail.setNext(node);
        }
        tail = node;
        size++;
    }

    // O(1)
    public WagonNode peekFirst(){
        return head;
    }

    // O(n)
    public void clear(){
        while (!isEmpty()){
            removeFirst();
        }
    }

    // O(1)
    public boolean isEmpty(){
        return size == 0;
    }

    // O(1)
    public int size(){
        return size;
    }
}