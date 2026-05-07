package org.example.zaf;

import java.time.LocalDateTime;

public class Order {
    private int orderId;
    private int userId;
    private String userName;         // from Users.name
    private int addressId;
    private String orderStatus;
    private String paymentStatus;
    private String paymentMethod;
    private double shippingFee;
    private double totalAmount;
    private double finalAmount;
    private LocalDateTime orderDate;

    public Order() {}

    public Order(int orderId, int userId, String userName, int addressId,
                 String orderStatus, String paymentStatus, String paymentMethod,
                 double shippingFee, double totalAmount, double finalAmount, LocalDateTime orderDate) {
        this.orderId = orderId;
        this.userId = userId;
        this.userName = userName;
        this.addressId = addressId;
        this.orderStatus = orderStatus;
        this.paymentStatus = paymentStatus;
        this.paymentMethod = paymentMethod;
        this.shippingFee = shippingFee;
        this.totalAmount = totalAmount;
        this.finalAmount = finalAmount;
        this.orderDate = orderDate;
    }

    // getters & setters (generate them in your IDE)
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public int getAddressId() { return addressId; }
    public void setAddressId(int addressId) { this.addressId = addressId; }
    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public double getShippingFee() { return shippingFee; }
    public void setShippingFee(double shippingFee) { this.shippingFee = shippingFee; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public double getFinalAmount() { return finalAmount; }
    public void setFinalAmount(double finalAmount) { this.finalAmount = finalAmount; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
}
