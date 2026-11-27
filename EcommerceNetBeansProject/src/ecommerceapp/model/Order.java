package ecommerceapp.model;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private final String id;
    private final String username;
    private final String date;
    private final double total;
    private final List<CartItem> items;

    public Order(String id, String username, String date, double total, List<CartItem> items) {
        this.id = id;
        this.username = username;
        this.date = date;
        this.total = total;
        this.items = new ArrayList<>();
        for (CartItem item : items) {
            this.items.add(new CartItem(item.getProduct(), item.getQuantity()));
        }
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getDate() { return date; }
    public double getTotal() { return total; }
    public List<CartItem> getItems() { return new ArrayList<>(items); }
}
