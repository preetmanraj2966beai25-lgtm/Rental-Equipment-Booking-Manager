package service;

import java.sql.SQLException;
import java.util.List;

import dao.EquipmentDAO;
import model.Equipment;

public class EquipmentService {

    private EquipmentDAO equipmentDAO = new EquipmentDAO();

    public int addEquipment(String name, String category,
            double dailyRate, int totalQuantity,
            int maintenanceQuantity, String conditionStatus)
            throws SQLException {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Equipment name is required.");
        }

        if (dailyRate <= 0) {
            throw new IllegalArgumentException("Daily rate must be greater than zero.");
        }

        if (totalQuantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        if (maintenanceQuantity < 0 || maintenanceQuantity > totalQuantity) {
            throw new IllegalArgumentException("Invalid maintenance quantity.");
        }

        Equipment equipment = new Equipment(
                0, name, category, dailyRate, totalQuantity,
                maintenanceQuantity, conditionStatus, true
        );

        return equipmentDAO.addEquipment(equipment);
    }

    public List<Equipment> getAllEquipment() throws SQLException {
        return equipmentDAO.getAllEquipment();
    }

    public Equipment searchEquipment(int equipmentId) throws SQLException {
        return equipmentDAO.getEquipmentById(equipmentId);
    }

    public boolean updateEquipment(Equipment equipment) throws SQLException {
        return equipmentDAO.updateEquipment(equipment);
    }

    public boolean deleteEquipment(int equipmentId) throws SQLException {
        return equipmentDAO.deleteEquipment(equipmentId);
    }
}