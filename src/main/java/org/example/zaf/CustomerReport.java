package org.example.zaf;

import com.itextpdf.text.*;
import com.itextpdf.text.Font;
import com.itextpdf.text.pdf.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.*;
import java.text.DecimalFormat;

public class CustomerReport {

    private TableView<CustomerData> table = new TableView<>();
    private ObservableList<CustomerData> customerList = FXCollections.observableArrayList();

    // Summary labels
    private Label totalCustomersLabel = new Label("0");
    private Label totalOrdersLabel = new Label("0");
    private Label totalSpentLabel = new Label("0");

    public void start(Stage stage) {
        stage.setTitle("Customer Report - ZAF Apparels");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #f3f3f3, #e0e0e0);");

        // HEADER
        Label title = new Label("Customer Report");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #333;");
        VBox topBanner = new VBox(title);
        topBanner.setAlignment(Pos.CENTER);
        topBanner.setPadding(new Insets(10));

        // BUTTONS
        Button loadBtn = new Button("Load Customers");
        loadBtn.setStyle("-fx-background-color: #5c6bc0; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 14; -fx-background-radius: 10;");
        HBox topBox = new HBox(15, loadBtn);
        topBox.setPadding(new Insets(15));
        topBox.setAlignment(Pos.CENTER_LEFT);

        // SUMMARY CARDS
        HBox cards = new HBox(15,
                createCard("Total Customers", totalCustomersLabel, "#ffd54f"),
                createCard("Total Orders", totalOrdersLabel, "#4db6ac"),
                createCard("Total Spent (Rs)", totalSpentLabel, "#7986cb")
        );
        cards.setAlignment(Pos.CENTER);
        cards.setPadding(new Insets(10));

        // TABLE
        setupTable();

        VBox centerPanel = new VBox(10, topBanner, topBox, cards, table);
        centerPanel.setPadding(new Insets(15));
        centerPanel.setAlignment(Pos.TOP_CENTER);
        root.setCenter(centerPanel);

        // FOOTER BUTTONS
        Button pdfBtn = new Button("Export PDF");
        Button excelBtn = new Button("Export Excel");
        Button printBtn = new Button("Print");
        for (Button b : new Button[]{pdfBtn, excelBtn, printBtn}) {
            b.setStyle("-fx-background-color: #5c6bc0; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 8;");
        }
        HBox bottomBar = new HBox(10, pdfBtn, excelBtn, printBtn);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.setPadding(new Insets(12));
        root.setBottom(bottomBar);

        Scene scene = new Scene(root, 1000, 650);
        stage.setScene(scene);
        stage.show();

        // ACTIONS
        loadBtn.setOnAction(e -> loadCustomers());
        pdfBtn.setOnAction(e -> exportPDF());
        excelBtn.setOnAction(e -> exportExcel());
        printBtn.setOnAction(e -> printTable());
    }

