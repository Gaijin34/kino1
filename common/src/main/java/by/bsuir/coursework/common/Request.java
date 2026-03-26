package by.bsuir.coursework.common;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


public class Request implements Serializable {
    private static final long serialVersionUID = 1L;

    private final CommandType type;
    private final String sessionToken;
    private final Map<String, Object> payload = new HashMap<String, Object>();

    public Request(CommandType type, String sessionToken) {
        this.type = type;
        this.sessionToken = sessionToken;
    }

    public CommandType getType() { return type; }
    public String getSessionToken() { return sessionToken; }

    public Map<String, Object> getPayload() { return payload; }
    public Request put(String key, Object value) {
        payload.put(key, value);
        return this;
    }
}
