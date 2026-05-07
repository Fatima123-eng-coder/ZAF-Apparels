package org.example.zaf;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class LoginPage {

    public void start(Stage stage, Stage authStage) {
        stage.setTitle("Login - ZAF Apparels");

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #FFF3E0, #F7E6C4, #E6D0A3);");

        // Translucent center card
        VBox card = new VBox(15);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30));
        card.setMaxWidth(400);
        card.setStyle(
                "-fx-background-color: rgba(255,255,255,0.85);" + // Translucent white
                        "-fx-background-radius: 18;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 25, 0.2, 0, 6);"
        );

        // Back button
        Button backBtn = new Button("← Back");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #4E342E; -fx-font-size: 14px;");
        backBtn.setOnAction(e -> {
            stage.close();
            authStage.show();
        });

        Label title = new Label("Login");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #4E342E;");

        TextField email = new TextField();
        email.setPromptText("Email");
        email.setMaxWidth(300);

        PasswordField pass = new PasswordField();
        pass.setPromptText("Password");
        pass.setMaxWidth(300);

        Button loginBtn = new Button("Login");
        loginBtn.setStyle("-fx-background-color: #4E342E; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 8 18; -fx-background-radius: 6;");
        loginBtn.setOnAction(e -> {
            // Replace with actual User.login() logic
            User user = User.login(email.getText(), pass.getText());
            if (user == null) {
                showAlert(Alert.AlertType.ERROR, "Email or password incorrect!");
                return;
            }
            stage.close();
            switch (user.getRoleId()) {
             case 1 -> AdminDashboard.showDashboard(new Stage(), user);
                case 2 -> new CustomerDashboard(user, new Stage()).show(new Stage());
                case 3 -> new DeliveryBoyDashboard(user.getUserId()).show(new Stage());
            }
        });

        Text signupLink = new Text("Don't have an account? Sign Up");
        signupLink.setStyle("-fx-fill: blue; -fx-underline: true; -fx-cursor: hand;");
        signupLink.setOnMouseClicked(e -> {
            stage.close();
            new SignupPage().start(new Stage(), authStage);
        });

        card.getChildren().addAll(backBtn, title, email, pass, loginBtn, signupLink);
        root.getChildren().add(card);

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true); // Full screen
        stage.show();
    }

    private void showAlert(Alert.AlertType type, String msg) {
        Alert a = new Alert(type);
        a.setContentText(msg);
        a.show();
    }
}
