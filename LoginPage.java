package Assignment;


import javax.swing.*;
import java.awt.*;
import java.sql.*;

import Assignment.customer.CustomerDashboard;
import Assignment.staff.StaffDashboard;
import Assignment.Adminloginpage;



public class LoginPage extends JFrame {


    JTextField emailField;

    JPasswordField passwordField;



    public LoginPage(){


        setTitle("User Login");

        setSize(400,450);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);


        setLayout(null);





        JLabel title =
                new JLabel("Customer / Staff Login");


        title.setBounds(
                90,
                30,
                250,
                30
        );


        title.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        18
                )
        );


        add(title);







        JLabel emailLabel =
                new JLabel("Email:");



        emailLabel.setBounds(
                50,
                100,
                100,
                30
        );


        add(emailLabel);





        emailField =
                new JTextField();


        emailField.setBounds(
                150,
                100,
                170,
                30
        );


        add(emailField);







        JLabel passwordLabel =
                new JLabel("Password:");



        passwordLabel.setBounds(
                50,
                150,
                100,
                30
        );


        add(passwordLabel);





        passwordField =
                new JPasswordField();



        passwordField.setBounds(
                150,
                150,
                170,
                30
        );



        add(passwordField);







        JButton loginButton =
                new JButton("Login");



        loginButton.setBounds(
                150,
                210,
                100,
                35
        );



        add(loginButton);








        JButton registerButton =
                new JButton("Register");



        registerButton.setBounds(
                150,
                260,
                100,
                35
        );



        add(registerButton);







        JButton adminLoginButton =
                new JButton("Admin Login");



        adminLoginButton.setBounds(
                130,
                310,
                140,
                35
        );



        // deep green, same color used across the Admin/Staff dashboards
        adminLoginButton.setBackground(new Color(46, 125, 50));
        adminLoginButton.setForeground(Color.WHITE);



        add(adminLoginButton);







        loginButton.addActionListener(e -> login());





        registerButton.addActionListener(e -> {


            new RegisterPage();


        });





        adminLoginButton.addActionListener(e -> {


            dispose();

            new Adminloginpage();


        });







        setVisible(true);


    }









    private void login(){



        String email =
                emailField.getText();



        String password =
                String.valueOf(
                        passwordField.getPassword()
                );







        try{


            Connection con =
                    DatabaseConnection.getConnection();





            String sql =

                    "SELECT * FROM users WHERE email=? AND password=?";






            PreparedStatement ps =
                    con.prepareStatement(sql);



            ps.setString(
                    1,
                    email
            );


            ps.setString(
                    2,
                    password
            );





            ResultSet rs =
                    ps.executeQuery();






            if(rs.next()){



                String role =
                        rs.getString("role");





                if(role.equals("CUSTOMER")){



                    JOptionPane.showMessageDialog(
                            this,
                            "Customer Login Successful"
                    );



                    int userId =
                            rs.getInt("user_id");



                    String username =
                            rs.getString("username");





                    dispose();




                    new CustomerDashboard(
                            userId,
                            username
                    );



                }





                else if(role.equals("STAFF")){



                    JOptionPane.showMessageDialog(
                            this,
                            "Staff Login Successful"
                    );



                    int userId =
                            rs.getInt("user_id");



                    String username =
                            rs.getString("username");





                    dispose();




                    new StaffDashboard(
                            userId,
                            username
                    );



                }





                else{


                    JOptionPane.showMessageDialog(
                            this,
                            "Admin use Admin Login"
                    );


                }



            }



            else{


                JOptionPane.showMessageDialog(
                        this,
                        "Invalid Email or Password"
                );


            }





        }
        catch(Exception e){


            e.printStackTrace();


        }



    }









    public static void main(String[] args){


        new LoginPage();


    }



}