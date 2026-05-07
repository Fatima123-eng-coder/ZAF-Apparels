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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ProductVariantForm {

    public interface VariantFormCallback {
        void onSave();
    }

    private final String IMAGE_FOLDER = "D:\\ZAF\\images\\";

    public void openForm(Stage parentStage, boolean isNew, int productId, ProductVariant variant, VariantFormCallback callback) {
        Stage window = new Stage();
        window.setTitle(isNew ? "Add Variant" : "Edit Variant");
        window.initModality(Modality.APPLICATION_MODAL);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(10);
        grid.setHgap(10);

        Label sizeLabel = new Label("Size:");
        TextField sizeField = new TextField();

        Label colorLabel = new Label("Color:");
        TextField colorField = new TextField();

        Label priceLabel = new Label("Price:");
        TextField priceField = new TextField();

        Label stockLabel = new Label("Quantity In Stock:");
        TextField stockField = new TextField();

        // ---- Image field ----
        Label imageLabel = new Label("Image:");
        TextField imageField = new TextField();
        imageField.setEditable(false);
        Button browseBtn = new Button("Browse");

        browseBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
            );
            File selectedFile = fileChooser.showOpenDialog(window);
            if (selectedFile != null) {
                imageField.setText(selectedFile.getName()); // store only file name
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

        // Add components to grid
        grid.add(sizeLabel, 0, 0); grid.add(sizeField, 1, 0);
        grid.add(colorLabel, 0, 1); grid.add(colorField, 1, 1);
        grid.add(priceLabel, 0, 2); grid.add(priceField, 1, 2);
        grid.add(stockLabel, 0, 3); grid.add(stockField, 1, 3);
        grid.add(imageLabel, 0, 4); grid.add(imageField, 1, 4); grid.add(browseBtn, 2, 4);

        Button saveBtn = new Button("Save");
        grid.add(saveBtn, 1, 5);

        // Pre-fill if editing
        if (!isNew && variant != null) {
            sizeField.setText(variant.getSize());
            colorField.setText(variant.getColor());
            priceField.setText(String.valueOf(variant.getPrice()));
            stockField.setText(String.valueOf(variant.getQuantityInStock()));
            imageField.setText(variant.getImagePath());
        }

        // Save action
        saveBtn.setOnAction(e -> {
            String size = sizeField.getText().trim();
            String color = colorField.getText().trim();
            String imagePath = imageField.getText(); // only file name
            double price;
            int stock;

            try {
                price = Double.parseDouble(priceField.getText());
                stock = Integer.parseInt(stockField.getText());
            } catch (NumberFormatException ex) {
                showAlert("Invalid numeric value!");
                return;
            }

            if (size.isEmpty() || color.isEmpty() || imagePath.isEmpty()) {
                showAlert("Please fill all fields, including image.");
                return;
            }

            if (isNew) {
                double discountPrice = getDiscountedPrice(productId, price);
                addVariant(productId, size, color, price, discountPrice, stock, imagePath);
            } else {
                updateVariant(variant.getVariantId(), size, color, price, stock, imagePath);
            }

            callback.onSave();
            window.close();
        });

        Scene scene = new Scene(grid, 500, 350);
        window.setScene(scene);
        window.show();
    }

    private double getDiscountedPrice(int productId, double price) {
        double discountPrice = price;
        double activeDiscount = getActiveDiscountPercentage(productId);
        if (activeDiscount > 0) {
            discountPrice = price - (price * activeDiscount / 100);
        }
        return discountPrice;
    }

    private double getActiveDiscountPercentage(int productId) {
        double discount = 0;
        String sql = "SELECT TOP 1 percentage FROM Discount " +
                "WHERE product_id = ? AND valid_from <= GETDATE() AND valid_to >= GETDATE()";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                discount = rs.getDouble("percentage");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return discount;
    }

    private void addVariant(int productId, String size, String color, double price, double discountPrice, int stock, String imagePath) {
        String sql = "INSERT INTO ProductVariant (product_id, size, color, price, discount_price, quantity_in_stock, image_path) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setString(2, size);
            ps.setString(3, color);
            ps.setDouble(4, price);
            ps.setDouble(5, discountPrice);
            ps.setInt(6, stock);
            ps.setString(7, imagePath); // store only file name
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error adding variant!");
        }
    }

    private void updateVariant(int variantId, String size, String color, double price, int stock, String imagePath) {
        String sql = "UPDATE ProductVariant SET size=?, color=?, price=?, quantity_in_stock=?, image_path=? WHERE variant_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, size);
            ps.setString(2, color);
            ps.setDouble(3, price);
            ps.setInt(4, stock);
            ps.setString(5, imagePath); // store only file name
            ps.setInt(6, variantId);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error updating variant!");
        }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(msg);
        alert.show();
    }
}
