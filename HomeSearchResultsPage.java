package Assignment;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.sql.*;

// Opened by HomePage's search button, in a NEW window - same idea as
// CustomerDashboard opening CustomerSearchResultsPage. This version is for
// guests, so Add to Cart / Order both just ask the user to log in.

public class HomeSearchResultsPage extends JFrame {

    JPanel productsPanel;
    String keyword;

    Color green = new Color(46, 125, 50);
    Color darkGreen = new Color(27, 94, 32);
    Color orange = new Color(245, 124, 0);
    Color lightGray = new Color(240, 240, 240);
    Color white = Color.WHITE;

    Font titleFont = new Font("Arial", Font.BOLD, 20);
    Font normalFont = new Font("Arial", Font.PLAIN, 14);
    Font boldFont = new Font("Arial", Font.BOLD, 14);

    public HomeSearchResultsPage(String keyword) {

        this.keyword = keyword;

        setTitle("Search Results");
        setSize(900, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(lightGray);

        // ================= HEADER =================

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(green);
        header.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Results for: \"" + keyword + "\"");
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(white);
        header.add(titleLabel, BorderLayout.WEST);

        JButton back = new JButton("Back to Home");
        styleButton(back, white, orange);
        back.addActionListener(e -> dispose());
        header.add(back, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // ================= CENTER =================

        productsPanel = new JPanel();
        productsPanel.setLayout(new GridLayout(0, 1, 10, 10));
        productsPanel.setBackground(lightGray);
        productsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(productsPanel);
        add(scroll, BorderLayout.CENTER);

        loadResults();

        setVisible(true);
    }

    // ================= LOAD SEARCH RESULTS =================

    private void loadResults() {

        productsPanel.removeAll();

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql = "SELECT * FROM products WHERE product_name LIKE ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");

            ResultSet rs = ps.executeQuery();

            boolean found = false;

            while (rs.next()) {
                addProductCard(rs);
                found = true;
            }

            if (!found) {
                JLabel noResults = new JLabel("No products found for \"" + keyword + "\"", JLabel.CENTER);
                noResults.setFont(boldFont);
                productsPanel.setLayout(new BorderLayout());
                productsPanel.add(noResults, BorderLayout.CENTER);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not load search results:\n" + e.getMessage(),
                    "Search Error",
                    JOptionPane.ERROR_MESSAGE);
        }

        productsPanel.revalidate();
        productsPanel.repaint();
    }

    // ================= BUILD ONE PRODUCT CARD =================
    // Same layout as HomePage's cards.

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

    private ImageIcon loadProductImage(String storedPath) {

        if (storedPath == null || storedPath.trim().isEmpty()) {
            return null;
        }

        String path = storedPath.trim();

        String resourcePath = path.startsWith("/") ? path : "/" + path;
        URL url = getClass().getResource(resourcePath);
        if (url != null) {
            return new ImageIcon(url);
        }

        java.io.File direct = new java.io.File(path);
        if (direct.exists()) {
            return new ImageIcon(direct.getAbsolutePath());
        }

        java.io.File insideAssignment = new java.io.File("Assignment", path);
        if (insideAssignment.exists()) {
            return new ImageIcon(insideAssignment.getAbsolutePath());
        }

        return null;
    }

    // ================= LOGIN PROMPT =================
    // OK -> go to LoginPage (closes this window). Cancel -> stay here.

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
    }

    // ================= HELPER METHODS FOR STYLING =================

    private void styleButton(JButton button, Color textColor, Color backgroundColor) {
        button.setFont(boldFont);
        button.setForeground(textColor);
        button.setBackground(backgroundColor);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
    }
}