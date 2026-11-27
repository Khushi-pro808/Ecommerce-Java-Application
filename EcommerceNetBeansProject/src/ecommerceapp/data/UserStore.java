package ecommerceapp.data;

import ecommerceapp.model.User;
import java.util.HashMap;
import java.util.Map;

public class UserStore {
    private static final Map<String, String> users = new HashMap<>();

    static {
        users.put("admin", "admin123");
        users.put("customer", "customer123");
    }

    public static boolean isValidUser(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        String normalizedUsername = username.trim().toLowerCase();
        return password.equals(users.get(normalizedUsername));
    }

    public static String getRole(String username) {
        if (username != null && "admin".equals(username.trim().toLowerCase())) {
            return "ADMIN";
        }
        return "CUSTOMER";
    }

    public static String register(String username, String password) {
        if (username == null || password == null) {
            return "Enter a username and password.";
        }

        String normalizedUsername = username.trim().toLowerCase();
        if (normalizedUsername.length() < 3) {
            return "Username must be at least 3 characters.";
        }
        if (password.length() < 6) {
            return "Password must be at least 6 characters.";
        }
        if (users.containsKey(normalizedUsername)) {
            return "That username is already registered.";
        }

        users.put(normalizedUsername, password);
        return null;
    }
}
