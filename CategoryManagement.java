package Assignment.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

import Assignment.DatabaseConnection;

public class CategoryManagement extends JFrame {

    int userId;
    String username;

    JTextField categoryNameField;

    JTable table;
    DefaultTableModel model;

    int selectedCategoryId = -1;

    public CategoryManagement(int userId, String username) {

        this.userId = userId;
        this.username = username;

        setTitle("FreshMart - Category Management");
        setSize(700, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ================= HEADER =================

        JLabel title = new JLabel("CATEGORY MANAGEMENT", JLabel.CENTER);
        title.setFont(AdminDashboard.TITLE_FONT);
        title.setOpaque(true);
        title.setBackground(AdminDashboard.HEADER_COLOR);
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        add(title, BorderLayout.NORTH);

        // ================= ADD/EDIT PANEL =================

        JPanel addPanel = new JPanel();
        addPanel.setLayout(new GridLayout(2, 2, 10, 10));
        addPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Add / Edit Category"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        categoryNameField = new JTextField();

        JButton addButton = new JButton("Add Category");
        styleButton(addButton);

        addPanel.add(new JLabel("Category Name"));
        addPanel.add(categoryNameField);

        addPanel.add(new JLabel(""));
        addPanel.add(addButton);

        add(addPanel, BorderLayout.WEST);

        // ================= TABLE PANEL =================

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Category Records"));

        model = new DefaultTableModel() {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        model.addColumn("ID");
        model.addColumn("Category Name");

        table = new JTable(model);
        table.setRowHeight(24);
        table.setFont(AdminDashboard.NORMAL_FONT);

        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // ================= FOOTER =================

        JPanel bottom = new JPanel();
        bottom.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));

        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");
        JButton backButton = new JButton("Back");

        styleButton(updateButton);
        styleButton(deleteButton);
        styleButton(refreshButton);
        styleButton(backButton);

        bottom.add(updateButton);
        bottom.add(deleteButton);
        bottom.add(refreshButton);
        bottom.add(backButton);

        add(bottom, BorderLayout.SOUTH);

        // ================= ACTIONS =================

        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addCategory();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateCategory();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteCategory();
            }
        });

        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadCategories();
                clearFields();
            }
        });

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new AdminDashboard(userId, username);
            }
        });

        // clicking a row loads it into the field for editing
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedCategoryId = (int) table.getValueAt(row, 0);
                categoryNameField.setText((String) table.getValueAt(row, 1));
            }
        });

        loadCategories();

        setVisible(true);
    }

    // ---------- SAFETY-NET CONSTRUCTOR ----------
    public CategoryManagement() {
        this(0, "Admin");
    }

    private void styleButton(JButton button) {
        button.setFont(AdminDashboard.NORMAL_FONT);
        button.setBackground(AdminDashboard.BUTTON_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    // ================= LOAD CATEGORIES =================

    private void loadCategories() {

        model.setRowCount(0);

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql = "SELECT category_id,category_name FROM category";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("category_id"),
                        rs.getString("category_name")
                });
            }

            rs.close();
            st.close();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not load categories:\n" + e.getMessage());
        }
    }

    // ================= ADD CATEGORY =================

    private void addCategory() {

        String categoryName = categoryNameField.getText().trim();

        if (categoryName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a category name.");
            return;
        }

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql = "INSERT INTO category(category_name) VALUES(?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, categoryName);
            ps.executeUpdate();
            ps.close();

            JOptionPane.showMessageDialog(this, "Category Added Successfully");

            loadCategories();
            clearFields();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error Adding Category:\n" + e.getMessage());
        }
    }

    // ================= UPDATE CATEGORY =================

    private void updateCategory() {

        if (selectedCategoryId == -1) {
            JOptionPane.showMessageDialog(this, "Select a category first");
            return;
        }

        String categoryName = categoryNameField.getText().trim();

        if (categoryName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a category name.");
            return;
        }

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql = "UPDATE category SET category_name=? WHERE category_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, categoryName);
            ps.setInt(2, selectedCategoryId);
            ps.executeUpdate();
            ps.close();

            JOptionPane.showMessageDialog(this, "Category Updated Successfully");

            loadCategories();
            clearFields();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not update category:\n" + e.getMessage());
        }
    }

    // ================= DELETE CATEGORY =================

    private void deleteCategory() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select category first");
            return;
        }

        int id = (int) table.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this, "Delete this category?", "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("DELETE FROM category WHERE category_id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            ps.close();

            JOptionPane.showMessageDialog(this, "Category Deleted");

            loadCategories();
            clearFields();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not delete category:\n" + e.getMessage());
        }
    }

    // ================= CLEAR FIELDS =================

    private void clearFields() {
        categoryNameField.setText("");
        selectedCategoryId = -1;
        table.clearSelection();
    }

    public static void main(String[] args) {
        new CategoryManagement(1, "Admin");
    }
}