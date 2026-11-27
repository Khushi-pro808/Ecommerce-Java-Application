package ecommerceapp.ui;

import ecommerceapp.model.CartItem;
import ecommerceapp.service.CartService;
import ecommerceapp.service.OrderService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CartFrame extends JFrame {
    private final CartService cart;
    private final ProductFrame parent;
    private final DefaultTableModel cartModel;
    private final JLabel totalLabel = new JLabel();

    public CartFrame(CartService cart, ProductFrame parent) {
        this.cart = cart;
        this.parent = parent;

        setTitle("JavaShop - Shopping Cart");
        setSize(700, 480);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        String[] columns = {"Product", "Unit Price", "Quantity", "Subtotal"};
        cartModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable cartTable = new JTable(cartModel);
        cartTable.setRowHeight(28);
        add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton removeButton = new JButton("Remove Selected");
        JButton checkoutButton = new JButton("Checkout");
        JButton closeButton = new JButton("Close");

        bottom.add(removeButton);
        bottom.add(checkoutButton);
        bottom.add(closeButton);
        add(bottom, BorderLayout.SOUTH);

        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        totalPanel.add(totalLabel);
        add(totalPanel, BorderLayout.NORTH);

        removeButton.addActionListener(e -> removeSelected(cartTable));
        checkoutButton.addActionListener(e -> checkout());
        closeButton.addActionListener(e -> dispose());

        loadCart();
    }

    private void loadCart() {
        cartModel.setRowCount(0);

        for (CartItem item : cart.getItems()) {
            cartModel.addRow(new Object[]{
                    item.getProduct().getName(),
                    String.format("Rs. %.2f", item.getProduct().getPrice()),
                    item.getQuantity(),
                    String.format("Rs. %.2f", item.getSubtotal())
            });
        }

        totalLabel.setText(String.format("Total Payable: Rs. %.2f", cart.getTotal()));
    }

    private void removeSelected(JTable table) {
        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an item to remove.",
                    "No Item Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String productName = (String) cartModel.getValueAt(row, 0);
        for (CartItem item : cart.getItems()) {
            if (item.getProduct().getName().equals(productName)) {
                int result = JOptionPane.showConfirmDialog(this,
                        "Remove " + productName + " from your cart?",
                        "Remove Item", JOptionPane.YES_NO_OPTION);
                if (result == JOptionPane.YES_OPTION) {
                    cart.removeItem(item.getProduct().getId());
                    loadCart();
                    parent.refreshTable();
                }
                return;
            }
        }
    }

    private void checkout() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty.",
                    "Cart Empty", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmed = JOptionPane.showConfirmDialog(this,
                String.format("Place order for Rs. %.2f?", cart.getTotal()),
                "Confirm Checkout", JOptionPane.YES_NO_OPTION);
        if (confirmed != JOptionPane.YES_OPTION) {
            return;
        }

        double total = cart.getTotal();
        String orderId = OrderService.placeOrder(
                cart.getItems(), total, parent.getUsername());

        if (orderId != null) {
            JOptionPane.showMessageDialog(this,
                    "Order placed successfully!\nOrder ID: " + orderId
                            + String.format("\nTotal: Rs. %.2f", total),
                    "Order Confirmed", JOptionPane.INFORMATION_MESSAGE);

            cart.clear();
            loadCart();
            parent.refreshTable();
        }
    }
}
