package service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import dao.PaymentDAO;

public class PaymentService {

    private PaymentDAO paymentDAO = new PaymentDAO();

    public int makePayment(int rentalId, BigDecimal amount,
            String paymentMethod) throws SQLException {

        if (rentalId <= 0) {
            throw new IllegalArgumentException("Invalid rental ID.");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }

        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method is required.");
        }

        return paymentDAO.addPayment(rentalId, amount, paymentMethod);
    }

    public List<String> getAllPayments() throws SQLException {
        return paymentDAO.getAllPayments();
    }

    public List<String> getPaymentsByRental(int rentalId) throws SQLException {
        return paymentDAO.getPaymentsByRental(rentalId);
    }

    public BigDecimal getTotalRevenue() throws SQLException {
        return paymentDAO.getTotalRevenue();
    }
}