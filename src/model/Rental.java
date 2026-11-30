package model;

import java.time.LocalDate;
import java.math.BigDecimal;

public class Rental {

    private int rentalId;
    private int customerId;

    private LocalDate bookingDate;
    private LocalDate startDate;
    private LocalDate dueDate;

    private String status;

    private BigDecimal baseAmount;
    private BigDecimal lateFeeTotal;
    private BigDecimal totalAmount;

    public Rental(int rentalId, int customerId,
            LocalDate bookingDate, LocalDate startDate,
            LocalDate dueDate, String status,
            BigDecimal baseAmount, BigDecimal lateFeeTotal,
            BigDecimal totalAmount) {
    	super();
        this.rentalId = rentalId;
        this.customerId = customerId;
        this.bookingDate = bookingDate;
        this.startDate = startDate;
        this.dueDate = dueDate;
        this.status = status;
        this.baseAmount = baseAmount;
        this.lateFeeTotal = lateFeeTotal;
        this.totalAmount = totalAmount;
    }

    public int getRentalId() {
        return rentalId;
    }

    public void setRentalId(int rentalId) {
        this.rentalId = rentalId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getBaseAmount() {
        return baseAmount;
    }

    public void setBaseAmount(BigDecimal baseAmount) {
        this.baseAmount = baseAmount;
    }

    public BigDecimal getLateFeeTotal() {
        return lateFeeTotal;
    }

    public void setLateFeeTotal(BigDecimal lateFeeTotal) {
        this.lateFeeTotal = lateFeeTotal;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}