    private VBox createCard(String title, Label valueLabel, String color) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: linear-gradient(to bottom right, " + color + ", white);" +
                "-fx-background-radius: 15;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 8,0,0,2);");
        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #333;");
        valueLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #222;");
        card.getChildren().addAll(lblTitle, valueLabel);
        return card;
    }

    private void setupTable() {
        TableColumn<CustomerData, String> nameCol = new TableColumn<>("Customer Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<CustomerData, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<CustomerData, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<CustomerData, Integer> totalOrdersCol = new TableColumn<>("Total Orders");
        totalOrdersCol.setCellValueFactory(new PropertyValueFactory<>("totalOrders"));

        TableColumn<CustomerData, Double> totalSpentCol = new TableColumn<>("Total Spent");
        totalSpentCol.setCellValueFactory(new PropertyValueFactory<>("totalSpent"));

        table.getColumns().addAll(nameCol, emailCol, phoneCol, totalOrdersCol, totalSpentCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void loadCustomers() {
        customerList.clear();
        int totalCustomers = 0;
        int totalOrdersCount = 0;
        double totalSpentAmount = 0;

        String query = "SELECT u.name, u.email, u.phone_no, " +
                "COUNT(o.order_id) AS total_orders, " +
                "COALESCE(SUM(o.final_amount), 0) AS total_spent " +
                "FROM Users u " +
                "LEFT JOIN Orders o ON u.user_id = o.user_id " +
                "GROUP BY u.name, u.email, u.phone_no " +
                "ORDER BY total_spent DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                CustomerData c = new CustomerData(
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone_no"),
                        rs.getInt("total_orders"),
                        rs.getDouble("total_spent")
                );
                customerList.add(c);
                totalCustomers++;
                totalOrdersCount += c.getTotalOrders();
                totalSpentAmount += c.getTotalSpent();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        table.setItems(customerList);

        totalCustomersLabel.setText(String.valueOf(totalCustomers));
        totalOrdersLabel.setText(String.valueOf(totalOrdersCount));
        totalSpentLabel.setText(String.format("%.2f", totalSpentAmount));
    }

    private void exportPDF() {
        if (customerList.isEmpty()) { showAlert("No data to export!"); return; }

        File file = chooseFile("Save PDF File", "*.pdf", "CustomerReport.pdf");
        if (file == null) return;

        try {
            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream(file));
            doc.open();

            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            doc.add(new Paragraph("Customer Report - ZAF Apparels", headerFont));
            doc.add(new Paragraph("\n"));

            PdfPTable pdfTable = new PdfPTable(table.getColumns().size());
            pdfTable.setWidthPercentage(100);

            for (TableColumn<?, ?> col : table.getColumns()) {
                pdfTable.addCell(new PdfPCell(new Phrase(col.getText(), headerFont)));
            }

            DecimalFormat df = new DecimalFormat("#.00");
            for (CustomerData c : customerList) {
                pdfTable.addCell(new PdfPCell(new Phrase(c.getName(), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(c.getEmail(), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(c.getPhone(), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(String.valueOf(c.getTotalOrders()), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(df.format(c.getTotalSpent()), cellFont)));
            }

            doc.add(pdfTable);
            doc.close();
            Desktop.getDesktop().open(file);
            showAlert("PDF exported successfully!\nSaved at: " + file.getAbsolutePath());

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error exporting PDF!");
        }
    }

    private void exportExcel() {
        if (customerList.isEmpty()) { showAlert("No data to export!"); return; }

        File file = chooseFile("Save Excel File", "*.xlsx", "CustomerReport.xlsx");
        if (file == null) return;

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Customer Report");

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < table.getColumns().size(); i++) {
                headerRow.createCell(i).setCellValue(table.getColumns().get(i).getText());
            }

            for (int i = 0; i < customerList.size(); i++) {
                CustomerData c = customerList.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(c.getName());
                row.createCell(1).setCellValue(c.getEmail());
                row.createCell(2).setCellValue(c.getPhone());
                row.createCell(3).setCellValue(c.getTotalOrders());
                row.createCell(4).setCellValue(c.getTotalSpent());
            }

            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }

            Desktop.getDesktop().open(file);
            showAlert("Excel exported successfully!\nSaved at: " + file.getAbsolutePath());

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error exporting Excel!");
        }
    }

    private File chooseFile(String title, String extFilter, String defaultName) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(extFilter + " Files", extFilter));
        chooser.setInitialFileName(defaultName);
        return chooser.showSaveDialog(table.getScene().getWindow());
    }

    private void printTable() {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(table.getScene().getWindow())) {
            boolean success = job.printPage(table);
            if (success) job.endJob();
        }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.show();
    }

    // ===== CUSTOMER DATA CLASS =====
    public static class CustomerData {
        private String name;
        private String email;
        private String phone;
        private int totalOrders;
        private double totalSpent;

        public CustomerData(String name, String email, String phone, int totalOrders, double totalSpent) {
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.totalOrders = totalOrders;
            this.totalSpent = totalSpent;
        }

        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public int getTotalOrders() { return totalOrders; }
        public double getTotalSpent() { return totalSpent; }
    }
}
