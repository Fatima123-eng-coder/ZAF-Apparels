

package org.example.zaf;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * CartManager: handles cart UI and all cart/order related DB operations.
 * Uses ProductVariant.quantity_in_stock for stock checks/updates.
 */
public class CartManager {

    private final User currentUser;
    private Label subtotalLabel;

    public CartManager(User user) {
        this.currentUser = user;
    }

    // -----------------------------
    // Get cart items for current user
    // -----------------------------
    public ObservableList<CartItem> getCartItems() {
        ObservableList<CartItem> list = FXCollections.observableArrayList();
        String sql = "SELECT c.variant_id, c.quantity, pv.color, pv.size, pv.price, p.name AS product_name " +
                "FROM Cart c " +
                "JOIN ProductVariant pv ON pv.variant_id = c.variant_id " +
                "JOIN Products p ON p.product_id = pv.product_id " +
                "WHERE c.user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

// Instead of currentUser.getRoleId(), use currentUser.getUserId()
            ps.setInt(1, currentUser.getUserId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new CartItem(
                        rs.getInt("variant_id"),
                        rs.getString("product_name"),
                        rs.getString("color") + " / " + rs.getString("size"),
                        rs.getDouble("price"),
                        rs.getInt("quantity")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // -----------------------------
    // Get cart items using existing connection (for confirm order transaction)
    // -----------------------------
    public ObservableList<CartItem> getCartItems(Connection con, int userId) {
        ObservableList<CartItem> list = FXCollections.observableArrayList();
        String sql = "SELECT c.variant_id, c.quantity, pv.color, pv.size, pv.price, p.name AS product_name " +
                "FROM Cart c " +
                "JOIN ProductVariant pv ON pv.variant_id = c.variant_id " +
                "JOIN Products p ON p.product_id = pv.product_id " +
                "WHERE c.user_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new CartItem(
                        rs.getInt("variant_id"),
                        rs.getString("product_name"),
                        rs.getString("color") + " / " + rs.getString("size"),
                        rs.getDouble("price"),
                        rs.getInt("quantity")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // -----------------------------
    // Add to cart (insert or update)
    // -----------------------------
    public boolean addToCart(int userId, int variantId, int quantity) {
        String checkSql = "SELECT quantity FROM Cart WHERE user_id=? AND variant_id=?";
        String insertSql = "INSERT INTO Cart (user_id, variant_id, quantity) VALUES (?,?,?)";
        String updateSql = "UPDATE Cart SET quantity = quantity + ? WHERE user_id=? AND variant_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement psCheck = con.prepareStatement(checkSql)) {

            psCheck.setInt(1, userId);
            psCheck.setInt(2, variantId);
            ResultSet rs = psCheck.executeQuery();

            if (rs.next()) {
                try (PreparedStatement psUpd = con.prepareStatement(updateSql)) {
                    psUpd.setInt(1, quantity);
                    psUpd.setInt(2, userId);
                    psUpd.setInt(3, variantId);
                    psUpd.executeUpdate();
                }
            } else {
                try (PreparedStatement psIns = con.prepareStatement(insertSql)) {
                    psIns.setInt(1, userId);
                    psIns.setInt(2, variantId);
                    psIns.setInt(3, quantity);
                    psIns.executeUpdate();
                }
            }
            return true; // success
        } catch (Exception e) {
            e.printStackTrace();
            return false; // failure
        }
    }


    // -----------------------------
    // Update cart quantity (absolute set)
    // -----------------------------
    public void updateCartQuantity(int variantId, int change) {
        String getSql = "SELECT quantity FROM Cart WHERE user_id=? AND variant_id=?";
        String updateSql = "UPDATE Cart SET quantity=? WHERE user_id=? AND variant_id=?";
        String deleteSql = "DELETE FROM Cart WHERE user_id=? AND variant_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement psGet = con.prepareStatement(getSql)) {

            psGet.setInt(1, currentUser.getUserId());
            psGet.setInt(2, variantId);
            ResultSet rs = psGet.executeQuery();

            if (rs.next()) {
                int qty = rs.getInt("quantity");
                int newQty = qty + change;
                if (newQty <= 0) {
                    try (PreparedStatement psDel = con.prepareStatement(deleteSql)) {
                        psDel.setInt(1, currentUser.getUserId());
                        psDel.setInt(2, variantId);
                        psDel.executeUpdate();
                    }
                } else {
                    try (PreparedStatement psUpd = con.prepareStatement(updateSql)) {
                        psUpd.setInt(1, newQty);
                        psUpd.setInt(2, currentUser.getUserId());
                        psUpd.setInt(3, variantId);
                        psUpd.executeUpdate();
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // -----------------------------
    // Delete single variant from cart
    // -----------------------------
    public void deleteCartItem(int variantId) {
        String sql = "DELETE FROM Cart WHERE user_id=? AND variant_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, currentUser.getUserId());
            ps.setInt(2, variantId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // -----------------------------
    // Calculate subtotal from cart
    // -----------------------------
    public double calculateSubtotal() {
        double subtotal = 0;
        for (CartItem i : getCartItems()) {
            subtotal += i.getPrice() * i.getQuantity();
        }
        return subtotal;
    }

    // -----------------------------
    // UI: Cart window with checkout button
    // -----------------------------
    public void openCartWindow() {
        Stage stage = new Stage();
        stage.setTitle("My Cart");

        VBox box = new VBox(12);
        box.setPadding(new Insets(15));

        TableView<CartItem> table = new TableView<>();
        table.setItems(getCartItems());

        TableColumn<CartItem, String> nameCol = new TableColumn<>("Product");
        nameCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("productName"));

        TableColumn<CartItem, String> variantCol = new TableColumn<>("Variant");
        variantCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("variant"));

        TableColumn<CartItem, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("price"));

        TableColumn<CartItem, Integer> qtyCol = new TableColumn<>("Qty");
        qtyCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("quantity"));

        // plus column
        TableColumn<CartItem, Void> plusCol = new TableColumn<>("+");
        plusCol.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("+");
            {
                btn.setOnAction(e -> {
                    CartItem item = getTableView().getItems().get(getIndex());
                    updateCartQuantity(item.getVariantId(), 1);
                    table.setItems(getCartItems());
                    subtotalLabel.setText("Subtotal: PKR" + String.format("%.2f", calculateSubtotal()));
                });
            }
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : btn);
            }
        });

        // minus column
        TableColumn<CartItem, Void> minusCol = new TableColumn<>("-");
        minusCol.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("-");
            {
                btn.setOnAction(e -> {
                    CartItem item = getTableView().getItems().get(getIndex());
                    updateCartQuantity(item.getVariantId(), -1);
                    table.setItems(getCartItems());
                    subtotalLabel.setText("Subtotal: PKR" + String.format("%.2f", calculateSubtotal()));
                });
            }
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : btn);
            }
        });

        // delete column
        TableColumn<CartItem, Void> delCol = new TableColumn<>("Delete");
        delCol.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("X");
            {
                btn.setOnAction(e -> {
                    CartItem item = getTableView().getItems().get(getIndex());
                    deleteCartItem(item.getVariantId());
                    table.setItems(getCartItems());
                    subtotalLabel.setText("Subtotal: PKR" + String.format("%.2f", calculateSubtotal()));
                });
            }
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : btn);
            }
        });

        table.getColumns().addAll(nameCol, variantCol, priceCol, qtyCol, plusCol, minusCol, delCol);

        subtotalLabel = new Label("Subtotal: PKR" + String.format("%.2f", calculateSubtotal()));
        subtotalLabel.setStyle("-fx-font-size:16px; -fx-font-weight:bold;");

        Button checkoutBtn = new Button("Checkout");
        checkoutBtn.setStyle("-fx-background-color: #0A84FF; -fx-text-fill: white; -fx-font-size: 14px;");
        checkoutBtn.setOnAction(e -> openCheckoutWindow());

        box.getChildren().addAll(table, subtotalLabel, checkoutBtn);

        stage.setScene(new Scene(box, 700, 450));
        stage.show();
    }

    // -----------------------------
    // CHECK STOCK BEFORE ORDER (uses quantity_in_stock)
    // -----------------------------
    public boolean hasEnoughStock(int userId) {
        String sql = "SELECT c.variant_id, c.quantity, pv.quantity_in_stock " +
                "FROM Cart c JOIN ProductVariant pv ON c.variant_id = pv.variant_id " +
                "WHERE c.user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int cartQty = rs.getInt("quantity");
                int stock = rs.getInt("quantity_in_stock");
                int variantId = rs.getInt("variant_id");
                if (cartQty > stock) {
                    new Alert(Alert.AlertType.ERROR, "Insufficient stock for variant ID: " + variantId).show();
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // -----------------------------
    // REDUCE STOCK AFTER ORDER (uses quantity_in_stock)
    // -----------------------------
    public void reduceStockAfterOrder(int userId, Connection con) throws Exception {
        String selectSql = "SELECT variant_id, quantity FROM Cart WHERE user_id = ?";
        String updateSql = "UPDATE ProductVariant SET quantity_in_stock = quantity_in_stock - ? WHERE variant_id = ?";

        try (PreparedStatement psSel = con.prepareStatement(selectSql)) {
            psSel.setInt(1, userId);
            ResultSet rs = psSel.executeQuery();
            while (rs.next()) {
                int variantId = rs.getInt("variant_id");
                int qty = rs.getInt("quantity");
                try (PreparedStatement psUpd = con.prepareStatement(updateSql)) {
                    psUpd.setInt(1, qty);
                    psUpd.setInt(2, variantId);
                    psUpd.executeUpdate();
                }
            }
        }
    }

    // -----------------------------
    // CLEAR CART (uses provided connection)
    // -----------------------------
    public void clearCart(int userId, Connection con) throws Exception {
        String sql = "DELETE FROM Cart WHERE user_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    // -----------------------------
    // CHECKOUT / CONFIRM ORDER (transactional)
    // -----------------------------
    private void confirmOrder(String name, String street, String city,
                              String postal, String province, String contact,
                              String paymentMethod) {

        int userId = currentUser.getUserId();

        // Check stock first
        if (!hasEnoughStock(userId)) {
            return;
        }

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // 1) Insert address
            String addSql = "INSERT INTO Addresses (street, city, postal_code, province, user_id) VALUES (?,?,?,?,?)";
            int addressId;
            try (PreparedStatement psAdd = con.prepareStatement(addSql, Statement.RETURN_GENERATED_KEYS)) {
                psAdd.setString(1, street);
                psAdd.setString(2, city);
                psAdd.setString(3, postal);
                psAdd.setString(4, province);
                psAdd.setInt(5, userId);
                psAdd.executeUpdate();
                try (ResultSet gk = psAdd.getGeneratedKeys()) {
                    if (gk.next()) addressId = gk.getInt(1);
                    else throw new RuntimeException("Failed to insert address");
                }
            }

            // 2) Calculate subtotal
            double subtotal = 0;
            for (CartItem i : getCartItems(con, userId)) {
                subtotal += i.getPrice() * i.getQuantity();
            }

            // 3) Determine payment and order status
            String paymentStatus;
            String orderStatus = "Pending"; // default

            if ("Cash on Delivery".equalsIgnoreCase(paymentMethod)) {
                paymentStatus = "Unpaid";
            } else {
                paymentStatus = "Paid";
            }

            // 4) Insert order
            String orderSql = "INSERT INTO Orders (shipping_fee, total_amount, payment_method, order_status, final_amount, payment_status, user_id, address_id) " +
                    "VALUES (0.00, ?, ?, ?, ?, ?, ?, ?)";
            int orderId;
            try (PreparedStatement psOrder = con.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                psOrder.setDouble(1, subtotal);                     // total_amount
                psOrder.setString(2, paymentMethod);               // payment_method
                psOrder.setString(3, orderStatus);                 // order_status
                psOrder.setDouble(4, subtotal);                    // final_amount
                psOrder.setString(5, paymentStatus);               // payment_status
                psOrder.setInt(6, userId);
                psOrder.setInt(7, addressId);
                psOrder.executeUpdate();
                try (ResultSet gk = psOrder.getGeneratedKeys()) {
                    if (gk.next()) orderId = gk.getInt(1);
                    else throw new RuntimeException("Failed to insert order");
                }
            }

            // 5) Insert order items
            String itemSql = "INSERT INTO Order_Item (quantity, price_at_time, order_id, variant_id) VALUES (?,?,?,?)";
            try (PreparedStatement psCart = con.prepareStatement(
                    "SELECT variant_id, quantity, (SELECT price FROM ProductVariant pv WHERE pv.variant_id = c.variant_id) AS price " +
                            "FROM Cart c WHERE c.user_id = ?")) {
                psCart.setInt(1, userId);
                ResultSet rs = psCart.executeQuery();
                try (PreparedStatement psItem = con.prepareStatement(itemSql)) {
                    while (rs.next()) {
                        int variantId = rs.getInt("variant_id");
                        int qty = rs.getInt("quantity");
                        double price = rs.getDouble("price");
                        psItem.setInt(1, qty);
                        psItem.setDouble(2, price);
                        psItem.setInt(3, orderId);
                        psItem.setInt(4, variantId);
                        psItem.executeUpdate();
                    }
                }
            }

            // 6) Reduce stock
            reduceStockAfterOrder(userId, con);

            // 7) Insert delivery
            String delSql = "INSERT INTO Delivery (order_id, address_id, user_id) VALUES (?,?,?)";
            try (PreparedStatement psDel = con.prepareStatement(delSql)) {
                psDel.setInt(1, orderId);
                psDel.setInt(2, addressId);
                psDel.setInt(3, userId);
                psDel.executeUpdate();
            }

            // 8) Clear cart
            clearCart(userId, con);

            // Commit transaction
            con.commit();
            new Alert(Alert.AlertType.INFORMATION, "Order Confirmed Successfully! Order ID: " + orderId).show();

        } catch (Exception e) {
            e.printStackTrace();
            try { if (con != null) con.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
            new Alert(Alert.AlertType.ERROR, "Error confirming order: " + e.getMessage()).show();
        } finally {
            try { if (con != null) con.setAutoCommit(true); con.close(); } catch (Exception ignored) {}
        }
    }


    // -----------------------------
    // Checkout UI window (collect address/payment then call confirmOrder)
    // -----------------------------
    public void openCheckoutWindow() {
        Stage stage = new Stage();
        stage.setTitle("Checkout");

        VBox root = new VBox(12);
        root.setPadding(new Insets(15));

        // Shipping fields
        TextField nameField = new TextField(); nameField.setPromptText("Full Name");
        TextField streetField = new TextField(); streetField.setPromptText("Street");
        TextField cityField = new TextField(); cityField.setPromptText("City");
        TextField postalField = new TextField(); postalField.setPromptText("Postal Code");
        TextField provinceField = new TextField(); provinceField.setPromptText("Province");
        TextField contactField = new TextField(); contactField.setPromptText("Contact Number");

        // Payment method combo
        ComboBox<String> paymentBox = new ComboBox<>();
        paymentBox.getItems().addAll("Cash on Delivery", "Card", "Easypaisa", "JazzCash");

        // Payment status label
        Label paymentStatusLabel = new Label("Payment Status: Unpaid");
        paymentStatusLabel.setStyle("-fx-font-weight:bold; -fx-text-fill:blue;");

        // Update payment status dynamically
        paymentBox.setOnAction(e -> {
            String selected = paymentBox.getValue();
            if ("Cash on Delivery".equalsIgnoreCase(selected)) {
                paymentStatusLabel.setText("Payment Status: Unpaid");
                paymentStatusLabel.setStyle("-fx-font-weight:bold; -fx-text-fill:red;");
            } else {
                paymentStatusLabel.setText("Payment Status: Paid");
                paymentStatusLabel.setStyle("-fx-font-weight:bold; -fx-text-fill:green;");
            }
        });

        Label totalLabel = new Label("Total Amount: PKR" + String.format("%.2f", calculateSubtotal()));
        totalLabel.setStyle("-fx-font-size: 16px; -fx-font-weight:bold;");

        // Confirm button
        Button confirmBtn = new Button("Confirm Order");
        confirmBtn.setStyle("-fx-background-color: green; -fx-text-fill:white; -fx-font-size:14px;");
        confirmBtn.setOnAction(e -> {
            // basic validation
            if (streetField.getText().trim().isEmpty() || cityField.getText().trim().isEmpty()) {
                new Alert(Alert.AlertType.ERROR, "Please enter shipping address (street & city).").show();
                return;
            }
            confirmOrder(
                    nameField.getText(),
                    streetField.getText(),
                    cityField.getText(),
                    postalField.getText(),
                    provinceField.getText(),
                    contactField.getText(),
                    paymentBox.getValue()
            );
            stage.close();
        });

        root.getChildren().addAll(
                new Label("Enter Shipping Information"), nameField, streetField, cityField,
                postalField, provinceField, contactField,
                new Label("Payment Method"), paymentBox, paymentStatusLabel,
                totalLabel, confirmBtn
        );

        stage.setScene(new Scene(root, 420, 550));
        stage.show();
    }

    /*public void openCheckoutWindow() {
        Stage stage = new Stage();
        stage.setTitle("Checkout");

        VBox root = new VBox(12);
        root.setPadding(new Insets(15));

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");

        TextField streetField = new TextField();
        streetField.setPromptText("Street");

        TextField cityField = new TextField();
        cityField.setPromptText("City");

        TextField postalField = new TextField();
        postalField.setPromptText("Postal Code");

        TextField provinceField = new TextField();
        provinceField.setPromptText("Province");

        TextField contactField = new TextField();
        contactField.setPromptText("Contact Number");

        ComboBox<String> paymentBox = new ComboBox<>();
        paymentBox.getItems().addAll("Cash on Delivery", "Card", "Easypaisa", "JazzCash");

        Label totalLabel = new Label("Total Amount: PKR" + String.format("%.2f", calculateSubtotal()));
        totalLabel.setStyle("-fx-font-size: 16px; -fx-font-weight:bold;");

        Button confirmBtn = new Button("Confirm Order");
        confirmBtn.setStyle("-fx-background-color: green; -fx-text-fill:white; -fx-font-size:14px;");
        confirmBtn.setOnAction(e -> {
            // basic validation
            if (streetField.getText().trim().isEmpty() || cityField.getText().trim().isEmpty()) {
                new Alert(Alert.AlertType.ERROR, "Please enter shipping address (street & city).").show();
                return;
            }
            confirmOrder(
                    nameField.getText(),
                    streetField.getText(),
                    cityField.getText(),
                    postalField.getText(),
                    provinceField.getText(),
                    contactField.getText(),
                    paymentBox.getValue()
            );
            stage.close();
        });

        root.getChildren().addAll(
                new Label("Enter Shipping Information"), nameField, streetField, cityField,
                postalField, provinceField, contactField,
                new Label("Payment Method"), paymentBox,
                totalLabel, confirmBtn
        );

        stage.setScene(new Scene(root, 420, 520));
        stage.show();
    }*/

}
