package event;

import java.io.Serializable;

public class Event implements Serializable {

    protected final String type;
    protected final String message;
    private static long n = 0;
    private final long id = n++;

    public Event(String type, String message) {
        this.type = type;
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public String getType() {
        return type;
    }

    @Override
    public String toString() {
        return "ID" + id + "[" + type + "] : " + message;
    }
}
