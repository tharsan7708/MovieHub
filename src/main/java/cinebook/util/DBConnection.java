
package cinebook.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String HOST =
        System.getenv("MYSQLHOST");

    private static final String PORT =
        System.getenv("MYSQLPORT");

    private static final String DATABASE =
        System.getenv("MYSQLDATABASE");

    private static final String USER =
        System.getenv("MYSQLUSER");

    private static final String PASSWORD =
        System.getenv("MYSQLPASSWORD");

    public static Connection getConnection() {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            String url = "jdbc:mysql://" + HOST + ":" + PORT
                + "/" + DATABASE
                + "?useSSL=true&serverTimezone=Asia/Kolkata";

            Connection con = DriverManager.getConnection(
                url, USER, PASSWORD
            );

            System.out.println("Railway MySQL Connected Successfully!");

            return con;

        } catch (ClassNotFoundException | SQLException e) {

            System.out.println("Database Connection Failed!");
            e.printStackTrace();

            return null;
        }
    }
}
