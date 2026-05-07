package org.example.zaf;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.example.zaf.*;

public class ReportsMenu {

    public void start(Stage stage) {
        stage.setTitle("Reports & Analytics - ZAF Apparels");

        // ======== BUTTONS FOR REPORTS ========
        Button salesByCategoryBtn = new Button("Sales By Category");
        Button inventoryBtn = new Button("Inventory");
        Button ordersBtn = new Button("Orders");
        Button customersBtn = new Button("Customer");
        Button returnsBtn = new Button("Returns");
        Button deliveryBtn = new Button("Delivery");

        Button[] buttons = {salesByCategoryBtn, inventoryBtn, ordersBtn, customersBtn, returnsBtn, deliveryBtn};
        for (Button b : buttons) {
            b.setMinWidth(180);
            b.setMinHeight(40);
            b.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        }

        // ======== GRID LAYOUT ========
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setPadding(new Insets(40));
        grid.setHgap(25);
        grid.setVgap(25);

        grid.add(salesByCategoryBtn, 0, 0);
        grid.add(inventoryBtn, 1, 0);
        grid.add(ordersBtn, 0, 1);
        grid.add(customersBtn, 1, 1);
        grid.add(returnsBtn, 0, 2);
        grid.add(deliveryBtn, 1, 2);

        Scene scene = new Scene(grid, 500, 400);
        stage.setScene(scene);
        stage.show();

        // ======== BUTTON ACTIONS ========
        salesByCategoryBtn.setOnAction(e -> new SalesByCategoryReport().start(new Stage()));
        inventoryBtn.setOnAction(e -> new InventoryReport().start(new Stage()));
        ordersBtn.setOnAction(e -> new OrdersReport().start(new Stage()));
        customersBtn.setOnAction(e -> new CustomerReport().start(new Stage()));
        returnsBtn.setOnAction(e -> new ReturnsReport().start(new Stage()));
        deliveryBtn.setOnAction(e -> new DeliveryReport().start(new Stage()));
    }
}
