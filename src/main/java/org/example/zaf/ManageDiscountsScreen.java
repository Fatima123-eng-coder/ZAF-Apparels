package org.example.zaf;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;

public class ManageDiscountsScreen extends Application {

    private ComboBox<Product> productDropdown;
    private TextField productDiscountField;
    private TableView<ProductVariant> variantTable;

    private TextField codeField, codePercentField;
    private DatePicker fromDate, toDate;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Manage Discounts");

        // ---------------------------
        // Product Discount Section
        // ---------------------------
        productDropdown = new ComboBox<>();
        productDropdown.setPrefWidth(250);
        productDropdown.setPromptText("Select Product");
        loadProducts();

        productDropdown.setOnAction(e -> {
            Product selectedProduct = productDropdown.getSelectionModel().getSelectedItem();
            if (selectedProduct != null) {
                variantTable.setItems(getVariantsByProduct(selectedProduct.getProductId()));
            } else {
                variantTable.getItems().clear();
            }
        });

        productDiscountField = new TextField();
        productDiscountField.setPromptText("Enter discount %");
        productDiscountField.setPrefWidth(150);

        Button applyProductDiscountBtn = new Button("Apply Discount");
        applyProductDiscountBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill:white;");
        applyProductDiscountBtn.setOnAction(e -> applyProductDiscount());

        Button removeProductDiscountBtn = new Button("Remove Discount");
        removeProductDiscountBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill:white;");
        removeProductDiscountBtn.setOnAction(e -> removeProductDiscount());

        HBox productBox = new HBox(15, new Label("Product:"), productDropdown, productDiscountField,
                applyProductDiscountBtn, removeProductDiscountBtn);
        productBox.setPadding(new Insets(10));
        productBox.setAlignment(Pos.CENTER_LEFT);

        // ---------------------------
        // Table for Product Variants
        // ---------------------------
        variantTable = new TableView<>();
        TableColumn<ProductVariant, Integer> idCol = new TableColumn<>("Variant ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("variantId"));

        TableColumn<ProductVariant, String> colorCol = new TableColumn<>("Color");
        colorCol.setCellValueFactory(new PropertyValueFactory<>("color"));

        TableColumn<ProductVariant, String> sizeCol = new TableColumn<>("Size");
        sizeCol.setCellValueFactory(new PropertyValueFactory<>("size"));

        TableColumn<ProductVariant, Double> priceCol = new TableColumn<>("Original Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<ProductVariant, Double> discountCol = new TableColumn<>("Discount Price");
        discountCol.setCellValueFactory(new PropertyValueFactory<>("discountPrice"));

        TableColumn<ProductVariant, Integer> qtyCol = new TableColumn<>("Stock");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantityInStock"));

        variantTable.getColumns().addAll(idCol, colorCol, sizeCol, priceCol, discountCol, qtyCol);

        VBox productSection = new VBox(10, productBox, variantTable);

        // ---------------------------
        // Discount Code Section
        // ---------------------------
        codeField = new TextField();
        codeField.setPromptText("Discount Code");
        codePercentField = new TextField();
        codePercentField.setPromptText("Discount %");
        fromDate = new DatePicker();
        fromDate.setPromptText("Valid From");
        toDate = new DatePicker();
        toDate.setPromptText("Valid To");

        Button createCodeBtn = new Button("Create Discount Code");
        createCodeBtn.setStyle("-fx-background-color: #2980b9; -fx-text-fill:white;");
        createCodeBtn.setOnAction(e -> createDiscountCode());

        HBox codeBox = new HBox(15, codeField, codePercentField, fromDate, toDate, createCodeBtn);
        codeBox.setPadding(new Insets(15));
        codeBox.setAlignment(Pos.CENTER_LEFT);

        VBox codeSection = new VBox(5, new Label("Create Discount Code for Customers:"), codeBox);
        codeSection.setPadding(new Insets(10));
        codeSection.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-border-radius: 5;");

        // ---------------------------
        // Main Layout
        // ---------------------------
        VBox mainLayout = new VBox(20, productSection, codeSection);
        mainLayout.setPadding(new Insets(20));

        Scene scene = new Scene(mainLayout, 1000, 600);
        stage.setScene(scene);
        stage.show();
    }

    // ---------------------------
    // Load products into dropdown
    // ---------------------------
    private void loadProducts() {
        ObservableList<Product> list = FXCollections.observableArrayList();
        String sql = "SELECT product_id, name, base_price FROM Products";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Product(rs.getInt("product_id"), rs.getString("name"), rs.getDouble("base_price")));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        productDropdown.setItems(list);
        productDropdown.setConverter(new javafx.util.StringConverter<Product>() {
            @Override
            public String toString(Product product) {
                return product == null ? "" : product.getName();
            }

            @Override
            public Product fromString(String string) {
                return null;
            }
        });
    }

