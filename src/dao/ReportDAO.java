package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import util.DBConnection;

public class ReportDAO {

    // 1. Get active rentals
    public List<String> getActiveRentals() throws SQLException {

        List<String> reports = new ArrayList<>();

        String query = """
                SELECT r.rental_id, c.full_name,
                       r.start_date, r.due_date, r.status
                FROM rentals r
                JOIN customers c ON r.customer_id = c.customer_id
                WHERE r.status IN ('CONFIRMED', 'ACTIVE')
                """;

        try (Connection con = DBConnection.dbconnect();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                reports.add(
                    "Rental ID: " + rs.getInt("rental_id")
                    + " | Customer: " + rs.getString("full_name")
                    + " | Start: " + rs.getDate("start_date")
                    + " | Due: " + rs.getDate("due_date")
                    + " | Status: " + rs.getString("status")
                );
            }
        }

        return reports;
    }

    // 2. Get overdue rentals
    public List<String> getOverdueRentals() throws SQLException {

        List<String> reports = new ArrayList<>();

        String query = """
                SELECT r.rental_id, c.full_name,
                       r.due_date, r.status
                FROM rentals r
                JOIN customers c ON r.customer_id = c.customer_id
                WHERE r.due_date < CURRENT_DATE
                AND r.status IN ('CONFIRMED', 'ACTIVE')
                """;

        try (Connection con = DBConnection.dbconnect();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                reports.add(
                    "Rental ID: " + rs.getInt("rental_id")
                    + " | Customer: " + rs.getString("full_name")
                    + " | Due Date: " + rs.getDate("due_date")
                    + " | Status: " + rs.getString("status")
                );
            }
        }

        return reports;
    }

    // 3. Get equipment condition report
    public List<String> getEquipmentConditionReport() throws SQLException {

        List<String> reports = new ArrayList<>();

        String query = """
                SELECT equipment_id, equipment_name,
                       total_quantity, maintenance_quantity,
                       condition_status
                FROM equipment
                WHERE is_active = 1
                """;

        try (Connection con = DBConnection.dbconnect();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                reports.add(
                    "Equipment ID: " + rs.getInt("equipment_id")
                    + " | Name: " + rs.getString("equipment_name")
                    + " | Total: " + rs.getInt("total_quantity")
                    + " | Under Maintenance: " + rs.getInt("maintenance_quantity")
                    + " | Condition: " + rs.getString("condition_status")
                );
            }
        }

        return reports;
    }
}