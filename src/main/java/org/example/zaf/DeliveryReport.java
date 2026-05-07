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

public class DeliveryReport {

    private TableView<DeliveryData> table = new TableView<>();
    private ObservableList<DeliveryData> deliveryList = FXCollections.observableArrayList();

    // Summary labels
    private Label totalDeliveriesLabel = new Label("0");
    private Label pendingLabel = new Label("0");
    private Label outForDeliveryLabel = new Label("0");
    private Label deliveredLabel = new Label("0");

    public void start(Stage stage) {
        stage.setTitle("Delivery Report - ZAF Apparels");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #f3f3f3, #e0e0e0);");

        // HEADER
        Label title = new Label("Delivery Report");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #333;");
        VBox topBanner = new VBox(title);
        topBanner.setAlignment(Pos.CENTER);
        topBanner.setPadding(new Insets(10));

        // BUTTONS
        Button loadBtn = new Button("Load Deliveries");
        loadBtn.setStyle("-fx-background-color: #5c6bc0; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 14; -fx-background-radius: 10;");
        HBox topBox = new HBox(15, loadBtn);
        topBox.setPadding(new Insets(15));
        topBox.setAlignment(Pos.CENTER_LEFT);

        // SUMMARY CARDS
        HBox cards = new HBox(15,
                createCard("Total Deliveries", totalDeliveriesLabel, "#ffd54f"),
                createCard("Pending", pendingLabel, "#ff8a65"),
                createCard("Out for Delivery", outForDeliveryLabel, "#4db6ac"),
                createCard("Delivered", deliveredLabel, "#7986cb")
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

        Scene scene = new Scene(root, 1100, 650);
        stage.setScene(scene);
        stage.show();

        // ACTIONS
        loadBtn.setOnAction(e -> loadData());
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
        TableColumn<DeliveryData, Integer> deliveryIdCol = new TableColumn<>("Delivery ID");
        deliveryIdCol.setCellValueFactory(new PropertyValueFactory<>("deliveryId"));

        TableColumn<DeliveryData, Integer> orderIdCol = new TableColumn<>("Order ID");
        orderIdCol.setCellValueFactory(new PropertyValueFactory<>("orderId"));

        TableColumn<DeliveryData, String> customerCol = new TableColumn<>("Customer");
        customerCol.setCellValueFactory(new PropertyValueFactory<>("customerName"));

        TableColumn<DeliveryData, String> deliveryBoyCol = new TableColumn<>("Delivery Boy");
        deliveryBoyCol.setCellValueFactory(new PropertyValueFactory<>("deliveryBoyName"));

        TableColumn<DeliveryData, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableColumn<DeliveryData, Timestamp> assignedDateCol = new TableColumn<>("Assigned Date");
        assignedDateCol.setCellValueFactory(new PropertyValueFactory<>("assignedDate"));

        TableColumn<DeliveryData, Timestamp> outForDeliveryDateCol = new TableColumn<>("Out for Delivery");
        outForDeliveryDateCol.setCellValueFactory(new PropertyValueFactory<>("outForDeliveryDate"));

        TableColumn<DeliveryData, Timestamp> deliveryDateCol = new TableColumn<>("Delivered Date");
        deliveryDateCol.setCellValueFactory(new PropertyValueFactory<>("deliveryDate"));

        table.getColumns().addAll(deliveryIdCol, orderIdCol, customerCol, deliveryBoyCol,
                statusCol, assignedDateCol, outForDeliveryDateCol, deliveryDateCol);

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void loadData() {
        deliveryList.clear();
        int total = 0, pending = 0, outFor = 0, delivered = 0;

        String query = "SELECT d.delivery_id, d.order_id, u.name AS customer_name, db.name AS delivery_boy, " +
                "d.status, d.assigned_date, d.out_for_delivery_date, d.date_of_delivery " +
                "FROM Delivery d " +
                "JOIN Orders o ON d.order_id = o.order_id " +
                "JOIN Users u ON o.user_id = u.user_id " +
                "JOIN Users db ON d.user_id = db.user_id " +
                "ORDER BY d.assigned_date DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                DeliveryData d = new DeliveryData(
                        rs.getInt("delivery_id"),
                        rs.getInt("order_id"),
                        rs.getString("customer_name"),
                        rs.getString("delivery_boy"),
                        rs.getString("status"),
                        rs.getTimestamp("assigned_date"),
                        rs.getTimestamp("out_for_delivery_date"),
                        rs.getTimestamp("date_of_delivery")
                );
                deliveryList.add(d);

                total++;
                switch (d.getStatus().toLowerCase()) {
                    case "pending" -> pending++;
                    case "out for delivery" -> outFor++;
                    case "delivered" -> delivered++;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        table.setItems(deliveryList);

        totalDeliveriesLabel.setText(String.valueOf(total));
        pendingLabel.setText(String.valueOf(pending));
        outForDeliveryLabel.setText(String.valueOf(outFor));
        deliveredLabel.setText(String.valueOf(delivered));
    }

    private void exportPDF() {
        if (deliveryList.isEmpty()) { showAlert("No data to export!"); return; }

        File file = chooseFile("Save PDF File", "*.pdf", "DeliveryReport.pdf");
        if (file == null) return;

        try {
            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream(file));
            doc.open();
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            doc.add(new Paragraph("Delivery Report - ZAF Apparels", headerFont));
            doc.add(new Paragraph("\n"));

            PdfPTable pdfTable = new PdfPTable(table.getColumns().size());
            pdfTable.setWidthPercentage(100);

            for (TableColumn<?, ?> col : table.getColumns()) {
                pdfTable.addCell(new PdfPCell(new Phrase(col.getText(), headerFont)));
            }

            for (DeliveryData d : deliveryList) {
                pdfTable.addCell(new PdfPCell(new Phrase(String.valueOf(d.getDeliveryId()), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(String.valueOf(d.getOrderId()), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(d.getCustomerName(), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(d.getDeliveryBoyName(), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(d.getStatus(), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(String.valueOf(d.getAssignedDate()), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(String.valueOf(d.getOutForDeliveryDate()), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(String.valueOf(d.getDeliveryDate()), cellFont)));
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
        if (deliveryList.isEmpty()) { showAlert("No data to export!"); return; }

        File file = chooseFile("Save Excel File", "*.xlsx", "DeliveryReport.xlsx");
        if (file == null) return;

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Delivery Report");

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < table.getColumns().size(); i++) {
                headerRow.createCell(i).setCellValue(table.getColumns().get(i).getText());
            }

            for (int i = 0; i < deliveryList.size(); i++) {
                DeliveryData d = deliveryList.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(d.getDeliveryId());
                row.createCell(1).setCellValue(d.getOrderId());
                row.createCell(2).setCellValue(d.getCustomerName());
                row.createCell(3).setCellValue(d.getDeliveryBoyName());
                row.createCell(4).setCellValue(d.getStatus());
                row.createCell(5).setCellValue(String.valueOf(d.getAssignedDate()));
                row.createCell(6).setCellValue(String.valueOf(d.getOutForDeliveryDate()));
                row.createCell(7).setCellValue(String.valueOf(d.getDeliveryDate()));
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

    // ===== DELIVERY DATA CLASS =====
    public static class DeliveryData {
        private int deliveryId;
        private int orderId;
        private String customerName;
        private String deliveryBoyName;
        private String status;
        private Timestamp assignedDate;
        private Timestamp outForDeliveryDate;
        private Timestamp deliveryDate;

        public DeliveryData(int deliveryId, int orderId, String customerName, String deliveryBoyName,
                            String status, Timestamp assignedDate, Timestamp outForDeliveryDate, Timestamp deliveryDate) {
            this.deliveryId = deliveryId;
            this.orderId = orderId;
            this.customerName = customerName;
            this.deliveryBoyName = deliveryBoyName;
            this.status = status;
            this.assignedDate = assignedDate;
            this.outForDeliveryDate = outForDeliveryDate;
            this.deliveryDate = deliveryDate;
        }

        public int getDeliveryId() { return deliveryId; }
        public int getOrderId() { return orderId; }
        public String getCustomerName() { return customerName; }
        public String getDeliveryBoyName() { return deliveryBoyName; }
        public String getStatus() { return status; }
        public Timestamp getAssignedDate() { return assignedDate; }
        public Timestamp getOutForDeliveryDate() { return outForDeliveryDate; }
        public Timestamp getDeliveryDate() { return deliveryDate; }
    }
}
