package org.example.zaf.admin;

import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.example.zaf.dao.ReturnsDAO;
import org.example.zaf.model.ReturnRow;

public class AdminReturnApprovalScreen {

    public static void show() {

        Stage stage = new Stage();
        stage.setTitle("Admin - Return Approvals");

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        Label title = new Label("Pending Return Requests");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        TableView<ReturnRow> table = new TableView<>();
        ObservableList<ReturnRow> data = ReturnsDAO.getPendingReturns();
        table.setItems(data);

        TableColumn<ReturnRow, Integer> colReturnId = new TableColumn<>("Return ID");
        colReturnId.setCellValueFactory(new PropertyValueFactory<>("returnId"));

        TableColumn<ReturnRow, Integer> colOrderId = new TableColumn<>("Order ID");
        colOrderId.setCellValueFactory(new PropertyValueFactory<>("orderId"));

        TableColumn<ReturnRow, String> colProduct = new TableColumn<>("Product");
        colProduct.setCellValueFactory(new PropertyValueFactory<>("productName"));

        TableColumn<ReturnRow, String> colColor = new TableColumn<>("Color");
        colColor.setCellValueFactory(new PropertyValueFactory<>("color"));

        TableColumn<ReturnRow, String> colSize = new TableColumn<>("Size");
        colSize.setCellValueFactory(new PropertyValueFactory<>("size"));

        TableColumn<ReturnRow, Integer> colQty = new TableColumn<>("Qty");
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        TableColumn<ReturnRow, String> colReason = new TableColumn<>("Reason");
        colReason.setCellValueFactory(new PropertyValueFactory<>("reason"));

        TableColumn<ReturnRow, Void> colAction = new TableColumn<>("Actions");

        colAction.setCellFactory(param -> new TableCell<>() {

            private final Button approveBtn = new Button("Approve");
            private final Button rejectBtn = new Button("Reject");

            {
                approveBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
                rejectBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

                approveBtn.setOnAction(e -> {
                    ReturnRow row = getTableView().getItems().get(getIndex());

                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                            "Approve return and restock item?",
                            ButtonType.YES, ButtonType.NO);

                    if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                        if (ReturnsDAO.approveReturnAndRestock(row)) {
                            getTableView().getItems().remove(row);
                        }
                    }
                });

                rejectBtn.setOnAction(e -> {
                    ReturnRow row = getTableView().getItems().get(getIndex());
                    if (ReturnsDAO.rejectReturn(row.getReturnId())) {
                        getTableView().getItems().remove(row);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox box = new HBox(10, approveBtn, rejectBtn);
                    box.setAlignment(Pos.CENTER);
                    setGraphic(box);
                }
            }
        });

        table.getColumns().addAll(
                colReturnId, colOrderId, colProduct,
                colColor, colSize, colQty,
                colReason, colAction
        );

        root.setTop(title);
        root.setCenter(table);

        Scene scene = new Scene(root, 1000, 500);
        stage.setScene(scene);
        stage.show();
    }
}
