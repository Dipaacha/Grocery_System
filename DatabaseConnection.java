package Assignment;

import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseConnection {


    public static Connection getConnection() {


        Connection con = null;


        try {

            String url = "jdbc:mysql://localhost:3306/grocery_system";
            String username = "root";
            String password = "";


            con = DriverManager.getConnection(
                    url,
                    username,
                    password
            );


            System.out.println("Database Connected Successfully!");


        } catch(Exception e) {

            System.out.println("Connection Failed!");
            e.printStackTrace();

        }


        return con;

    }



    public static void main(String[] args) {

        getConnection();

    }

}