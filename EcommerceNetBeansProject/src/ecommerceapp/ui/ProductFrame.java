package ecommerceapp.ui;

import ecommerceapp.data.ProductStore;
import ecommerceapp.model.Product;
import ecommerceapp.service.CartService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImage;

public class ProductFrame extends JFrame {

    private final CartService cart = new CartService();
    private final DefaultTableModel tableModel;
    private final JTable productTable;
    private final JLabel totalLabel = new JLabel("Cart Total: Rs. 0.00");
    private final JLabel userLabel;
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> categoryFilter = new JComboBox<>();
    private final String username;
    private final String role;

    public ProductFrame(String username, String role) {
        this.username = username;
        this.role = role;
        setTitle("JavaShop - Product Catalog");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        userLabel = new JLabel("Welcome, " + username + " | Role: " + role);
        userLabel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));

        String[] columns = {"Image", "ID", "Product Name", "Category", "Price", "Stock"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Product p : ProductStore.getProducts()) {
            tableModel.addRow(new Object[]{
                    getProductIcon(p),
                    p.getId(),
                    p.getName(),
                    p.getCategory(),
                    p.getPrice(),
                    p.getStock()
            });
        }

        productTable = new JTable(tableModel);
        productTable.setRowHeight(70);
        productTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        productTable.getColumnModel().getColumn(0).setPreferredWidth(90);
        productTable.getColumnModel().getColumn(0).setMaxWidth(110);
        add(new JScrollPane(productTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));

        JTextField quantityField = new JTextField("1", 4);
        JButton addButton = new JButton("Add to Cart");
        JButton viewCartButton = new JButton("View Cart");
        JButton refreshButton = new JButton("Refresh");
        JButton historyButton = new JButton("Order History");
        JButton adminButton = new JButton("Admin");
        JButton logoutButton = new JButton("Logout");

        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));

        bottom.add(new JLabel("Quantity:"));
        bottom.add(quantityField);
        bottom.add(addButton);
        bottom.add(viewCartButton);
        bottom.add(refreshButton);
        bottom.add(historyButton);
        if ("ADMIN".equals(role)) {
            bottom.add(adminButton);
        }
        bottom.add(logoutButton);
        bottom.add(totalLabel);

        add(bottom, BorderLayout.SOUTH);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.add(userLabel);
        top.add(new JLabel("Search:"));
        top.add(searchField);
        categoryFilter.addItem("All Categories");
        for (Product product : ProductStore.getProducts()) {
            String category = product.getCategory();
            if (!containsCategory(category)) {
                categoryFilter.addItem(category);
            }
        }
        top.add(categoryFilter);
        add(top, BorderLayout.NORTH);
        userLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        addButton.addActionListener(e -> addToCart(quantityField));
        viewCartButton.addActionListener(e -> new CartFrame(cart, this).setVisible(true));
        refreshButton.addActionListener(e -> refreshTable());
        historyButton.addActionListener(e ->
                new OrderHistoryFrame(username, this).setVisible(true));
        adminButton.addActionListener(e -> new AdminFrame(this).setVisible(true));
        logoutButton.addActionListener(e -> logout());
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
        });
        categoryFilter.addActionListener(e -> refreshTable());
    }

    private void addToCart(JTextField quantityField) {
        int selectedRow = productTable.getSelectedRow();

        if (selectedRow < 0) {
            showMessage("Please select a product first.",
                    "No Product Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int productId = (int) tableModel.getValueAt(selectedRow, 1);
            int quantity = Integer.parseInt(quantityField.getText().trim());

            Product product = ProductStore.findById(productId);

            if (product == null) {
                showMessage("Product not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (quantity <= 0) {
                showMessage("Quantity must be greater than zero.",
                        "Invalid Quantity", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (quantity > product.getStock()) {
                showMessage("Only " + product.getStock() + " item(s) available.",
                        "Stock Limit", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean added = cart.addItem(product, quantity);

            if (added) {
                refreshTable();
                updateTotal();
                showMessage(quantity + " item(s) added to cart.",
                        "Cart Updated", JOptionPane.INFORMATION_MESSAGE);
            } else {
                showMessage("Unable to add product to cart.",
                        "Cart Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            showMessage("Please enter a valid quantity.",
                    "Invalid Quantity", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void refreshTable() {
        tableModel.setRowCount(0);

        for (Product p : ProductStore.getProducts()) {
            String search = searchField.getText().trim().toLowerCase();
            String category = (String) categoryFilter.getSelectedItem();
            boolean matchesSearch = search.isEmpty()
                    || p.getName().toLowerCase().contains(search)
                    || p.getCategory().toLowerCase().contains(search);
            boolean matchesCategory = category == null
                    || "All Categories".equals(category)
                    || p.getCategory().equals(category);
            if (!matchesSearch || !matchesCategory) {
                continue;
            }
            tableModel.addRow(new Object[]{
                    getProductIcon(p),
                    p.getId(),
                    p.getName(),
                    p.getCategory(),
                    p.getPrice(),
                    p.getStock()
            });
        }

        updateTotal();
    }

    private void updateTotal() {
        totalLabel.setText(String.format("Cart Total: Rs. %.2f", cart.getTotal()));
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void showMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }

    private boolean containsCategory(String category) {
        for (int i = 0; i < categoryFilter.getItemCount(); i++) {
            if (category.equals(categoryFilter.getItemAt(i))) {
                return true;
            }
        }
        return false;
    }

    private void logout() {
        int confirmed = JOptionPane.showConfirmDialog(this,
                "Log out of JavaShop?", "Confirm Logout",
                JOptionPane.YES_NO_OPTION);
        if (confirmed == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    public String getUsername() {
        return username;
    }

    private ImageIcon getProductIcon(Product product) {
        java.net.URL resource = product.getImagePath() == null
                ? null : getClass().getResource(product.getImagePath());
        if (resource == null && product.getImagePath() != null) {
            String relative = product.getImagePath().replace(
                    "/ecommerceapp/", "ecommerceapp/");
            java.io.File buildFile = new java.io.File(
                    "build/classes/" + relative);
            java.io.File sourceFile = new java.io.File(
                    "src/" + relative);
            java.io.File imageFile = buildFile.isFile()
                    ? buildFile : (sourceFile.isFile() ? sourceFile : null);
            if (imageFile != null) {
                ImageIcon icon = new ImageIcon(imageFile.getAbsolutePath());
                Image scaled = icon.getImage().getScaledInstance(
                        64, 64, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            }
        }
        if (resource == null) {
            BufferedImage image = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(new Color(238, 243, 248));
            graphics.fillRoundRect(4, 4, 88, 88, 18, 18);

            String name = product.getName().toLowerCase();
            graphics.setStroke(new BasicStroke(5));
            if (name.contains("mouse")) {
                graphics.setColor(new Color(55, 99, 170));
                graphics.fillOval(30, 20, 36, 56);
                graphics.setColor(Color.WHITE);
                graphics.drawLine(48, 20, 48, 43);
            } else if (name.contains("keyboard")) {
                graphics.setColor(new Color(70, 78, 92));
                graphics.fillRoundRect(14, 32, 68, 38, 8, 8);
                graphics.setColor(new Color(210, 215, 220));
                for (int row = 0; row < 2; row++) {
                    for (int column = 0; column < 7; column++) {
                        graphics.fillRect(21 + column * 8, 40 + row * 12, 5, 5);
                    }
                }
            } else if (name.contains("cable")) {
                graphics.setColor(new Color(70, 78, 92));
                graphics.drawArc(18, 24, 60, 48, 180, 180);
                graphics.fillRect(16, 47, 18, 12);
                graphics.fillRect(64, 47, 18, 12);
            } else if (name.contains("book")) {
                graphics.setColor(new Color(55, 99, 170));
                graphics.fillRect(24, 18, 48, 60);
                graphics.setColor(Color.WHITE);
                graphics.fillRect(34, 28, 28, 4);
                graphics.fillRect(34, 38, 28, 4);
            } else if (name.contains("mug")) {
                graphics.setColor(new Color(145, 91, 55));
                graphics.fillRoundRect(20, 28, 48, 48, 12, 12);
                graphics.setColor(Color.WHITE);
                graphics.fillOval(27, 35, 34, 34);
                graphics.setColor(new Color(145, 91, 55));
                graphics.drawArc(58, 38, 25, 28, 270, 180);
            } else if (name.contains("lamp")) {
                graphics.setColor(new Color(230, 170, 45));
                graphics.fillPolygon(new int[]{28, 68, 76, 20},
                        new int[]{28, 28, 48, 48}, 4);
                graphics.setColor(new Color(70, 78, 92));
                graphics.fillRect(46, 48, 6, 34);
            } else if (name.contains("bottle")) {
                graphics.setColor(new Color(64, 149, 205));
                graphics.fillRoundRect(34, 24, 28, 56, 12, 12);
                graphics.fillRect(42, 16, 12, 12);
            } else {
                graphics.setColor(new Color(55, 99, 170));
                graphics.fillOval(24, 24, 48, 48);
                graphics.setColor(Color.WHITE);
                graphics.setFont(new Font("Segoe UI", Font.BOLD, 18));
                String initial = product.getName().isEmpty()
                        ? "P" : product.getName().substring(0, 1).toUpperCase();
                graphics.drawString(initial, 42, 55);
            }
            graphics.dispose();
            return new ImageIcon(image);
        }
        ImageIcon icon = new ImageIcon(resource);
        Image scaled = icon.getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
}