package org.example.zaf;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoleDAO {

    public List<Role> getAllRoles() {
        List<Role> roles = new ArrayList<>();

        String query = "SELECT role_id, role_name FROM Roles";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Role role = new Role(
                        rs.getInt("role_id"),
                        rs.getString("role_name")
                );
                roles.add(role);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return roles;
    }

    public Role getRoleById(int id) {
        String query = "SELECT role_id, role_name FROM Roles WHERE role_id = ?";
        Role role = null;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                role = new Role(
                        rs.getInt("role_id"),
                        rs.getString("role_name")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return role;
    }
    public ObservableList<String> getRoleNames() {
        ObservableList<String> list = FXCollections.observableArrayList();
        String sql = "SELECT role_name FROM Roles";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(rs.getString("role_name"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }



}
