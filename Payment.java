package Assignment.customer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import Assignment.DatabaseConnection;

public class Payment extends JFrame {

    private int userId;
    private String customerName;
    private String phone;
    private String address;
    private double total;

    // only the cart_id values the user selected back in MyCart
    private ArrayList<Integer> selectedCartIds;

    private JComboBox<String> method;
    private JTextField cardNumber;
    private JPasswordField pin;

    public Payment(int userId, String customerName, String phone, String address,
                   double total, ArrayList<Integer> selectedCartIds) {

        this.userId = userId;
        this.customerName = customerName;
        this.phone = phone;
        this.address = address;
        this.total = total;
        this.selectedCartIds = selectedCartIds;

        setTitle("FreshMart - Payment");
        setSize(450, 330);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Payment", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));

        panel.add(new JLabel("Total Amount"));
        panel.add(new JLabel("Rs " + total));

        panel.add(new JLabel("Payment Method"));
        method = new JComboBox<String>();
        method.addItem("Cash on Delivery");
        method.addItem("Card Payment");
        panel.add(method);

        panel.add(new JLabel("Card Number"));
        cardNumber = new JTextField();
        panel.add(cardNumber);

        panel.add(new JLabel("PIN"));
        pin = new JPasswordField();
        panel.add(pin);

        add(panel, BorderLayout.CENTER);

        JButton pay = new JButton("Confirm Payment & Place Order");
        add(pay, BorderLayout.SOUTH);

        method.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                boolean card = method.getSelectedItem().equals("Card Payment");
                cardNumber.setEnabled(card);
                pin.setEnabled(card);

                if (!card) {
                    cardNumber.setText("");
                    pin.setText("");
                }
            }
        });

        cardNumber.setEnabled(false);
        pin.setEnabled(false);

        pay.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {

                if (method.getSelectedItem().equals("Card Payment")) {

                    if (cardNumber.getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(Payment.this, "Enter card number.");
                        return;
                    }

                    if (String.valueOf(pin.getPassword()).trim().isEmpty()) {
                        JOptionPane.showMessageDialog(Payment.this, "Enter PIN.");
                        return;
                    }
                }

                placeOrderAndPay();
            }
        });

        setVisible(true);
    }

    // builds "?,?,?" with one "?" per selected cart_id
    private String buildPlaceholders() {
        String placeholders = "";
        for (int i = 0; i < selectedCartIds.size(); i++) {
            if (i > 0) {
                placeholders = placeholders + ",";
            }
            placeholders = placeholders + "?";
        }
        return placeholders;
    }

    // ---------- CREATE: ORDER + ORDER ITEMS + PAYMENT, IN ONE TRANSACTION ----------
    private void placeOrderAndPay() {

        boolean isCard = method.getSelectedItem().equals("Card Payment");

        // short, DB-safe codes instead of the long display text
        String paymentMethodCode = isCard ? "Card" : "COD";
        String paymentStatus = isCard ? "Completed" : "Pending";
        String orderStatus = isCard ? "Processing" : "Pending";

        Connection con = null;

        try {
            con = DatabaseConnection.getConnection();
            con.setAutoCommit(false);

            // 1) INSERT ORDER
            String orderSQL = "INSERT INTO orders "
                    + "(user_id, order_date, total_amount, order_status, payment_method, customer_name, phone, delivery_address) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement orderPS = con.prepareStatement(orderSQL, Statement.RETURN_GENERATED_KEYS);
            orderPS.setInt(1, userId);
            orderPS.setDate(2, new Date(System.currentTimeMillis()));
            orderPS.setDouble(3, total);
            orderPS.setString(4, orderStatus);
            orderPS.setString(5, paymentMethodCode);
            orderPS.setString(6, customerName);
            orderPS.setString(7, phone);
            orderPS.setString(8, address);
            orderPS.executeUpdate();

            ResultSet keys = orderPS.getGeneratedKeys();
            int orderId = 0;
            if (keys.next()) {
                orderId = keys.getInt(1);
            }

            String placeholders = buildPlaceholders();

            // 2) MOVE ONLY THE SELECTED CART ITEMS INTO ORDER_ITEMS
            String cartSQL = "SELECT c.product_id, c.quantity, p.price "
                    + "FROM cart c "
                    + "JOIN products p ON c.product_id = p.product_id "
                    + "WHERE c.user_id = ? AND c.cart_id IN (" + placeholders + ")";

            PreparedStatement cartPS = con.prepareStatement(cartSQL);
            cartPS.setInt(1, userId);
            for (int i = 0; i < selectedCartIds.size(); i++) {
                cartPS.setInt(i + 2, selectedCartIds.get(i));
            }

            ResultSet rs = cartPS.executeQuery();

            while (rs.next()) {

                PreparedStatement itemPS = con.prepareStatement(
                        "INSERT INTO order_items (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)");

                itemPS.setInt(1, orderId);
                itemPS.setInt(2, rs.getInt("product_id"));
                itemPS.setInt(3, rs.getInt("quantity"));
                itemPS.setDouble(4, rs.getDouble("price"));
                itemPS.executeUpdate();
            }

            // 3) REMOVE ONLY THE SELECTED ITEMS FROM THE CART
            // (items the user did NOT select stay in the cart for later)
            String clearSQL = "DELETE FROM cart WHERE user_id = ? AND cart_id IN (" + placeholders + ")";
            PreparedStatement clearPS = con.prepareStatement(clearSQL);
            clearPS.setInt(1, userId);
            for (int i = 0; i < selectedCartIds.size(); i++) {
                clearPS.setInt(i + 2, selectedCartIds.get(i));
            }
            clearPS.executeUpdate();

            // 4) INSERT PAYMENT RECORD
            String paySQL = "INSERT INTO payments (order_id, payment_method, payment_status, payment_date) "
                    + "VALUES (?, ?, ?, ?)";

            PreparedStatement payPS = con.prepareStatement(paySQL);
            payPS.setInt(1, orderId);
            payPS.setString(2, paymentMethodCode);
            payPS.setString(3, paymentStatus);
            payPS.setDate(4, new Date(System.currentTimeMillis()));
            payPS.executeUpdate();

            con.commit();

            dispose();

            if (isCard) {
                JOptionPane.showMessageDialog(null, "Payment Successful!\nOrder Placed.");
            } else {
                JOptionPane.showMessageDialog(null,
                        "Order Placed Successfully!\nYou will pay Cash on Delivery.");
            }

        } catch (Exception e) {
            e.printStackTrace();

            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            JOptionPane.showMessageDialog(this,
                    "Could not complete order:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (con != null) con.setAutoCommit(true);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        // for quick testing only - normally this screen is opened from Checkout
        ArrayList<Integer> testIds = new ArrayList<Integer>();
        testIds.add(1);
        new Payment(1, "Test User", "9800000000", "Kathmandu", 500.0, testIds);
    }
}