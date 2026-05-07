package org.example.zaf;

public class Supplier {
    private int supplierId;
    private String supplierName; // match DAO alias

    private String phoneNo;
    private String email;
    private String address;
    private String city;

    // constructor
    public Supplier(int supplierId, String supplierName, String phoneNo, String email, String address, String city) {
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.phoneNo = phoneNo;
        this.email = email;
        this.address = address;
        this.city = city;
    }

    public int getSupplierId() { return supplierId; }
    public String getSupplierName() { return supplierName; } // important
    public String getPhoneNo() { return phoneNo; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public String getCity() { return city; }

    public String toString() {
        return supplierName;  // Display name in ComboBox
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Supplier)) return false;
        Supplier s = (Supplier) o;
        return this.supplierId == s.supplierId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(supplierId);
    }

}
