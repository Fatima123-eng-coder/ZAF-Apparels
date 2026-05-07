package org.example.zaf;

import javafx.beans.property.*;

public class OrderModel {

    private IntegerProperty orderId;
    private StringProperty customerName;
    private StringProperty address;
    private StringProperty phone;
    private StringProperty status;

    public OrderModel(int id, String name, String address, String phone, String status) {
        this.orderId = new SimpleIntegerProperty(id);
        this.customerName = new SimpleStringProperty(name);
        this.address = new SimpleStringProperty(address);
        this.phone = new SimpleStringProperty(phone);
        this.status = new SimpleStringProperty(status);
    }

    public int getOrderId() { return orderId.get(); }
    public String getCustomerName() { return customerName.get(); }
    public String getAddress() { return address.get(); }
    public String getPhone() { return phone.get(); }
    public String getStatus() { return status.get(); }

    public IntegerProperty orderIdProperty() { return orderId; }
    public StringProperty customerNameProperty() { return customerName; }
    public StringProperty addressProperty() { return address; }
    public StringProperty phoneProperty() { return phone; }
    public StringProperty statusProperty() { return status; }
}

