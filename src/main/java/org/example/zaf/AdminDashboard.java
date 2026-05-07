package org.example.zaf;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.zaf.admin.AdminReturnApprovalScreen;

public class AdminDashboard {

    public static void showDashboard(Stage stage, User user) {

        stage.setTitle("Admin Dashboard - ZAF Apparels");

        // ---------- Top Header ----------
        Label title = new Label("Admin Dashboard");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        ToolBar topBar = new ToolBar(title);

        // ---------- Left Menu ----------
        VBox menu = new VBox(15);
        menu.setPadding(new Insets(20));
        menu.setStyle("-fx-background-color: #EFEFEF;");

        Button manageProductsBtn = new Button("Manage Products");
        Button manageOrdersBtn = new Button("View Orders");
        Button returnApprovalBtn = new Button("Return Approvals"); // ✅ NEW
        Button manageDiscountsBtn = new Button("Manage Discounts");
        Button reportsBtn = new Button("Reports & Analytics");

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #d9534f; -fx-text-fill: white;");

        menu.getChildren().addAll(
                manageProductsBtn,
                manageOrdersBtn,
                returnApprovalBtn,   // ✅ Added here
                manageDiscountsBtn,
                reportsBtn,
                logoutBtn
        );

        // ---------- Center Content ----------
        Label welcome = new Label("Welcome, Admin: " + user.getName());
        welcome.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        BorderPane centerPane = new BorderPane();
        centerPane.setPadding(new Insets(20));
        centerPane.setCenter(welcome);

        // ---------- Button Actions ----------

        // Manage Products
        manageProductsBtn.setOnAction(e -> {
            ManageProductsScreen screen = new ManageProductsScreen();
            screen.start(new Stage());
        });

        // View Orders
        manageOrdersBtn.setOnAction(e ->
                new ViewOrderScreen().start(new Stage())
        );

        // ✅ Return Approval Screen
        returnApprovalBtn.setOnAction(e ->
                AdminReturnApprovalScreen.show()
        );

        // Reports
        reportsBtn.setOnAction(e -> {
            ReportsMenu reportsMenu = new ReportsMenu();
            reportsMenu.start(new Stage());
        });

        // Manage Discounts
        manageDiscountsBtn.setOnAction(e -> {
            ManageDiscountsScreen screen = new ManageDiscountsScreen();
            screen.start(new Stage());
        });

        // ---------- Logout ----------
        logoutBtn.setOnAction(e -> {
            try {
                LoginPage loginPage = new LoginPage();
                Stage loginStage = new Stage();
                loginPage.start(loginStage, stage);
                stage.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // ---------- Main Layout ----------
        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setLeft(menu);
        root.setCenter(centerPane);

        Scene scene = new Scene(root, 900, 500);
        stage.setScene(scene);
        stage.show();
    }
}
