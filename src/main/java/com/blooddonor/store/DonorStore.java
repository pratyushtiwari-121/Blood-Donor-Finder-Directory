package com.blooddonor.store;

import com.blooddonor.model.Donor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores and searches blood donors in the MySQL database using JDBC.
 * Records stay saved permanently, even after the server restarts.
 */
public class DonorStore {

    public static boolean contactExists(String contact) {
        String sql = "SELECT id FROM donors WHERE contact = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, contact.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean addDonor(Donor donor) {
        if (donor == null || contactExists(donor.getContact())) {
            return false;
        }
        String sql = "INSERT INTO donors (name, blood_group, city, contact, age, available) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, donor.getName());
            ps.setString(2, donor.getBloodGroup());
            ps.setString(3, donor.getCity());
            ps.setString(4, donor.getContact());
            ps.setInt(5, donor.getAge());
            ps.setBoolean(6, donor.isAvailable());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<Donor> searchDonors(String bloodGroup, String city) {
        List<Donor> results = new ArrayList<>();
        if (bloodGroup == null || bloodGroup.trim().isEmpty()) {
            return results;
        }
        boolean filterByCity = city != null && !city.trim().isEmpty();
        String sql = filterByCity
                ? "SELECT * FROM donors WHERE blood_group = ? AND LOWER(city) = LOWER(?) ORDER BY name"
                : "SELECT * FROM donors WHERE blood_group = ? ORDER BY name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, bloodGroup.trim());
            if (filterByCity) {
                ps.setString(2, city.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapDonor(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }

    public static List<Donor> searchDonorsByName(String name) {
        List<Donor> results = new ArrayList<>();
        if (name == null || name.trim().isEmpty()) {
            return results;
        }
        String sql = "SELECT * FROM donors WHERE LOWER(name) LIKE LOWER(?) ORDER BY name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + name.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapDonor(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }

    public static List<Donor> getAllDonors() {
        List<Donor> results = new ArrayList<>();
        String sql = "SELECT * FROM donors ORDER BY name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(mapDonor(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }

    public static int getTotalDonors() {
        return getAllDonors().size();
    }

    public static java.util.Map<String, Integer> getCountByBloodGroup() {
        java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
        String[] groups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        for (String g : groups) counts.put(g, 0);
        String sql = "SELECT blood_group, COUNT(*) AS total FROM donors GROUP BY blood_group";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(rs.getString("blood_group"), rs.getInt("total"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return counts;
    }

    private static Donor mapDonor(ResultSet rs) throws SQLException {
        return new Donor(
                rs.getString("name"),
                rs.getString("blood_group"),
                rs.getString("city"),
                rs.getString("contact"),
                rs.getInt("age"),
                rs.getBoolean("available"));
    }
}
