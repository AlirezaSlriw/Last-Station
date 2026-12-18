package station;

import ds.Queue;
import ds.Stack;
import ds.WagonNode;
import huffman.HuffmanCodec;

public class StationEngine {
    private final Queue input = new Queue();
    private final Stack stack;
    private final Queue output = new Queue();
    private final IdRegistry ids = new IdRegistry();
    private final EventLog log = new EventLog();
    private final HuffmanCodec codec = new HuffmanCodec();
    //M
    private final int maxCount;
    //W
    private final int maxWeight;
    private int failureCount = 0;

    // O(1)
    public StationEngine(int maxCount, int maxWeight){
        this.maxCount = maxCount;
        this.maxWeight = maxWeight;
        this.stack = new Stack(maxCount, maxWeight);
    }

    // O(1)
    public WagonNode getInputHead(){ return input.peek(); }
    // O(1)
    public WagonNode getStackTop(){ return stack.peek(); }
    // O(1)
    public WagonNode getOutputHead(){ return output.peek(); }

    // O(1)
    public int getInputSize(){ return input.size(); }
    // O(1)
    public int getStackSize(){ return stack.size(); }
    // O(1)
    public int getOutputSize(){ return output.size(); }

    // O(1)
    public int getCurrentWeight(){ return stack.getCurrentWeight(); }
    // O(1)
    public int getMaxCount(){ return maxCount; }
    // O(1)
    public int getMaxWeight(){ return maxWeight; }
    // O(1)
    public int getFailureCount(){ return failureCount; }
    // O(n)
    public String getEventLog(){ return log.getLog(); }

    // O(1)
    public Result recordFailure(String message){
        failureCount++;
        log.record('F');
        return Result.fail(message);
    }

    //Releases every remaining wagon
    // O(n)
    public void shutdown(){
        input.clear();
        output.clear();
        stack.clear();
    }

    //Weight above W is allowed in the input queue (it is only checked on PUSH)
    // O(m) amortized (m = number of registered ids)
    public Result enqueue(int id, int weight){
        if(id <= 0){
            return recordFailure("ENQ rejected: id must be a positive whole number.");
        }
        if(weight <= 0){
            return recordFailure("ENQ rejected: weight must be a positive whole number.");
        }
        if(ids.contain(id)){
            return recordFailure("ENQ rejected: id " + id + " has already been used.");
        }

        ids.register(id);
        input.enqueue(new WagonNode(id, weight));
        log.record('A');
        return Result.ok("Wagon " + id + " (weight " + weight + ") added to the input queue.");
    }

    //All checks happen before anything is moved
    // O(1)
    public Result push(){
        WagonNode head = input.peek();
        if(head == null){
            return recordFailure("PUSH rejected: the input queue is empty.");
        }
        if(stack.isFull()){
            return recordFailure("PUSH rejected: the stack is full (limit m = " + maxCount + ").");
        }
        if(stack.wouldExceedWeight(head.getWeight())){
            int total = stack.getCurrentWeight() + head.getWeight();
            return recordFailure("PUSH rejected: total weight would be " + total
                    + ", above the limit W = " + maxWeight + ".");
        }

        WagonNode wagon = input.dequeue();
        stack.push(wagon);
        log.record('B');
        return Result.ok("Wagon " + wagon.getId() + " moved from the input queue to the stack.");
    }

    // O(1)
    public Result pop(){
        if(stack.isEmpty()){
            return recordFailure("POP rejected: the stack is empty.");
        }

        WagonNode wagon = stack.pop();
        output.enqueue(wagon);
        log.record('C');
        return Result.ok("Wagon " + wagon.getId() + " moved from the stack to the output queue.");
    }

    // O(1)
    public Result bypass(){
        if(input.isEmpty()){
            return recordFailure("BYPASS rejected: the input queue is empty.");
        }

        WagonNode wagon = input.dequeue();
        output.enqueue(wagon);
        log.record('D');
        return Result.ok("Wagon " + wagon.getId() + " went straight to the output queue.");
    }

    //The id stays registered in IdRegistry so it can never be used again
    // O(1)
    public Result dequeue(){
        if(output.isEmpty()){
            return recordFailure("DEQ rejected: the output queue is empty.");
        }

        WagonNode wagon = output.dequeue();
        log.record('E');
        return Result.ok("Wagon " + wagon.getId() + " (weight " + wagon.getWeight() + ") left the station.");
    }

    //Read-only. changes nothing and records no event
    // O(n)
    public Result find(int id){
        String found = search("input queue", "front", input.peek(), id);
        if(found == null){ found = search("stack", "top", stack.peek(), id); }
        if(found == null){ found = search("output queue", "front", output.peek(), id); }
        if(found == null){ return Result.ok("Wagon " + id + " was not found in any section."); }
        return Result.ok(found);
    }

    // O(n)
    private String search(String section, String from, WagonNode head, int id){
        int position = 1;
        WagonNode current = head;
        while(current != null){
            if(current.getId() == id){
                return "Wagon " + id + " found in the " + section + " at position " + position
                        + " (counted from the " + from + "), weight " + current.getWeight() + ".";
            }
            current = current.getNext();
            position++;
        }
        return null;
    }

    //Runs Huffman on the recorded events
    // O(n + k^2)
    public Result compress(){
        return Result.ok(codec.compress(log.getLog()));
    }
}