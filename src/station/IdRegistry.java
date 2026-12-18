package station;

public class IdRegistry {
    private int[] ids;
    private int size;

    // O(1)
    public IdRegistry(){
        this.ids = new int[16];
        this.size = 0;
    }

    // O(n)
    public boolean contain(int id){
        for(int i = 0; i < size; i++){
            if(ids[i] == id){
                return true;
            }
        }
        return false;
    }

    // O(n)
    public void register (int id){
        if(contain(id)){
            return;
        }
        if(size == ids.length){
            int[] bigger = new int[ids.length * 2];
            for(int i = 0; i < size; i++){
                bigger[i] = ids[i];
            }
            ids = bigger;
        }
        ids[size] = id;
        size++;
    }
}