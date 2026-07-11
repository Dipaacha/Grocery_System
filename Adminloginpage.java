package Assignment;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

import Assignment.admin.AdminDashboard;

public class Adminloginpage extends JFrame {

    JTextField emailField;
    JPasswordField passwordField;

    public Adminloginpage() {

        setTitle("Admin Login");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel title = new JLabel("Admin Login");
        title.setBounds(130, 30, 200, 30);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        add(title);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(50, 100, 100, 30);
        add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(150, 100, 170, 30);
        add(emailField);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(50, 150, 100, 30);
        add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(150, 150, 170, 30);
        add(passwordField);

        JButton loginButton = new JButton("Login");
        loginButton.setBounds(150, 210, 100, 35);
        add(loginButton);

        JButton backButton = new JButton("Back to Login");
        backButton.setBounds(120, 260, 160, 30);
        add(backButton);

        loginButton.addActionListener(e -> login());

        backButton.addActionListener(e -> {
            dispose();
            new LoginPage();
        });

        setVisible(true);
    }

    private void login() {

        String email = emailField.getText();
        String password = String.valueOf(passwordField.getPassword());

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql = "SELECT * FROM users WHERE email=? AND password=? AND role='ADMIN'";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                JOptionPane.showMessageDialog(this, "Admin Login Successful");

                int userId = rs.getInt("user_id");
                String username = rs.getString("username");

                dispose();
                new AdminDashboard(userId, username);

            } else {
                JOptionPane.showMessageDialog(this, "Invalid Admin Email or Password");
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Login failed:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        new Adminloginpage();
    }
}