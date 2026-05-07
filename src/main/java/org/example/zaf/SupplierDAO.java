package org.example.zaf;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SupplierDAO {

    public static List<Supplier> getAllSuppliers() {
        List<Supplier> list = new ArrayList<>();
        // alias 'name' as 'supplier_name'
        String query = "SELECT supplier_id, name AS supplier_name, phone_no, email, address, city FROM Supplier";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(new Supplier(
                        rs.getInt("supplier_id"),
                        rs.getString("supplier_name"), // now matches alias
                        rs.getString("phone_no"),
                        rs.getString("email"),
                        rs.getString("address"),
                        rs.getString("city")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // For combo boxes or dropdowns
    public static List<String> getSupplierNames() {
        List<String> names = new ArrayList<>();
        for (Supplier s : getAllSuppliers()) {
            names.add(s.getSupplierName());
        }
        return names;
    }
}
