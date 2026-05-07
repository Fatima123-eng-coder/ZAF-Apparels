package org.example.zaf;

import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class ViewOrderScreen {

    private TableView<Order> table;
    private OrderDAO orderDAO = new OrderDAO();

    public void start(Stage stage) {
        table = new TableView<>();

        TableColumn<Order, Integer> idCol = new TableColumn<>("Order ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        idCol.setPrefWidth(80);

        TableColumn<Order, String> customerCol = new TableColumn<>("Customer");
        customerCol.setCellValueFactory(new PropertyValueFactory<>("userName"));
        customerCol.setPrefWidth(180);

        TableColumn<Order, String> statusCol = new TableColumn<>("Order Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("orderStatus"));
        statusCol.setPrefWidth(120);

        TableColumn<Order, String> payStatusCol = new TableColumn<>("Payment Status");
        payStatusCol.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        payStatusCol.setPrefWidth(120);

        TableColumn<Order, Double> totalCol = new TableColumn<>("Total");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("finalAmount"));
        totalCol.setPrefWidth(100);

        TableColumn<Order, Object> dateCol = new TableColumn<>("Order Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("orderDate"));
        dateCol.setPrefWidth(160);

        table.getColumns().addAll(idCol, customerCol, statusCol, payStatusCol, totalCol, dateCol);

        loadOrders();

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> loadOrders());

        Button viewBtn = new Button("View Details");
        viewBtn.setOnAction(e -> {
            Order selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                new Alert(Alert.AlertType.WARNING, "Select an order first.").showAndWait();
                return;
            }
            OrderDetailsScreen details = new OrderDetailsScreen();
            details.openDetails(selected.getOrderId());
        });

        HBox btnBar = new HBox(10, refreshBtn, viewBtn);
        btnBar.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setCenter(table);
        root.setBottom(btnBar);

        Scene scene = new Scene(root, 900, 520);
        stage.setTitle("View Orders");
        stage.setScene(scene);
        stage.show();
    }

    private void loadOrders() {
        ObservableList<Order> orders = orderDAO.getAllOrders();
        table.setItems(orders);
    }
}
