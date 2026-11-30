package service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;
import java.util.List;

import dao.RentalDAO;

public class RentalService {

    private RentalDAO rentalDAO = new RentalDAO();

    // Create a rental booking
    public int createBooking(int customerId, LocalDate startDate,
            LocalDate dueDate, Map<Integer, Integer> items)
            throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException("Invalid customer ID.");
        }

        if (startDate == null || dueDate == null) {
            throw new IllegalArgumentException("Booking dates are required.");
        }

        if (dueDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Due date cannot be before start date.");
        }

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Select at least one equipment item.");
        }

        for (Map.Entry<Integer, Integer> item : items.entrySet()) {
            if (item.getKey() <= 0 || item.getValue() <= 0) {
                throw new IllegalArgumentException("Invalid equipment ID or quantity.");
            }
        }

        return rentalDAO.createRental(
                customerId, startDate, dueDate, items
        );
    }

    // Display all rental bookings
    public List<String> getAllRentals() throws SQLException {
        return rentalDAO.getAllRentals();
    }

}