package org.example.zaf.model;

import java.time.LocalDateTime;

public class Returns {

    private int returnId;
    private String reason;
    private String status;
    private double refundAmount;
    private LocalDateTime returnDate;
    private LocalDateTime processedDate;
    private int orderId;
    private int orderItemId;

    // Constructors
    public Returns() {}

    public Returns(String reason, int orderId, int orderItemId) {
        this.reason = reason;
        this.orderId = orderId;
        this.orderItemId = orderItemId;
    }

    // Getters & Setters
    public int getReturnId() { return returnId; }
    public void setReturnId(int returnId) { this.returnId = returnId; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getRefundAmount() { return refundAmount; }
    public void setRefundAmount(double refundAmount) { this.refundAmount = refundAmount; }

    public LocalDateTime getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDateTime returnDate) { this.returnDate = returnDate; }

    public LocalDateTime getProcessedDate() { return processedDate; }
    public void setProcessedDate(LocalDateTime processedDate) { this.processedDate = processedDate; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getOrderItemId() { return orderItemId; }
    public void setOrderItemId(int orderItemId) { this.orderItemId = orderItemId; }
}
