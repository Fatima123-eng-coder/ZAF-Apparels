package org.example.zaf;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class OrderDAO {

    // get list of orders (basic)
    public ObservableList<Order> getAllOrders() {
        ObservableList<Order> list = FXCollections.observableArrayList();
        String sql = "SELECT o.order_id, o.user_id, u.name AS user_name, o.address_id, o.order_status, " +
                "o.payment_status, o.payment_method, o.shipping_fee, o.total_amount, o.final_amount, o.order_date " +
                "FROM Orders o " +
                "LEFT JOIN Users u ON o.user_id = u.user_id " +
                "ORDER BY o.order_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("order_date");
                LocalDateTime orderDate = ts != null ? ts.toLocalDateTime() : null;

                Order o = new Order(
                        rs.getInt("order_id"),
                        rs.getInt("user_id"),
                        rs.getString("user_name"),
                        rs.getInt("address_id"),
                        rs.getString("order_status"),
                        rs.getString("payment_status"),
                        rs.getString("payment_method"),
                        rs.getDouble("shipping_fee"),
                        rs.getDouble("total_amount"),
                        rs.getDouble("final_amount"),
                        orderDate
                );
                list.add(o);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // get single order by id (if you want more details)
    public Order getOrderById(int orderId) {
        String sql = "SELECT o.order_id, o.user_id, u.name AS user_name, o.address_id, o.order_status, " +
                "o.payment_status, o.payment_method, o.shipping_fee, o.total_amount, o.final_amount, o.order_date " +
                "FROM Orders o " +
                "LEFT JOIN Users u ON o.user_id = u.user_id " +
                "WHERE o.order_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Timestamp ts = rs.getTimestamp("order_date");
                LocalDateTime orderDate = ts != null ? ts.toLocalDateTime() : null;

                return new Order(
                        rs.getInt("order_id"),
                        rs.getInt("user_id"),
                        rs.getString("user_name"),
                        rs.getInt("address_id"),
                        rs.getString("order_status"),
                        rs.getString("payment_status"),
                        rs.getString("payment_method"),
                        rs.getDouble("shipping_fee"),
                        rs.getDouble("total_amount"),
                        rs.getDouble("final_amount"),
                        orderDate
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
