package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import util.DBConnection;
import exception.InvalidRentalDateException;
import exception.InsufficientEquipmentException;

public class RentalDAO {

    // 1. Create a new rental booking
    public int createRental(int customerId, LocalDate startDate,
            LocalDate dueDate, Map<Integer, Integer> items)
            throws SQLException {

        if (startDate == null || dueDate == null
                || dueDate.isBefore(startDate)) {
            throw new InvalidRentalDateException(
                    "Invalid rental dates.");
        }

        if (items == null || items.isEmpty()) {
            throw new SQLException("No equipment selected.");
        }

        String equipmentQuery =
                "SELECT * FROM equipment WHERE equipment_id = ? AND is_active = 1 FOR UPDATE";

        String availabilityQuery = """
                SELECT COALESCE(SUM(ri.quantity), 0) AS booked_quantity
                FROM rental_items ri
                JOIN rentals r ON ri.rental_id = r.rental_id
                WHERE ri.equipment_id = ?
                AND r.status IN ('CONFIRMED', 'ACTIVE')
                AND r.start_date <= ?
                AND r.due_date >= ?
                """;

        String rentalQuery = """
                INSERT INTO rentals
                (customer_id, booking_date, start_date, due_date,
                 status, base_amount, late_fee_total, total_amount)
                VALUES (?, CURRENT_DATE, ?, ?, 'CONFIRMED', ?, 0, ?)
                """;

        String itemQuery = """
                INSERT INTO rental_items
                (rental_id, equipment_id, quantity, daily_rate_at_booking)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.dbconnect()) {

            con.setAutoCommit(false);

            try {

                // Check customer
                String customerQuery =
                        "SELECT customer_id FROM customers WHERE customer_id = ?";

                try (PreparedStatement ps =
                        con.prepareStatement(customerQuery)) {

                    ps.setInt(1, customerId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Customer not found.");
                        }
                    }
                }

                long days = ChronoUnit.DAYS.between(
                        startDate, dueDate) + 1;

                BigDecimal baseAmount = BigDecimal.ZERO;

                // Calculate total rental amount
                for (Map.Entry<Integer, Integer> item : items.entrySet()) {

                    int equipmentId = item.getKey();
                    int requestedQuantity = item.getValue();

                    if (equipmentId <= 0 || requestedQuantity <= 0) {
                        throw new SQLException("Invalid equipment ID or quantity.");
                    }

                    BigDecimal dailyRate;

                    int totalQuantity;
                    int maintenanceQuantity;

                    // Lock equipment row
                    try (PreparedStatement ps =
                            con.prepareStatement(equipmentQuery)) {

                        ps.setInt(1, equipmentId);

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                        "Equipment not found or inactive. ID: "
                                        + equipmentId);
                            }

                            dailyRate = rs.getBigDecimal("daily_rate");
                            totalQuantity = rs.getInt("total_quantity");
                            maintenanceQuantity =
                                    rs.getInt("maintenance_quantity");
                        }
                    }

                    // Check already booked quantity
                    int bookedQuantity = 0;

                    try (PreparedStatement ps =
                            con.prepareStatement(availabilityQuery)) {

                        ps.setInt(1, equipmentId);
                        ps.setDate(2, java.sql.Date.valueOf(dueDate));
                        ps.setDate(3, java.sql.Date.valueOf(startDate));

                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                bookedQuantity =
                                        rs.getInt("booked_quantity");
                            }
                        }
                    }

                    int availableQuantity =
                            totalQuantity - maintenanceQuantity
                            - bookedQuantity;

                    if (requestedQuantity > availableQuantity) {
                        throw new InsufficientEquipmentException(
                                "Only " + availableQuantity
                                + " units available for equipment ID "
                                + equipmentId);
                    }

                    BigDecimal itemAmount = dailyRate
                            .multiply(BigDecimal.valueOf(requestedQuantity))
                            .multiply(BigDecimal.valueOf(days));

                    baseAmount = baseAmount.add(itemAmount);
                }

                // Insert rental record
                int rentalId;

                try (PreparedStatement ps = con.prepareStatement(
                        rentalQuery, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, customerId);
                    ps.setDate(2, java.sql.Date.valueOf(startDate));
                    ps.setDate(3, java.sql.Date.valueOf(dueDate));
                    ps.setBigDecimal(4, baseAmount);
                    ps.setBigDecimal(5, baseAmount);

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (rs.next()) {
                            rentalId = rs.getInt(1);
                        } else {
                            throw new SQLException(
                                    "Failed to create rental.");
                        }
                    }
                }

                // Insert rental items
                try (PreparedStatement ps =
                        con.prepareStatement(itemQuery)) {

                    for (Map.Entry<Integer, Integer> item : items.entrySet()) {

                        int equipmentId = item.getKey();
                        int quantity = item.getValue();

                        BigDecimal dailyRate;

                        try (PreparedStatement ratePS =
                                con.prepareStatement(
                                        "SELECT daily_rate FROM equipment WHERE equipment_id = ?")) {

                            ratePS.setInt(1, equipmentId);

                            try (ResultSet rs = ratePS.executeQuery()) {
                                rs.next();
                                dailyRate = rs.getBigDecimal("daily_rate");
                            }
                        }

                        ps.setInt(1, rentalId);
                        ps.setInt(2, equipmentId);
                        ps.setInt(3, quantity);
                        ps.setBigDecimal(4, dailyRate);

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                con.commit();

                return rentalId;

            } catch (Exception e) {

                con.rollback();

                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }

                throw new SQLException(
                        "Rental booking failed: " + e.getMessage(), e);

            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // 2. Display all rental bookings
    public List<String> getAllRentals() throws SQLException {

        List<String> rentals = new ArrayList<>();

        String query = """
                SELECT r.rental_id, c.full_name,
                       r.start_date, r.due_date,
                       r.status, r.total_amount
                FROM rentals r
                JOIN customers c ON r.customer_id = c.customer_id
                ORDER BY r.rental_id DESC
                """;

        try (Connection con = DBConnection.dbconnect();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                rentals.add(
                    "Rental ID: " + rs.getInt("rental_id")
                    + " | Customer: " + rs.getString("full_name")
                    + " | Start: " + rs.getDate("start_date")
                    + " | Due: " + rs.getDate("due_date")
                    + " | Status: " + rs.getString("status")
                    + " | Amount: ₹" + rs.getBigDecimal("total_amount")
                );
            }
        }

        return rentals;
    }
}