package Assignment.customer;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

import Assignment.DatabaseConnection;

// A simple, separate window that shows search results for a logged-in
// customer. Opened from CustomerDashboard when "Search" is clicked.
// Keeping it as its own window means CustomerDashboard itself never
// changes, so its category buttons keep working no matter how many
// times the user searches.

public class CustomerSearchResultsPage extends JFrame {

    private int userId;
    JPanel productsPanel;

    Color green = new Color(46, 125, 50);
    Color darkGreen = new Color(27, 94, 32);
    Color orange = new Color(245, 124, 0);
    Color lightGray = new Color(240, 240, 240);
    Color white = Color.WHITE;

    Font titleFont = new Font("Arial", Font.BOLD, 22);
    Font normalFont = new Font("Arial", Font.PLAIN, 14);
    Font boldFont = new Font("Arial", Font.BOLD, 14);

    public CustomerSearchResultsPage(int userId, String keyword) {

        this.userId = userId;

        setTitle("Search Results for: " + keyword);
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // closing this only closes THIS window
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(lightGray);

        // ================= HEADER =================

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(green);
        header.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Results for: " + keyword);
        title.setFont(titleFont);
        title.setForeground(white);
        header.add(title, BorderLayout.WEST);

        JButton backButton = new JButton("Back");
        styleButton(backButton, white, green);
        header.add(backButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // ================= PRODUCTS LIST =================

        productsPanel = new JPanel();
        productsPanel.setLayout(new GridLayout(0, 1, 10, 10));
        productsPanel.setBackground(lightGray);

        JScrollPane scroll = new JScrollPane(productsPanel);
        add(scroll, BorderLayout.CENTER);

        loadProducts(keyword);

        // ================= BUTTON EVENTS =================

        backButton.addActionListener(e -> {
            dispose(); // just closes this window, CustomerDashboard is still open behind it
        });

        setVisible(true);
    }

    // ================= LOAD PRODUCTS (SEARCH BY NAME OR CATEGORY) =================
    // Same simple step-by-step logic used in CustomerDashboard.

    private void loadProducts(String keyword) {

        productsPanel.removeAll();

        try {
            Connection con = DatabaseConnection.getConnection();

            // Step 1: does the keyword match a category name?
            int matchedCategoryId = 0;

            String categorySql = "SELECT category_id FROM category WHERE category_name LIKE ?";
            PreparedStatement categoryPs = con.prepareStatement(categorySql);
            categoryPs.setString(1, "%" + keyword + "%");
            ResultSet categoryRs = categoryPs.executeQuery();

            if (categoryRs.next()) {
                matchedCategoryId = categoryRs.getInt("category_id");
            }

            boolean useCategory = matchedCategoryId != 0;

            String sql;
            if (useCategory) {
                sql = "SELECT * FROM products WHERE product_name LIKE ? OR category_id = ?";
            } else {
                sql = "SELECT * FROM products WHERE product_name LIKE ?";
            }

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");

            if (useCategory) {
                ps.setInt(2, matchedCategoryId);
            }

            ResultSet rs = ps.executeQuery();

            boolean foundAny = false;

            while (rs.next()) {
                addProductCard(rs);
                foundAny = true;
            }

            if (!foundAny) {
                JLabel noResults = new JLabel("No products found for \"" + keyword + "\"", JLabel.CENTER);
                noResults.setFont(boldFont);
                productsPanel.add(noResults);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        productsPanel.revalidate();
        productsPanel.repaint();
    }

    private void addProductCard(ResultSet rs) throws SQLException {

        int id = rs.getInt("product_id");
        String name = rs.getString("product_name");
        double price = rs.getDouble("price");
        String image = rs.getString("image");
        String description = rs.getString("description");

        JPanel card = new JPanel(new BorderLayout(20, 20));
        card.setBackground(white);
        card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        card.setPreferredSize(new Dimension(700, 220));

        // ---- Image ----
        JLabel imageLabel = new JLabel("IMG", JLabel.CENTER);
        imageLabel.setPreferredSize(new Dimension(220, 180));
        imageLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        imageLabel.setFont(new Font("Arial", Font.BOLD, 18));

        if (image != null && !image.trim().isEmpty()) {
            ImageIcon icon = new ImageIcon(image);
            Image img = icon.getImage().getScaledInstance(180, 180, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(img));
            imageLabel.setText("");
        }

        card.add(imageLabel, BorderLayout.WEST);

        // ---- Right side ----
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(white);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 22));

        JTextArea desc = new JTextArea(description);
        desc.setEditable(false);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setBackground(white);
        desc.setFont(new Font("Arial", Font.PLAIN, 15));
        desc.setMaximumSize(new Dimension(450, 80));

        JLabel priceLabel = new JLabel("Price : Rs. " + price);
        priceLabel.setFont(new Font("Arial", Font.BOLD, 18));
        priceLabel.setForeground(darkGreen);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(white);

        JButton cartBtn = new JButton("Add to Cart");
        JButton orderBtn = new JButton("Order");

        styleButton(cartBtn, white, orange);
        styleButton(orderBtn, white, green);

        buttonPanel.add(cartBtn);
        buttonPanel.add(orderBtn);

        rightPanel.add(nameLabel);
        rightPanel.add(Box.createVerticalStrut(15));
        rightPanel.add(desc);
        rightPanel.add(Box.createVerticalStrut(15));
        rightPanel.add(priceLabel);
        rightPanel.add(Box.createVerticalStrut(20));
        rightPanel.add(buttonPanel);

        card.add(rightPanel, BorderLayout.CENTER);

        // Customer is already logged in, so these buttons work for real
        cartBtn.addActionListener(e -> addCart(id));

        orderBtn.addActionListener(e -> {
            addCart(id);
            new MyCart(userId);
        });

        productsPanel.add(card);
    }

    // ================= CREATE / UPDATE: ADD TO CART =================
    // Same logic as CustomerDashboard.addCart()

    private void addCart(int productId) {

        try {
            Connection con = DatabaseConnection.getConnection();

            String checkSql = "SELECT cart_id, quantity FROM cart WHERE user_id=? AND product_id=?";
            PreparedStatement checkPs = con.prepareStatement(checkSql);
            checkPs.setInt(1, userId);
            checkPs.setInt(2, productId);
            ResultSet rs = checkPs.executeQuery();

            if (rs.next()) {
                int cartId = rs.getInt("cart_id");
                int currentQty = rs.getInt("quantity");

                String updateSql = "UPDATE cart SET quantity=? WHERE cart_id=?";
                PreparedStatement updatePs = con.prepareStatement(updateSql);
                updatePs.setInt(1, currentQty + 1);
                updatePs.setInt(2, cartId);
                updatePs.executeUpdate();

            } else {
                String insertSql = "INSERT INTO cart (user_id,product_id,quantity) VALUES(?,?,1)";
                PreparedStatement insertPs = con.prepareStatement(insertSql);
                insertPs.setInt(1, userId);
                insertPs.setInt(2, productId);
                insertPs.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Added to cart");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not add to cart:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void styleButton(JButton button, Color textColor, Color backgroundColor) {
        button.setFont(boldFont);
        button.setForeground(textColor);
        button.setBackground(backgroundColor);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
    }
}