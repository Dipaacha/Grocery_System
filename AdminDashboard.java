package Assignment.admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import Assignment.LoginPage;

public class AdminDashboard extends JFrame {

    // ---------- simple color theme used all over the app ----------
    public static final Color HEADER_COLOR = new Color(46, 125, 50);   // dark green
    public static final Color BUTTON_COLOR = new Color(76, 175, 80);   // lighter green
    public static final Color BACKGROUND_COLOR = new Color(240, 244, 240); // soft grey-green
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font NORMAL_FONT = new Font("Segoe UI", Font.PLAIN, 16);

    int userId;
    String username;

    // ---------- MAIN CONSTRUCTOR (used after a real admin logs in) ----------
    public AdminDashboard(int userId, String username) {

        this.userId = userId;
        this.username = username;

        setTitle("FreshMart - Admin Dashboard");
        setSize(500, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        getContentPane().setBackground(BACKGROUND_COLOR);

        // ---------- HEADER (title + small subtitle) ----------
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new GridLayout(2, 1));
        headerPanel.setBackground(HEADER_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(18, 10, 18, 10));

        JLabel welcome = new JLabel("Welcome Admin: " + username, JLabel.CENTER);
        welcome.setFont(TITLE_FONT);
        welcome.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("FreshMart Grocery Management System", JLabel.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(220, 240, 220));

        headerPanel.add(welcome);
        headerPanel.add(subtitle);

        add(headerPanel, BorderLayout.NORTH);
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new GridLayout(6, 1, 0, 15));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));
        menuPanel.setBackground(BACKGROUND_COLOR);

        JButton categoryButton = new JButton("Manage Category");
        JButton productButton = new JButton("Manage Product");
        JButton inventoryButton = new JButton("Manage Inventory");
        JButton orderButton = new JButton("Manage Orders");
        JButton userButton = new JButton("Manage Users");
        JButton logoutButton = new JButton("Logout");

        styleButton(categoryButton);
        styleButton(productButton);
        styleButton(inventoryButton);
        styleButton(orderButton);
        styleButton(userButton);
        styleButton(logoutButton);

        // logout gets its own color so it stands out from the rest
        logoutButton.setBackground(new Color(198, 40, 40));

        menuPanel.add(categoryButton);
        menuPanel.add(productButton);
        menuPanel.add(inventoryButton);
        menuPanel.add(orderButton);
        menuPanel.add(userButton);
        menuPanel.add(logoutButton);

        add(menuPanel, BorderLayout.CENTER);

        // ---------- FOOTER ----------
        JLabel footer = new JLabel("Logged in as Admin ID: " + userId, JLabel.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setForeground(Color.GRAY);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        add(footer, BorderLayout.SOUTH);

        // ---------- BUTTON EVENTS ----------
        // open the chosen screen and close this menu window

        categoryButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new CategoryManagement(userId, username);
            }
        });

        productButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new ProductManagement(userId, username);
            }
        });

        inventoryButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new InventoryManagement(userId, username);
            }
        });

        orderButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new OrderManagement(userId, username);
            }
        });

        userButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new UserManagement(userId, username);
            }
        });

        logoutButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new LoginPage();
            }
        });

        setVisible(true);
    }


    public AdminDashboard() {
        this(0, "Admin");
    }

    // ---------- small helper to keep every button looking the same ----------
    private void styleButton(JButton button) {
        button.setFont(NORMAL_FONT);
        button.setBackground(BUTTON_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    public static void main(String[] args) {
        new AdminDashboard(1, "Admin");
    }
}