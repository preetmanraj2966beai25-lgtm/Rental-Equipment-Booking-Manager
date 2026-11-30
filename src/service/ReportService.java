package service;

import java.sql.SQLException;
import java.util.List;

import dao.ReportDAO;

public class ReportService {

    private ReportDAO reportDAO = new ReportDAO();

    public List<String> getActiveRentals() throws SQLException {
        return reportDAO.getActiveRentals();
    }

    public List<String> getOverdueRentals() throws SQLException {
        return reportDAO.getOverdueRentals();
    }

    public List<String> getEquipmentConditionReport() throws SQLException {
        return reportDAO.getEquipmentConditionReport();
    }
}