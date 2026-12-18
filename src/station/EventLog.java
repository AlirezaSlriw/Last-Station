package station;

public class EventLog {
    private final StringBuilder sb = new StringBuilder();

    // O(1)
    public void record(char symbol) {
        if (symbol < 'A' || symbol > 'F') {
            return;
        }
        sb.append(symbol);
    }

    // O(n)
    public String getLog() {
        return sb.toString();
    }

    // O(1)
    public int length() {
        return sb.length();
    }
}