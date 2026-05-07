package org.example.zaf;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SignupPage {

    public void start(Stage stage, Stage authStage) { // Pass AuthPage stage
        stage.setTitle("Sign Up - ZAF Apparels");

        // Root StackPane with gradient background
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #FFF3E0, #F7E6C4, #E6D0A3);");

        // Translucent Card
        VBox card = new VBox(15);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30));
        card.setMaxWidth(480);
        card.setStyle(
                "-fx-background-color: rgba(255,255,255,0.85);" + // Translucent white
                        "-fx-background-radius: 18;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 25, 0.2, 0, 6);"
        );

        // Back button to AuthPage
        Button backBtn = new Button("← Back");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #4E342E; -fx-font-size: 14px;");
        backBtn.setOnAction(e -> {
            stage.close();
            authStage.show(); // show AuthPage again
        });

        Label title = new Label("Create Your Account");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #6D4C41;");

        TextField name = field("Full Name");
        TextField email = field("Email");
        TextField phone = field("Phone Number");

        ComboBox<String> genderBox = new ComboBox<>();
        genderBox.getItems().addAll("Male", "Female");
        genderBox.setPromptText("Gender");
        genderBox.setMaxWidth(300);

        DatePicker dobPicker = new DatePicker();
        dobPicker.setPromptText("Date of Birth");
        dobPicker.setMaxWidth(300);

        PasswordField pass = passField("Password");

        ComboBox<String> roles = new ComboBox<>();
        roles.getItems().addAll("Admin", "Customer", "Delivery Boy");
        roles.setValue("Customer");
        roles.setMaxWidth(300);

        Button signUpBtn = new Button("Sign Up");
        signUpBtn.setStyle(buttonStyle("#6D4C41"));
        addHover(signUpBtn, "#6D4C41");

        signUpBtn.setOnAction(e -> processSignup(stage, authStage, name, email, phone, genderBox, dobPicker, pass, roles));

        // Bottom link
        Text loginLink = new Text("Already have an account? Login");
        loginLink.setStyle("-fx-fill: #4E342E; -fx-font-size: 13px; -fx-underline: true; -fx-cursor: hand;");
        loginLink.setOnMouseClicked((MouseEvent e) -> {
            stage.close();
            new LoginPage().start(new Stage(), authStage);
        });

        card.getChildren().addAll(backBtn, title, name, email, phone, genderBox, dobPicker, pass, roles, signUpBtn, loginLink);
        root.getChildren().add(card);

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true); // full screen
        stage.show();
    }

    // -----------------------------------------------------------------
    private void processSignup(Stage stage, Stage authStage, TextField name, TextField email, TextField phone,
                               ComboBox<String> genderBox, DatePicker dobPicker, PasswordField pass,
                               ComboBox<String> roles) {

        if (genderBox.getValue() == null || dobPicker.getValue() == null) {
            show("Please select Gender and Date of Birth", Alert.AlertType.WARNING);
            return;
        }

        int roleId = switch (roles.getValue()) {
            case "Admin" -> 1;
            case "Customer" -> 2;
            default -> 3;
        };

        try (Connection con = DBConnection.getConnection()) {

            if (roleId == 1) {
                PreparedStatement checkAdmin = con.prepareStatement("SELECT COUNT(*) FROM Users WHERE role_id = 1");
                ResultSet rs = checkAdmin.executeQuery();
                if (rs.next() && rs.getInt(1) >= 1) {
                    show("Admin already exists. Only one admin allowed.", Alert.AlertType.ERROR);
                    return;
                }
            }

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Users (name, email, phone_no, gender, DOB, password_hash, role_id) " +
                            "VALUES (?,?,?,?,?,?,?)"
            );

            ps.setString(1, name.getText());
            ps.setString(2, email.getText());
            ps.setString(3, phone.getText());
            ps.setString(4, genderBox.getValue());
            ps.setString(5, dobPicker.getValue().toString());
            ps.setString(6, PasswordUtil.hashPassword(pass.getText()));
            ps.setInt(7, roleId);
            ps.executeUpdate();

            show("Account Created Successfully!", Alert.AlertType.INFORMATION);

            stage.close();       // only close signup stage
            authStage.show();    // go back to AuthPage

        } catch (Exception ex) {
            ex.printStackTrace();
            show("Signup Failed: " + ex.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private TextField field(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setMaxWidth(300);
        tf.setStyle("-fx-background-radius: 10; -fx-padding: 10; -fx-font-size: 15px; -fx-border-color: #A1887F; -fx-border-radius: 10;");
        return tf;
    }

    private PasswordField passField(String prompt) {
        PasswordField pf = new PasswordField();
        pf.setPromptText(prompt);
        pf.setMaxWidth(300);
        pf.setStyle("-fx-background-radius: 10; -fx-padding: 10; -fx-font-size: 15px; -fx-border-color: #A1887F; -fx-border-radius: 10;");
        return pf;
    }

    private String buttonStyle(String color) {
        return "-fx-font-size: 16px; -fx-background-color: " + color + "; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 10 30; -fx-font-weight: bold; -fx-cursor: hand;";
    }

    private void addHover(Button btn, String base) {
        btn.setOnMouseEntered(e -> btn.setStyle(buttonStyle("derive(" + base + ", 18%)")));
        btn.setOnMouseExited(e -> btn.setStyle(buttonStyle(base)));
    }

    private void show(String msg, Alert.AlertType t) {
        Alert a = new Alert(t);
        a.setContentText(msg);
        a.show();
    }
}

