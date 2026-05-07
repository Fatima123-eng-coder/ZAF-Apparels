package org.example.zaf;

import java.sql.*;

public class AddressDAO {

    public String getAddressTextById(int addressId) {
        if (addressId <= 0) return "";
        String sql = "SELECT street, city, postal_code, province FROM Addresses WHERE address_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, addressId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String street = rs.getString("street");
                String city = rs.getString("city");
                String postal = rs.getString("postal_code");
                String province = rs.getString("province");
                StringBuilder sb = new StringBuilder();
                if (street != null && !street.isBlank()) sb.append(street);
                if (city != null && !city.isBlank()) sb.append(", ").append(city);
                if (province != null && !province.isBlank()) sb.append(", ").append(province);
                if (postal != null && !postal.isBlank()) sb.append(" - ").append(postal);
                return sb.toString();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }
}
