package Assignment.customer;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

import Assignment.DatabaseConnection;
import Assignment.LoginPage;


public class CustomerDashboard extends JFrame {

    private int userId;
    private String username;

    JPanel productsPanel;
    JTextField searchField;
    int selectedCategoryId = 0; // 0 means "All Products"

    // Colors used in the app (kept simple and reused everywhere)
    Color green = new Color(46, 125, 50);
    Color darkGreen = new Color(27, 94, 32);
    Color orange = new Color(245, 124, 0);
    Color lightGray = new Color(240, 240, 240);
    Color white = Color.WHITE;

    Font titleFont = new Font("Arial", Font.BOLD, 22);
    Font normalFont = new Font("Arial", Font.PLAIN, 14);
    Font boldFont = new Font("Arial", Font.BOLD, 14);


    public CustomerDashboard(int userId, String username) {

        this.userId = userId;
        this.username = username;

        setTitle("FreshMart Grocery");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(lightGray);


        // ================= HEADER =================

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(green);
        header.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel welcome = new JLabel("FreshMart  |  Welcome " + username);
        welcome.setFont(titleFont);
        welcome.setForeground(white);
        header.add(welcome, BorderLayout.WEST);

        JPanel menu = new JPanel();
        menu.setBackground(green);

        JButton cart = new JButton("My Cart");
        JButton orders = new JButton("Orders");
        JButton profile = new JButton("Profile");
        JButton logout = new JButton("Logout");

        styleButton(cart, white, green);
        styleButton(orders, white, green);
        styleButton(profile, white, green);
        styleButton(logout, orange, white);

        menu.add(cart);
        menu.add(orders);
        menu.add(profile);
        menu.add(logout);
        header.add(menu, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);


        // ================= LEFT CATEGORY PANEL =================
        // Buttons are built from whatever categories exist in the database,
        // so adding/deleting a category there updates this panel automatically.

        JPanel categoryPanel = new JPanel();
        categoryPanel.setBackground(white);
        categoryPanel.setBorder(BorderFactory.createTitledBorder("Categories"));

        loadCategoryPanel(categoryPanel);

        add(categoryPanel, BorderLayout.WEST);


        // ================= CENTER =================

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(lightGray);
        center.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel searchPanel = new JPanel();
        searchPanel.setBackground(lightGray);

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(boldFont);

        searchField = new JTextField(20);
        searchField.setFont(normalFont);

        JButton search = new JButton("Search");
        styleButton(search, white, green);

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(search);

        center.add(searchPanel, BorderLayout.NORTH);

        productsPanel = new JPanel();
        productsPanel.setLayout(new GridLayout(0, 1, 10, 10));
        productsPanel.setBackground(lightGray);

        JScrollPane scroll = new JScrollPane(productsPanel);
        center.add(scroll, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        loadDefaultProducts();


        // ================= BUTTON EVENTS =================

        search.addActionListener(e -> {
            String keyword = searchField.getText();
            new CustomerSearchResultsPage(userId, keyword); // opens results in a NEW window
            searchField.setText("");
        });

        cart.addActionListener(e -> {
            new MyCart(userId);
        });

        orders.addActionListener(e -> {
            new OrderHistory(userId);
        });

        profile.addActionListener(e -> {
            new Profile(userId);
        });

        logout.addActionListener(e -> {
            dispose();
            new LoginPage();
        });

        setVisible(true);
    }


    // ================= LOAD CATEGORIES (FROM DATABASE) =================

    private void loadCategoryPanel(JPanel categoryPanel) {

        categoryPanel.removeAll();

        // "All Products" button is always shown first, on top of whatever
        // categories currently exist in the database.
        JButton all = new JButton("All Products");
        styleCategoryButton(all);
        categoryPanel.add(all);

        all.addActionListener(e -> {
            selectedCategoryId = 0;
            loadProducts("", selectedCategoryId);
        });

        int categoryCount = 1;

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql = "SELECT category_id, category_name FROM category";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                int categoryId = rs.getInt("category_id");
                String categoryName = rs.getString("category_name");

                JButton categoryButton = new JButton(categoryName);
                styleCategoryButton(categoryButton);
                categoryPanel.add(categoryButton);
                categoryCount++;

                categoryButton.addActionListener(e -> {
                    selectedCategoryId = categoryId;
                    loadProducts("", selectedCategoryId);
                });
            }

            System.out.println("Categories loaded from database: " + (categoryCount - 1));

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not load categories:\n" + e.getMessage(),
                    "Category Load Error",
                    JOptionPane.ERROR_MESSAGE);
        }

        categoryPanel.setLayout(new GridLayout(categoryCount, 1, 8, 8));
        categoryPanel.revalidate();
        categoryPanel.repaint();
    }


    // ================= LOAD A FEW RANDOM PRODUCTS (DEFAULT VIEW) =================

    private void loadDefaultProducts() {

        productsPanel.removeAll();

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql = "SELECT * FROM products ORDER BY RAND() LIMIT 4";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                addProductCard(rs);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        productsPanel.revalidate();
        productsPanel.repaint();
    }


    // ================= LOAD PRODUCTS (CATEGORY FILTER ONLY) =================
    // Used by the category buttons on the left. Search now has its own
    // separate window (CustomerSearchResultsPage), so this just filters
    // by category id.

    private void loadProducts(String keyword, int categoryId) {

        productsPanel.removeAll();

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql;
            boolean useCategory = categoryId != 0;

            if (useCategory) {
                sql = "SELECT * FROM products WHERE product_name LIKE ? AND category_id = ?";
            } else {
                sql = "SELECT * FROM products WHERE product_name LIKE ?";
            }

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");

            if (useCategory) {
                ps.setInt(2, categoryId);
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                addProductCard(rs);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        productsPanel.revalidate();
        productsPanel.repaint();
    }


    // ================= BUILD ONE PRODUCT CARD =================
    // Shared by loadDefaultProducts() and loadProducts() so the card
    // layout only needs to be written once.

    private void addProductCard(ResultSet rs) throws SQLException {

        int id = rs.getInt("product_id");
        String name = rs.getString("product_name");
        double price = rs.getDouble("price");
        String image = rs.getString("image");
        String description = rs.getString("description");

        // Main Card
        JPanel card = new JPanel(new BorderLayout(20, 20));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        card.setPreferredSize(new Dimension(700, 220)); // Bigger card

        // ================= LEFT IMAGE =================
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

        // ================= RIGHT SIDE =================
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 22));

        JTextArea desc = new JTextArea(description);
        desc.setEditable(false);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setBackground(Color.WHITE);
        desc.setFont(new Font("Arial", Font.PLAIN, 15));
        desc.setMaximumSize(new Dimension(450, 80));

        JLabel priceLabel = new JLabel("Price : Rs. " + price);
        priceLabel.setFont(new Font("Arial", Font.BOLD, 18));
        priceLabel.setForeground(darkGreen);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(Color.WHITE);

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

        // Button Action
        cartBtn.addActionListener(e -> addCart(id));

        // "Order" now goes straight to checkout with just this one product,
        // by adding it to the cart first and then opening MyCart.
        orderBtn.addActionListener(e -> {
            addCart(id);
            new MyCart(userId);
        });

        productsPanel.add(card);
    }

    // ================= CREATE / UPDATE: ADD TO CART =================

    private void addCart(int productId) {

        try {
            Connection con = DatabaseConnection.getConnection();

            // check if this product is already in the user's cart
            String checkSql = "SELECT cart_id, quantity FROM cart WHERE user_id=? AND product_id=?";
            PreparedStatement checkPs = con.prepareStatement(checkSql);
            checkPs.setInt(1, userId);
            checkPs.setInt(2, productId);
            ResultSet rs = checkPs.executeQuery();

            if (rs.next()) {
                // already in cart -> just increase the quantity
                int cartId = rs.getInt("cart_id");
                int currentQty = rs.getInt("quantity");

                String updateSql = "UPDATE cart SET quantity=? WHERE cart_id=?";
                PreparedStatement updatePs = con.prepareStatement(updateSql);
                updatePs.setInt(1, currentQty + 1);
                updatePs.setInt(2, cartId);
                updatePs.executeUpdate();

            } else {
                // not in cart yet -> insert a new row with quantity 1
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


    // ================= HELPER METHODS FOR STYLING =================

    // Makes header/search buttons look nice (colored background, white-ish text)
    private void styleButton(JButton button, Color textColor, Color backgroundColor) {
        button.setFont(boldFont);
        button.setForeground(textColor);
        button.setBackground(backgroundColor);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
    }

    // Makes the sidebar category buttons look nice
    private void styleCategoryButton(JButton button) {
        button.setFont(normalFont);
        button.setBackground(white);
        button.setForeground(Color.DARK_GRAY);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
    }

    public static void main(String[] args) {
        // for quick testing only - normally this screen is opened after login
        new CustomerDashboard(1, "TestUser");
    }
}