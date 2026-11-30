package exception;

import java.sql.SQLException;

public class InvalidRentalDateException extends SQLException {

    private static final long serialVersionUID = 1L;

    public InvalidRentalDateException(String message) {
        super(message);
    }
}