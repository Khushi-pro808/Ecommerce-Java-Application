package ecommerceapp.ui;

import ecommerceapp.data.ProductStore;
import ecommerceapp.model.Product;
import ecommerceapp.service.ProductImageService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminFrame extends JDialog {
    private final DefaultTableModel model;
    private final JTable table;

    public AdminFrame(JFrame parent) {
        super(parent, "JavaShop - Product Administration", true);
        setSize(760, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        model = new DefaultTableModel(
                new String[]{"ID", "Name", "Category", "Price", "Stock"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton addButton = new JButton("Add Product");
        JButton restockButton = new JButton("Restock");
        JButton removeButton = new JButton("Remove");
        JButton closeButton = new JButton("Close");
        buttons.add(addButton);
        buttons.add(restockButton);
        buttons.add(removeButton);
        buttons.add(closeButton);
        add(buttons, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addProduct());
        restockButton.addActionListener(e -> restock());
        removeButton.addActionListener(e -> removeProduct());
        closeButton.addActionListener(e -> dispose());

        refresh();
    }

    private void refresh() {
        model.setRowCount(0);
        for (Product product : ProductStore.getProducts()) {
            model.addRow(new Object[]{
                    product.getId(), product.getName(), product.getCategory(),
                    product.getPrice(), product.getStock()
            });
        }
    }

    private int selectedId() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : (int) model.getValueAt(row, 0);
    }

    private void addProduct() {
        JTextField name = new JTextField();
        JTextField category = new JTextField();
        JTextField price = new JTextField();
        JTextField stock = new JTextField("0");
        JTextField imageUrl = new JTextField();
        JPanel panel = new JPanel(new GridLayout(5, 2, 8, 8));
        panel.add(new JLabel("Name:")); panel.add(name);
        panel.add(new JLabel("Category:")); panel.add(category);
        panel.add(new JLabel("Price:")); panel.add(price);
        panel.add(new JLabel("Stock:")); panel.add(stock);
        panel.add(new JLabel("Image URL:")); panel.add(imageUrl);

        if (JOptionPane.showConfirmDialog(this, panel, "Add Product",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String error = ProductStore.addProduct(name.getText(),
                    category.getText(), Double.parseDouble(price.getText().trim()),
                    Integer.parseInt(stock.getText().trim()), null);
            if (error != null) {
                JOptionPane.showMessageDialog(this, error,
                        "Invalid Product", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Product addedProduct = ProductStore.getProducts()
                    .get(ProductStore.getProducts().size() - 1);
            if (!imageUrl.getText().trim().isEmpty()) {
                try {
                    String imagePath = ProductImageService.download(
                            imageUrl.getText(), addedProduct.getId());
                    if (imagePath != null) {
                        addedProduct.setImagePath(imagePath);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                            "Product added, but image download failed:\n" + ex.getMessage(),
                            "Image Download Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
            refresh();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter valid numeric price and stock values.",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void restock() {
        int id = selectedId();
        if (id < 0) {
            JOptionPane.showMessageDialog(this, "Select a product first.");
            return;
        }
        String value = JOptionPane.showInputDialog(this, "Quantity to add:");
        if (value == null) return;
        try {
            int quantity = Integer.parseInt(value.trim());
            if (!ProductStore.restock(id, quantity)) {
                JOptionPane.showMessageDialog(this,
                        "Quantity must be greater than zero.",
                        "Invalid Quantity", JOptionPane.WARNING_MESSAGE);
                return;
            }
            refresh();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid quantity.", "Invalid Input",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void removeProduct() {
        int id = selectedId();
        if (id < 0) {
            JOptionPane.showMessageDialog(this, "Select a product first.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "Remove selected product?", "Confirm Removal",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION
                && ProductStore.removeProduct(id)) {
            refresh();
        }
    }
}
