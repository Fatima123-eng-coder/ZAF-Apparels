package org.example.zaf;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    public static List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        // alias 'name' as 'category_name'
        String query = "SELECT category_id, name AS category_name, description FROM Category";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(new Category(
                        rs.getInt("category_id"),
                        rs.getString("category_name"), // now matches alias
                        rs.getString("description")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // For combo boxes or dropdowns
    public static List<String> getCategoryNames() {
        List<String> names = new ArrayList<>();
        for (Category c : getAllCategories()) {
            names.add(c.getCategoryName());
        }
        return names;
    }
}
