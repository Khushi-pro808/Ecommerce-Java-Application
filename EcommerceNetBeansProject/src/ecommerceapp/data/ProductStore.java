package ecommerceapp.data;

import ecommerceapp.model.Product;
import java.util.ArrayList;
import java.util.List;

public class ProductStore {
    private static final List<Product> products = new ArrayList<>();

    static {
        products.add(new Product(101, "Wireless Mouse", "Electronics", 799.00, 25, "/ecommerceapp/resources/images/wireless-mouse.png"));
        products.add(new Product(102, "Mechanical Keyboard", "Electronics", 2499.00, 15, "/ecommerceapp/resources/images/mechanical-keyboard.png"));
        products.add(new Product(103, "USB-C Cable", "Electronics", 349.00, 60, "/ecommerceapp/resources/images/usb-c-cable.png"));
        products.add(new Product(104, "Java Programming Book", "Books", 599.00, 30, "/ecommerceapp/resources/images/java-book.png"));
        products.add(new Product(105, "Data Structures Book", "Books", 749.00, 20, "/ecommerceapp/resources/images/data-structures-book.png"));
        products.add(new Product(106, "Coffee Mug", "Home", 299.00, 45, "/ecommerceapp/resources/images/coffee-mug.png"));
        products.add(new Product(107, "Desk Lamp", "Home", 1299.00, 18, "/ecommerceapp/resources/images/desk-lamp.png"));
        products.add(new Product(108, "Water Bottle", "Home", 499.00, 35, "/ecommerceapp/resources/images/water-bottle.png"));
    }

    public static List<Product> getProducts() {
        return products;
    }

    public static Product findById(int id) {
        for (Product p : products) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    public static synchronized String addProduct(String name, String category, double price, int stock) {
        return addProduct(name, category, price, stock, null);
    }

    public static synchronized String addProduct(String name, String category, double price,
                                                  int stock, String imagePath) {
        if (name == null || name.trim().isEmpty()) {
            return "Product name is required.";
        }
        if (category == null || category.trim().isEmpty()) {
            return "Category is required.";
        }
        if (price <= 0) {
            return "Price must be greater than zero.";
        }
        if (stock < 0) {
            return "Stock cannot be negative.";
        }

        int nextId = 100;
        for (Product product : products) {
            if (product.getId() >= nextId) {
                nextId = product.getId() + 1;
            }
        }
        products.add(new Product(nextId, name.trim(), category.trim(), price, stock, imagePath));
        return null;
    }

    public static synchronized boolean restock(int id, int quantity) {
        Product product = findById(id);
        if (product == null || quantity <= 0) {
            return false;
        }
        product.restoreStock(quantity);
        return true;
    }

    public static synchronized boolean removeProduct(int id) {
        Product product = findById(id);
        return product != null && products.remove(product);
    }
}
