// File: src/com/example/zaf_apparels/WishlistItem.java
package org.example.zaf;

public class WishlistItem {
    private final int wishlistId;
    private final int variantId;
    private final int productId;
    private final String productName;
    private final String color;
    private final String size;
    private final double price;

    public WishlistItem(int wishlistId, int variantId, int productId, String productName, String color, String size, double price) {
        this.wishlistId = wishlistId;
        this.variantId = variantId;
        this.productId = productId;
        this.productName = productName;
        this.color = color;
        this.size = size;
        this.price = price;
    }

    public int getWishlistId() { return wishlistId; }
    public int getVariantId() { return variantId; }
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getColor() { return color; }
    public String getSize() { return size; }
    public double getPrice() { return price; }
}

