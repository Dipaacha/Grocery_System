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

public class MyCart extends JFrame {

    JTable table;
    DefaultTableModel model;

    JLabel totalLabel;

    int userId;

    public MyCart(int userId) {

        this.userId = userId;

        setTitle("FreshMart - My Cart");
        setSize(750, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ---------- TITLE ----------
        JLabel title = new JLabel("My Shopping Cart", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 25));
        add(title, BorderLayout.NORTH);

        // ---------- TABLE ----------
        // column 0 is a checkbox ("Select") so the user can choose which
        // items should go to checkout
        model = new DefaultTableModel() {

            public boolean isCellEditable(int row, int col) {
                // only the checkbox column can be edited/clicked
                return col == 0;
            }

            public Class getColumnClass(int col) {
                if (col == 0) {
                    return Boolean.class; // makes Swing draw a real checkbox
                }
                return Object.class;
            }
        };

        table = new JTable(model);

        model.addColumn("Select");
        model.addColumn("Cart ID");
        model.addColumn("Product");
        model.addColumn("Quantity");
        model.addColumn("Price");
        model.addColumn("Total");

        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        // ---------- BOTTOM PANEL ----------
        JPanel bottom = new JPanel();

        totalLabel = new JLabel("Total: Rs 0");

        JButton decrease = new JButton("-");
        JButton increase = new JButton("+");
        JButton remove = new JButton("Remove");
        JButton checkout = new JButton("Checkout Selected");

        bottom.add(totalLabel);
        bottom.add(decrease);
        bottom.add(increase);
        bottom.add(remove);
        bottom.add(checkout);

        add(bottom, BorderLayout.SOUTH);

        // ---------- BUTTON EVENTS (simple ActionListener, no lambda) ----------
        remove.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                removeItem();
            }
        });

        increase.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                changeQuantity(1);
            }
        });

        decrease.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                changeQuantity(-1);
            }
        });

        checkout.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                goToCheckout();
            }
        });

        // load whatever this user already has saved in the cart table
        loadCart();

        setVisible(true);
    }

    // ---------- READ: LOAD ALL CART ITEMS OF THIS USER FROM THE DATABASE ----------
    private void loadCart() {

        // clear the table first so we don't show old rows twice
        model.setRowCount(0);

        double total = 0;

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = DatabaseConnection.getConnection();

            String sql = "SELECT c.cart_id, p.product_name, c.quantity, p.price "
                    + "FROM cart c "
                    + "JOIN products p ON c.product_id = p.product_id "
                    + "WHERE c.user_id = ?";

            ps = con.prepareStatement(sql);
            ps.setInt(1, userId);

            rs = ps.executeQuery();

            while (rs.next()) {

                int cartId = rs.getInt("cart_id");
                String productName = rs.getString("product_name");
                int quantity = rs.getInt("quantity");
                double price = rs.getDouble("price");

                double itemTotal = price * quantity;
                total = total + itemTotal;

                // first column starts unchecked (Boolean.FALSE)
                model.addRow(new Object[]{Boolean.FALSE, cartId, productName, quantity, price, itemTotal});
            }

            totalLabel.setText("Total: Rs " + total);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Could not load cart:\n" + e.getMessage(),
                    "Cart Load Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ---------- GO TO CHECKOUT WITH ONLY THE SELECTED ITEMS ----------
    private void goToCheckout() {

        ArrayList<Integer> selectedCartIds = new ArrayList<Integer>();

        for (int i = 0; i < model.getRowCount(); i++) {

            Boolean selected = (Boolean) model.getValueAt(i, 0);

            if (selected != null && selected.booleanValue() == true) {
                int cartId = (Integer) model.getValueAt(i, 1);
                selectedCartIds.add(cartId);
            }
        }

        if (selectedCartIds.size() == 0) {
            JOptionPane.showMessageDialog(this, "Please select at least one item to checkout.");
            return;
        }

        dispose();
        new Checkout(userId, selectedCartIds);
    }

    // ---------- UPDATE / DELETE: CHANGE QUANTITY ----------
    private void changeQuantity(int change) {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select product first");
            return;
        }

        int cartId = (Integer) table.getValueAt(row, 1);
        int currentQty = (Integer) table.getValueAt(row, 3);

        int newQty = currentQty + change;

        try {
            Connection con = DatabaseConnection.getConnection();

            if (newQty <= 0) {

                // quantity would drop to 0 or below -> just remove the item
                PreparedStatement ps = con.prepareStatement("DELETE FROM cart WHERE cart_id=?");
                ps.setInt(1, cartId);
                ps.executeUpdate();

            } else {

                PreparedStatement ps = con.prepareStatement("UPDATE cart SET quantity=? WHERE cart_id=?");
                ps.setInt(1, newQty);
                ps.setInt(2, cartId);
                ps.executeUpdate();
            }

            // reload from database so the table always matches what is saved
            loadCart();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not update quantity:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- DELETE: REMOVE ITEM ----------
    private void removeItem() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select product first");
            return;
        }

        int cartId = (Integer) table.getValueAt(row, 1);

        try {
            Connection con = DatabaseConnection.getConnection();

            PreparedStatement ps = con.prepareStatement("DELETE FROM cart WHERE cart_id=?");
            ps.setInt(1, cartId);
            ps.executeUpdate();

            // reload from database so the table always matches what is saved
            loadCart();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not remove item:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- CREATE: ADD A PRODUCT TO THE CART TABLE ----------
    // Call this from your Product page when the user clicks "Add to Cart".
    // Example: new MyCart(userId).addToCart(productId, 1);
    public void addToCart(int productId, int quantity) {

        Connection con = null;
        PreparedStatement checkPs = null;
        ResultSet rs = null;

        try {
            con = DatabaseConnection.getConnection();

            String checkSql = "SELECT cart_id, quantity FROM cart WHERE user_id = ? AND product_id = ?";
            checkPs = con.prepareStatement(checkSql);
            checkPs.setInt(1, userId);
            checkPs.setInt(2, productId);

            rs = checkPs.executeQuery();

            if (rs.next()) {

                int cartId = rs.getInt("cart_id");
                int existingQty = rs.getInt("quantity");
                int newQty = existingQty + quantity;

                PreparedStatement updatePs = con.prepareStatement("UPDATE cart SET quantity=? WHERE cart_id=?");
                updatePs.setInt(1, newQty);
                updatePs.setInt(2, cartId);
                updatePs.executeUpdate();

            } else {

                String insertSql = "INSERT INTO cart (user_id, product_id, quantity) VALUES (?, ?, ?)";
                PreparedStatement insertPs = con.prepareStatement(insertSql);
                insertPs.setInt(1, userId);
                insertPs.setInt(2, productId);
                insertPs.setInt(3, quantity);
                insertPs.executeUpdate();
            }

            loadCart();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not add item to cart:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // for quick testing only - normally this screen is opened from CustomerDashboard
        new MyCart(1);
    }
}