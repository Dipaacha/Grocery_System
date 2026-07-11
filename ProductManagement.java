package Assignment.staff;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import Assignment.DatabaseConnection;
import Assignment.admin.AdminDashboard;

public class ProductManagement extends JFrame {

    int userId;
    String username;
    String role; // "ADMIN" or "STAFF" - tells the Back button which menu to open

    JTextField nameField;
    JTextField descriptionField;
    JTextField imageField;
    JTextField priceField;
    JTextField expiryField;

    JComboBox<CategoryItem> categoryBox;

    JTable table;
    DefaultTableModel model;

    int selectedProductId = -1;

    // ---------- wrapper so the combo box carries the real category_id ----------
    // This removes the old "look up category_id by name" step, which broke
    // silently whenever two categories shared the same name.
    private static class CategoryItem {
        int id;
        String name;

        CategoryItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public ProductManagement(int userId, String username, String role) {

        this.userId = userId;
        this.username = username;
        this.role = role;

        setTitle("FreshMart - Product Management");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ================= TITLE =================

        JLabel title = new JLabel("PRODUCT MANAGEMENT", JLabel.CENTER);
        title.setFont(AdminDashboard.TITLE_FONT);
        title.setOpaque(true);
        title.setBackground(AdminDashboard.HEADER_COLOR);
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        add(title, BorderLayout.NORTH);

        // ================= FORM =================

        JPanel form = new JPanel();
        form.setLayout(new GridLayout(7, 2, 10, 10));
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Product Details"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        nameField = new JTextField();
        descriptionField = new JTextField();
        imageField = new JTextField();
        imageField.setEditable(false);

        priceField = new JTextField();
        expiryField = new JTextField();

        categoryBox = new JComboBox<>();
        loadCategories();

        JButton chooseImageButton = new JButton("Choose Image");

        chooseImageButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                int result = chooser.showOpenDialog(ProductManagement.this);

                if (result == JFileChooser.APPROVE_OPTION) {
                    imageField.setText(chooser.getSelectedFile().getPath());
                }
            }
        });

        form.add(new JLabel("Product Name"));
        form.add(nameField);

        form.add(new JLabel("Description"));
        form.add(descriptionField);

        form.add(new JLabel("Image"));

        JPanel imagePanel = new JPanel(new BorderLayout(5, 0));
        imagePanel.add(imageField, BorderLayout.CENTER);
        imagePanel.add(chooseImageButton, BorderLayout.EAST);
        form.add(imagePanel);

        form.add(new JLabel("Price"));
        form.add(priceField);

        form.add(new JLabel("Category"));
        form.add(categoryBox);

        form.add(new JLabel("Expiry Date (yyyy-mm-dd)"));
        form.add(expiryField);

        JButton addButton = new JButton("Add Product");
        styleButton(addButton);
        form.add(addButton);

        add(form, BorderLayout.WEST);

        // ================= TABLE =================

        model = new DefaultTableModel() {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(24);
        table.setFont(AdminDashboard.NORMAL_FONT);

        model.addColumn("ID");
        model.addColumn("Name");
        model.addColumn("Description");
        model.addColumn("Price");
        model.addColumn("Category");
        model.addColumn("Expiry");

        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        // ================= BUTTONS =================

        JPanel buttons = new JPanel();
        buttons.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));

        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");
        JButton backButton = new JButton("Back");

        styleButton(updateButton);
        styleButton(deleteButton);
        styleButton(refreshButton);
        styleButton(backButton);

        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);
        buttons.add(backButton);

        add(buttons, BorderLayout.SOUTH);

        // ================= ACTIONS =================

        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addProduct();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateProduct();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteProduct();
            }
        });

        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadProducts();
                loadCategories(); // pick up any category added elsewhere too
                clearFields();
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

        // fill the form when a row is clicked, so it's easy to update
        table.getSelectionModel().addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent e) {
                selectProduct();
            }
        });

        loadProducts();

        setVisible(true);
    }

    // ---------- EASY CONSTRUCTORS ----------
    // If nobody says the role, just assume ADMIN so old code still works.
    public ProductManagement(int userId, String username) {
        this(userId, username, "ADMIN");
    }

    public ProductManagement() {
        this(0, "Admin", "ADMIN");
    }

    private void styleButton(JButton button) {
        button.setFont(AdminDashboard.NORMAL_FONT);
        button.setBackground(AdminDashboard.BUTTON_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    // ================= CATEGORY LOAD =================
    // Loads id+name together into CategoryItem objects, so the combo box
    // always knows the exact category_id it's pointing at - no separate
    // "look it up by name" step that can pick the wrong row when two
    // categories share a name.

    private void loadCategories() {

        categoryBox.removeAllItems();

        try {
            Connection con = DatabaseConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT category_id, category_name FROM category ORDER BY category_name");

            while (rs.next()) {
                categoryBox.addItem(new CategoryItem(rs.getInt("category_id"), rs.getString("category_name")));
            }

            rs.close();
            st.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= GET SELECTED CATEGORY ID =================
    // Reads the id straight off the selected combo box item - no DB lookup,
    // no ambiguity.

    private int getCategoryId() {
        CategoryItem selected = (CategoryItem) categoryBox.getSelectedItem();
        if (selected == null) {
            return 0;
        }
        return selected.id;
    }

    // ================= ADD PRODUCT =================

    private void addProduct() {

        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();

        if (name.isEmpty() || priceText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter at least a name and price.");
            return;
        }

        if (categoryBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a category (or add one first in Category Management).");
            return;
        }

        try {
            double price = Double.parseDouble(priceText);

            Connection con = DatabaseConnection.getConnection();

            String sql = "INSERT INTO products (product_name,description,image,price,category_id,expiry_date) "
                    + "VALUES(?,?,?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, descriptionField.getText());
            ps.setString(3, imageField.getText());
            ps.setDouble(4, price);
            ps.setInt(5, getCategoryId());

            if (expiryField.getText().trim().isEmpty()) {
                ps.setNull(6, Types.DATE);
            } else {
                ps.setDate(6, Date.valueOf(expiryField.getText().trim()));
            }

            ps.executeUpdate();
            ps.close();

            JOptionPane.showMessageDialog(this, "Product Added");

            loadProducts();
            clearFields();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Price must be a number.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Expiry date must look like yyyy-mm-dd.");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not add product:\n" + e.getMessage());
        }
    }

    // ================= LOAD PRODUCTS =================

    private void loadProducts() {

        model.setRowCount(0);

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql = "SELECT p.product_id, p.product_name, p.description, p.price, "
                    + "c.category_name, p.expiry_date "
                    + "FROM products p JOIN category c ON p.category_id = c.category_id";

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getDouble(4),
                        rs.getString(5),
                        rs.getDate(6)
                });
            }

            rs.close();
            st.close();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not load products:\n" + e.getMessage());
        }
    }

    // ================= SELECT PRODUCT =================

    private void selectProduct() {

        int row = table.getSelectedRow();

        if (row == -1) {
            return;
        }

        selectedProductId = (int) table.getValueAt(row, 0);

        nameField.setText(table.getValueAt(row, 1).toString());

        Object description = table.getValueAt(row, 2);
        descriptionField.setText(description == null ? "" : description.toString());

        priceField.setText(table.getValueAt(row, 3).toString());

        // also select the matching category in the dropdown, so Update
        // doesn't accidentally overwrite it with whatever was left selected
        String categoryName = table.getValueAt(row, 4) == null ? null : table.getValueAt(row, 4).toString();
        if (categoryName != null) {
            for (int i = 0; i < categoryBox.getItemCount(); i++) {
                if (categoryBox.getItemAt(i).name.equals(categoryName)) {
                    categoryBox.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    // ================= UPDATE =================

    private void updateProduct() {

        if (selectedProductId == -1) {
            JOptionPane.showMessageDialog(this, "Select product first");
            return;
        }

        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();

        if (name.isEmpty() || priceText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter at least a name and price.");
            return;
        }

        try {
            double price = Double.parseDouble(priceText);

            Connection con = DatabaseConnection.getConnection();

            String sql = "UPDATE products SET product_name=?, description=?, price=?, "
                    + "category_id=?, expiry_date=? WHERE product_id=?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, descriptionField.getText());
            ps.setDouble(3, price);
            ps.setInt(4, getCategoryId());

            if (expiryField.getText().trim().isEmpty()) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setDate(5, Date.valueOf(expiryField.getText().trim()));
            }

            ps.setInt(6, selectedProductId);
            ps.executeUpdate();
            ps.close();

            JOptionPane.showMessageDialog(this, "Product Updated");

            loadProducts();
            clearFields();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Price must be a number.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Expiry date must look like yyyy-mm-dd.");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not update product:\n" + e.getMessage());
        }
    }

    // ================= DELETE =================

    private void deleteProduct() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select product");
            return;
        }

        int id = (int) table.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this, "Delete this product?", "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Connection con = DatabaseConnection.getConnection();

            // a cart row is just a pending selection, not a real order,
            // so it's safe to clear it automatically before deleting
            PreparedStatement clearCart = con.prepareStatement("DELETE FROM cart WHERE product_id=?");
            clearCart.setInt(1, id);
            clearCart.executeUpdate();
            clearCart.close();

            PreparedStatement ps = con.prepareStatement("DELETE FROM products WHERE product_id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            ps.close();

            JOptionPane.showMessageDialog(this, "Product Deleted");

            loadProducts();
            clearFields();

        } catch (SQLIntegrityConstraintViolationException e) {
            // cart rows are already cleared automatically above, so if we
            // still land here it means the product is in a real placed order
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "This product cannot be deleted because it is part of an\n"
                            + "existing customer order.",
                    "Cannot Delete", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not delete product:\n" + e.getMessage());
        }
    }

    private void clearFields() {
        nameField.setText("");
        descriptionField.setText("");
        imageField.setText("");
        priceField.setText("");
        expiryField.setText("");
        selectedProductId = -1;
    }

    public static void main(String[] args) {
        new ProductManagement(1, "Admin", "ADMIN");
    }
}