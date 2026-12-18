package station;

public class Result {
    private final boolean success;
    private final String message;

    // O(1)
    private Result(boolean success, String message){
        this.success = success;
        this.message = message;
    }

    // O(1)
    public static Result ok(String message){
        return new Result(true, message);
    }

    // O(1)
    public static Result fail(String message){
        return new Result(false, message);
    }

    // O(1)
    public boolean isSuccess() {
        return success;
    }
    // O(1)
    public String getMessage(){
        return message;
    }
}