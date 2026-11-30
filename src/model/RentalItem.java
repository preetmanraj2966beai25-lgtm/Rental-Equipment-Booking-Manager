package model;

import java.math.BigDecimal;

public class RentalItem {

    private int rentalItemId;
    private int rentalId;
    private int equipmentId;
    private int quantity;
    private BigDecimal dailyRateAtBooking;

    // Constructor
    public RentalItem(int rentalItemId, int rentalId,
            int equipmentId, int quantity,
            BigDecimal dailyRateAtBooking) {

        this.rentalItemId = rentalItemId;
        this.rentalId = rentalId;
        this.equipmentId = equipmentId;
        this.quantity = quantity;
        this.dailyRateAtBooking = dailyRateAtBooking;
    }

    public int getRentalItemId() {
        return rentalItemId;
    }

    public void setRentalItemId(int rentalItemId) {
        this.rentalItemId = rentalItemId;
    }

    public int getRentalId() {
        return rentalId;
    }

    public void setRentalId(int rentalId) {
        this.rentalId = rentalId;
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(int equipmentId) {
        this.equipmentId = equipmentId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getDailyRateAtBooking() {
        return dailyRateAtBooking;
    }

    public void setDailyRateAtBooking(BigDecimal dailyRateAtBooking) {
        this.dailyRateAtBooking = dailyRateAtBooking;
    }
}