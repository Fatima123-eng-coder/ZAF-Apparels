package org.example.zaf;

import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * Simple Wishlist Window that shows items and allows remove / add to cart.
 */
public class WishlistWindow {
    private final ObservableList<WishlistItem> items;
    private final IntConsumer onRemoved; // accepts wishlistId
    private final Consumer<Integer> onViewProduct; // accepts productId

    public WishlistWindow(ObservableList<WishlistItem> items, IntConsumer onRemoved, Consumer<Integer> onViewProduct) {
        this.items = items;
        this.onRemoved = onRemoved;
        this.onViewProduct = onViewProduct;
    }



    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Wishlist");

        TableView<WishlistItem> table = new TableView<>();
        TableColumn<WishlistItem, Integer> colId = new TableColumn<>("#");
        colId.setCellValueFactory(new PropertyValueFactory<>("wishlistId"));
        TableColumn<WishlistItem, String> colProduct = new TableColumn<>("Product");
        colProduct.setCellValueFactory(new PropertyValueFactory<>("productName"));
        TableColumn<WishlistItem, String> colVariant = new TableColumn<>("Variant");
        colVariant.setCellValueFactory(new PropertyValueFactory<>("color"));
        TableColumn<WishlistItem, String> colSize = new TableColumn<>("Size");
        colSize.setCellValueFactory(new PropertyValueFactory<>("size"));
        TableColumn<WishlistItem, Double> colPrice = new TableColumn<>("Price");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));

        table.getColumns().addAll(colId, colProduct, colVariant, colSize, colPrice);
        table.setItems(items);

        Button removeBtn = new Button("Remove");
        removeBtn.setOnAction(e -> {
            WishlistItem sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            // delete from DB
            String sql = "DELETE FROM Wishlist WHERE wishlist_id=?";
            try (java.sql.Connection con = DBConnection.getConnection();
                 java.sql.PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, sel.getWishlistId());
                ps.executeUpdate();
                if (onRemoved != null) onRemoved.accept(sel.getWishlistId());
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        Button addToCart = new Button("Add to Cart");
        addToCart.setOnAction(e -> {
            WishlistItem sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            // add to cart by variant id
            CartManager cm = new CartManager(null);
            cm.addToCart(sel.getProductId(), sel.getVariantId(), 1);
            // Optionally remove from wishlist
        });

        Button viewProduct = new Button("View Product");
        viewProduct.setOnAction(e -> {
            WishlistItem sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            if (onViewProduct != null) onViewProduct.accept(sel.getProductId());
        });

        HBox actions = new HBox(10, removeBtn, addToCart, viewProduct);
        actions.setPadding(new Insets(10));
        actions.setAlignment(Pos.CENTER_RIGHT);

        BorderPane root = new BorderPane();
        root.setCenter(table);
        root.setBottom(actions);

        Scene scene = new Scene(root, 700, 400);
        stage.setScene(scene);
        stage.show();
    }
}
