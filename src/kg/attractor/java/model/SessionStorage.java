package kg.attractor.java.model;

import java.util.HashMap;
import java.util.Map;

public class SessionStorage {
    private static final Map<String, Employee> sessions = new HashMap<>();

    public static void save(String token, Employee user) {
        sessions.put(token, user);
    }

    public static Employee get(String token) {
        return sessions.get(token);
    }
}
