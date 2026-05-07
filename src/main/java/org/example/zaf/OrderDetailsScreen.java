package org.example.zaf;

import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class OrderDetailsScreen {

    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderItemDAO itemDAO = new OrderItemDAO();
    private final AddressDAO addressDAO = new AddressDAO();

    public void openDetails(int orderId) {
        Order order = orderDAO.getOrderById(orderId);
        if (order == null) {
            new Alert(Alert.AlertType.ERROR, "Order not found").showAndWait();
            return;
        }

        Stage window = new Stage();
        window.initModality(Modality.APPLICATION_MODAL);
        window.setTitle("Order Details - #" + orderId);

        GridPane topGrid = new GridPane();
        topGrid.setPadding(new Insets(10));
        topGrid.setHgap(10);
        topGrid.setVgap(8);

        topGrid.add(new Label("Order ID:"), 0, 0);
        topGrid.add(new Label(String.valueOf(order.getOrderId())), 1, 0);

        topGrid.add(new Label("Customer:"), 0, 1);
        topGrid.add(new Label(order.getUserName()), 1, 1);

        topGrid.add(new Label("Order Status:"), 0, 2);
        topGrid.add(new Label(order.getOrderStatus() != null ? order.getOrderStatus() : ""), 1, 2);

        topGrid.add(new Label("Payment Status:"), 0, 3);
        topGrid.add(new Label(order.getPaymentStatus() != null ? order.getPaymentStatus() : ""), 1, 3);

        topGrid.add(new Label("Payment Method:"), 0, 4);
        topGrid.add(new Label(order.getPaymentMethod() != null ? order.getPaymentMethod() : ""), 1, 4);

        topGrid.add(new Label("Order Date:"), 0, 5);
        topGrid.add(new Label(order.getOrderDate() != null ? order.getOrderDate().toString() : ""), 1, 5);

        topGrid.add(new Label("Shipping Fee:"), 2, 0);
        topGrid.add(new Label(String.format("%.2f", order.getShippingFee())), 3, 0);

        topGrid.add(new Label("Total Amount:"), 2, 1);
        topGrid.add(new Label(String.format("%.2f", order.getTotalAmount())), 3, 1);

        topGrid.add(new Label("Final Amount:"), 2, 2);
        topGrid.add(new Label(String.format("%.2f", order.getFinalAmount())), 3, 2);

        // address
        String addressText = addressDAO.getAddressTextById(order.getAddressId());
        topGrid.add(new Label("Shipping Address:"), 0, 7);
        TextArea addrArea = new TextArea(addressText);
        addrArea.setWrapText(true);
        addrArea.setEditable(false);
        addrArea.setPrefRowCount(2);
        topGrid.add(addrArea, 1, 7, 3, 1);

        // order items table
        TableView<OrderItem> itemsTable = new TableView<>();

        TableColumn<OrderItem, Integer> colId = new TableColumn<>("Item ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("orderItemId"));
        colId.setPrefWidth(80);

        TableColumn<OrderItem, String> colProduct = new TableColumn<>("Product");
        colProduct.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colProduct.setPrefWidth(240);

        TableColumn<OrderItem, String> colVariant = new TableColumn<>("Variant");
        colVariant.setCellValueFactory(cell -> {
            OrderItem it = cell.getValue();
            String v = (it.getColor()!=null?it.getColor():"") + " " + (it.getSize()!=null?it.getSize():"");
            return new javafx.beans.property.SimpleStringProperty(v.trim());
        });
        colVariant.setPrefWidth(150);

        TableColumn<OrderItem, Integer> colQty = new TableColumn<>("Qty");
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colQty.setPrefWidth(60);

        TableColumn<OrderItem, Double> colPrice = new TableColumn<>("Price");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("priceAtTime"));
        colPrice.setPrefWidth(90);

        TableColumn<OrderItem, Double> colSubtotal = new TableColumn<>("Subtotal");
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        colSubtotal.setPrefWidth(100);

        itemsTable.getColumns().addAll(colId, colProduct, colVariant, colQty, colPrice, colSubtotal);

        ObservableList<OrderItem> items = itemDAO.getItemsByOrderId(orderId);
        itemsTable.setItems(items);

        VBox vbox = new VBox(10, topGrid, new Label("Order Items:"), itemsTable);
        vbox.setPadding(new Insets(12));

        Scene scene = new Scene(vbox, 850, 520);
        window.setScene(scene);
        window.show();
    }
}