    // ---------------------------
    // Apply discount to product and update variants
    // ---------------------------
    private void applyProductDiscount() {
        Product selected = productDropdown.getValue();
        if (selected == null) {
            showAlert("Error", "Please select a product.");
            return;
        }

        String percentStr = productDiscountField.getText().trim();
        if (percentStr.isEmpty()) {
            showAlert("Error", "Enter discount percentage.");
            return;
        }

        try {
            double percent = Double.parseDouble(percentStr);
            if (percent <= 0 || percent > 90) {
                showAlert("Error", "Discount must be between 1% and 90%.");
                return;
            }

            DiscountDAO.applyDiscountToProduct(selected.getProductId(), percent);
            updateVariantDiscounts(selected.getProductId(), percent);
            showAlert("Success", "Discount applied to all variants.");
            variantTable.setItems(getVariantsByProduct(selected.getProductId()));

        } catch (Exception e) {
            showAlert("Error", "Invalid discount value.");
            e.printStackTrace();
        }
    }

    // ---------------------------
    // Remove discount and reset variants
    // ---------------------------
    private void removeProductDiscount() {
        Product selected = productDropdown.getValue();
        if (selected == null) {
            showAlert("Error", "Please select a product.");
            return;
        }

        DiscountDAO.removeDiscountFromProduct(selected.getProductId());
        updateVariantDiscounts(selected.getProductId(), 0); // reset discount
        showAlert("Success", "Discount removed.");
        variantTable.setItems(getVariantsByProduct(selected.getProductId()));
    }

    // ---------------------------
    // Update discount_price for all variants
    // ---------------------------
    private void updateVariantDiscounts(int productId, double percent) {
        String sql = "UPDATE ProductVariant SET discount_price = price - (price * ? / 100) WHERE product_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, percent);
            ps.setInt(2, productId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to update variant discounts.");
        }
    }

    // ---------------------------
    // Get variants for selected product
    // ---------------------------
    private ObservableList<ProductVariant> getVariantsByProduct(int productId) {
        ObservableList<ProductVariant> list = FXCollections.observableArrayList();
        String sql = "SELECT variant_id, color, size, price, discount_price, quantity_in_stock, product_id " +
                "FROM ProductVariant WHERE product_id = ?";

        double activeDiscount = getActiveProductDiscount(productId); // get product discount %

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                double price = rs.getDouble("price");
                double discountPrice = rs.getDouble("discount_price");

                // Apply active product discount if exists
                if (activeDiscount > 0) {
                    discountPrice = price - (price * activeDiscount / 100);
                }

                list.add(new ProductVariant(
                        rs.getInt("variant_id"),
                        rs.getInt("product_id"),
                        rs.getString("size"),
                        rs.getString("color"),
                        price,
                        discountPrice,
                        rs.getInt("quantity_in_stock")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // Fetch active discount percentage for a product
    private double getActiveProductDiscount(int productId) {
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


    // ---------------------------
    // Create discount code
    // ---------------------------
    private void createDiscountCode() {
        String code = codeField.getText().trim();
        String percentStr = codePercentField.getText().trim();
        LocalDate validFrom = fromDate.getValue();
        LocalDate validTo = toDate.getValue();

        if (code.isEmpty() || percentStr.isEmpty() || validFrom == null || validTo == null) {
            showAlert("Error", "Please fill all fields!");
            return;
        }

        try {
            double percent = Double.parseDouble(percentStr);
            if (percent <= 0 || percent > 90) {
                showAlert("Error", "Discount must be between 1% and 90%.");
                return;
            }

            if (validTo.isBefore(validFrom)) {
                showAlert("Error", "Valid To must be after Valid From.");
                return;
            }

            String sql = "INSERT INTO Discount (discount_code, percentage, valid_from, valid_to) VALUES (?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, code);
                stmt.setDouble(2, percent);
                stmt.setDate(3, java.sql.Date.valueOf(validFrom));
                stmt.setDate(4, java.sql.Date.valueOf(validTo));

                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    showAlert("Success", "Discount code created successfully!");
                    clearCodeFields();
                } else {
                    showAlert("Error", "Failed to create discount code!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Invalid input or duplicate code!");
        }
    }

    private void clearCodeFields() {
        codeField.clear();
        codePercentField.clear();
        fromDate.setValue(null);
        toDate.setValue(null);
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.show();
    }
}
