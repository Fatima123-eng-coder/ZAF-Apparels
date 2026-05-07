package org.example.zaf;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class ProductDAO {

    // ------------------------
    // GET ALL PRODUCTS
    // ------------------------
    public ObservableList<Product> getAllProducts() {
        ObservableList<Product> list = FXCollections.observableArrayList();
        String sql =  "SELECT " +
                "p.product_id, " +
                "p.name, " +
                "p.base_price, " +
                "p.description, " +
                "p.fabric_type, " +
                "p.status, " +
                "p.category_id, " +
                "c.name AS category_name, " +
                "p.supplier_id, " +
                "s.name AS supplier_name " +
                "FROM Products p " +
                "LEFT JOIN Category c ON p.category_id = c.category_id " +
                "LEFT JOIN Supplier s ON p.supplier_id = s.supplier_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Product(
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getDouble("base_price"),
                        rs.getString("description"),
                        rs.getString("fabric_type"),
                        rs.getString("status"),
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getInt("supplier_id"),
                        rs.getString("supplier_name")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // ------------------------
    // FILTERED PRODUCTS
    // ------------------------
    public ObservableList<Product> getFilteredProducts(String keyword, String categoryName, String supplierName, String status) {
        ObservableList<Product> list = FXCollections.observableArrayList();

        StringBuilder sql = new StringBuilder(
                "SELECT p.product_id, p.name, p.base_price, p.description, p.fabric_type, p.status, " +
                        "c.category_id, c.name AS category_name, s.supplier_id, s.name AS supplier_name " +
                        "FROM Products p " +
                        "LEFT JOIN Category c ON p.category_id = c.category_id " +
                        "LEFT JOIN Supplier s ON p.supplier_id = s.supplier_id " +
                        "WHERE 1=1"
        );

        // Dynamic filters
        if (keyword != null && !keyword.isEmpty()) sql.append(" AND p.name LIKE ?");
        if (categoryName != null && !categoryName.equals("All Categories")) sql.append(" AND c.name = ?");
        if (supplierName != null && !supplierName.equals("All Suppliers")) sql.append(" AND s.name = ?");
        if (status != null && !status.equals("All")) sql.append(" AND p.status = ?");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int index = 1;

            if (keyword != null && !keyword.isEmpty()) ps.setString(index++, "%" + keyword + "%");
            if (categoryName != null && !categoryName.equals("All Categories")) ps.setString(index++, categoryName);
            if (supplierName != null && !supplierName.equals("All Suppliers")) ps.setString(index++, supplierName);
            if (status != null && !status.equals("All")) ps.setString(index++, status);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Product(
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getDouble("base_price"),
                        rs.getString("description"),
                        rs.getString("fabric_type"),
                        rs.getString("status"),
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getInt("supplier_id"),
                        rs.getString("supplier_name")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // ------------------------
    // INSERT PRODUCT
    // ------------------------
    public void insertProduct(String name, double price, String desc, String fabric, String status, int categoryId, int supplierId) {
        String sql = "INSERT INTO Products (name, base_price, description, fabric_type, status, category_id, supplier_id) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setString(3, desc);
            ps.setString(4, fabric);
            ps.setString(5, status);
            ps.setInt(6, categoryId);
            ps.setInt(7, supplierId);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------------
    // UPDATE PRODUCT
    // ------------------------
    public void updateProduct(int productId, String name, double price, String desc, String fabric, String status, int categoryId, int supplierId) {
        String sql = "UPDATE Products SET name=?, base_price=?, description=?, fabric_type=?, status=?, category_id=?, supplier_id=? WHERE product_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setString(3, desc);
            ps.setString(4, fabric);
            ps.setString(5, status);
            ps.setInt(6, categoryId);
            ps.setInt(7, supplierId);
            ps.setInt(8, productId);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------------
    // DELETE PRODUCT
    // ------------------------
    public void deleteProduct(int productId) {
        String sql = "DELETE FROM Products WHERE product_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------------
    // COUNT VARIANTS FOR A PRODUCT
    // ------------------------
    public int countVariants(int productId) {
        String sql = "SELECT COUNT(*) FROM ProductVariant WHERE product_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;


    }

    public void insertProductWithImage(String name, double price, String desc, String fabric,
                                       String status, int categoryId, int supplierId, String imagePath) {
        String sql = "INSERT INTO Products (name, base_price, description, fabric_type, status, category_id, supplier_id, image_path) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setString(3, desc);
            ps.setString(4, fabric);
            ps.setString(5, status);
            ps.setInt(6, categoryId);
            ps.setInt(7, supplierId);
            ps.setString(8, imagePath);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void updateProductWithImage(int productId, String name, double price, String desc, String fabric,
                                       String status, int categoryId, int supplierId, String imagePath) {
        String sql = "UPDATE Products SET name=?, base_price=?, description=?, fabric_type=?, status=?, category_id=?, supplier_id=?, image_path=? WHERE product_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setString(3, desc);
            ps.setString(4, fabric);
            ps.setString(5, status);
            ps.setInt(6, categoryId);
            ps.setInt(7, supplierId);
            ps.setString(8, imagePath);
            ps.setInt(9, productId);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

}
