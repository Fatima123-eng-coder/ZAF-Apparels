package org.example.zaf;

public class Discount {

    private int id;
    private int productId;
    private double discountPercentage;
    private double discountedPrice;

    public Discount(int productId, double discountPercentage, double discountedPrice) {
        this.productId = productId;
        this.discountPercentage = discountPercentage;
        this.discountedPrice = discountedPrice;
    }

    public Discount(int id, int productId, double discountPercentage, double discountedPrice) {
        this.id = id;
        this.productId = productId;
        this.discountPercentage = discountPercentage;
        this.discountedPrice = discountedPrice;
    }

    public int getId() { return id; }
    public int getProductId() { return productId; }
    public double getDiscountPercentage() { return discountPercentage; }
    public double getDiscountedPrice() { return discountedPrice; }
}
