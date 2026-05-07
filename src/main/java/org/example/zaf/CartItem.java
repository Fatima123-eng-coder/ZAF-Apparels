package org.example.zaf;
public class CartItem {
    private int variantId;
    private String productName;
    private String variant;
    private double price;
    private int quantity;

    public CartItem(int variantId, String productName, String variant, double price, int quantity) {
        this.variantId = variantId;
        this.productName = productName;
        this.variant = variant;
        this.price = price;
        this.quantity = quantity;
    }

    public int getVariantId() { return variantId; }
    public String getProductName() { return productName; }
    public String getVariant() { return variant; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
}
