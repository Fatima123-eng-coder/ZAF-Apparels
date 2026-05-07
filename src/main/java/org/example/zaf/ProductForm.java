package org.example.zaf;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class ProductForm {

    public interface ProductFormCallback {
        void onSave(String name, double price, String desc, String fabric, String status, int categoryId, int supplierId, String imagePath);
    }

    private CategoryDAO categoryDAO = new CategoryDAO();
    private SupplierDAO supplierDAO = new SupplierDAO();
    private final String IMAGE_FOLDER = "D:\\ZAF\\images\\";

    public void openForm(Stage parentStage, boolean isNew, Product product, ProductFormCallback callback) {
        Stage window = new Stage();
        window.setTitle(isNew ? "Add Product" : "Edit Product");
        window.initModality(Modality.APPLICATION_MODAL);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(10);
        grid.setHgap(10);

        // ---- Fields ----
        Label nameLabel = new Label("Name:");
        TextField nameField = new TextField();

        Label priceLabel = new Label("Price:");
        TextField priceField = new TextField();

        Label descLabel = new Label("Description:");
        TextField descField = new TextField();

        Label fabricLabel = new Label("Fabric Type:");
        TextField fabricField = new TextField();

        Label statusLabel = new Label("Status:");
        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("Active", "Inactive");

        Label categoryLabel = new Label("Category:");
        ComboBox<Category> categoryBox = new ComboBox<>();
        List<Category> categories = categoryDAO.getAllCategories();
        categoryBox.getItems().addAll(categories);

        Label supplierLabel = new Label("Supplier:");
        ComboBox<Supplier> supplierBox = new ComboBox<>();
        List<Supplier> suppliers = supplierDAO.getAllSuppliers();
        supplierBox.getItems().addAll(suppliers);

        Label imageLabel = new Label("Image:");
        TextField imageField = new TextField();
        imageField.setEditable(false);
        Button browseBtn = new Button("Browse");

        // Browse image button
        browseBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
            );
            File selectedFile = fileChooser.showOpenDialog(window);
            if (selectedFile != null) {
                imageField.setText(selectedFile.getName()); // just the file name
                try {
                    Files.copy(selectedFile.toPath(),
                            Paths.get(IMAGE_FOLDER + selectedFile.getName()),
                            StandardCopyOption.REPLACE_EXISTING);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    showAlert("Error copying image file!");
                }
            }
        });

        // Add fields to grid
        grid.add(nameLabel, 0, 0); grid.add(nameField, 1, 0);
        grid.add(priceLabel, 0, 1); grid.add(priceField, 1, 1);
        grid.add(descLabel, 0, 2); grid.add(descField, 1, 2);
        grid.add(fabricLabel, 0, 3); grid.add(fabricField, 1, 3);
        grid.add(statusLabel, 0, 4); grid.add(statusBox, 1, 4);
        grid.add(categoryLabel, 0, 5); grid.add(categoryBox, 1, 5);
        grid.add(supplierLabel, 0, 6); grid.add(supplierBox, 1, 6);
        grid.add(imageLabel, 0, 7); grid.add(imageField, 1, 7);
        grid.add(browseBtn, 2, 7);

        Button saveBtn = new Button("Save");
        grid.add(saveBtn, 1, 8);

        // Pre-fill fields if editing
        if (!isNew && product != null) {
            nameField.setText(product.getName());
            priceField.setText(String.valueOf(product.getBasePrice()));
            descField.setText(product.getDescription());
            fabricField.setText(product.getFabricType());
            statusBox.setValue(product.getStatus());
            imageField.setText(product.getImagePath());

            categories.stream()
                    .filter(c -> c.getCategoryId() == product.getCategoryId())
                    .findFirst()
                    .ifPresent(categoryBox::setValue);

            suppliers.stream()
                    .filter(s -> s.getSupplierId() == product.getSupplierId())
                    .findFirst()
                    .ifPresent(supplierBox::setValue);
        }

        // Save button action
        saveBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String priceTxt = priceField.getText().trim();
            String desc = descField.getText().trim();
            String fabric = fabricField.getText().trim();
            String status = statusBox.getValue();
            Category selectedCategory = categoryBox.getValue();
            Supplier selectedSupplier = supplierBox.getValue();
            String imagePath = imageField.getText(); // only file name

            if (name.isEmpty() || priceTxt.isEmpty() || status == null || selectedCategory == null || selectedSupplier == null) {
                showAlert("Please fill all required fields.");
                return;
            }

            double price;
            try {
                price = Double.parseDouble(priceTxt);
            } catch (NumberFormatException ex) {
                showAlert("Price must be a valid number.");
                return;
            }

            // Callback includes imagePath
            callback.onSave(name, price, desc, fabric, status,
                    selectedCategory.getCategoryId(),
                    selectedSupplier.getSupplierId(),
                    imagePath
            );

            window.close();
        });

        Scene scene = new Scene(grid, 500, 450);
        window.setScene(scene);
        window.show();
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(msg);
        alert.show();
    }
}
