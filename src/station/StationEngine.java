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

    public StationEngine(int maxCount, int maxWeight){
        this.maxCount = maxCount;
        this.maxWeight = maxWeight;
        this.stack = new Stack(maxCount, maxWeight);
    }

    public WagonNode getInputHead(){ return input.peek(); }
    public WagonNode getStackTop(){ return stack.peek(); }
    public WagonNode getOutputHead(){ return output.peek(); }

    public int getInputSize(){ return input.size(); }
    public int getStackSize(){ return stack.size(); }
    public int getOutputSize(){ return output.size(); }

    public int getCurrentWeight(){ return stack.getCurrentWeight(); }
    public int getMaxCount(){ return maxCount; }
    public int getMaxWeight(){ return maxWeight; }
    public int getFailureCount(){ return failureCount; }
    public String getEventLog(){ return log.getLog(); }

    public Result recordFailure(String message){
        failureCount++;
        log.record('F');
        return Result.fail(message);
    }

    //Releases every remaining wagon
    public void shutdown(){
        input.clear();
        output.clear();
        while(!stack.isEmpty()){
            stack.pop();
        }
    }

    //Weight above W is allowed in the input queue (it is only checked on PUSH)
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
}