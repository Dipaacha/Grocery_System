package Assignment.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

import Assignment.DatabaseConnection;

public class UserManagement extends JFrame {

    int userId;
    String username;

    JTextField usernameField;
    JTextField emailField;
    JTextField passwordField;
    JTextField searchField;

    JComboBox<String> roleBox;

    JTable table;
    DefaultTableModel model;

    public UserManagement(int userId, String username) {

        this.userId = userId;
        this.username = username;

        setTitle("FreshMart - User Management");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ================= HEADER =================

        JLabel title = new JLabel("USER MANAGEMENT", JLabel.CENTER);
        title.setFont(AdminDashboard.TITLE_FONT);
        title.setOpaque(true);
        title.setBackground(AdminDashboard.HEADER_COLOR);
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        add(title, BorderLayout.NORTH);

        // ================= ADD USER PANEL =================

        JPanel addPanel = new JPanel();
        addPanel.setLayout(new GridLayout(5, 2, 10, 10));
        addPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Add New User"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        usernameField = new JTextField();
        emailField = new JTextField();
        passwordField = new JTextField();

        roleBox = new JComboBox<>();
        roleBox.addItem("CUSTOMER");
        roleBox.addItem("STAFF");

        JButton addButton = new JButton("Add User");
        styleButton(addButton);

        addPanel.add(new JLabel("Username"));
        addPanel.add(usernameField);

        addPanel.add(new JLabel("Email"));
        addPanel.add(emailField);

        addPanel.add(new JLabel("Password"));
        addPanel.add(passwordField);

        addPanel.add(new JLabel("Role"));
        addPanel.add(roleBox);

        addPanel.add(new JLabel(""));
        addPanel.add(addButton);

        add(addPanel, BorderLayout.WEST);

        // ================= TABLE PANEL =================

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("User Records"));

        searchField = new JTextField();
        JButton searchButton = new JButton("Search");
        styleButton(searchButton);

        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        centerPanel.add(searchPanel, BorderLayout.NORTH);

        model = new DefaultTableModel() {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        model.addColumn("ID");
        model.addColumn("Username");
        model.addColumn("Email");
        model.addColumn("Role");

        table = new JTable(model);
        table.setRowHeight(24);
        table.setFont(AdminDashboard.NORMAL_FONT);

        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // ================= FOOTER =================

        JPanel bottom = new JPanel();
        bottom.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));

        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");
        JButton backButton = new JButton("Back");

        styleButton(deleteButton);
        styleButton(refreshButton);
        styleButton(backButton);

        bottom.add(deleteButton);
        bottom.add(refreshButton);
        bottom.add(backButton);

        add(bottom, BorderLayout.SOUTH);

        // ================= ACTIONS =================

        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addUser();
            }
        });

        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadUsers();
                clearFields();
            }
        });

        searchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                searchUser();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteUser();
            }
        });

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new AdminDashboard(userId, username);
            }
        });

        loadUsers();

        setVisible(true);
    }

    // ---------- SAFETY-NET CONSTRUCTOR ----------
    // Only here so old code calling "new UserManagement()" still compiles.
    public UserManagement() {
        this(0, "Admin");
    }

    private void styleButton(JButton button) {
        button.setFont(AdminDashboard.NORMAL_FONT);
        button.setBackground(AdminDashboard.BUTTON_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    // ================= LOAD USERS =================

    private void loadUsers() {

        model.setRowCount(0);

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql = "SELECT user_id,username,email,role FROM users";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("role")
                });
            }

            rs.close();
            st.close();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not load users:\n" + e.getMessage());
        }
    }

    // ================= ADD USER =================

    private void addUser() {

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in username, email and password.");
            return;
        }

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql = "INSERT INTO users(username,email,password,role) VALUES(?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, roleBox.getSelectedItem().toString());
            ps.executeUpdate();
            ps.close();

            JOptionPane.showMessageDialog(this, "User Added Successfully");

            loadUsers();
            clearFields();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error Adding User:\n" + e.getMessage());
        }
    }

    // ================= SEARCH USER =================

    private void searchUser() {

        model.setRowCount(0);

        try {
            Connection con = DatabaseConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                    "SELECT user_id,username,email,role FROM users WHERE username LIKE ?");
            ps.setString(1, "%" + searchField.getText().trim() + "%");

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("role")
                });
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Search failed:\n" + e.getMessage());
        }
    }

    // ================= DELETE USER =================

    private void deleteUser() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select user first");
            return;
        }

        int id = (int) table.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this, "Delete this user?", "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("DELETE FROM users WHERE user_id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            ps.close();

            JOptionPane.showMessageDialog(this, "User Deleted");

            loadUsers();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not delete user:\n" + e.getMessage());
        }
    }

    // ================= CLEAR FIELDS =================

    private void clearFields() {
        usernameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        roleBox.setSelectedIndex(0);
    }

    public static void main(String[] args) {
        new UserManagement(1, "Admin");
    }
}