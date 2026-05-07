package org.example.zaf;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SignUp {
    private String name, email, phone, gender, dob, password;
    private int roleId; // 2=Customer, 3=Delivery Boy

    public SignUp(String name, String email, String phone, String gender, String dob, String password, int roleId) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.gender = gender;
        this.dob = dob;
        this.password = password;
        this.roleId = roleId;
    }

    // Signup method - database me insert kare
    public boolean registerUser() {
        String sql = "INSERT INTO Users (name, email, phone_no, gender, DOB, password_hash, role_id) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, gender);
            ps.setString(5, dob);
            ps.setString(6, PasswordUtil.hashPassword(password)); // Encrypt password
            ps.setInt(7, roleId);

            ps.executeUpdate();
            return true; // Signup successful
        } catch (SQLException e) {
            e.printStackTrace();
            return false; // Signup failed
        }
    }
}
