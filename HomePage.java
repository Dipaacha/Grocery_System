package Assignment;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.sql.*;

public class HomePage extends JFrame {

    JPanel productsPanel;
    JPanel categoryPanel;
    JTextField searchField;
    int selectedCategoryId = 0; // 0 means "All Products"

    // Same color palette as CustomerDashboard, so the app looks consistent
    // before and after login.
    Color green = new Color(46, 125, 50);
    Color darkGreen = new Color(27, 94, 32);
    Color orange = new Color(245, 124, 0);
    Color lightGray = new Color(240, 240, 240);
    Color white = Color.WHITE;

    Font titleFont = new Font("Arial", Font.BOLD, 22);
    Font normalFont = new Font("Arial", Font.PLAIN, 14);
    Font boldFont = new Font("Arial", Font.BOLD, 14);

    public HomePage() {

        setTitle("NAMI Grocery");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(lightGray);

        // ================= HEADER =================

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(green);
        header.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("NAMI Grocery");
        title.setFont(titleFont);
        title.setForeground(white);
        header.add(title, BorderLayout.WEST);

        JPanel menu = new JPanel();
        menu.setBackground(green);

        JButton login = new JButton("Login");
        JButton register = new JButton("Register");
        JButton cart = new JButton("Cart");
        JButton admin = new JButton("Admin");

        styleButton(login, white, green);
        styleButton(register, white, green);
        styleButton(cart, white, green);
        styleButton(admin, orange, white);

        menu.add(login);
        menu.add(register);
        menu.add(cart);
        menu.add(admin);
        header.add(menu, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // ================= LEFT CATEGORY PANEL =================
        // Buttons are built from whatever categories exist in the database,
        // exactly like CustomerDashboard. Adding/deleting a category there
        // updates this panel automatically.

        categoryPanel = new JPanel();
        categoryPanel.setBackground(white);
        categoryPanel.setBorder(BorderFactory.createTitledBorder("Categories"));

        loadCategoryPanel();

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

        JButton searchButton = new JButton("Search");
        styleButton(searchButton, white, green);

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        center.add(searchPanel, BorderLayout.NORTH);

        productsPanel = new JPanel();
        productsPanel.setLayout(new GridLayout(0, 1, 10, 10));
        productsPanel.setBackground(lightGray);

        JScrollPane scroll = new JScrollPane(productsPanel);
        center.add(scroll, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        loadDefaultProducts();

        // ================= FOOTER =================

        JLabel footer = new JLabel("FreshMart - Online Grocery Store", JLabel.CENTER);
        footer.setFont(normalFont);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        add(footer, BorderLayout.SOUTH);

        // ================= BUTTON EVENTS =================

        searchButton.addActionListener(e -> {
            String keyword = searchField.getText();
            new HomeSearchResultsPage(keyword); // opens results in a NEW window
            searchField.setText("");
        });

        login.addActionListener(e -> {
            dispose();
            new LoginPage();
        });

        register.addActionListener(e -> {
            dispose();
            new RegisterPage();
        });

        cart.addActionListener(e -> askToLogin());

        admin.addActionListener(e -> {
            dispose();
            new Adminloginpage();
        });

        setVisible(true);
    }

    // ================= LOAD CATEGORIES (FROM DATABASE) =================
    // Same simple, synchronous approach as CustomerDashboard.

    private void loadCategoryPanel() {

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

    // ================= LOAD PRODUCTS (SEARCH + CATEGORY FILTER) =================
    // Same simple approach as CustomerDashboard: filter by name keyword,
    // AND-ed with the selected category if one is chosen.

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
    // Shared by loadDefaultProducts() and loadProducts(), same as CustomerDashboard.

    private void addProductCard(ResultSet rs) throws SQLException {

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

        ImageIcon icon = loadProductImage(image);
        if (icon != null) {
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

        // Guest hasn't logged in yet, so both buttons just ask them to log in
        cartBtn.addActionListener(e -> askToLogin());
        orderBtn.addActionListener(e -> askToLogin());

        productsPanel.add(card);
    }

    // ================= IMAGE LOADING (ROBUST) =================
    // Tries a few strategies in order and uses whichever one actually
    // finds the file, falling back to the "IMG" placeholder if none work.

    private ImageIcon loadProductImage(String storedPath) {

        if (storedPath == null || storedPath.trim().isEmpty()) {
            return null;
        }

        String path = storedPath.trim();

        // 1. Try as a classpath resource
        String resourcePath = path.startsWith("/") ? path : "/" + path;
        URL url = getClass().getResource(resourcePath);
        if (url != null) {
            return new ImageIcon(url);
        }

        // 2. Try exactly as stored, relative to wherever the app was launched
        java.io.File direct = new java.io.File(path);
        if (direct.exists()) {
            return new ImageIcon(direct.getAbsolutePath());
        }

        // 3. Try relative to the "Assignment" folder specifically
        java.io.File insideAssignment = new java.io.File("Assignment", path);
        if (insideAssignment.exists()) {
            return new ImageIcon(insideAssignment.getAbsolutePath());
        }

        return null;
    }

    // ================= LOGIN PROMPT =================
    // Shown whenever a guest tries to add to cart / order / open cart.
    // OK -> go to LoginPage, Cancel -> stay on HomePage.

    private void askToLogin() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Please login to continue.",
                "Login Required",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.INFORMATION_MESSAGE
        );

        if (choice == JOptionPane.OK_OPTION) {
            dispose();
            new LoginPage();
        }
        // Cancel (or closing the dialog) -> do nothing, stay on HomePage
    }

    // ================= HELPER METHODS FOR STYLING =================

    private void styleButton(JButton button, Color textColor, Color backgroundColor) {
        button.setFont(boldFont);
        button.setForeground(textColor);
        button.setBackground(backgroundColor);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
    }

    private void styleCategoryButton(JButton button) {
        button.setFont(normalFont);
        button.setBackground(white);
        button.setForeground(Color.DARK_GRAY);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
    }

    public static void main(String[] args) {
        new HomePage();
    }
}