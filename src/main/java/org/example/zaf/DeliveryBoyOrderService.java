package org.example.zaf;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.example.zaf.DBConnection;

import java.sql.*;

public class DeliveryBoyOrderService {

    // Get all orders assigned or pending delivery
    public ObservableList<OrderModel> getAssignedOrders(int deliveryBoyId) {
        ObservableList<OrderModel> list = FXCollections.observableArrayList();

        String query = """
    SELECT o.order_id,
           u.name AS customer_name,
           a.street + ', ' + a.city AS address,
           u.phone_no,
           d.status
    FROM Delivery d
    JOIN Orders o ON d.order_id = o.order_id
    JOIN Users u ON o.user_id = u.user_id
    JOIN Addresses a ON d.address_id = a.address_id
    WHERE d.user_id = ?
      AND d.status IN ('Assigned', 'Out for Delivery')
    ORDER BY o.order_id DESC
""";


        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, deliveryBoyId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(new OrderModel(
                        rs.getInt("order_id"),
                        rs.getString("customer_name"),
                        rs.getString("address"),
                        rs.getString("phone_no"),
                        rs.getString("status")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }


    // Get order item details
    public String getOrderDetails(int orderId) {
        StringBuilder sb = new StringBuilder();

        String query = """
            SELECT p.name AS product_name, pv.color, pv.size, oi.quantity, oi.unit_price
            FROM Order_Item oi
            JOIN ProductVariant pv ON oi.variant_id = pv.variant_id
            JOIN Products p ON pv.product_id = p.product_id
            WHERE oi.order_id = ?
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                sb.append("Product: ").append(rs.getString("product_name")).append("\n")
                        .append("Color: ").append(rs.getString("color")).append("\n")
                        .append("Size: ").append(rs.getString("size")).append("\n")
                        .append("Qty: ").append(rs.getInt("quantity")).append("\n")
                        .append("Price: ").append(rs.getDouble("unit_price")).append("\n")
                        .append("-----------------------------------\n");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return sb.toString();
    }

    // Update Delivery status in Delivery table
    public boolean updateOrderStatus(int orderId, String newStatus) {
        String query = "UPDATE Delivery SET status = ? WHERE order_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, newStatus);
            stmt.setInt(2, orderId);

            return stmt.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // When delivery is delivered, update main Orders table status as Completed
    public boolean updateOrderStatusInOrdersTable(int orderId, String newStatus) {
        String query = "UPDATE Orders SET order_status = ? WHERE order_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, newStatus);
            stmt.setInt(2, orderId);

            return stmt.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
