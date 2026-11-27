package ecommerceapp.service;

import ecommerceapp.model.CartItem;
import ecommerceapp.model.Product;
import java.util.ArrayList;
import java.util.List;

public class CartService {
    private final List<CartItem> items = new ArrayList<>();

    public boolean addItem(Product product, int quantity) {
        if (product == null || quantity <= 0) {
            return false;
        }

        for (CartItem item : items) {
            if (item.getProduct().getId() == product.getId()) {
                if (quantity > product.getStock()) {
                    return false;
                }
                item.increaseQuantity(quantity);
                product.reduceStock(quantity);
                return true;
            }
        }

        if (quantity > product.getStock()) {
            return false;
        }
        items.add(new CartItem(product, quantity));
        product.reduceStock(quantity);
        return true;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public double getTotal() {
        double total = 0;
        for (CartItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    public void clear() {
        items.clear();
    }

    public boolean removeItem(int productId) {
        for (CartItem item : items) {
            if (item.getProduct().getId() == productId) {
                item.getProduct().restoreStock(item.getQuantity());
                items.remove(item);
                return true;
            }
        }
        return false;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
