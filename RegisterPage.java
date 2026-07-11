package Assignment;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RegisterPage extends JFrame {


    JTextField usernameField;
    JTextField emailField;
    JPasswordField passwordField;



    public RegisterPage() {


        setTitle("Customer Registration");
        setSize(400,400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(null);



        JLabel title = new JLabel("Customer Registration");

        title.setBounds(100,30,250,30);

        title.setFont(
                new Font("Arial",Font.BOLD,18)
        );

        add(title);




        JLabel usernameLabel = new JLabel("Username:");

        usernameLabel.setBounds(50,90,100,30);

        add(usernameLabel);



        usernameField = new JTextField();

        usernameField.setBounds(150,90,170,30);

        add(usernameField);





        JLabel emailLabel = new JLabel("Email:");

        emailLabel.setBounds(50,140,100,30);

        add(emailLabel);



        emailField = new JTextField();

        emailField.setBounds(150,140,170,30);

        add(emailField);





        JLabel passwordLabel = new JLabel("Password:");

        passwordLabel.setBounds(50,190,100,30);

        add(passwordLabel);



        passwordField = new JPasswordField();

        passwordField.setBounds(150,190,170,30);

        add(passwordField);






        JButton registerButton = new JButton("Register");


        registerButton.setBounds(130,260,120,40);


        add(registerButton);




        registerButton.addActionListener(e -> registerUser());



        setVisible(true);

    }





    private void registerUser() {


        String username =
                usernameField.getText();


        String email =
                emailField.getText();


        String password =
                String.valueOf(
                        passwordField.getPassword()
                );



        try {


            Connection con =
                    DatabaseConnection.getConnection();



            String sql =
                    "INSERT INTO users(username,email,password,role,otp) VALUES(?,?,?,?,?)";



            PreparedStatement ps =
                    con.prepareStatement(sql);



            ps.setString(1, username);

            ps.setString(2, email);

            ps.setString(3, password);


            // Automatically customer
            ps.setString(4, "CUSTOMER");


            // Empty OTP for now
            ps.setString(5, null);



            ps.executeUpdate();



            JOptionPane.showMessageDialog(
                    this,
                    "Registration Successful"
            );



            dispose();



        }
        catch(SQLException e) {


            JOptionPane.showMessageDialog(
                    this,
                    "Username or Email already exists"
            );


            e.printStackTrace();

        }


    }





    public static void main(String[] args) {


        new RegisterPage();

    }

}