package model;

public class Equipment {

    private int equipmentId;
    private String equipmentName;
    private String category;
    private double dailyRate;
    private int totalQuantity;
    private int maintenanceQuantity;
    private String conditionStatus;
    private boolean active;

    public Equipment(int equipmentId, String equipmentName,
            String category, double dailyRate, int totalQuantity,
            int maintenanceQuantity, String conditionStatus,
            boolean active) {

        this.equipmentId = equipmentId;
        this.equipmentName = equipmentName;
        this.category = category;
        this.dailyRate = dailyRate;
        this.totalQuantity = totalQuantity;
        this.maintenanceQuantity = maintenanceQuantity;
        this.conditionStatus = conditionStatus;
        this.active = active;
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(int equipmentId) {
        this.equipmentId = equipmentId;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public void setEquipmentName(String equipmentName) {
        this.equipmentName = equipmentName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(double dailyRate) {
        this.dailyRate = dailyRate;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(int totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public int getMaintenanceQuantity() {
        return maintenanceQuantity;
    }

    public void setMaintenanceQuantity(int maintenanceQuantity) {
        this.maintenanceQuantity = maintenanceQuantity;
    }

    public String getConditionStatus() {
        return conditionStatus;
    }

    public void setConditionStatus(String conditionStatus) {
        this.conditionStatus = conditionStatus;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}