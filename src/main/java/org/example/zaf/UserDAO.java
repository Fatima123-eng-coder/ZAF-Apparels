package org.example.zaf;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;

public class UserDAO {

    // ------------------------
    // GET ALL USERS
    // ------------------------
    public ObservableList<User> getAllUsers() {
        ObservableList<User> list = FXCollections.observableArrayList();
        String sql = "SELECT u.user_id, u.name, u.email, u.phone_no, u.gender, u.DOB, " +
                "r.role_id, r.role_name " +
                "FROM Users u " +
                "LEFT JOIN Roles r ON u.role_id = r.role_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone_no"),
                        rs.getInt("role_id"),
                        rs.getString("role_name")
                );

                // ADD NEW FIELDS
                user.setGender(rs.getString("gender"));
                user.setDob(rs.getDate("DOB"));

                list.add(user);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // ------------------------
    // FILTERED USERS
    // ------------------------
    public ObservableList<User> getFilteredUsers(String keyword, String roleName) {
        ObservableList<User> list = FXCollections.observableArrayList();

        StringBuilder sql = new StringBuilder(
                "SELECT u.user_id, u.name, u.email, u.phone_no, u.gender, u.DOB, " +
                        "r.role_id, r.role_name " +
                        "FROM Users u " +
                        "LEFT JOIN Roles r ON u.role_id = r.role_id WHERE 1=1"
        );

        if (keyword != null && !keyword.isEmpty()) sql.append(" AND u.name LIKE ?");
        if (roleName != null && !roleName.equals("All Roles")) sql.append(" AND r.role_name = ?");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int index = 1;
            if (keyword != null && !keyword.isEmpty()) ps.setString(index++, "%" + keyword + "%");
            if (roleName != null && !roleName.equals("All Roles")) ps.setString(index++, roleName);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone_no"),
                        rs.getInt("role_id"),
                        rs.getString("role_name")
                );

                // ADD NEW FIELDS
                user.setGender(rs.getString("gender"));
                user.setDob(rs.getDate("DOB"));

                list.add(user);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // ------------------------
    // INSERT USER
    // ------------------------
    public void insertUser(String name, String email, String phone,
                           String password, int roleId, String gender, Date dob) {

        String sql = "INSERT INTO Users (name, email, phone_no, password_hash, role_id, gender, DOB) " +
                "VALUES (?,?,?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String hashed = hashPassword(password);

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, hashed);
            ps.setInt(5, roleId);
            ps.setString(6, gender);
            ps.setDate(7, dob);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------------
    // UPDATE USER
    // ------------------------
    public void updateUser(int userId, String name, String email, String phone,
                           String password, int roleId, String gender, Date dob) {

        String hashedPassword;

        if (password == null || password.trim().isEmpty()) {
            String sqlGet = "SELECT password_hash FROM Users WHERE user_id = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sqlGet)) {

                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) hashedPassword = rs.getString("password_hash");
                else return;

            } catch (Exception e) {
                e.printStackTrace();
                return;
            }

        } else {
            hashedPassword = hashPassword(password);
        }

        String sql = "UPDATE Users SET name=?, email=?, phone_no=?, password_hash=?, " +
                "role_id=?, gender=?, DOB=? WHERE user_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, hashedPassword);
            ps.setInt(5, roleId);
            ps.setString(6, gender);
            ps.setDate(7, dob);
            ps.setInt(8, userId);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // ------------------------
    // DELETE USER
    // ------------------------
    public void deleteUser(int userId) {
        String sql = "DELETE FROM Users WHERE user_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------------
    // Password Hashing
    // ------------------------
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));

            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }
}
