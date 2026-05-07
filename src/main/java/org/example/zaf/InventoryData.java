package org.example.zaf;

import javafx.beans.property.*;

public class InventoryData {
    private final StringProperty productName;
    private final StringProperty variant;
    private final DoubleProperty price;
    private final DoubleProperty discountPrice;
    private final IntegerProperty quantity;

    public InventoryData(String productName, String variant, double price, double discountPrice, int quantity) {
        this.productName = new SimpleStringProperty(productName);
        this.variant = new SimpleStringProperty(variant);
        this.price = new SimpleDoubleProperty(price);
        this.discountPrice = new SimpleDoubleProperty(discountPrice);
        this.quantity = new SimpleIntegerProperty(quantity);
    }

    public String getProductName() { return productName.get(); }
    public StringProperty productNameProperty() { return productName; }

    public String getVariant() { return variant.get(); }
    public StringProperty variantProperty() { return variant; }

    public double getPrice() { return price.get(); }
    public DoubleProperty priceProperty() { return price; }

    public double getDiscountPrice() { return discountPrice.get(); }
    public DoubleProperty discountPriceProperty() { return discountPrice; }

    public int getQuantity() { return quantity.get(); }
    public IntegerProperty quantityProperty() { return quantity; }
}
