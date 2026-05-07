package org.example.zaf;

public class Product {
    private int productId;
    private String name;
    private double basePrice;
    private String description;
    private String fabricType;
    private String status;
    private int categoryId;
    private String categoryName;
    private int supplierId;
    private String supplierName;

    private String imagePath;

    public String getImagePath() { return imagePath; }

    public void setImagePath(String imagePath) { this.imagePath = imagePath; }






    public Product(int productId, String name, double basePrice, String description, String fabricType, String status,
                   int categoryId, String categoryName, int supplierId, String supplierName) {
        this.productId = productId;
        this.name = name;
        this.basePrice = basePrice;
        this.description = description;
        this.fabricType = fabricType;
        this.status = status;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
    }

    public Product(int productId, String name, double basePrice) {
        this.productId = productId;
        this.name = name;
        this.basePrice = basePrice;
    }

    public Product(int productId, String name, double basePrice, String description, String fabricType, String status,
                   int categoryId, String categoryName, int supplierId, String supplierName, String imagePath) {
        this.productId = productId;
        this.name = name;
        this.basePrice = basePrice;
        this.description = description;
        this.fabricType = fabricType;
        this.status = status;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.imagePath = imagePath;
    }


    // ------------------------
    // GETTERS
    // ------------------------
    public int getProductId() { return productId; }
    public String getName() { return name; }
    public double getBasePrice() { return basePrice; }
    public String getDescription() { return description; }
    public String getFabricType() { return fabricType; }
    public String getStatus() { return status; }
    public int getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public int getSupplierId() { return supplierId; }
    public String getSupplierName() { return supplierName; }

    // ------------------------
    // SETTERS
    // ------------------------
    public void setName(String name) { this.name = name; }
    public void setBasePrice(double basePrice) { this.basePrice = basePrice; }
    public void setDescription(String description) { this.description = description; }
    public void setFabricType(String fabricType) { this.fabricType = fabricType; }
    public void setStatus(String status) { this.status = status; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public String toString() {
        return name; // ComboBox will now display the product name
    }
}
