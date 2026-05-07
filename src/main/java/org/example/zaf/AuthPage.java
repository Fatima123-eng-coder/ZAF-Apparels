package org.example.zaf;


import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AuthPage extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("ZAF Apparels - Welcome");

        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #E3F2FD, #BBDEFB);");

        Button loginBtn = new Button("Login");
        loginBtn.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-background-color: #4CAF50;" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 10 20;" +
                        "-fx-background-radius: 8;"
        );
        loginBtn.setOnAction(e -> {
            Stage loginStage = new Stage();
            new LoginPage().start(loginStage, stage); // pass current stage as authStage
            stage.close();
        });


        Button signUpBtn = new Button("Sign Up");
        signUpBtn.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-background-color: #E53935;" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 10 20;" +
                        "-fx-background-radius: 8;"
        );
        signUpBtn.setOnAction(e -> {
            Stage signupStage = new Stage();
            new SignupPage().start(signupStage, stage); // pass current stage
            stage.close();
        });

        root.getChildren().addAll(loginBtn, signUpBtn);

        Scene scene = new Scene(root, 500, 400);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) { launch(); }
}
