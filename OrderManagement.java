package Assignment.staff;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

import Assignment.DatabaseConnection;
import Assignment.admin.AdminDashboard;

public class OrderManagement extends JFrame {

    int userId;
    String username;
    String role; // "ADMIN" or "STAFF" - tells the Back button which menu to open

    JTable table;
    DefaultTableModel model;

    public OrderManagement(int userId, String username, String role) {

        this.userId = userId;
        this.username = username;
        this.role = role;

        setTitle("FreshMart - Order Management");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ================= TITLE =================

        JLabel title = new JLabel("ORDER MANAGEMENT", JLabel.CENTER);
        title.setFont(AdminDashboard.TITLE_FONT);
        title.setOpaque(true);
        title.setBackground(AdminDashboard.HEADER_COLOR);
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        add(title, BorderLayout.NORTH);

        // ================= TABLE =================

        model = new DefaultTableModel() {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        model.addColumn("Order ID");
        model.addColumn("User ID");
        model.addColumn("Order Date");
        model.addColumn("Total Amount");
        model.addColumn("Status");

        table = new JTable(model);
        table.setRowHeight(24);
        table.setFont(AdminDashboard.NORMAL_FONT);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scroll, BorderLayout.CENTER);

        // ================= BUTTONS =================

        JPanel buttons = new JPanel();
        buttons.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton pendingButton = new JButton("Mark Pending");
        JButton confirmedButton = new JButton("Mark Confirmed");
        JButton deliveredButton = new JButton("Mark Delivered");
        JButton refreshButton = new JButton("Refresh");
        JButton backButton = new JButton("Back");

        styleButton(pendingButton);
        styleButton(confirmedButton);
        styleButton(deliveredButton);
        styleButton(refreshButton);
        styleButton(backButton);

        buttons.add(pendingButton);
        buttons.add(confirmedButton);
        buttons.add(deliveredButton);
        buttons.add(refreshButton);
        buttons.add(backButton);

        add(buttons, BorderLayout.SOUTH);

        // ================= ACTIONS =================

        pendingButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateStatus("PENDING");
            }
        });

        confirmedButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateStatus("CONFIRMED");
            }
        });

        deliveredButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateStatus("DELIVERED");
            }
        });

        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadOrders();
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

        loadOrders();

        setVisible(true);
    }

    // ---------- EASY CONSTRUCTORS ----------
    // If nobody says the role, just assume ADMIN so old code still works.
    public OrderManagement(int userId, String username) {
        this(userId, username, "ADMIN");
    }

    public OrderManagement() {
        this(0, "Admin", "ADMIN");
    }

    private void styleButton(JButton button) {
        button.setFont(AdminDashboard.NORMAL_FONT);
        button.setBackground(AdminDashboard.BUTTON_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    // ================= LOAD ORDERS =================

    private void loadOrders() {

        model.setRowCount(0);

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql = "SELECT * FROM orders";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("order_id"),
                        rs.getInt("user_id"),
                        rs.getDate("order_date"),
                        rs.getDouble("total_amount"),
                        rs.getString("order_status")
                });
            }

            rs.close();
            st.close();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not load orders:\n" + e.getMessage());
        }
    }

    // ================= UPDATE STATUS =================

    private void updateStatus(String status) {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an order first");
            return;
        }

        int orderID = (int) table.getValueAt(row, 0);

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql = "UPDATE orders SET order_status=? WHERE order_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, orderID);
            ps.executeUpdate();
            ps.close();

            JOptionPane.showMessageDialog(this, "Order Status Updated");

            loadOrders();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not update order:\n" + e.getMessage());
        }
    }

    public static void main(String[] args) {
        new OrderManagement(1, "Admin", "ADMIN");
    }
}