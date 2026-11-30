package service;

import java.sql.SQLException;
import java.util.Map;

import dao.ReturnDAO;

public class ReturnService {

    private ReturnDAO returnDAO = new ReturnDAO();

    public void recordReturn(int rentalId, String receivedBy,
            String notes, Map<Integer, Integer> returnedItems,
            String condition) throws SQLException {

        if (rentalId <= 0) {
            throw new IllegalArgumentException("Invalid rental ID.");
        }

        if (receivedBy == null || receivedBy.trim().isEmpty()) {
            throw new IllegalArgumentException("Received by is required.");
        }

        if (returnedItems == null || returnedItems.isEmpty()) {
            throw new IllegalArgumentException("No returned items selected.");
        }

        if (condition == null || condition.trim().isEmpty()) {
            throw new IllegalArgumentException("Equipment condition is required.");
        }

        for (Map.Entry<Integer, Integer> item : returnedItems.entrySet()) {
            if (item.getKey() <= 0 || item.getValue() <= 0) {
                throw new IllegalArgumentException("Invalid item ID or quantity.");
            }
        }

        returnDAO.recordReturn(
                rentalId, receivedBy, notes, returnedItems, condition
        );
    }
}