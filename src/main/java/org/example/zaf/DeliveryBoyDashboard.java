package org.example.zaf;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class DeliveryBoyDashboard {

    private int deliveryBoyId;
    private DeliveryBoyOrderService service = new DeliveryBoyOrderService();

    private TableView<OrderModel> ordersTable = new TableView<>();
    private TextArea orderDetailsArea = new TextArea();
    private ComboBox<String> statusCombo = new ComboBox<>();
    private Button updateStatusBtn = new Button("Update Status");

    public DeliveryBoyDashboard(int id) {
        this.deliveryBoyId = id;
    }

    public void show(Stage stage) {

        // ===== Top Header =====
        Label header = new Label("Delivery Boy Dashboard");
        header.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        header.setTextFill(Color.web("#6D4C41"));
        header.setPadding(new Insets(10));
        header.setAlignment(Pos.CENTER);

        HBox topHeader = new HBox(header);
        topHeader.setAlignment(Pos.CENTER);
        topHeader.setStyle("-fx-background-color: linear-gradient(to right, #FFF3E0, #F7E6C4);");
        topHeader.setEffect(new DropShadow(5, Color.GRAY));

        // ===== Table Columns =====
        TableColumn<OrderModel, Integer> colOrderId = new TableColumn<>("Order ID");
        colOrderId.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        colOrderId.setPrefWidth(80);

        TableColumn<OrderModel, String> colCustomerName = new TableColumn<>("Customer");
        colCustomerName.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colCustomerName.setPrefWidth(150);

        TableColumn<OrderModel, String> colAddress = new TableColumn<>("Address");
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colAddress.setPrefWidth(200);

        TableColumn<OrderModel, String> colPhone = new TableColumn<>("Phone");
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colPhone.setPrefWidth(120);

        TableColumn<OrderModel, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(120);

        ordersTable.getColumns().addAll(colOrderId, colCustomerName, colAddress, colPhone, colStatus);
        ordersTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(OrderModel item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else if (item.getStatus().equalsIgnoreCase("Completed") || item.getStatus().equalsIgnoreCase("Cancelled")) {
                    setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: #888;");
                } else {
                    setStyle("");
                }
            }
        });
        // Load data
        loadAssignedOrders();

        ordersTable.setOnMouseClicked(e -> onOrderSelected());
        ordersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // ===== Right Pane: Order Details and Status Update =====
        Label detailsLabel = new Label("Order Details");
        detailsLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        detailsLabel.setTextFill(Color.web("#4E342E"));

        orderDetailsArea.setEditable(false);
        orderDetailsArea.setWrapText(true);
        orderDetailsArea.setPrefHeight(200);

        statusCombo.setItems(FXCollections.observableArrayList(
                "Assigned", "Out for Delivery", "Delivered", "Cancelled"
        ));
        statusCombo.setPrefWidth(180);

        updateStatusBtn.setStyle("-fx-background-color: #6D4C41; -fx-text-fill: white; -fx-font-weight: bold;");
        updateStatusBtn.setOnAction(e -> updateOrderStatus());

        VBox rightPane = new VBox(15, detailsLabel, orderDetailsArea, statusCombo, updateStatusBtn);
        rightPane.setPadding(new Insets(15));
        rightPane.setPrefWidth(250);
        rightPane.setStyle("-fx-background-color: #FFF8E1; -fx-border-color: #BCA27D; -fx-border-radius: 10; -fx-background-radius: 10;");
        rightPane.setAlignment(Pos.TOP_CENTER);

        // ===== Main Layout =====
        HBox mainContent = new HBox(15, ordersTable, rightPane);
        mainContent.setPadding(new Insets(15));

        VBox root = new VBox(topHeader, mainContent);
        root.setSpacing(10);

        Scene scene = new Scene(root, 1000, 600);
        stage.setScene(scene);
        stage.setTitle("Delivery Boy Dashboard");
        stage.show();
    }

    private void loadAssignedOrders() {
        ObservableList<OrderModel> list = service.getAssignedOrders(deliveryBoyId);
        ordersTable.setItems(list);
    }


    private void updateOrderStatus() {
        OrderModel selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        String newStatus = statusCombo.getValue();

        boolean ok = service.updateOrderStatus(selected.getOrderId(), newStatus);

        if (ok) {
            // If marked delivered, set Orders table status to Completed
            if (newStatus.equalsIgnoreCase("Delivered")) {
                service.updateOrderStatusInOrdersTable(selected.getOrderId(), "Completed");
            }
            loadAssignedOrders();
        }
    }
    private void onOrderSelected() {
        OrderModel selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        orderDetailsArea.setText(service.getOrderDetails(selected.getOrderId()));
        statusCombo.setValue(selected.getStatus());

        // Disable update if order is Completed or Cancelled
        if (selected.getStatus().equalsIgnoreCase("Completed") || selected.getStatus().equalsIgnoreCase("Cancelled")) {
            statusCombo.setDisable(true);
            updateStatusBtn.setDisable(true);
        } else {
            statusCombo.setDisable(false);
            updateStatusBtn.setDisable(false);
        }
    }

}
