package org.example.zaf;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class ManageProductsScreen {

    private TableView<Product> table;
    private ObservableList<Product> productList = FXCollections.observableArrayList();

    private ComboBox<String> categoryFilter;
    private ComboBox<String> supplierFilter;
    private ComboBox<String> statusFilter;
    private TextField searchField;

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final ProductDAO productDAO = new ProductDAO();

    public void start(Stage stage) {

        // -------------------------
        // TOP FILTER BAR
        // -------------------------
        searchField = new TextField();
        searchField.setPromptText("Search product name...");
        searchField.textProperty().addListener((obs, oldVal, newVal) -> loadFilteredProducts());

        categoryFilter = new ComboBox<>();
        categoryFilter.getItems().add("All Categories");
        categoryFilter.getItems().addAll(CategoryDAO.getCategoryNames());
        categoryFilter.setValue("All Categories");
        categoryFilter.setOnAction(e -> loadFilteredProducts());

        supplierFilter = new ComboBox<>();
        supplierFilter.getItems().add("All Suppliers");
        supplierFilter.getItems().addAll(SupplierDAO.getSupplierNames());
        supplierFilter.setValue("All Suppliers");
        supplierFilter.setOnAction(e -> loadFilteredProducts());

        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All", "Active", "Inactive");
        statusFilter.setValue("All");
        statusFilter.setOnAction(e -> loadFilteredProducts());

        HBox filterBar = new HBox(10, searchField, categoryFilter, supplierFilter, statusFilter);
        filterBar.setPadding(new Insets(10));

        // -------------------------
        // TABLE VIEW
        // -------------------------
        table = new TableView<>();

        TableColumn<Product, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("productId"));

        TableColumn<Product, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Product, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("basePrice"));

        TableColumn<Product, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));

        TableColumn<Product, String> fabricCol = new TableColumn<>("Fabric");
        fabricCol.setCellValueFactory(new PropertyValueFactory<>("fabricType"));

        TableColumn<Product, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(new PropertyValueFactory<>("categoryName"));

        TableColumn<Product, String> supCol = new TableColumn<>("Supplier");
        supCol.setCellValueFactory(new PropertyValueFactory<>("supplierName"));

        TableColumn<Product, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().addAll(idCol, nameCol, priceCol, descCol, fabricCol, catCol, supCol, statusCol);

        // -------------------------
        // BUTTON BAR
        // -------------------------
        Button addBtn = new Button("Add Product");
        addBtn.setOnAction(e -> openProductForm(stage, true, null)); // true = Add

        Button editBtn = new Button("Edit Product");
        editBtn.setOnAction(e -> {
            Product selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Please select a product to edit.");
                return;
            }
            openProductForm(stage, false, selected); // false = Edit
        });

        Button deleteBtn = new Button("Delete Product");
        deleteBtn.setOnAction(e -> deleteProductSafe());

        Button variantBtn = new Button("Manage Variants");
        variantBtn.setOnAction(e -> {
            Product selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Select product first.");
                return;
            }
            new ProductVariantManager(selected.getProductId()).show(new Stage());
        });

        HBox btnBar = new HBox(10, addBtn, editBtn, deleteBtn, variantBtn);
        btnBar.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(filterBar);
        root.setCenter(table);
        root.setBottom(btnBar);

        Scene scene = new Scene(root, 1100, 650);
        stage.setTitle("Manage Products");
        stage.setScene(scene);
        stage.show();

        loadFilteredProducts(); // initially load all
    }

    // -------------------------
    // LOAD PRODUCTS WITH FILTERS
    // -------------------------
    private void loadFilteredProducts() {
        String keyword = searchField.getText().trim();
        String categoryName = categoryFilter.getValue();
        String supplierName = supplierFilter.getValue();
        String status = statusFilter.getValue();

        productList = productDAO.getFilteredProducts(
                keyword.isEmpty() ? null : keyword,
                "All Categories".equals(categoryName) ? null : categoryName,
                "All Suppliers".equals(supplierName) ? null : supplierName,
                "All".equals(status) ? null : status
        );
        table.setItems(productList);
    }

    // -------------------------
    // OPEN PRODUCT FORM
    // -------------------------
    private void openProductForm(Stage stage, boolean isNew, Product product) {
        new ProductForm().openForm(stage, isNew, product,
                (name, price, desc, fabric, status, categoryId, supplierId, imagePath) -> {
                    if (isNew) {
                        productDAO.insertProductWithImage(name, price, desc, fabric, status, categoryId, supplierId, imagePath);
                    } else {
                        productDAO.updateProductWithImage(product.getProductId(), name, price, desc, fabric, status, categoryId, supplierId, imagePath);
                    }
                    loadFilteredProducts(); // refresh admin view
                }
        );

    }

    // -------------------------
    // SAFE DELETE
    // -------------------------
    private void deleteProductSafe() {
        Product selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select a product to delete.");
            return;
        }

        int count = productDAO.countVariants(selected.getProductId());

        if (count > 0) {
            showAlert("Cannot delete! Product has variants. Delete variants first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setHeaderText("Delete Product?");
        confirm.setContentText("Product: " + selected.getName());

        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                productDAO.deleteProduct(selected.getProductId());
                loadFilteredProducts();
            }
        });
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setContentText(msg);
        alert.show();
    }
}
