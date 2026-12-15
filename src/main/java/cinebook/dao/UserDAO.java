
package cinebook.dao;

import java.sql.*;
import java.util.*;

import cinebook.model.User;
import cinebook.util.DBConnection;

public class UserDAO {

    // Get a valid database connection
    private Connection getConnection() throws SQLException {

        Connection con = DBConnection.getConnection();

        if (con == null) {
            throw new SQLException("Database connection failed. Check DBConnection.java");
        }

        return con;
    }

    // Register user
    public boolean register(User user) throws SQLException {

        String sql = "INSERT INTO movie_users (username,password,email) VALUES (?,?,?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getEmail());

            return ps.executeUpdate() == 1;
        }
    }

    // Login user
    public User login(String username, String password)
            throws SQLException {

        String sql = "SELECT * FROM movie_users WHERE username=? AND password=?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }

        return null;
    }

    // Get all registered users
    public List<User> getAllUsers() throws SQLException {

        String sql = "SELECT * FROM movie_users ORDER BY id";

        List<User> users = new ArrayList<>();

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapUser(rs));
            }
        }

        return users;
    }

    // Find user by username
    public User findByUsername(String username)
            throws SQLException {

        String sql = "SELECT * FROM movie_users WHERE username=?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }

        return null;
    }

    // Search users by email domain
    public List<User> findByEmailDomain(String domain)
            throws SQLException {

        String sql = "SELECT * FROM movie_users WHERE email LIKE ?";

        List<User> users = new ArrayList<>();

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + domain);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapUser(rs));
                }
            }
        }

        return users;
    }

    // Delete user
    public boolean deleteUser(int id) throws SQLException {

        String sql = "DELETE FROM movie_users WHERE id=?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() == 1;
        }
    }

    // Convert ResultSet into User object
    private User mapUser(ResultSet rs) throws SQLException {

        return new User(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("password"),
            rs.getString("email"),
            rs.getString("created_at")
        );
    }
}
