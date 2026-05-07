package org.example.zaf;

import javafx.beans.property.*;

public class CategorySalesData {
    private final StringProperty category;
    private final DoubleProperty revenue;

    public CategorySalesData(String category, double revenue) {
        this.category = new SimpleStringProperty(category);
        this.revenue = new SimpleDoubleProperty(revenue);
    }

    public String getCategory() { return category.get(); }
    public StringProperty categoryProperty() { return category; }

    public double getRevenue() { return revenue.get(); }
    public DoubleProperty revenueProperty() { return revenue; }
}
