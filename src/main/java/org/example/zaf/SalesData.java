package org.example.zaf;

import javafx.beans.property.*;

public class SalesData {
    private final StringProperty date;
    private final DoubleProperty revenue;

    public SalesData(String date, double revenue) {
        this.date = new SimpleStringProperty(date);
        this.revenue = new SimpleDoubleProperty(revenue);
    }

    public String getDate() { return date.get(); }
    public StringProperty dateProperty() { return date; }

    public double getRevenue() { return revenue.get(); }
    public DoubleProperty revenueProperty() { return revenue; }
}
