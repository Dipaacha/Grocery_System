package Assignment.customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import Assignment.DatabaseConnection;

public class Checkout extends JFrame {

    JTable cartTable;
    DefaultTableModel tableModel;

    JLabel totalLabel;
    double total = 0;

    // the id of the user who is checking out (passed in from MyCart)
    int userId;

    // only the cart_id values the user actually selected in MyCart
    ArrayList<Integer> selectedCartIds;

    public Checkout(int userId, ArrayList<Integer> selectedCartIds) {

        this.userId = userId;
        this.selectedCartIds = selectedCartIds;

        setTitle("FreshMart - Checkout");
        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ---------- TITLE ----------
        JLabel title = new JLabel("Order Checkout", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 25));
        add(title, BorderLayout.NORTH);

        // ---------- CART TABLE (shows product, price, quantity, subtotal) ----------
        String[] columns = {"Product", "Price", "Quantity", "Subtotal"};

        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) {
                return false; // keep it simple: not editable in the table
            }
        };

        cartTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(cartTable);
        add(scrollPane, BorderLayout.CENTER);

        // ---------- BOTTOM PANEL: total + button ----------
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new GridLayout(2, 1));

        totalLabel = new JLabel("Total Amount : Rs 0.0", JLabel.CENTER);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        bottomPanel.add(totalLabel);

        JButton placeOrder = new JButton("Place Order");
        bottomPanel.add(placeOrder);

        add(bottomPanel, BorderLayout.SOUTH);

        // Load only the selected cart items into the table and calculate the total
        loadCartItems();

        // ---------- BUTTON EVENT ----------
        // Payment method is chosen on the Payment screen, not here.
        // Clicking "Place Order" first collects delivery details, then opens
        // the Payment screen where the customer picks Cash on Delivery or
        // Card and confirms. Nothing is written to the database until then.
        placeOrder.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {

                if (tableModel.getRowCount() == 0) {
                    JOptionPane.showMessageDialog(Checkout.this, "Your cart is empty.");
                    return;
                }

                Customerdetails details = new Customerdetails(Checkout.this);
                details.setVisible(true); // modal - blocks until closed

                if (details.isConfirmed()) {
                    dispose();
                    new Payment(
                            userId,
                            details.getCustomerName(),
                            details.getPhone(),
                            details.getAddress(),
                            total,
                            selectedCartIds
                    );
                }
                // if not confirmed (user closed the dialog), stay on Checkout screen
            }
        });

        setVisible(true);
    }

    // ---------- READ: LOAD ONLY THE SELECTED CART ITEMS INTO THE TABLE ----------
    private void loadCartItems() {

        // nothing selected -> nothing to load
        if (selectedCartIds == null || selectedCartIds.size() == 0) {
            return;
        }

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = DatabaseConnection.getConnection();

            // build "?, ?, ?" with one "?" per selected cart_id
            String placeholders = "";
            for (int i = 0; i < selectedCartIds.size(); i++) {
                if (i > 0) {
                    placeholders = placeholders + ",";
                }
                placeholders = placeholders + "?";
            }

            String sql = "SELECT p.product_name, p.price, c.quantity "
                    + "FROM cart c "
                    + "JOIN products p ON c.product_id = p.product_id "
                    + "WHERE c.user_id = ? AND c.cart_id IN (" + placeholders + ")";

            ps = con.prepareStatement(sql);

            ps.setInt(1, userId);

            for (int i = 0; i < selectedCartIds.size(); i++) {
                ps.setInt(i + 2, selectedCartIds.get(i));
            }

            rs = ps.executeQuery();

            total = 0;

            while (rs.next()) {

                String productName = rs.getString("product_name");
                double price = rs.getDouble("price");
                int quantity = rs.getInt("quantity");
                double subtotal = price * quantity;

                total = total + subtotal;

                tableModel.addRow(new Object[]{productName, price, quantity, subtotal});
            }

            totalLabel.setText("Total Amount : Rs " + total);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not load your cart:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // for quick testing only - normally this screen is opened from MyCart
        ArrayList<Integer> testIds = new ArrayList<Integer>();
        testIds.add(1);
        new Checkout(1, testIds);
    }
}