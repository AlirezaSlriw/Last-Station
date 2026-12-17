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
    //m
    private final int maxCount;
    //w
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
}