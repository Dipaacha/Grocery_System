package Assignment.staff;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import Assignment.LoginPage;
import Assignment.admin.AdminDashboard;

public class StaffDashboard extends JFrame {

    int userId;
    String username;

    // ---------- MAIN CONSTRUCTOR (used after a real staff member logs in) ----------
    public StaffDashboard(int userId, String username) {

        this.userId = userId;
        this.username = username;

        setTitle("FreshMart - Staff Dashboard");
        setSize(500, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // reuse the same colors/fonts already defined on AdminDashboard
        getContentPane().setBackground(AdminDashboard.BACKGROUND_COLOR);

        // ---------- HEADER (title + small subtitle) ----------
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new GridLayout(2, 1));
        headerPanel.setBackground(AdminDashboard.HEADER_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(18, 10, 18, 10));

        JLabel welcome = new JLabel("Welcome Staff: " + username, JLabel.CENTER);
        welcome.setFont(AdminDashboard.TITLE_FONT);
        welcome.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("FreshMart Grocery Management System", JLabel.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(220, 240, 220));

        headerPanel.add(welcome);
        headerPanel.add(subtitle);

        add(headerPanel, BorderLayout.NORTH);

        // ---------- MENU PANEL ----------
        // Same three working screens as Admin, but NO "Manage Users" button,
        // since staff should not be able to manage user accounts.
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new GridLayout(4, 1, 0, 18));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(35, 60, 35, 60));
        menuPanel.setBackground(AdminDashboard.BACKGROUND_COLOR);

        JButton productButton = new JButton("Manage Product");
        JButton inventoryButton = new JButton("Manage Inventory");
        JButton orderButton = new JButton("Manage Orders");
        JButton logoutButton = new JButton("Logout");

        styleButton(productButton);
        styleButton(inventoryButton);
        styleButton(orderButton);
        styleButton(logoutButton);

        // logout gets its own color so it stands out from the rest
        logoutButton.setBackground(new Color(198, 40, 40));

        menuPanel.add(productButton);
        menuPanel.add(inventoryButton);
        menuPanel.add(orderButton);
        menuPanel.add(logoutButton);

        add(menuPanel, BorderLayout.CENTER);

        // ---------- FOOTER ----------
        JLabel footer = new JLabel("Logged in as Staff ID: " + userId, JLabel.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setForeground(Color.GRAY);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        add(footer, BorderLayout.SOUTH);

        // ---------- BUTTON EVENTS ----------
        // open the chosen screen and close this menu window
        // "STAFF" is passed so each screen's Back button knows to return here

        productButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new ProductManagement(userId, username, "STAFF");
            }
        });

        inventoryButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new InventoryManagement(userId, username, "STAFF");
            }
        });

        orderButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new OrderManagement(userId, username, "STAFF");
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

    // ---------- SAFETY-NET CONSTRUCTOR ----------
    // Only here so the program still compiles if some old code calls
    // "new StaffDashboard()" with no arguments.
    public StaffDashboard() {
        this(0, "Staff");
    }

    // ---------- small helper to keep every button looking the same ----------
    private void styleButton(JButton button) {
        button.setFont(AdminDashboard.NORMAL_FONT);
        button.setBackground(AdminDashboard.BUTTON_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    public static void main(String[] args) {
        new StaffDashboard(1, "Staff");
    }
}