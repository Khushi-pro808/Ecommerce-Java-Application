package ecommerceapp.service;

import ecommerceapp.data.OrderStore;
import ecommerceapp.model.CartItem;
import ecommerceapp.model.Order;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class OrderService {
    private static int orderCounter = 1000;

    public static String placeOrder(List<CartItem> items, double total) {
        return placeOrder(items, total, "customer");
    }

    public static String placeOrder(List<CartItem> items, double total, String username) {
        if (items == null || items.isEmpty()) {
            return null;
        }

        orderCounter++;
        String orderId = "ORD-" + orderCounter;
        String date = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        OrderStore.add(new Order(orderId, username, date, total, items));

        System.out.println("Order placed: " + orderId);
        System.out.println("Date: " + date);
        System.out.println("Items: " + items.size());
        System.out.printf("Total: Rs. %.2f%n", total);

        return orderId;
    }
}
