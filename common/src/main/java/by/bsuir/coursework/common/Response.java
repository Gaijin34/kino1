package by.bsuir.coursework.common;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Response implements Serializable {
    private static final long serialVersionUID = 1L;

    private final boolean ok;
    private final String message;
    private final Map<String, Object> data = new HashMap<String, Object>();

    private Response(boolean ok, String message) {
        this.ok = ok;
        this.message = message;
    }

    public static Response ok() { return new Response(true, "OK"); }
    public static Response ok(String message) { return new Response(true, message); }
    public static Response error(String message) { return new Response(false, message); }

    public boolean isOk() { return ok; }
    public String getMessage() { return message; }

    public Map<String, Object> getData() { return data; }
    public Response put(String key, Object value) {
        data.put(key, value);
        return this;
    }
}
