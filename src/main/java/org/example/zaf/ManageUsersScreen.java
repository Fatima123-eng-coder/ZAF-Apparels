package org.example.zaf;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class ManageUsersScreen {

    private TableView<User> table;
    private ObservableList<User> userList = FXCollections.observableArrayList();

    private TextField searchField;
    private ComboBox<String> roleFilter;
  //  private ComboBox<String> statusFilter;

    UserDAO userDAO = new UserDAO();

    // -------------------------------------------------
    // START UI
    // -------------------------------------------------
    public void start(Stage stage) {

        // ----------- TOP FILTER BAR -----------
        searchField = new TextField();
        searchField.setPromptText("Search user name...");
        searchField.textProperty().addListener((obs, oldV, newV) -> loadFilteredUsers());

        RoleDAO roleDAO = new RoleDAO();

        roleFilter = new ComboBox<>();
        roleFilter.getItems().add("All Roles");
        roleFilter.getItems().addAll(roleDAO.getRoleNames());
        roleFilter.setValue("All Roles");

        roleFilter.setOnAction(e -> loadFilteredUsers());
/*
       statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All", "Active", "Inactive");
        statusFilter.setValue("All");
        statusFilter.setOnAction(e -> loadFilteredUsers());
*/
        HBox filterBar = new HBox(12, searchField, roleFilter);
        filterBar.setPadding(new Insets(10));


        // ----------- TABLE VIEW -----------
        table = new TableView<>();

        TableColumn<User, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("userId"));

        TableColumn<User, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<User, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phoneNo"));

        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("roleName"));

        table.getColumns().addAll(idCol, nameCol, emailCol, phoneCol, roleCol);

        loadFilteredUsers();


        // ----------- BUTTON BAR -----------
        Button addBtn = new Button("Add User");
        addBtn.setOnAction(e -> openAddUser(stage));

        Button editBtn = new Button("Edit User");
        editBtn.setOnAction(e -> openEditUser(stage));

        Button deleteBtn = new Button("Delete User");
        deleteBtn.setOnAction(e -> deleteUser());

        HBox btnBar = new HBox(12, addBtn, editBtn, deleteBtn);
        btnBar.setPadding(new Insets(10));


        // ----------- LAYOUT -----------
        BorderPane root = new BorderPane();
        root.setTop(filterBar);
        root.setCenter(table);
        root.setBottom(btnBar);

        Scene scene = new Scene(root, 900, 550);
        stage.setTitle("Manage Users");
        stage.setScene(scene);
        stage.show();
    }


    // -------------------------------------------------
    // LOAD USERS WITH FILTERS
    // -------------------------------------------------
    private void loadFilteredUsers() {
        String keyword = searchField.getText().trim();
        String roleName = roleFilter.getValue();
       // String status = statusFilter.getValue();

        userList = userDAO.getFilteredUsers(keyword, roleName);
        table.setItems(userList);
    }


    // -------------------------------------------------
    // ADD USER
    // -------------------------------------------------


        private void openAddUser(Stage parent) {
            UserForm form = new UserForm();
            form.openForm(parent, true, null,
                    (name, email, phone, password, roleId,gender,dob) -> {

                        userDAO.insertUser(name, email, phone, password, roleId,gender,dob);
                        loadFilteredUsers();
                    });
        }



    // -------------------------------------------------
    // EDIT USER
    // -------------------------------------------------
    private void openEditUser(Stage parent) {
        User selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("Select a user to edit.");
            return;
        }


        UserForm form = new UserForm();
        form.openForm(parent, false, selected,
                (name, email, phone, password, roleId,gender,dob) -> {

                    userDAO.updateUser(selected.getUserId(), name, email, phone, password, roleId,gender,dob);
                });
    }


    // -------------------------------------------------
    // DELETE USER
    // -------------------------------------------------
    private void deleteUser() {
        User selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("Select a user to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setHeaderText("Delete User?");
        confirm.setContentText("User: " + selected.getName());

        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) {
                userDAO.deleteUser(selected.getUserId());
                loadFilteredUsers();
            }
        });
    }


    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setContentText(msg);
        a.show();
    }
}
