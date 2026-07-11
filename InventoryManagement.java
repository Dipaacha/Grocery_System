package Assignment.staff;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

import Assignment.DatabaseConnection;
import Assignment.admin.AdminDashboard;

public class InventoryManagement extends JFrame {

    int userId;
    String username;
    String role; // "ADMIN" or "STAFF" - tells the Back button which menu to open

    JTextField productIDField;
    JTextField quantityField;

    JTable table;
    DefaultTableModel model;

    public InventoryManagement(int userId, String username, String role) {

        this.userId = userId;
        this.username = username;
        this.role = role;

        setTitle("FreshMart - Inventory Management");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ================= TITLE =================

        JLabel title = new JLabel("INVENTORY MANAGEMENT", JLabel.CENTER);
        title.setFont(AdminDashboard.TITLE_FONT);
        title.setOpaque(true);
        title.setBackground(AdminDashboard.HEADER_COLOR);
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));

        // ================= FORM =================

        JPanel form = new JPanel();
        form.setLayout(new GridLayout(2, 2, 10, 10));
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Stock Details"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        productIDField = new JTextField();
        quantityField = new JTextField();

        form.add(new JLabel("Product ID"));
        form.add(productIDField);

        form.add(new JLabel("Quantity"));
        form.add(quantityField);

        // put the title above the form using a small container
        JPanel headerContainer = new JPanel(new BorderLayout());
        headerContainer.add(title, BorderLayout.NORTH);
        headerContainer.add(form, BorderLayout.SOUTH);
        add(headerContainer, BorderLayout.NORTH);

        // ================= BUTTONS =================

        JPanel buttons = new JPanel();
        buttons.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton addButton = new JButton("Add Stock");
        JButton updateButton = new JButton("Update Stock");
        JButton deleteButton = new JButton("Delete Stock");
        JButton refreshButton = new JButton("Refresh");
        JButton backButton = new JButton("Back");

        styleButton(addButton);
        styleButton(updateButton);
        styleButton(deleteButton);
        styleButton(refreshButton);
        styleButton(backButton);

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);
        buttons.add(backButton);

        add(buttons, BorderLayout.SOUTH);

        // ================= TABLE =================

        model = new DefaultTableModel() {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        model.addColumn("Inventory ID");
        model.addColumn("Product ID");
        model.addColumn("Quantity");
        model.addColumn("Status");

        table = new JTable(model);
        table.setRowHeight(24);
        table.setFont(AdminDashboard.NORMAL_FONT);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        add(scroll, BorderLayout.CENTER);

        // fill the form when a row is clicked, to make updating easy
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                productIDField.setText(model.getValueAt(row, 1).toString());
                quantityField.setText(model.getValueAt(row, 2).toString());
            }
        });

        // ================= ACTIONS =================

        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addStock();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateStock();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteStock();
            }
        });

        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadInventory();
            }
        });

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                // simple check: ADMIN goes back to the admin menu,
                // anyone else (STAFF) goes back to the staff menu
                if (role.equals("ADMIN")) {
                    new AdminDashboard(userId, username);
                } else {
                    new StaffDashboard(userId, username);
                }
            }
        });

        loadInventory();

        setVisible(true);
    }

    // ---------- EASY CONSTRUCTORS ----------
    // If nobody says the role, just assume ADMIN so old code still works.
    public InventoryManagement(int userId, String username) {
        this(userId, username, "ADMIN");
    }

    public InventoryManagement() {
        this(0, "Admin", "ADMIN");
    }

    private void styleButton(JButton button) {
        button.setFont(AdminDashboard.NORMAL_FONT);
        button.setBackground(AdminDashboard.BUTTON_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    // ================= ADD STOCK =================

    private void addStock() {

        String productIdText = productIDField.getText().trim();
        String quantityText = quantityField.getText().trim();

        if (productIdText.isEmpty() || quantityText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Product ID and Quantity.");
            return;
        }

        try {
            int productId = Integer.parseInt(productIdText);
            int quantity = Integer.parseInt(quantityText);

            String status = quantity > 0 ? "AVAILABLE" : "OUT OF STOCK";

            Connection con = DatabaseConnection.getConnection();

            String sql = "INSERT INTO inventory(product_id,quantity,stock_status) VALUES(?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, productId);
            ps.setInt(2, quantity);
            ps.setString(3, status);
            ps.executeUpdate();
            ps.close();

            JOptionPane.showMessageDialog(this, "Stock Added");

            clearFields();
            loadInventory();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Product ID and Quantity must be numbers.");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not add stock:\n" + e.getMessage());
        }
    }

    // ================= VIEW STOCK =================

    private void loadInventory() {

        model.setRowCount(0);

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql = "SELECT * FROM inventory";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("inventory_id"),
                        rs.getInt("product_id"),
                        rs.getInt("quantity"),
                        rs.getString("stock_status")
                });
            }

            rs.close();
            st.close();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not load inventory:\n" + e.getMessage());
        }
    }

    // ================= UPDATE STOCK =================

    private void updateStock() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select stock first");
            return;
        }

        String quantityText = quantityField.getText().trim();

        if (quantityText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a quantity.");
            return;
        }

        try {
            int id = (int) table.getValueAt(row, 0);
            int quantity = Integer.parseInt(quantityText);

            String status = quantity > 0 ? "AVAILABLE" : "OUT OF STOCK";

            Connection con = DatabaseConnection.getConnection();

            String sql = "UPDATE inventory SET quantity=?,stock_status=? WHERE inventory_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, quantity);
            ps.setString(2, status);
            ps.setInt(3, id);
            ps.executeUpdate();
            ps.close();

            JOptionPane.showMessageDialog(this, "Stock Updated");

            clearFields();
            loadInventory();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantity must be a number.");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not update stock:\n" + e.getMessage());
        }
    }

    // ================= DELETE STOCK =================

    private void deleteStock() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select stock first");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this, "Delete this stock record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int id = (int) table.getValueAt(row, 0);

            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("DELETE FROM inventory WHERE inventory_id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            ps.close();

            JOptionPane.showMessageDialog(this, "Stock Deleted");

            clearFields();
            loadInventory();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not delete stock:\n" + e.getMessage());
        }
    }

    private void clearFields() {
        productIDField.setText("");
        quantityField.setText("");
    }

    public static void main(String[] args) {
        new InventoryManagement(1, "Admin", "ADMIN");
    }
}