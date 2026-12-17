package station;

public class EventLog {
    private final StringBuilder sb = new StringBuilder();

    public void record(char symbol) {
        if (symbol < 'A' || symbol > 'F') {
            return;
        }
        sb.append(symbol);
    }

    public String getLog() {
        return sb.toString();
    }

    public int length() {
        return sb.length();
    }
}