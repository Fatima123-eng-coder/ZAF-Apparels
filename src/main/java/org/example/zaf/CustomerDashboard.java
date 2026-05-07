
package org.example.zaf;

import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;


public class CustomerDashboard {

    private final User currentUser;
    private final CartManager cartManager;

    private ListView<String> categoryListView;
    private GridPane productsBox;
    private TextField searchField;
    private int productsPerRow = 3;

    // Current displayed products for sorting
    private ObservableList<Product> currentProducts = FXCollections.observableArrayList();

    // Simple caches to reduce DB calls across the lifetime of the screen
    private final Map<Integer, List<ProductVariant>> variantCache = new HashMap<>();
    private final ObservableList<WishlistItem> wishlistItems = FXCollections.observableArrayList();
    private final Set<Integer> wishlistVariantIds = new HashSet<>();

    // Footer labels
    private Label footerWishlistCountLabel;
    private Label footerCartCountLabel;

    // Store selected variant in product details window
    private ProductVariant selectedVariantForCart = null;
    private Stage mainStage;


    public CustomerDashboard(User user, Stage mainStage) {
        this.currentUser = user;
        this.cartManager = new CartManager(user);
        this.mainStage = mainStage;

    }


    public void show(Stage stage) {
        stage.setTitle("Customer Dashboard - Welcome " + currentUser.getName());

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // -------------------- Top: Logo + Search + Buttons --------------------
        HBox topBar = new HBox(20);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15, 25, 15, 25));
        topBar.setStyle("-fx-background-color: linear-gradient(to right, #f8f9fa, #e9ecef);");

        // Logo
        ImageView logoView = new ImageView(
                new Image("file:/D:/images/zaf_logo.png")
        );
        logoView.setFitWidth(100);
        logoView.setPreserveRatio(true);
        logoView.setSmooth(true);
        logoView.setCache(true);

        // Search Bar
        searchField = new TextField();
        searchField.setPromptText("Search for products...");
        searchField.setPrefWidth(350);
        searchField.setStyle("""
        -fx-background-radius: 25;
        -fx-border-radius: 25;
        -fx-border-color: #ccc;
        -fx-font-size: 14px;
        -fx-padding: 8 15 8 15;
    """);

        // Buttons
        Button wishlistBtn = new Button("Wishlist ❤️");
        Button cartBtn = new Button("Cart 🛒");
        Button searchBtn = new Button("Search 🔍");
        //return
        Button ordersBtn = new Button("My Orders 📦");

        ordersBtn.setStyle("""
    -fx-background-color: linear-gradient(to right, #6a11cb, #2575fc);
    -fx-text-fill: white;
    -fx-background-radius: 25;
    -fx-font-weight: bold;
    -fx-padding: 8 18;
    -fx-font-size: 14px;
""");

        ordersBtn.setOnAction(e -> openMyOrdersWindow());



        wishlistBtn.setOnAction(e -> openWishlistWindow());
        cartBtn.setOnAction(e -> cartManager.openCartWindow());

        for (Button btn : new Button[]{searchBtn, wishlistBtn, cartBtn}) {
            btn.setStyle("""
            -fx-background-color: linear-gradient(to right, #ff7e5f, #feb47b);
            -fx-text-fill: white;
            -fx-background-radius: 25;
            -fx-font-weight: bold;
            -fx-padding: 8 18 8 18;
            -fx-font-size: 14px;
        """);
            // Hover effect
            btn.setOnMouseEntered(e -> btn.setStyle("""
            -fx-background-color: linear-gradient(to right, #feb47b, #ff7e5f);
            -fx-text-fill: white;
            -fx-background-radius: 25;
            -fx-font-weight: bold;
            -fx-padding: 8 18 8 18;
            -fx-font-size: 14px;
        """));
            btn.setOnMouseExited(e -> btn.setStyle("""
            -fx-background-color: linear-gradient(to right, #ff7e5f, #feb47b);
            -fx-text-fill: white;
            -fx-background-radius: 25;
            -fx-font-weight: bold;
            -fx-padding: 8 18 8 18;
            -fx-font-size: 14px;
        """));
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBar.getChildren().addAll(
                logoView, spacer, searchField, searchBtn,
                wishlistBtn, cartBtn, ordersBtn
        );

        topBar.setEffect(new DropShadow(5, Color.GRAY));

        // -------------------- Left: Categories --------------------
        categoryListView = new ListView<>();
        categoryListView.setPrefWidth(200);
        loadCategories();
        root.setLeft(categoryListView);

        // -------------------- Center: Products Grid --------------------
        productsBox = new GridPane();
        productsBox.setPadding(new Insets(10));
        productsBox.setHgap(15);
        productsBox.setVgap(15);
        productsBox.setEffect(new DropShadow(10, Color.LIGHTGRAY));

        ScrollPane centerScroll = new ScrollPane();
        centerScroll.setFitToWidth(true);
        centerScroll.setContent(productsBox);
        root.setCenter(centerScroll);

        // -------------------- Right: Filters / Sorting --------------------
        VBox filterBox = new VBox(14);
        filterBox.setPadding(new Insets(10));
        filterBox.setPrefWidth(220);
        filterBox.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5;");

        Label sortLabel = new Label("Sort Products");
        sortLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        ComboBox<String> sortCombo = new ComboBox<>();
        sortCombo.getItems().addAll(
                "Popularity",
                "Alphabetical (A → Z)",
                "Alphabetical (Z → A)",
                "Price (Low → High)",
                "Price (High → Low)"
        );
        sortCombo.setValue("Popularity");
        sortCombo.setOnAction(e -> applySorting(sortCombo.getValue()));

        // Price Filter
        Label priceLabel = new Label("Filter by Price:");
        priceLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Slider priceSlider = new Slider(500, 10000, 10000);
        priceSlider.setShowTickLabels(true);
        priceSlider.setShowTickMarks(true);
        priceSlider.setMajorTickUnit(2500);
        priceSlider.setMinorTickCount(4);
        priceSlider.setBlockIncrement(500);
        priceSlider.setPrefWidth(300);

        Label selectedPrice = new Label("Up to: 10000 PKR");
        selectedPrice.setStyle("-fx-font-size: 13px; -fx-text-fill: #555;");

        priceSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            int priceLimit = newVal.intValue();
            selectedPrice.setText("Up to: " + priceLimit + " PKR");
            filterProductsByPrice(priceLimit);
        });

        VBox priceBox = new VBox(15, priceLabel, priceSlider, selectedPrice);
        priceBox.setPadding(new Insets(10, 25, 10, 25));
        priceBox.setAlignment(Pos.CENTER_LEFT);

        filterBox.getChildren().addAll(sortLabel, sortCombo, priceBox);
        root.setRight(filterBox);

        // -------------------- Footer --------------------
        HBox footer = new HBox(20);
        footer.setPadding(new Insets(10));
        footer.setAlignment(Pos.CENTER_LEFT);
        footerWishlistCountLabel = new Label("0");
        footerCartCountLabel = new Label("0");
        footer.getChildren().addAll(
                new Label("Wishlist:"), footerWishlistCountLabel,
                new Label("Cart:"), footerCartCountLabel
        );
        root.setBottom(footer);

        // -------------------- Top-level layout --------------------
        VBox mainLayout = new VBox(10, topBar);
        root.setTop(mainLayout);

        // -------------------- Event handlers --------------------
        categoryListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) loadProductsByCategory(newVal, stage.getWidth());
        });
        searchBtn.setOnAction(e -> searchProducts(stage.getWidth()));

        // Load initial data
        loadWishlistForUser();
        updateCartCount();
        loadAllProducts(stage.getWidth());

        // Responsive grid
        stage.widthProperty().addListener((obs, oldW, newW) -> displayProducts(currentProducts, newW.doubleValue()));

        Scene scene = new Scene(root, 1100, 700);
        stage.setScene(scene);
        stage.show();
    }


    // -----------------------------
    // Wishlist Window
    // -----------------------------
    private void openWishlistWindow() {
        Stage stage = new Stage();
        stage.setTitle("My Wishlist");

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // Header
        Label headerLabel = new Label("My Wishlist (" + wishlistItems.size() + " items)");
        headerLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        // Table view for wishlist items
        TableView<WishlistItem> tableView = new TableView<>();
        tableView.setItems(wishlistItems);

        TableColumn<WishlistItem, String> nameCol = new TableColumn<>("Product");
        nameCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getProductName()));

        TableColumn<WishlistItem, String> colorCol = new TableColumn<>("Color");
        colorCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getColor()));

        TableColumn<WishlistItem, String> sizeCol = new TableColumn<>("Size");
        sizeCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getSize()));

        TableColumn<WishlistItem, String> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty("PKR " + cellData.getValue().getPrice()));

        TableColumn<WishlistItem, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button removeBtn = new Button("Remove");
            private final Button addToCartBtn = new Button("Add to Cart");
            private final Button viewProductBtn = new Button("View");

            {
                removeBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 5 10;");
                removeBtn.setOnAction(e -> {
                    WishlistItem item = getTableView().getItems().get(getIndex());
                    if (removeFromWishlistDB(item.getVariantId())) {
                        wishlistItems.remove(item);
                        updateFooterCounts();
                        showNotification("Removed from wishlist!");
                    }
                });

                addToCartBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 5 10;");
                addToCartBtn.setOnAction(e -> {
                    WishlistItem item = getTableView().getItems().get(getIndex());
                    int userId = currentUser.getUserId();
                    if (userId > 0) {
                        boolean added = cartManager.addToCart(userId, item.getVariantId(), 1);
                        if (added) {
                            showNotification("Added to cart!");
                            updateCartCount();

                        } else {
                            showAlert("Failed to add to cart.");
                        }
                    } else {
                        showAlert("Invalid user ID. Please log in again.");
                    }
                });

                viewProductBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-padding: 5 10;");
                viewProductBtn.setOnAction(e -> {
                    WishlistItem item = getTableView().getItems().get(getIndex());
                    // Find product by ID and open details
                    for (Product product : currentProducts) {
                        if (product.getProductId() == item.getProductId()) {
                            openProductDetailsWindow(product, stage);
                            stage.close();
                            return;
                        }
                    }
                    // If product not in current view, fetch it
                    Product product = getProductById(item.getProductId());
                    if (product != null) {
                        openProductDetailsWindow(product, stage);
                        stage.close();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox buttons = new HBox(5, viewProductBtn, addToCartBtn, removeBtn);
                    buttons.setSpacing(5);
                    setGraphic(buttons);
                }
            }
        });

        tableView.getColumns().addAll(nameCol, colorCol, sizeCol, priceCol, actionCol);

        // Buttons
        HBox buttonBox = new HBox(15);
        Button clearAllBtn = new Button("Clear All");
        clearAllBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 10 20;");
        clearAllBtn.setOnAction(e -> clearWishlist());

        Button continueShoppingBtn = new Button("Continue Shopping");
        continueShoppingBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 10 20;");
        continueShoppingBtn.setOnAction(e -> stage.close());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        buttonBox.getChildren().addAll(clearAllBtn, spacer, continueShoppingBtn);

        VBox content = new VBox(20, headerLabel, tableView, buttonBox);
        content.setPadding(new Insets(10));
        root.setCenter(content);

        Scene scene = new Scene(root, 800, 600);
        stage.setScene(scene);
        stage.show();
    }

    // -----------------------------
    // Wishlist handling
    // -----------------------------
    private void loadWishlistForUser() {
        wishlistVariantIds.clear();
        wishlistItems.clear();

        // Use currentUser.getUserId() directly
        int userId = currentUser.getUserId();
        System.out.println("DEBUG: Loading wishlist for user ID: " + userId);

        String sql = "SELECT w.wishlist_id, w.variant_id, pv.product_id, p.name AS product_name, pv.color, pv.size, pv.price " +
                "FROM Wishlist w " +
                "JOIN ProductVariant pv ON w.variant_id = pv.variant_id " +
                "JOIN Products p ON pv.product_id = p.product_id " +
                "WHERE w.user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int variantId = rs.getInt("variant_id");
                wishlistVariantIds.add(variantId);
                wishlistItems.add(new WishlistItem(
                        rs.getInt("wishlist_id"),
                        variantId,
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getString("color"),
                        rs.getString("size"),
                        rs.getDouble("price")
                ));
            }
            System.out.println("DEBUG: Loaded " + wishlistItems.size() + " wishlist items");
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error loading wishlist for user " + userId + ": " + e.getMessage());
        }
        updateFooterCounts();
    }

    private boolean addToWishlistDB(int variantId) {
        // Add validation at the beginning
        int userId = currentUser.getUserId();
        if (userId <= 0) {
            System.out.println("ERROR: Cannot add to wishlist - invalid user ID: " + userId);
            showAlert("Please log in again to use wishlist feature.");
            return false;
        }

        String sql = "INSERT INTO Wishlist (user_id, variant_id) VALUES (?, ?)";
        System.out.println("DEBUG: Adding to wishlist - User ID: " + userId + ", Variant ID: " + variantId);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, variantId);
            int rows = ps.executeUpdate();
            System.out.println("DEBUG: Wishlist insert rows affected: " + rows);

            loadWishlistForUser();
            return true;
        } catch (java.sql.SQLIntegrityConstraintViolationException ex) {
            // Already in wishlist
            System.out.println("DEBUG: Already in wishlist");
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error adding to wishlist: " + e.getMessage());
            showAlert("Error adding to wishlist: " + e.getMessage());
            return false;
        }
    }

    private boolean removeFromWishlistDB(int variantId) {
        String sql = "DELETE FROM Wishlist WHERE user_id = ? AND variant_id = ?";

        // Use currentUser.getUserId() directly
        int userId = currentUser.getUserId();
        System.out.println("DEBUG: Removing from wishlist - User ID: " + userId + ", Variant ID: " + variantId);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, variantId);
            int rows = ps.executeUpdate();
            System.out.println("DEBUG: Wishlist delete rows affected: " + rows);

            loadWishlistForUser();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error removing from wishlist: " + e.getMessage());
            showAlert("Error removing from wishlist: " + e.getMessage());
            return false;
        }
    }

    private Product getProductById(int productId) {
        String sql = "SELECT p.product_id, p.name, p.base_price, p.description, p.fabric_type, p.status, p.image_path, " +
                "p.category_id, c.name AS category_name, p.supplier_id, s.name AS supplier_name " +
                "FROM Products p " +
                "LEFT JOIN Category c ON p.category_id = c.category_id " +
                "LEFT JOIN Supplier s ON p.supplier_id = s.supplier_id " +
                "WHERE p.product_id = ? AND p.status = 'Active'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Product(
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getDouble("base_price"),
                        rs.getString("description"),
                        rs.getString("fabric_type"),
                        rs.getString("status"),
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getInt("supplier_id"),
                        rs.getString("supplier_name"),
                        rs.getString("image_path")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private void clearWishlist() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Clear Wishlist");
        confirm.setHeaderText("Are you sure you want to clear your wishlist?");
        confirm.setContentText("This action cannot be undone.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String sql = "DELETE FROM Wishlist WHERE user_id = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, currentUser.getUserId());
                int rowsAffected = ps.executeUpdate();

                if (rowsAffected > 0) {
                    wishlistItems.clear();
                    wishlistVariantIds.clear();
                    updateFooterCounts();
                    showNotification("Wishlist cleared successfully!");
                }
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Error clearing wishlist: " + e.getMessage());
            }
        }
    }

    // -----------------------------
    // Categories & Products
    // -----------------------------
    private void loadCategories() {
        categoryListView.getItems().clear();
        categoryListView.getItems().add("All");
        String sql = "SELECT name FROM Category ORDER BY name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categoryListView.getItems().add(rs.getString("name"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        categoryListView.getSelectionModel().selectFirst();
    }

    private void loadAllProducts(double stageWidth) {
        currentProducts = getAllProducts();
        displayProducts(currentProducts, stageWidth);
    }

    private void loadProductsByCategory(String categoryName, double stageWidth) {
        ObservableList<Product> products;
        if (categoryName.equals("All")) {
            products = getAllProducts();
        } else {
            products = FXCollections.observableArrayList();
            String sql = "SELECT p.product_id, p.name, p.base_price, p.description, p.fabric_type, p.status, p.image_path, " +
                    "p.category_id, c.name AS category_name, p.supplier_id, s.name AS supplier_name " +
                    "FROM Products p " +
                    "LEFT JOIN Category c ON p.category_id = c.category_id " +
                    "LEFT JOIN Supplier s ON p.supplier_id = s.supplier_id " +
                    "WHERE c.name = ? AND p.status = 'Active'";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, categoryName);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    products.add(new Product(
                            rs.getInt("product_id"),
                            rs.getString("name"),
                            rs.getDouble("base_price"),
                            rs.getString("description"),
                            rs.getString("fabric_type"),
                            rs.getString("status"),
                            rs.getInt("category_id"),
                            rs.getString("category_name"),
                            rs.getInt("supplier_id"),
                            rs.getString("supplier_name"),
                            rs.getString("image_path")
                    ));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        currentProducts = products;
        displayProducts(currentProducts, stageWidth);
    }

    private void searchProducts(double stageWidth) {
        String keyword = searchField.getText();
        currentProducts = searchProductsDB(keyword);
        displayProducts(currentProducts, stageWidth);
    }

    // -----------------------------
    // Display Products in Grid (responsive)
    // -----------------------------
    private void displayProducts(ObservableList<Product> products, double stageWidth) {
        productsBox.getChildren().clear();

        // calculate card width based on available width (take into account right/left columns)
        double sideColumns = 200 + 220; // left category + right filters (estimates)
        double availableWidth = Math.max(600, stageWidth - sideColumns - 60); // don't go below 600
        double cardWidth = (availableWidth - (productsPerRow - 1) * productsBox.getHgap()) / Math.max(1, productsPerRow);

        int col = 0, row = 0;
        for (Product p : products) {
            VBox productCard = buildProductCard(p, cardWidth);
            productsBox.add(productCard, col, row);
            col++;
            if (col >= productsPerRow) {
                col = 0;
                row++;
            }
        }
    }

    // -----------------------------
    // Product Card
    // -----------------------------
    /*private VBox buildProductCard(Product p, double width) {
        VBox box = new VBox(8);
        box.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-radius: 8; -fx-padding: 10;");
        box.setPrefWidth(width);
        box.setAlignment(Pos.CENTER);

        ImageView img = new ImageView();
        Image image = loadImage(p.getImagePath(), 0, 0);
        img.setImage(image);
        img.setFitWidth(Math.max(100, width - 15));
        img.setSmooth(true);
        img.setCache(true);
        img.setPreserveRatio(true);
        img.setStyle("""
    -fx-background-radius: 15;
    -fx-border-radius: 15;
    -fx-border-color: transparent;
    -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 8, 0, 0, 3);
    -fx-alignment: center; -fx-background-color: #f9f9f9;
""");

        applyHoverZoom(img, 0.95, 180);

        Label nameLbl = new Label(p.getName());
        nameLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        Label priceLbl = new Label("PKR " + p.getBasePrice());
        priceLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #444;");

        ToggleButton heartBtn = new ToggleButton("\u2661");
        heartBtn.setStyle("-fx-font-size: 16px; -fx-background-color: transparent;");
        heartBtn.setCursor(Cursor.HAND);

        // find if any variant of this product is in wishlist
        List<ProductVariant> variants = getVariantsByProductId(p.getProductId());
        Integer defaultVariantId = null;
        for (ProductVariant v : variants) {
            if (wishlistVariantIds.contains(v.getVariantId())) {
                defaultVariantId = v.getVariantId();
                break;
            }
        }
        if (defaultVariantId != null) {
            heartBtn.setSelected(true);
            heartBtn.setText("\u2665");
        } else {
            heartBtn.setText("\u2661");
        }

        heartBtn.setOnAction(ev -> {
            if (variants.isEmpty()) {
                showAlert("No variants available to add to wishlist.");
                heartBtn.setSelected(false);
                heartBtn.setText("\u2661");
                return;
            }
            int chosenVariant = variants.get(0).getVariantId();
            if (heartBtn.isSelected()) {
                boolean ok = addToWishlistDB(chosenVariant);
                if (ok) {
                    heartBtn.setText("\u2665");
                } else {
                    heartBtn.setSelected(false);
                    heartBtn.setText("\u2661");
                }
            } else {
                boolean ok = removeFromWishlistDB(chosenVariant);
                if (ok) {
                    heartBtn.setText("\u2661");
                } else {
                    heartBtn.setSelected(true);
                    heartBtn.setText("\u2665");
                }
            }
            updateFooterCounts();
        });

        StackPane imagePane = new StackPane(img);
        StackPane.setAlignment(heartBtn, Pos.TOP_RIGHT);
        heartBtn.setPadding(new Insets(6));
        imagePane.getChildren().add(heartBtn);

        // Quick view button
        Button quickViewBtn = new Button("Quick View");
        quickViewBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px; -fx-padding: 5 10;");
        quickViewBtn.setMaxWidth(Double.MAX_VALUE);
        quickViewBtn.setOnAction(e -> openProductDetailsWindow(p, mainStage));

        box.setOnMouseClicked(e -> {
            if (e.getTarget() instanceof ToggleButton || e.getTarget() instanceof Button) return;
            if (e.getClickCount() == 2) {
                openProductDetailsWindow(p, mainStage);
            }
        });

        box.getChildren().addAll(imagePane, nameLbl, priceLbl, quickViewBtn);
        return box;
    }*/

    private VBox buildProductCard(Product p, double width) {

        VBox box = new VBox(8);
        box.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-radius: 8; -fx-padding: 10;");
        box.setPrefWidth(width);
        box.setAlignment(Pos.CENTER);

        // ✅ PRODUCT IMAGE ONLY
        ImageView img = new ImageView();
        Image image = loadImage(p.getImagePath(), 0, 0);
        img.setImage(image);

        img.setFitWidth(Math.max(100, width - 15));
        img.setPreserveRatio(true);
        img.setSmooth(true);
        img.setCache(true);

        applyHoverZoom(img, 0.95, 180);

        Label nameLbl = new Label(p.getName());
        nameLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        Label priceLbl = new Label("PKR " + p.getBasePrice());
        priceLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #444;");

        Button quickViewBtn = new Button("Quick View");
        quickViewBtn.setMaxWidth(Double.MAX_VALUE);
        quickViewBtn.setOnAction(e -> openProductDetailsWindow(p, mainStage));

        box.getChildren().addAll(img, nameLbl, priceLbl, quickViewBtn);
        return box;
    }


    // -----------------------------
    // Product Details with Smart Variant Selector
    // -----------------------------
    private void openProductDetailsWindow(Product p, Stage mainStage) {

        variantCache.remove(p.getProductId());

        selectedVariantForCart = null;

        Stage detailsStage = new Stage();
        detailsStage.setTitle(p.getName() + " - Product Details");

        BorderPane root = new BorderPane();

        // Top navigation bar
        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(10, 20, 10, 20));
        topBar.setAlignment(Pos.CENTER_LEFT);

        Button backBtn = new Button("← Back");
        backBtn.setStyle("-fx-font-size: 14px; -fx-background-color: transparent;");
        backBtn.setOnAction(e -> detailsStage.close());

        Button wishlistBtn = new Button("❤️ Add to Wishlist");
        wishlistBtn.setStyle("-fx-background-color: transparent;");
        wishlistBtn.setOnAction(e -> {
            if (selectedVariantForCart == null) {
                showAlert("Please select color and size first!");
                return;
            }

            int variantId = selectedVariantForCart.getVariantId();

            if (addToWishlistDB(variantId)) {
                showNotification("❤️ Added to wishlist!");
            } else {
                showAlert("Failed to add to wishlist.");
            }
        });


        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topBar.getChildren().addAll(backBtn, spacer, wishlistBtn);

        // Main content
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent;");

        VBox content = new VBox(30);
        content.setPadding(new Insets(30));

        // Product header
        HBox productHeader = new HBox(40);
        productHeader.setAlignment(Pos.CENTER_LEFT);

        // Product image (safe handling for missing file)
        Image img = loadImage(p.getImagePath(), 400, 400);
        if (img == null) {
            System.out.println("Image not found, using placeholder.");
            img = new Image("file:D:/ZAF/images/placeholder.png", 400, 400, true, true);
        }
        ImageView bigImg = new ImageView(img);
        bigImg.setFitWidth(380);
        bigImg.setPreserveRatio(true);
        applyHoverZoom(bigImg, 1.1, 200);

        // Product details
        VBox productDetails = new VBox(15);
        productDetails.setPrefWidth(500);

        Label nameLbl = new Label(p.getName());
        nameLbl.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label priceLbl = new Label("PKR " + p.getBasePrice());
        priceLbl.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");

        Label descLbl = new Label(p.getDescription());
        descLbl.setWrapText(true);
        descLbl.setStyle("-fx-font-size: 16px; -fx-text-fill: #7f8c8d;");

        // Variants section
        Label variantSectionLabel = new Label("Select Variant:");
        variantSectionLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18px;");

        List<ProductVariant> variants = getVariantsByProductId(p.getProductId());

        // Group variants by color safely (replace null with "Unknown")
        Map<String, List<ProductVariant>> variantsByColor = variants.stream()
                .collect(Collectors.groupingBy(
                        v -> v.getColor() == null ? "Unknown" : v.getColor().trim()
                ));


        // Color selection
        Label colorLabel = new Label("Color:");
        colorLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

        HBox colorBox = new HBox(10);
        ToggleGroup colorGroup = new ToggleGroup();

        for (String color : variantsByColor.keySet()) {
            RadioButton colorBtn = new RadioButton(color);
            colorBtn.setToggleGroup(colorGroup);
            colorBtn.setUserData(color);
            colorBtn.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 3; " +
                    "-fx-padding: 8 15; -fx-cursor: hand; -fx-font-size: 14px;");
            colorBox.getChildren().add(colorBtn);
        }

        // Size selection
        Label sizeLabel = new Label("Size:");
        sizeLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

        HBox sizeBox = new HBox(10);
        ToggleGroup sizeGroup = new ToggleGroup();

        Map<String, List<RadioButton>> sizeButtonsByColor = new HashMap<>();

        for (Map.Entry<String, List<ProductVariant>> entry : variantsByColor.entrySet()) {
            String color = entry.getKey();
            List<ProductVariant> colorVariants = entry.getValue();

            List<RadioButton> sizeButtons = new ArrayList<>();

            for (ProductVariant variant : colorVariants) {
                RadioButton sizeBtn = new RadioButton(variant.getSize());
                sizeBtn.setUserData(variant);
                sizeBtn.setToggleGroup(sizeGroup);
                sizeBtn.setVisible(false); // Hidden initially

                sizeBtn.setStyle("-fx-background-color: #f6f6f6; -fx-background-radius: 3; " +
                        "-fx-padding: 8 15; -fx-cursor: hand; -fx-font-size: 14px;");

                sizeBtn.selectedProperty().addListener((obs, oldVal, newVal) -> {
                    if (newVal) {
                        selectedVariantForCart = (ProductVariant) sizeBtn.getUserData();

                        // ✅ NO image change here
                        sizeBtn.setStyle(
                                "-fx-background-color: #3498db; -fx-text-fill: white;" +
                                        "-fx-background-radius: 3; -fx-padding: 8 15;" +
                                        "-fx-border-color: #2980b9; -fx-border-width: 2;"
                        );
                    } else {
                        sizeBtn.setStyle(
                                "-fx-background-color: #f6f6f6; -fx-background-radius: 3;" +
                                        "-fx-padding: 8 15; -fx-text-fill: black;"
                        );
                    }
                });



                sizeButtons.add(sizeBtn);
                sizeBox.getChildren().add(sizeBtn);
            }

            sizeButtonsByColor.put(color, sizeButtons);
        }

        // Show sizes when color is selected
        colorGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {

            if (newToggle == null) return;

            String selectedColor = (String) newToggle.getUserData();

            // Hide all sizes
            sizeButtonsByColor.values()
                    .forEach(list -> list.forEach(btn -> btn.setVisible(false)));

            // Show sizes of selected color
            List<RadioButton> sizeButtons = sizeButtonsByColor.get(selectedColor);
            if (sizeButtons != null && !sizeButtons.isEmpty()) {

                sizeButtons.forEach(btn -> btn.setVisible(true));
                sizeButtons.get(0).setSelected(true); // auto select first size

                // ✅ CHANGE IMAGE USING COLOR IMAGE
                ProductVariant firstVariant = (ProductVariant) sizeButtons.get(0).getUserData();
                if (firstVariant.getImagePath() != null) {
                    bigImg.setImage(loadImage(firstVariant.getImagePath(), 400, 400));
                }

                selectedVariantForCart = firstVariant;
            }
        });



        // Select first color by default
        if (!variantsByColor.isEmpty() && !colorBox.getChildren().isEmpty()) {
            ((RadioButton) colorBox.getChildren().get(0)).setSelected(true);
        }

        // Add to cart button
        Button addToCartBtn = new Button("Add to Cart");
        addToCartBtn.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-background-color: #2ecc71; -fx-text-fill: white; -fx-padding: 12 24;");
        addToCartBtn.setDisable(true);

        sizeGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            addToCartBtn.setDisable(newToggle == null);
        });

        addToCartBtn.setOnAction(e -> {
            if (selectedVariantForCart != null) {
                int userId = currentUser.getUserId();
                if (userId > 0) {
                    boolean added = cartManager.addToCart(userId, selectedVariantForCart.getVariantId(), 1);
                    if (added) {
                        showNotification("✓ Added to cart successfully!");
                        updateCartCount();
                        detailsStage.close();
                        if (currentProducts != null && !currentProducts.isEmpty()) {
                            displayProducts(currentProducts, mainStage.getWidth());
                        }
                    } else {
                        showAlert("Failed to add to cart. Please try again.");
                    }
                } else {
                    showAlert("Invalid user ID. Please log in again.");
                }
            } else {
                showAlert("Please select a size first!");
            }
        });

        // Size chart (same as your original code)
        Label sizeChartLabel = new Label("Size Chart ▼");
        sizeChartLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-cursor: hand;");

        TableView<SizeChartEntry> sizeChartTable = new TableView<>();
        sizeChartTable.setVisible(false);

        TableColumn<SizeChartEntry, String> colSize = new TableColumn<>("Size");
        colSize.setCellValueFactory(new PropertyValueFactory<>("size"));

        TableColumn<SizeChartEntry, String> colChest = new TableColumn<>("Chest (in)");
        colChest.setCellValueFactory(new PropertyValueFactory<>("chest"));

        TableColumn<SizeChartEntry, String> colWaist = new TableColumn<>("Waist (in)");
        colWaist.setCellValueFactory(new PropertyValueFactory<>("waist"));

        sizeChartTable.getColumns().addAll(colSize, colChest, colWaist);

        sizeChartTable.setItems(FXCollections.observableArrayList(
                new SizeChartEntry("S", "34-36", "28-30"),
                new SizeChartEntry("M", "38-40", "32-34"),
                new SizeChartEntry("L", "42-44", "36-38"),
                new SizeChartEntry("XL", "46-48", "40-42")
        ));

        sizeChartLabel.setOnMouseClicked(e -> {
            boolean visible = sizeChartTable.isVisible();
            sizeChartTable.setVisible(!visible);
            sizeChartLabel.setText(visible ? "Size Chart ▼" : "Size Chart ▲");
        });

        // Assemble product details
        VBox variantSection = new VBox(10, colorLabel, colorBox, sizeLabel, sizeBox);
        variantSection.setPadding(new Insets(10, 0, 10, 0));

        VBox sizeChartSection = new VBox(10, sizeChartLabel, sizeChartTable);
        sizeChartSection.setPadding(new Insets(10, 0, 10, 0));

        productDetails.getChildren().addAll(
                nameLbl, priceLbl, descLbl,
                variantSectionLabel, variantSection,
                sizeChartSection,
                addToCartBtn
        );

        productHeader.getChildren().addAll(bigImg, productDetails);
        content.getChildren().addAll(productHeader);
        scrollPane.setContent(content);
        root.setCenter(scrollPane);

        Scene scene = new Scene(root, 1000, 700);
        detailsStage.setScene(scene);
        detailsStage.show();
    }


    // -----------------------------
    // Safe Image Loading
    // -----------------------------
    // -----------------------------
