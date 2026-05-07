package org.example.zaf.dao;


import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.example.zaf.DBConnection;
import org.example.zaf.model.ReturnRow;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class ReturnsDAO {


    // 🔹 ADMIN: Fetch all pending returns

    public static ObservableList<ReturnRow> getPendingReturns() {

        ObservableList<ReturnRow> list = FXCollections.observableArrayList();

        String sql = """
        SELECT
            r.return_id,
            r.order_id,
            r.order_item_id,
            r.reason,
            r.status,
            r.return_date,
            oi.quantity,
            p.name AS product_name,
            pv.color,
            pv.size
        FROM Returns r
        JOIN Order_Item oi ON r.order_item_id = oi.order_item_id
        JOIN ProductVariant pv ON oi.variant_id = pv.variant_id
        JOIN Products p ON pv.product_id = p.product_id
        WHERE r.status = 'Pending'
        ORDER BY r.return_date DESC
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                ReturnRow row = new ReturnRow();
                row.setReturnId(rs.getInt("return_id"));
                row.setOrderId(rs.getInt("order_id"));
                row.setOrderItemId(rs.getInt("order_item_id"));
                row.setProductName(rs.getString("product_name")); // ✅ this now matches AS alias
                row.setColor(rs.getString("color"));
                row.setSize(rs.getString("size"));
                row.setQuantity(rs.getInt("quantity"));
                row.setReason(rs.getString("reason"));
                row.setStatus(rs.getString("status"));
                row.setReturnDate(rs.getTimestamp("return_date").toLocalDateTime());

                list.add(row);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public static boolean approveReturnAndRestock(ReturnRow row) {

        String approveSql = """
        UPDATE Returns
        SET status = 'Approved', processed_date = SYSUTCDATETIME()
        WHERE return_id = ?
    """;

        String restockSql = """
        UPDATE ProductVariant
        SET quantity_in_stock = quantity_in_stock + ?
        WHERE variant_id = (
            SELECT variant_id FROM Order_Item WHERE order_item_id = ?
        )
    """;

        try (Connection con = DBConnection.getConnection()) {

            // Begin transaction
            con.setAutoCommit(false);

            try (PreparedStatement psApprove = con.prepareStatement(approveSql);
                 PreparedStatement psRestock = con.prepareStatement(restockSql)) {

                // Approve the return
                psApprove.setInt(1, row.getReturnId());
                psApprove.executeUpdate();

                // Restock the product variant
                psRestock.setInt(1, row.getQuantity());
                psRestock.setInt(2, row.getOrderItemId());
                psRestock.executeUpdate();

                // Commit both updates together
                con.commit();
                return true;

            } catch (Exception ex) {
                // Rollback if anything goes wrong
                con.rollback();
                ex.printStackTrace();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }



    // 🔹 ADMIN: Approve return
    public static boolean approveReturn(int returnId) {
        String sql = "UPDATE Returns SET status = 'Approved' WHERE return_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, returnId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }


    // 🔹 ADMIN: Reject return
    public static boolean rejectReturn(int returnId) {
        String sql = "UPDATE Returns SET status = 'Rejected' WHERE return_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, returnId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    // 🔹 CUSTOMER: Submit return request
    public static boolean submitReturn(String reason, int orderId, int orderItemId) {

        String sql = """
        INSERT INTO Returns (order_item_id, reason, status, return_date)
        VALUES (?, ?, 'Pending', GETDATE())
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderItemId);
            ps.setString(2, reason);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
    // 🔹 Check if order item already has a return request
    public static boolean isAlreadyReturned(int orderItemId) {

        String sql = """
        SELECT COUNT(*) 
        FROM Returns
        WHERE order_item_id = ?
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderItemId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

}