package org.example.zaf;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class OrderItemDAO {

    public ObservableList<OrderItem> getItemsByOrderId(int orderId) {
        ObservableList<OrderItem> list = FXCollections.observableArrayList();

        String sql = "SELECT oi.order_item_id, oi.order_id, oi.variant_id, oi.quantity, oi.price_at_time, oi.subtotal, " +
                "pv.color, pv.size, p.name AS product_name " +
                "FROM Order_Item oi " +
                "LEFT JOIN ProductVariant pv ON oi.variant_id = pv.variant_id " +
                "LEFT JOIN Products p ON pv.product_id = p.product_id " +
                "WHERE oi.order_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                OrderItem it = new OrderItem(
                        rs.getInt("order_item_id"),
                        rs.getInt("order_id"),
                        rs.getInt("variant_id"),
                        rs.getString("product_name"),
                        rs.getString("color"),
                        rs.getString("size"),
                        rs.getInt("quantity"),
                        rs.getDouble("price_at_time"),
                        rs.getDouble("subtotal")
                );
                list.add(it);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
