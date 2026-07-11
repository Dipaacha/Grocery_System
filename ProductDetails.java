package Assignment.customer;


import javax.swing.*;
import java.awt.*;
import java.sql.*;

import Assignment.DatabaseConnection;



public class ProductDetails extends JFrame {


    int productId;


    JLabel nameLabel;
    JLabel priceLabel;
    JLabel categoryLabel;
    JLabel imageLabel;

    JTextArea descriptionArea;



    public ProductDetails(int productId){


        this.productId = productId;



        setTitle("Product Details");


        setSize(600,500);


        setLocationRelativeTo(null);


        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);



        setLayout(new BorderLayout());





        // TITLE


        JLabel title =
                new JLabel(
                        "Product Details",
                        JLabel.CENTER
                );


        title.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        25
                )
        );


        add(
                title,
                BorderLayout.NORTH
        );







        // CENTER PANEL


        JPanel center =
                new JPanel();


        center.setLayout(
                new GridLayout(5,1,10,10)
        );



        nameLabel =
                new JLabel();


        priceLabel =
                new JLabel();


        categoryLabel =
                new JLabel();



        imageLabel =
                new JLabel();



        descriptionArea =
                new JTextArea();



        descriptionArea.setLineWrap(true);



        center.add(nameLabel);

        center.add(priceLabel);

        center.add(categoryLabel);

        center.add(imageLabel);

        center.add(descriptionArea);




        add(
                center,
                BorderLayout.CENTER
        );








        // BUTTON


        JButton addCart =
                new JButton(
                        "Add To Cart"
                );



        add(
                addCart,
                BorderLayout.SOUTH
        );





        addCart.addActionListener(e -> {


            addToCart();


        });






        loadProduct();



        setVisible(true);


    }









    private void loadProduct(){



        try{


            Connection con =
                    DatabaseConnection.getConnection();




            String sql =


                    """
                    SELECT 
                    p.product_name,
                    p.description,
                    p.price,
                    p.image,
                    c.category_name
        
                    FROM products p
        
                    JOIN category c
        
                    ON p.category_id=c.category_id
        
                    WHERE p.product_id=?
        
                    """;





            PreparedStatement ps =
                    con.prepareStatement(sql);



            ps.setInt(
                    1,
                    productId
            );




            ResultSet rs =
                    ps.executeQuery();





            if(rs.next()){



                nameLabel.setText(
                        "Name : "
                                +
                                rs.getString("product_name")
                );



                priceLabel.setText(
                        "Price : Rs "
                                +
                                rs.getDouble("price")
                );



                categoryLabel.setText(
                        "Category : "
                                +
                                rs.getString("category_name")
                );



                descriptionArea.setText(
                        "Description :\n"
                                +
                                rs.getString("description")
                );





                String image =
                        rs.getString("image");



                if(image != null){


                    ImageIcon icon =
                            new ImageIcon(image);



                    Image img =
                            icon.getImage()
                                    .getScaledInstance(
                                            150,
                                            150,
                                            Image.SCALE_SMOOTH
                                    );


                    imageLabel.setIcon(
                            new ImageIcon(img)
                    );


                }



            }




        }
        catch(Exception e){


            e.printStackTrace();


        }


    }









    private void addToCart(){



        try{


            Connection con =
                    DatabaseConnection.getConnection();



            String sql =

                    """
                    INSERT INTO cart
                    (user_id,product_id,quantity)
        
                    VALUES(?,?,?)
        
                    """;




            PreparedStatement ps =
                    con.prepareStatement(sql);





            // temporary user id
            // later replace with logged user id


            ps.setInt(
                    1,
                    1
            );



            ps.setInt(
                    2,
                    productId
            );



            ps.setInt(
                    3,
                    1
            );




            ps.executeUpdate();




            JOptionPane.showMessageDialog(
                    this,
                    "Added to Cart"
            );



        }
        catch(Exception e){


            e.printStackTrace();


        }



    }









    public static void main(String[] args){


        new ProductDetails(1);


    }


}