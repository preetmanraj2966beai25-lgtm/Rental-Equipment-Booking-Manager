package exception;

import java.sql.SQLException;

public class InsufficientEquipmentException extends SQLException {

    private static final long serialVersionUID = 1L;

    public InsufficientEquipmentException(String message) {
        super(message);
    }
}