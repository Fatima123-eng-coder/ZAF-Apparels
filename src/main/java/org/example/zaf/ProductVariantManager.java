package org.example.zaf;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProductVariantManager {

    private TableView<ProductVariant> table;
    private int productId;
    private final String IMAGE_FOLDER = "D:\\ZAF\\images\\";

    public ProductVariantManager(int productId) {
        this.productId = productId;
    }

    public void show(Stage stage) {
        stage.setTitle("Manage Variants for Product ID: " + productId);

        table = new TableView<>();
        table.setPrefWidth(800);

        TableColumn<ProductVariant, String> sizeCol = new TableColumn<>("Size");
        sizeCol.setCellValueFactory(new PropertyValueFactory<>("size"));

        TableColumn<ProductVariant, String> colorCol = new TableColumn<>("Color");
        colorCol.setCellValueFactory(new PropertyValueFactory<>("color"));

        TableColumn<ProductVariant, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<ProductVariant, Double> discountCol = new TableColumn<>("Discount Price");
        discountCol.setCellValueFactory(new PropertyValueFactory<>("discountPrice"));

        TableColumn<ProductVariant, Integer> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("quantityInStock"));

        TableColumn<ProductVariant, String> imageCol = new TableColumn<>("Image");
        imageCol.setCellValueFactory(new PropertyValueFactory<>("imagePath"));
        imageCol.setCellFactory(col -> new TableCell<>() {
            private final ImageView imageView = new ImageView();
            {
                imageView.setFitWidth(50);
                imageView.setFitHeight(50);
                imageView.setPreserveRatio(true);
            }

            @Override
            protected void updateItem(String path, boolean empty) {
                super.updateItem(path, empty);
                if (empty || path == null || path.isEmpty()) {
                    setGraphic(null);
                } else {
                    try {
                        File imgFile = new File(IMAGE_FOLDER + path);
                        if (imgFile.exists()) {
                            imageView.setImage(new Image(imgFile.toURI().toString()));
                            setGraphic(imageView);
                        } else {
                            File placeholder = new File(IMAGE_FOLDER + "placeholder.jpeg");
                            imageView.setImage(new Image(placeholder.toURI().toString()));
                            setGraphic(imageView);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        setGraphic(null);
                    }
                }
            }
        });

        table.getColumns().addAll(sizeCol, colorCol, priceCol, discountCol, stockCol, imageCol);
        refreshTable();

        // Buttons
        Button addBtn = new Button("Add Variant");
        Button editBtn = new Button("Edit Variant");
        Button deleteBtn = new Button("Delete Variant");

        HBox buttons = new HBox(10, addBtn, editBtn, deleteBtn);
        buttons.setPadding(new Insets(10));

        addBtn.setOnAction(e -> new ProductVariantForm().openForm(stage, true, productId, null, this::refreshTable));
        editBtn.setOnAction(e -> {
            ProductVariant selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                new ProductVariantForm().openForm(stage, false, productId, selected, this::refreshTable);
            } else {
                showAlert("Select a variant to edit.");
            }
        });
        deleteBtn.setOnAction(e -> {
            ProductVariant selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setContentText("Delete variant " + selected.getColor() + "/" + selected.getSize() + "?");
                confirm.showAndWait().ifPresent(res -> {
                    if (res == ButtonType.OK) {
                        deleteVariant(selected.getVariantId());
                        refreshTable();
                    }
                });
            } else {
                showAlert("Select a variant to delete.");
            }
        });

        BorderPane root = new BorderPane();
        root.setCenter(table);
        root.setBottom(buttons);

        Scene scene = new Scene(root, 900, 400);
        stage.setScene(scene);
        stage.show();
    }

    private void refreshTable() {
        table.setItems(loadVariants());
    }

    private ObservableList<ProductVariant> loadVariants() {
        ObservableList<ProductVariant> list = FXCollections.observableArrayList();
        String sql = "SELECT * FROM ProductVariant WHERE product_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                ProductVariant v = new ProductVariant(
                        rs.getInt("variant_id"),
                        rs.getInt("product_id"),
                        rs.getString("size"),
                        rs.getString("color"),
                        rs.getDouble("price"),
                        rs.getDouble("discount_price"),
                        rs.getInt("quantity_in_stock"),
                        rs.getString("image_path") // store only filename
                );
                list.add(v);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error loading variants!");
        }
        return list;
    }

    private void deleteVariant(int id) {
        String sql = "DELETE FROM ProductVariant WHERE variant_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error deleting variant!");
        }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setContentText(msg);
        alert.show();
    }
}
