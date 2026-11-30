package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import model.Equipment;
import util.DBConnection;

public class EquipmentDAO {

    // Add new equipment
    public int addEquipment(Equipment equipment) throws SQLException {

        String query = "INSERT INTO equipment "
                + "(equipment_name, category, daily_rate, total_quantity, "
                + "maintenance_quantity, condition_status, is_active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.dbconnect();
                PreparedStatement ps = con.prepareStatement(
                        query, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, equipment.getEquipmentName());
            ps.setString(2, equipment.getCategory());
            ps.setDouble(3, equipment.getDailyRate());
            ps.setInt(4, equipment.getTotalQuantity());
            ps.setInt(5, equipment.getMaintenanceQuantity());
            ps.setString(6, equipment.getConditionStatus());
            ps.setBoolean(7, equipment.isActive());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return -1;
    }

    // Get all equipment
    public List<Equipment> getAllEquipment() throws SQLException {

        List<Equipment> equipmentList = new ArrayList<>();

        String query = "SELECT * FROM equipment";

        try (Connection con = DBConnection.dbconnect();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {

                Equipment equipment = new Equipment(
                        rs.getInt("equipment_id"),
                        rs.getString("equipment_name"),
                        rs.getString("category"),
                        rs.getDouble("daily_rate"),
                        rs.getInt("total_quantity"),
                        rs.getInt("maintenance_quantity"),
                        rs.getString("condition_status"),
                        rs.getBoolean("is_active")
                );

                equipmentList.add(equipment);
            }
        }

        return equipmentList;
    }

    // Search equipment by ID
    public Equipment getEquipmentById(int equipmentId) throws SQLException {

        String query = "SELECT * FROM equipment WHERE equipment_id = ?";

        try (Connection con = DBConnection.dbconnect();
                PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, equipmentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Equipment(
                            rs.getInt("equipment_id"),
                            rs.getString("equipment_name"),
                            rs.getString("category"),
                            rs.getDouble("daily_rate"),
                            rs.getInt("total_quantity"),
                            rs.getInt("maintenance_quantity"),
                            rs.getString("condition_status"),
                            rs.getBoolean("is_active")
                    );
                }
            }
        }

        return null;
    }

    // Update equipment
    public boolean updateEquipment(Equipment equipment) throws SQLException {

        String query = "UPDATE equipment SET equipment_name=?, category=?, "
                + "daily_rate=?, total_quantity=?, maintenance_quantity=?, "
                + "condition_status=?, is_active=? WHERE equipment_id=?";

        try (Connection con = DBConnection.dbconnect();
                PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, equipment.getEquipmentName());
            ps.setString(2, equipment.getCategory());
            ps.setDouble(3, equipment.getDailyRate());
            ps.setInt(4, equipment.getTotalQuantity());
            ps.setInt(5, equipment.getMaintenanceQuantity());
            ps.setString(6, equipment.getConditionStatus());
            ps.setBoolean(7, equipment.isActive());
            ps.setInt(8, equipment.getEquipmentId());

            return ps.executeUpdate() > 0;
        }
    }

    // Delete equipment
    public boolean deleteEquipment(int equipmentId) throws SQLException {

        String query = "DELETE FROM equipment WHERE equipment_id=?";

        try (Connection con = DBConnection.dbconnect();
                PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, equipmentId);

            return ps.executeUpdate() > 0;
        }
    }
}