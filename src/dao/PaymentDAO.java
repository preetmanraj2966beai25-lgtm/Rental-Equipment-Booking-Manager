package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import util.DBConnection;

public class PaymentDAO {

    // Record a new payment
    public int addPayment(int rentalId, BigDecimal amount,
            String paymentMethod) throws SQLException {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid payment amount.");
        }

        String query = "INSERT INTO payments "
                + "(rental_id, amount, payment_date, payment_method, payment_status) "
                + "VALUES (?, ?, CURRENT_DATE, ?, 'COMPLETED')";

        try (Connection con = DBConnection.dbconnect();
                PreparedStatement ps = con.prepareStatement(
                        query, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, rentalId);
            ps.setBigDecimal(2, amount);
            ps.setString(3, paymentMethod);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return -1;
    }

    // Display all payments
    public List<String> getAllPayments() throws SQLException {

        List<String> payments = new ArrayList<>();

        String query = "SELECT * FROM payments";

        try (Connection con = DBConnection.dbconnect();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {

                String payment = "Payment ID: " + rs.getInt("payment_id")
                        + " | Rental ID: " + rs.getInt("rental_id")
                        + " | Amount: " + rs.getBigDecimal("amount")
                        + " | Date: " + rs.getDate("payment_date")
                        + " | Method: " + rs.getString("payment_method")
                        + " | Status: " + rs.getString("payment_status");

                payments.add(payment);
            }
        }

        return payments;
    }

    // Get payments for a particular rental
    public List<String> getPaymentsByRental(int rentalId)
            throws SQLException {

        List<String> payments = new ArrayList<>();

        String query = "SELECT * FROM payments WHERE rental_id=?";

        try (Connection con = DBConnection.dbconnect();
                PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, rentalId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String payment = "Payment ID: " + rs.getInt("payment_id")
                            + " | Amount: " + rs.getBigDecimal("amount")
                            + " | Date: " + rs.getDate("payment_date")
                            + " | Method: " + rs.getString("payment_method")
                            + " | Status: " + rs.getString("payment_status");

                    payments.add(payment);
                }
            }
        }

        return payments;
    }

    // Calculate total payments received
    public BigDecimal getTotalRevenue() throws SQLException {

        String query = "SELECT COALESCE(SUM(amount), 0) "
                + "FROM payments WHERE payment_status='COMPLETED'";

        try (Connection con = DBConnection.dbconnect();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(query)) {

            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        }

        return BigDecimal.ZERO;
    }
}