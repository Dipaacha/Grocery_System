package Assignment.customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import Assignment.DatabaseConnection;

public class OrderHistory extends JFrame {

    // these must match exactly what the admin screen (OrderManagement) uses
    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_CANCELLED = "CANCELLED";

    int userId;

    JTable orderTable;
    DefaultTableModel orderModel;

    public OrderHistory(int userId) {

        this.userId = userId;

        setTitle("FreshMart - My Orders");
        setSize(750, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ---------- TITLE ----------
        JLabel title = new JLabel("My Orders", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 25));
        add(title, BorderLayout.NORTH);

        // ---------- TABLE ----------
        String[] columns = {"Order ID", "Order Date", "Total Amount", "Status", "Payment Method"};

        orderModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) {
                return false; // read only, changes happen through the buttons below
            }
        };

        orderTable = new JTable(orderModel);
        JScrollPane scrollPane = new JScrollPane(orderTable);
        add(scrollPane, BorderLayout.CENTER);

        // ---------- BOTTOM PANEL ----------
        JPanel bottomPanel = new JPanel();

        JButton viewItemsButton = new JButton("View Items");
        JButton cancelButton = new JButton("Cancel Order");
        JButton deleteButton = new JButton("Delete Order");
        JButton refreshButton = new JButton("Refresh");

        bottomPanel.add(viewItemsButton);
        bottomPanel.add(cancelButton);
        bottomPanel.add(deleteButton);
        bottomPanel.add(refreshButton);

        add(bottomPanel, BorderLayout.SOUTH);

        // ---------- BUTTON EVENTS (plain ActionListener, no lambda) ----------
        viewItemsButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                viewOrderItems();
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cancelOrder();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteOrder();
            }
        });

        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadOrders();
            }
        });

        // ---------- LOAD DATA ----------
        loadOrders();

        setVisible(true);
    }

    // ---------- READ: LOAD ALL ORDERS FOR THIS USER ----------
    private void loadOrders() {

        orderModel.setRowCount(0);

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql = "SELECT order_id, order_date, total_amount, order_status, payment_method "
                    + "FROM orders WHERE user_id = ? ORDER BY order_id DESC";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                orderModel.addRow(new Object[]{
                        rs.getInt("order_id"),
                        rs.getDate("order_date"),
                        rs.getDouble("total_amount"),
                        rs.getString("order_status"),
                        rs.getString("payment_method")
                });
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not load orders:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- READ: SHOW THE ITEMS INSIDE THE SELECTED ORDER ----------
    private void viewOrderItems() {

        int row = orderTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an order first");
            return;
        }

        int orderId = (int) orderTable.getValueAt(row, 0);

        JFrame itemsFrame = new JFrame("Order #" + orderId + " - Items");
        itemsFrame.setSize(500, 300);
        itemsFrame.setLocationRelativeTo(this);
        itemsFrame.setLayout(new BorderLayout());

        String[] columns = {"Product", "Quantity", "Price", "Subtotal"};
        DefaultTableModel itemModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable itemTable = new JTable(itemModel);
        itemsFrame.add(new JScrollPane(itemTable), BorderLayout.CENTER);

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql = "SELECT p.product_name, oi.quantity, oi.price "
                    + "FROM order_items oi "
                    + "JOIN products p ON oi.product_id = p.product_id "
                    + "WHERE oi.order_id = ?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, orderId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                double price = rs.getDouble("price");
                int quantity = rs.getInt("quantity");
                double subtotal = price * quantity;

                itemModel.addRow(new Object[]{
                        rs.getString("product_name"),
                        quantity,
                        price,
                        subtotal
                });
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not load order items:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        itemsFrame.setVisible(true);
    }

    // ---------- UPDATE: CANCEL A PENDING ORDER ----------
    private void cancelOrder() {

        int row = orderTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an order first");
            return;
        }

        int orderId = (int) orderTable.getValueAt(row, 0);
        String status = (String) orderTable.getValueAt(row, 3);

        // use equalsIgnoreCase so it still works even if the database
        // has the status saved in a different letter case
        if (!status.equalsIgnoreCase(STATUS_PENDING)) {
            JOptionPane.showMessageDialog(this, "Only pending orders can be cancelled");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Cancel order #" + orderId + "?",
                "Confirm Cancel",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql = "UPDATE orders SET order_status = ? WHERE order_id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, STATUS_CANCELLED);
            ps.setInt(2, orderId);
            ps.executeUpdate();
            ps.close();

            JOptionPane.showMessageDialog(this, "Order cancelled");

            // reload from the database so the table always matches what is saved
            loadOrders();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not cancel order:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- DELETE: REMOVE A CANCELLED ORDER COMPLETELY ----------
    private void deleteOrder() {

        int row = orderTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an order first");
            return;
        }

        int orderId = (int) orderTable.getValueAt(row, 0);
        String status = (String) orderTable.getValueAt(row, 3);

        if (!status.equalsIgnoreCase(STATUS_CANCELLED)) {
            JOptionPane.showMessageDialog(this, "Only cancelled orders can be deleted");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete order #" + orderId + " permanently?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Connection con = DatabaseConnection.getConnection();

            // an order is made up of rows in a few different tables,
            // so we delete the child rows first, then the order itself

            PreparedStatement deleteItems = con.prepareStatement(
                    "DELETE FROM order_items WHERE order_id = ?");
            deleteItems.setInt(1, orderId);
            deleteItems.executeUpdate();
            deleteItems.close();

            PreparedStatement deletePayment = con.prepareStatement(
                    "DELETE FROM payments WHERE order_id = ?");
            deletePayment.setInt(1, orderId);
            deletePayment.executeUpdate();
            deletePayment.close();

            PreparedStatement deleteOrderRow = con.prepareStatement(
                    "DELETE FROM orders WHERE order_id = ?");
            deleteOrderRow.setInt(1, orderId);
            deleteOrderRow.executeUpdate();
            deleteOrderRow.close();

            JOptionPane.showMessageDialog(this, "Order deleted");

            // reload from the database so the table always matches what is saved
            loadOrders();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not delete order:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // for quick testing only - normally this screen is opened from CustomerDashboard
        new OrderHistory(1);
    }
}