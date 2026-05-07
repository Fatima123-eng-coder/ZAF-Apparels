package org.example.zaf;

import java.sql.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class DiscountDAO {

    // -------------------------------------------------------
    // 1. Apply discount to ALL variants of a product
    // -------------------------------------------------------
    public static void applyDiscountToProduct(int productId, double percent) {

        String sql = """
            UPDATE ProductVariant
            SET discount_price = price - (price * ? / 100)
            WHERE product_id = ?
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, percent);
            stmt.setInt(2, productId);
            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // -------------------------------------------------------
    // 2. Remove discount from ALL variants of a product
    // -------------------------------------------------------
    public static void removeDiscountFromProduct(int productId) {

        String sql = """
            UPDATE ProductVariant
            SET discount_price = NULL
            WHERE product_id = ?
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // -------------------------------------------------------
    // 3. Fetch all discounted variants (correct constructor)
    // -------------------------------------------------------
    public static ObservableList<ProductVariant> getDiscountedVariants() {
        ObservableList<ProductVariant> list = FXCollections.observableArrayList();

        String sql = """
            SELECT * FROM ProductVariant
            WHERE discount_price IS NOT NULL
        """;

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                ProductVariant v = new ProductVariant(
                        rs.getInt("variant_id"),
                        rs.getInt("product_id"),
                        rs.getString("size"),
                        rs.getString("color"),
                        rs.getDouble("price"),
                        rs.getDouble("discount_price"),
                        rs.getInt("quantity_in_stock")
                );

                list.add(v);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
