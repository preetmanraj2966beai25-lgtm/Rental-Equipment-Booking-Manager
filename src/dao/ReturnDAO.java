package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import java.math.BigDecimal;
import java.util.Map;

import util.DBConnection;

public class ReturnDAO {

    private static final BigDecimal LATE_FEE_PER_ITEM_PER_DAY =
            new BigDecimal("50.00");

    // Record equipment return
    public void recordReturn(int rentalId, String receivedBy,
            String notes, Map<Integer, Integer> returnedItems,
            String condition) throws SQLException {

        if (returnedItems == null || returnedItems.isEmpty()) {
            throw new SQLException("No returned equipment provided.");
        }

        try (Connection con = DBConnection.dbconnect()) {

            con.setAutoCommit(false);

            try {

                // Check rental
                String rentalQuery =
                        "SELECT due_date, status FROM rentals "
                        + "WHERE rental_id=? FOR UPDATE";

                LocalDate dueDate;

                try (PreparedStatement ps =
                        con.prepareStatement(rentalQuery)) {

                    ps.setInt(1, rentalId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Rental not found.");
                        }

                        if ("COMPLETED".equals(rs.getString("status"))) {
                            throw new SQLException("Rental already completed.");
                        }

                        dueDate = rs.getDate("due_date").toLocalDate();
                    }
                }

                // Create return record
                String returnQuery =
                        "INSERT INTO return_records "
                        + "(rental_id, return_date, received_by, notes) "
                        + "VALUES (?, CURRENT_DATE, ?, ?)";

                int returnId;

                try (PreparedStatement ps = con.prepareStatement(
                        returnQuery, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, rentalId);
                    ps.setString(2, receivedBy);
                    ps.setString(3, notes);

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {
                            throw new SQLException("Return creation failed.");
                        }

                        returnId = rs.getInt(1);
                    }
                }

                // Insert returned equipment
                String itemQuery =
                        "INSERT INTO return_items "
                        + "(return_id, rental_item_id, quantity_returned, "
                        + "condition_on_return) VALUES (?, ?, ?, ?)";

                try (PreparedStatement ps = con.prepareStatement(itemQuery)) {

                    for (Map.Entry<Integer, Integer> entry :
                            returnedItems.entrySet()) {

                        int rentalItemId = entry.getKey();
                        int quantity = entry.getValue();

                        if (quantity <= 0) {
                            throw new SQLException("Invalid return quantity.");
                        }

                        // Check remaining quantity
                        String checkQuery =
                                "SELECT ri.quantity, "
                                + "COALESCE(SUM(ret.quantity_returned),0) "
                                + "AS returned "
                                + "FROM rental_items ri "
                                + "LEFT JOIN return_items ret "
                                + "ON ri.rental_item_id=ret.rental_item_id "
                                + "WHERE ri.rental_item_id=? "
                                + "AND ri.rental_id=? "
                                + "GROUP BY ri.rental_item_id, ri.quantity";

                        try (PreparedStatement check =
                                con.prepareStatement(checkQuery)) {

                            check.setInt(1, rentalItemId);
                            check.setInt(2, rentalId);

                            try (ResultSet rs = check.executeQuery()) {

                                if (!rs.next()) {
                                    throw new SQLException(
                                            "Rental item not found.");
                                }

                                int total = rs.getInt("quantity");
                                int alreadyReturned = rs.getInt("returned");

                                if (quantity > total - alreadyReturned) {
                                    throw new SQLException(
                                            "Return quantity exceeds remaining quantity.");
                                }
                            }
                        }

                        ps.setInt(1, returnId);
                        ps.setInt(2, rentalItemId);
                        ps.setInt(3, quantity);
                        ps.setString(4, condition);

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                // Check whether all equipment has been returned
                String remainingQuery =
                        "SELECT COUNT(*) FROM rental_items ri "
                        + "WHERE ri.rental_id=? "
                        + "AND ri.quantity > "
                        + "(SELECT COALESCE(SUM(ret.quantity_returned),0) "
                        + "FROM return_items ret "
                        + "WHERE ret.rental_item_id=ri.rental_item_id)";

                boolean completed;

                try (PreparedStatement ps =
                        con.prepareStatement(remainingQuery)) {

                    ps.setInt(1, rentalId);

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        completed = rs.getInt(1) == 0;
                    }
                }

                // Calculate late fee after complete return
                if (completed) {

                    LocalDate returnDate = LocalDate.now();

                    long lateDays = Math.max(0,
                            ChronoUnit.DAYS.between(dueDate, returnDate));

                    String quantityQuery =
                            "SELECT COALESCE(SUM(quantity),0) "
                            + "FROM rental_items WHERE rental_id=?";

                    int totalQuantity = 0;

                    try (PreparedStatement ps =
                            con.prepareStatement(quantityQuery)) {

                        ps.setInt(1, rentalId);

                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();
                            totalQuantity = rs.getInt(1);
                        }
                    }

                    BigDecimal lateFee = LATE_FEE_PER_ITEM_PER_DAY
                            .multiply(BigDecimal.valueOf(lateDays))
                            .multiply(BigDecimal.valueOf(totalQuantity));

                    String updateQuery =
                            "UPDATE rentals SET status='COMPLETED', "
                            + "late_fee_total=?, "
                            + "total_amount=base_amount+? "
                            + "WHERE rental_id=?";

                    try (PreparedStatement ps =
                            con.prepareStatement(updateQuery)) {

                        ps.setBigDecimal(1, lateFee);
                        ps.setBigDecimal(2, lateFee);
                        ps.setInt(3, rentalId);

                        ps.executeUpdate();
                    }
                }

                con.commit();

                System.out.println("Return recorded successfully!");

                if (completed) {
                    System.out.println("Rental completed.");
                } else {
                    System.out.println("Some equipment is still pending.");
                }

            } catch (Exception e) {

                con.rollback();

                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }

                throw new SQLException(e);

            } finally {

                con.setAutoCommit(true);
            }
        }
    }
}