package org.example.zaf;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.Date;

public class UserForm {

    public interface UserFormCallback {
        void onSave(String name, String email, String phone, String password,
                    int roleId, String gender, Date dob);
    }

    private final RoleDAO roleDAO = new RoleDAO();

    public void openForm(Stage parentStage, boolean isNew, User user, UserFormCallback callback) {
        Stage window = new Stage();
        window.setTitle(isNew ? "Add User" : "Edit User");
        window.initModality(Modality.APPLICATION_MODAL);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(10);
        grid.setHgap(10);

        Label nameLabel = new Label("Name:");
        TextField nameField = new TextField();

        Label emailLabel = new Label("Email:");
        TextField emailField = new TextField();

        Label phoneLabel = new Label("Phone:");
        TextField phoneField = new TextField();

        Label passLabel = new Label("Password:");
        PasswordField passField = new PasswordField();

        Label roleLabel = new Label("Role:");
        ComboBox<Role> roleBox = new ComboBox<>();
        roleBox.getItems().addAll(roleDAO.getAllRoles());

        // NEW: Gender
        Label genderLabel = new Label("Gender:");
        ComboBox<String> genderBox = new ComboBox<>();
        genderBox.getItems().addAll("Male", "Female", "Other");

        // NEW: DOB
        Label dobLabel = new Label("Date of Birth:");
        DatePicker dobPicker = new DatePicker();

        // Add to grid
        grid.add(nameLabel, 0, 0); grid.add(nameField, 1, 0);
        grid.add(emailLabel, 0, 1); grid.add(emailField, 1, 1);
        grid.add(phoneLabel, 0, 2); grid.add(phoneField, 1, 2);
        grid.add(passLabel, 0, 3); grid.add(passField, 1, 3);
        grid.add(roleLabel, 0, 4); grid.add(roleBox, 1, 4);
        grid.add(genderLabel, 0, 5); grid.add(genderBox, 1, 5);
        grid.add(dobLabel, 0, 6); grid.add(dobPicker, 1, 6);

        if (!isNew && user != null) {
            nameField.setText(user.getName());
            emailField.setText(user.getEmail());
            phoneField.setText(user.getPhoneNo());

            for (Role r : roleBox.getItems()) {
                if (r.getRoleId() == user.getRoleId()) {
                    roleBox.setValue(r);
                    break;
                }
            }

            // NEW: Gender & DOB load
            if (user.getGender() != null)
                genderBox.setValue(user.getGender());

            if (user.getDob() != null)
                dobPicker.setValue(user.getDob().toLocalDate());
        }

        Button saveBtn = new Button("Save");
        grid.add(saveBtn, 1, 7);

        saveBtn.setOnAction(e -> {
            String name = nameField.getText();
            String email = emailField.getText();
            String phone = phoneField.getText();
            String password = passField.getText();
            Role selectedRole = roleBox.getValue();
            String gender = genderBox.getValue();
            Date dob = (dobPicker.getValue() != null)
                    ? Date.valueOf(dobPicker.getValue())
                    : null;

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() ||
                    selectedRole == null || gender == null || dob == null) {

                showAlert("All fields except password (in edit mode) are required.");
                return;
            }

            if (isNew && password.isEmpty()) {
                showAlert("Password is required for new users.");
                return;
            }

            callback.onSave(name, email, phone, password,
                    selectedRole.getRoleId(), gender, dob);

            window.close();
        });

        Scene scene = new Scene(grid, 450, 430);
        window.setScene(scene);
        window.show();
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