// Safe Image Loading from D: Drive
// -----------------------------
    private Image loadImage(String path, double width, double height) {
        File f = new File("D:\\ZAF\\images\\men_kurta_cream.jpeg");
        System.out.println("Cream image exists: " + f.exists());

        try {
            if (path == null || path.isBlank()) {
                return new Image(
                        new File("D:\\ZAF\\images\\placeholder.jpeg").toURI().toString(),
                        width, height, true, true
                );

            }

            // Normalize path
            path = path.replace("/", "\\");
            if (path.startsWith("\\") || path.startsWith("images\\")) {
                path = path.replaceFirst("images\\\\", "");
            }

            File imgFile = new File("D:\\ZAF\\images\\" + path);

            if (imgFile.exists()) {
                return new Image(imgFile.toURI().toString(), width, height, true, true);
            }

            System.out.println("Image not found: " + imgFile.getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // fallback image
        return new Image(
                new File("D:\\\\ZAF\\\\images\\\\placeholder.jpeg")
                        .toURI().toString(),
                width, height, true, true
        );
    }



    private void applyHoverZoom(ImageView img, double scaleFactor, int durationMillis) {
        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(durationMillis), img);
        scaleUp.setToX(scaleFactor);
        scaleUp.setToY(scaleFactor);

        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(durationMillis), img);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);

        img.setOnMouseEntered(e -> { scaleDown.stop(); scaleUp.playFromStart(); });
        img.setOnMouseExited(e -> { scaleUp.stop(); scaleDown.playFromStart(); });
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showNotification(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    // -----------------------------
    // Database Methods (products/variants)
    // -----------------------------
    public ObservableList<Product> getAllProducts() {
        ObservableList<Product> list = FXCollections.observableArrayList();
        String sql = "SELECT p.product_id, p.name, p.base_price, p.description, p.fabric_type, p.status, p.image_path, " +
                "p.category_id, c.name AS category_name, p.supplier_id, s.name AS supplier_name " +
                "FROM Products p " +
                "LEFT JOIN Category c ON p.category_id = c.category_id " +
                "LEFT JOIN Supplier s ON p.supplier_id = s.supplier_id " +
                "WHERE p.status = 'Active'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Product(
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getDouble("base_price"),
                        rs.getString("description"),
                        rs.getString("fabric_type"),
                        rs.getString("status"),
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getInt("supplier_id"),
                        rs.getString("supplier_name"),
                        rs.getString("image_path")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public ObservableList<Product> searchProductsDB(String keyword) {
        ObservableList<Product> list = FXCollections.observableArrayList();
        String sql = "SELECT p.product_id, p.name, p.base_price, p.description, p.fabric_type, p.status, p.image_path, " +
                "p.category_id, c.name AS category_name, p.supplier_id, s.name AS supplier_name " +
                "FROM Products p " +
                "LEFT JOIN Category c ON p.category_id = c.category_id " +
                "LEFT JOIN Supplier s ON p.supplier_id = s.supplier_id " +
                "WHERE p.status = 'Active' AND p.name LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Product(
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getDouble("base_price"),
                        rs.getString("description"),
                        rs.getString("fabric_type"),
                        rs.getString("status"),
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getInt("supplier_id"),
                        rs.getString("supplier_name"),
                        rs.getString("image_path")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    private List<ProductVariant> getVariantsByProductId(int productId) {

        // ✅ Return cached result if exists
        if (variantCache.containsKey(productId)) {
            System.out.println("Returning cached variants for product ID: " + productId);
            return variantCache.get(productId);
        }

        List<ProductVariant> variants = new ArrayList<>();

        String sql = """
        SELECT variant_id, product_id, color, size, price, discount_price,
               quantity_in_stock, image_path
        FROM ProductVariant
        WHERE product_id = ?
    """; // Removed "quantity_in_stock > 0" to include all variants

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductVariant v = new ProductVariant(
                            rs.getInt("variant_id"),
                            rs.getInt("product_id"),
                            rs.getString("size"),
                            rs.getString("color"),
                            rs.getDouble("price"),
                            rs.getDouble("discount_price"),
                            rs.getInt("quantity_in_stock"),
                            rs.getString("image_path")
                    );

                    // ✅ Debug info
                    System.out.println("Fetched Variant -> ID: " + v.getVariantId()
                            + ", Color: " + v.getColor()
                            + ", Size: " + v.getSize()
                            + ", Stock: " + v.getQuantityInStock()
                            + ", Image: " + v.getImagePath());

                    variants.add(v);
                }
            }

            // ✅ Cache the result
            variantCache.put(productId, variants);

        } catch (SQLException e) {
            e.printStackTrace();
        }

        // ✅ Extra debug if list is empty
        if (variants.isEmpty()) {
            System.out.println("No variants found for product ID: " + productId);
        }

        return variants;
    }

    // -----------------------------
    // Sorting
    // -----------------------------
    private void applySorting(String type) {
        switch (type) {
            case "Alphabetical (A → Z)":
                FXCollections.sort(currentProducts, Comparator.comparing(Product::getName));
                break;
            case "Alphabetical (Z → A)":
                FXCollections.sort(currentProducts, Comparator.comparing(Product::getName).reversed());
                break;
            case "Price (Low → High)":
                FXCollections.sort(currentProducts, Comparator.comparing(Product::getBasePrice));
                break;
            case "Price (High → Low)":
                FXCollections.sort(currentProducts, Comparator.comparing(Product::getBasePrice).reversed());
                break;
            case "Popularity":
                FXCollections.shuffle(currentProducts);
                break;
        }
        displayProducts(currentProducts, 1000); // Use default width for re-display
    }

    // -----------------------------
    // Footer Counts
    // -----------------------------
    private void updateFooterCounts() {
        if (footerWishlistCountLabel != null) {
            footerWishlistCountLabel.setText(String.valueOf(wishlistVariantIds.size()));
        }
        updateCartCount();
    }

    private void updateCartCount() {
        if (footerCartCountLabel != null) {
            int cartCount = getCartCountFromDB();
            footerCartCountLabel.setText(String.valueOf(cartCount));
        }
    }

    private int getCartCountFromDB() {
        String sql = "SELECT SUM(quantity) as total FROM Cart WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int userId = currentUser.getUserId();
            if (userId <= 0) return 0;

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    private void filterProductsByPrice(int maxPrice) {
        List<Product> filtered = currentProducts.stream()
                .filter(p -> p.getBasePrice() <= maxPrice)
                .toList();

        ObservableList<Product> filteredList = FXCollections.observableArrayList(filtered);
        displayProducts(filteredList, 1000.0);
    }


    // Inner class for SizeChartEntry
    public static class SizeChartEntry {
        private final String size;
        private final String chest;
        private final String waist;

        public SizeChartEntry(String size, String chest, String waist) {
            this.size = size;
            this.chest = chest;
            this.waist = waist;
        }

        public String getSize() { return size; }
        public String getChest() { return chest; }
        public String getWaist() { return waist; }
    }
    ///returns

    // Add at the top of your class
    private TableView<OrderItemRow> ordersTable;


    private void openMyOrdersWindow() {

        Stage stage = new Stage();
        stage.setTitle("My Orders");

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        TableView<OrderItemRow> table = new TableView<>();
        this.ordersTable = table; // make accessible for updateReturnStatusInUI

        // --- Columns ---
        TableColumn<OrderItemRow, Integer> orderIdCol = new TableColumn<>("Order ID");
        orderIdCol.setCellValueFactory(new PropertyValueFactory<>("orderId"));

        TableColumn<OrderItemRow, String> productCol = new TableColumn<>("Product");
        productCol.setCellValueFactory(new PropertyValueFactory<>("productName"));

        TableColumn<OrderItemRow, String> statusCol = new TableColumn<>("Order Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("orderStatus"));

        TableColumn<OrderItemRow, String> returnStatusCol = new TableColumn<>("Return Status");
        returnStatusCol.setCellValueFactory(new PropertyValueFactory<>("returnStatus"));

        TableColumn<OrderItemRow, Void> actionCol = new TableColumn<>("Action");

        actionCol.setCellFactory(col -> new TableCell<>() {
            private final Button returnBtn = new Button("Return");

            {
                returnBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white;");
                returnBtn.setOnAction(e -> {
                    OrderItemRow row = getTableView().getItems().get(getIndex());
                    openReturnDialog(row.getOrderId(), row.getOrderItemId());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    OrderItemRow row = getTableView().getItems().get(getIndex());

                    boolean canReturn = row.getOrderStatus().equalsIgnoreCase("Completed")
                            && (row.getReturnStatus() == null || row.getReturnStatus().equalsIgnoreCase("No Return"));

                    returnBtn.setDisable(!canReturn);
                    setGraphic(returnBtn);
                }
            }
        });

        table.getColumns().addAll(orderIdCol, productCol, statusCol, returnStatusCol, actionCol);
        table.setItems(loadCustomerOrderItems());

        root.setCenter(table);

        stage.setScene(new Scene(root, 900, 500));
        stage.show();
    }

    private ObservableList<OrderItemRow> loadCustomerOrderItems() {

        ObservableList<OrderItemRow> list = FXCollections.observableArrayList();

        String sql = """
    SELECT 
        o.order_id,
        oi.order_item_id,
        p.name AS product_name,
        o.order_status,
        ISNULL(r.status, 'No Return') AS return_status
    FROM Orders o
    JOIN Order_Item oi ON o.order_id = oi.order_id
    JOIN ProductVariant pv ON oi.variant_id = pv.variant_id
    JOIN Products p ON pv.product_id = p.product_id
    LEFT JOIN Returns r ON oi.order_item_id = r.order_item_id
    WHERE o.user_id = ?  -- add this
    ORDER BY o.order_date DESC
""";


        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, currentUser.getUserId());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new OrderItemRow(
                        rs.getInt("order_id"),
                        rs.getInt("order_item_id"),
                        rs.getString("product_name"),
                        rs.getString("order_status"),
                        rs.getString("return_status")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // --- OrderItemRow class ---
    public static class OrderItemRow {
        private final int orderId;
        private final int orderItemId;
        private final String productName;
        private final String orderStatus;
        private String returnStatus; // NEW

        public OrderItemRow(int orderId, int orderItemId, String productName, String orderStatus, String returnStatus) {
            this.orderId = orderId;
            this.orderItemId = orderItemId;
            this.productName = productName;
            this.orderStatus = orderStatus;
            this.returnStatus = returnStatus;
        }

        public int getOrderId() { return orderId; }
        public int getOrderItemId() { return orderItemId; }
        public String getProductName() { return productName; }
        public String getOrderStatus() { return orderStatus; }
        public String getReturnStatus() { return returnStatus; }
        public void setReturnStatus(String returnStatus) { this.returnStatus = returnStatus; }
    }

    // --- Return Dialog ---
    private void openReturnDialog(int orderId, int orderItemId) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Return Item");

        TextArea reasonArea = new TextArea();
        reasonArea.setPromptText("Enter return reason...");
        reasonArea.setWrapText(true);

        dialog.getDialogPane().setContent(reasonArea);
        ButtonType submit = new ButtonType("Submit", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(submit, ButtonType.CANCEL);
        dialog.setResultConverter(btn -> btn == submit ? reasonArea.getText() : null);

        dialog.showAndWait().ifPresent(reason -> {
            if (reason.isBlank()) {
                showAlert("Return reason is required.");
                return;
            }

            boolean success = org.example.zaf.dao.ReturnsDAO.submitReturn(reason, orderId, orderItemId);
            if (success) {
                showNotification("Return request submitted!");
                updateReturnStatusInUI(orderId, orderItemId, "Pending");
            } else {
                showAlert("Failed to submit return.");
            }
        });
    }

    // --- Update table UI dynamically ---
    private void updateReturnStatusInUI(int orderId, int orderItemId, String status) {
        for (OrderItemRow row : ordersTable.getItems()) {
            if (row.getOrderId() == orderId && row.getOrderItemId() == orderItemId) {
                row.setReturnStatus(status);
                ordersTable.refresh();
                break;
            }
        }
    }

}