package ecommerceapp.ui;

import ecommerceapp.data.OrderStore;
import ecommerceapp.model.CartItem;
import ecommerceapp.model.Order;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class OrderHistoryFrame extends JFrame {
    public OrderHistoryFrame(String username, JFrame parent) {
        setTitle("JavaShop - Order History");
        setSize(820, 520);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        String[] columns = {"Order ID", "Date", "Items", "Total"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Order order : OrderStore.findByUsername(username)) {
            int itemCount = 0;
            for (CartItem item : order.getItems()) {
                itemCount += item.getQuantity();
            }
            model.addRow(new Object[]{
                    order.getId(), order.getDate(), itemCount,
                    String.format("Rs. %.2f", order.getTotal())
            });
        }

        JTable table = new JTable(model);
        table.setRowHeight(28);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        bottom.add(closeButton);
        add(bottom, BorderLayout.SOUTH);
    }
}
