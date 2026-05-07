package org.example.zaf.model;

import java.time.LocalDateTime;

public class ReturnRow {

    private int returnId;
    private int orderId;
    private int orderItemId;

    private String productName;
    private String color;
    private String size;
    private int quantity;

    private String reason;
    private String status;
    private LocalDateTime returnDate;
    private String returnStatus; // e.g., "Pending", "Approved", "Rejected"
    public String getReturnStatus() { return returnStatus; }
    public void setReturnStatus(String returnStatus) { this.returnStatus = returnStatus; }


    // ✅ Empty constructor (required for TableView + DAO)
    public ReturnRow() {}

    // ✅ Optional full constructor
    public ReturnRow(int returnId, int orderId, int orderItemId,
                     String productName, String color, String size,
                     int quantity, String reason, String status,
                     LocalDateTime returnDate) {

        this.returnId = returnId;
        this.orderId = orderId;
        this.orderItemId = orderItemId;
        this.productName = productName;
        this.color = color;
        this.size = size;
        this.quantity = quantity;
        this.reason = reason;
        this.status = status;
        this.returnDate = returnDate;
    }

    public int getReturnId() { return returnId; }
    public void setReturnId(int returnId) { this.returnId = returnId; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getOrderItemId() { return orderItemId; }
    public void setOrderItemId(int orderItemId) { this.orderItemId = orderItemId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDateTime returnDate) { this.returnDate = returnDate; }
}
