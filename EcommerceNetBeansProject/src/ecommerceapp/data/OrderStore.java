package ecommerceapp.data;

import ecommerceapp.model.Order;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OrderStore {
    private static final List<Order> orders = new ArrayList<>();

    public static void add(Order order) {
        orders.add(order);
    }

    public static List<Order> getOrders() {
        return Collections.unmodifiableList(orders);
    }

    public static List<Order> findByUsername(String username) {
        List<Order> result = new ArrayList<>();
        for (Order order : orders) {
            if (order.getUsername().equalsIgnoreCase(username)) {
                result.add(order);
            }
        }
        return result;
    }
}
