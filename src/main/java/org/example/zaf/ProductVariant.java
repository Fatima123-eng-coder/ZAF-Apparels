package org.example.zaf;

public class ProductVariant {

    private int variantId;
    private int productId;
    private String size;
    private String color;
    private double price;
    private double discountPrice;
    private int quantityInStock;
    private String imagePath;

    // ✅ FULL constructor (used when loading from DB)
    public ProductVariant(
            int variantId,
            int productId,
            String size,
            String color,
            double price,
            double discountPrice,
            int quantityInStock,
            String imagePath
    ) {
        this.variantId = variantId;
        this.productId = productId;
        this.size = size;
        this.color = color;
        this.price = price;
        this.discountPrice = discountPrice;
        this.quantityInStock = quantityInStock;
        this.imagePath = imagePath;
    }

    // ✅ Constructor WITHOUT image (optional)
    public ProductVariant(
            int variantId,
            int productId,
            String size,
            String color,
            double price,
            double discountPrice,
            int quantityInStock
    ) {
        this.variantId = variantId;
        this.productId = productId;
        this.size = size;
        this.color = color;
        this.price = price;
        this.discountPrice = discountPrice;
        this.quantityInStock = quantityInStock;
        this.imagePath = null;
    }

    // ✅ Empty constructor (needed for setters approach)
    public ProductVariant() {
    }

    // ===== GETTERS =====
    public int getVariantId() { return variantId; }
    public int getProductId() { return productId; }
    public String getSize() { return size; }
    public String getColor() { return color; }
    public double getPrice() { return price; }
    public double getDiscountPrice() { return discountPrice; }
    public int getQuantityInStock() { return quantityInStock; }
    public String getImagePath() { return imagePath; }

    // ===== SETTERS =====
    public void setVariantId(int variantId) { this.variantId = variantId; }
    public void setProductId(int productId) { this.productId = productId; }
    public void setSize(String size) { this.size = size; }
    public void setColor(String color) { this.color = color; }
    public void setPrice(double price) { this.price = price; }
    public void setDiscountPrice(double discountPrice) { this.discountPrice = discountPrice; }
    public void setQuantityInStock(int quantityInStock) { this.quantityInStock = quantityInStock; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}
