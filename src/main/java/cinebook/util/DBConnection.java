
package cinebook.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    public static Connection getConnection() {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            String host = System.getenv("MYSQLHOST");
            String port = System.getenv("MYSQLPORT");
            String database = System.getenv("MYSQLDATABASE");
            String username = System.getenv("MYSQLUSER");
            String password = System.getenv("MYSQLPASSWORD");

            if (host == null || port == null ||
                database == null || username == null ||
                password == null) {

                throw new SQLException(
                    "Railway database environment variables are missing."
                );
            }

            String url = "jdbc:mysql://" + host + ":" + port
                    + "/" + database
                    + "?serverTimezone=Asia/Kolkata";

            Connection con = DriverManager.getConnection(
                url, username, password
            );

            System.out.println(
                "Railway MySQL Connected Successfully!"
            );

            return con;

        } catch (ClassNotFoundException | SQLException e) {

            System.err.println("Database Connection Failed!");
            e.printStackTrace();

            return null;
        }
    }
}
