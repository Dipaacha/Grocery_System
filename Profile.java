package Assignment.customer;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

import Assignment.DatabaseConnection;

public class Profile extends JFrame {

    int userId;

    JTextField usernameField;
    JTextField emailField;
    JTextField roleField;
    JPasswordField passwordField;

    public Profile(int userId) {

        this.userId = userId;

        setTitle("FreshMart - My Profile");
        setSize(420, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ---------- TITLE ----------
        JLabel title = new JLabel("My Profile", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 25));
        add(title, BorderLayout.NORTH);

        // ---------- FORM ----------
        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        form.add(new JLabel("Username:"));
        usernameField = new JTextField();
        form.add(usernameField);

        form.add(new JLabel("Email:"));
        emailField = new JTextField();
        form.add(emailField);

        form.add(new JLabel("Role:"));
        roleField = new JTextField();
        roleField.setEditable(false); // role is set by the system, not the customer
        form.add(roleField);

        form.add(new JLabel("New Password:"));
        passwordField = new JPasswordField();
        form.add(passwordField);

        add(form, BorderLayout.CENTER);

        // ---------- BOTTOM PANEL ----------
        JPanel bottomPanel = new JPanel();

        JButton updateButton = new JButton("Update Profile");
        JButton refreshButton = new JButton("Refresh");

        bottomPanel.add(updateButton);
        bottomPanel.add(refreshButton);

        add(bottomPanel, BorderLayout.SOUTH);

        // ---------- LOAD DATA FIRST ----------
        loadProfile();

        // ---------- BUTTON EVENTS ----------
        updateButton.addActionListener(e -> updateProfile());
        refreshButton.addActionListener(e -> loadProfile());

        setVisible(true);
    }

    // ---------- READ: LOAD THE LOGGED IN USER'S DETAILS ----------
    private void loadProfile() {

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql = "SELECT username, email, role FROM users WHERE user_id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                usernameField.setText(rs.getString("username"));
                emailField.setText(rs.getString("email"));
                roleField.setText(rs.getString("role"));
            } else {
                JOptionPane.showMessageDialog(this, "User not found");
            }

            // never show the old password back to the user
            passwordField.setText("");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not load profile:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- UPDATE: SAVE CHANGES MADE ON THIS SCREEN ----------
    private void updateProfile() {

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String newPassword = String.valueOf(passwordField.getPassword()).trim();

        if (username.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and Email cannot be empty");
            return;
        }

        // only change the password in the database if the user actually typed a new one
        boolean changePassword = !newPassword.isEmpty();

        try {
            Connection con = DatabaseConnection.getConnection();

            String sql;

            if (changePassword) {
                sql = "UPDATE users SET username=?, email=?, password=? WHERE user_id=?";
            } else {
                sql = "UPDATE users SET username=?, email=? WHERE user_id=?";
            }

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, username);
            ps.setString(2, email);

            if (changePassword) {
                ps.setString(3, newPassword);
                ps.setInt(4, userId);
            } else {
                ps.setInt(3, userId);
            }

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Profile updated successfully");
            loadProfile();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not update profile:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // for quick testing only - normally this screen is opened from CustomerDashboard
        new Profile(1);
    }
}