package org.example.zaf;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class User {

    private int userId;
    private String name;
    private String email;
    private String phoneNo;
    private int roleId;
    private String roleName;

    // NEW FIELDS
    private String gender;
    private Date dob;

    public User() {}

    // Constructor used in getAllUsers(), getFilteredUsers()
    public User(int userId, String name, String email, String phoneNo,
                int roleId, String roleName) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phoneNo = phoneNo;
        this.roleId = roleId;
        this.roleName = roleName;
    }

    // Constructor used during login
    public User(String name, String email, String phoneNo,
                String gender, String DOB, String passwordHash, int roleId) {

        this.name = name;
        this.email = email;
        this.phoneNo = phoneNo;
        this.gender = gender;

        if (DOB != null) {
            this.dob = Date.valueOf(DOB);
        }

        this.roleId = roleId;
    }


    // -----------------------
    // GETTERS & SETTERS
    // -----------------------

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public int getRoleId() {
        return roleId;
    }

    public void setRoleId(int roleId) {
        this.roleId = roleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    // NEW GETTERS/SETTERS
    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Date getDob() {
        return dob;
    }

    public void setDob(Date dob) {
        this.dob = dob;
    }


    // -----------------------
    // LOGIN METHOD
    // -----------------------
    public static User login(String email, String password) {
        String sql = "SELECT * FROM Users WHERE email=? AND password_hash=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, PasswordUtil.hashPassword(password));

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User user = new User(
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone_no"),
                        rs.getString("gender"),
                        rs.getString("DOB"),
                        rs.getString("password_hash"),
                        rs.getInt("role_id")
                );
                // IMPORTANT: set the userId
                user.setUserId(rs.getInt("user_id"));
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null; // login failed
    }

}
