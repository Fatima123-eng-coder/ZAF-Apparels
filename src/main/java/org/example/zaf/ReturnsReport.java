package org.example.zaf;

import com.itextpdf.text.Font;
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
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.*;
import java.text.DecimalFormat;

public class ReturnsReport {

    private TableView<ReturnData> table = new TableView<>();
    private ObservableList<ReturnData> returnList = FXCollections.observableArrayList();

    private Label totalReturnsLabel = new Label("0");
    private Label totalRefundLabel = new Label("0");
    private Label pendingLabel = new Label("0");
    private Label processedLabel = new Label("0");

    public void start(Stage stage) {
        stage.setTitle("Returns Report - ZAF Apparels");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #f3e9dd, #e8d7c3);");

        // HEADER
        Label title = new Label("Returns Report");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #5e3e2c;");
        VBox topBanner = new VBox(title);
        topBanner.setAlignment(Pos.CENTER);
        topBanner.setPadding(new Insets(10));

        // FILTER & LOAD BUTTON
        Button loadBtn = new Button("Load Returns");
        loadBtn.setStyle("-fx-background-color: #b68b5b; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 6 16; -fx-font-weight: bold;");
        HBox topBox = new HBox(loadBtn);
        topBox.setAlignment(Pos.CENTER_LEFT);
        topBox.setPadding(new Insets(10));

        // CARDS
        HBox cards = new HBox(15,
                createCard("Total Returns", totalReturnsLabel, "#e7c892"),
                createCard("Total Refund", totalRefundLabel, "#cfb8a6"),
                createCard("Pending Returns", pendingLabel, "#f1a677"),
                createCard("Processed Returns", processedLabel, "#c8e6b5")
        );
        cards.setAlignment(Pos.CENTER);
        cards.setPadding(new Insets(10));

        // TABLE
        setupTable();

        VBox centerPanel = new VBox(8, topBanner, topBox, cards, table);
        centerPanel.setPadding(new Insets(15));
        centerPanel.setAlignment(Pos.TOP_CENTER);
        root.setCenter(centerPanel);

        // FOOTER BUTTONS
        Button pdfBtn = new Button("Export PDF");
        Button excelBtn = new Button("Export Excel");
        Button printBtn = new Button("Print");
        for (Button b : new Button[]{pdfBtn, excelBtn, printBtn}) {
            b.setStyle("-fx-background-color: #5e3e2c; -fx-text-fill: white; -fx-background-radius: 8; -fx-padding: 6 12; -fx-font-weight: bold;");
        }
        HBox bottomBar = new HBox(10, pdfBtn, excelBtn, printBtn);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.setPadding(new Insets(12));
        root.setBottom(bottomBar);

        Scene scene = new Scene(root, 1100, 650);
        stage.setScene(scene);
        stage.show();

        // BUTTON ACTIONS
        loadBtn.setOnAction(e -> loadReturns());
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
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10,0,0,3);");
        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #4b3621;");
        valueLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2d1f14;");
        card.getChildren().addAll(lblTitle, valueLabel);
        return card;
    }

    private void setupTable() {
        TableColumn<ReturnData, Integer> returnIdCol = new TableColumn<>("Return ID");
        returnIdCol.setCellValueFactory(new PropertyValueFactory<>("returnId"));

        TableColumn<ReturnData, Integer> orderIdCol = new TableColumn<>("Order ID");
        orderIdCol.setCellValueFactory(new PropertyValueFactory<>("orderId"));

        TableColumn<ReturnData, String> customerCol = new TableColumn<>("Customer");
        customerCol.setCellValueFactory(new PropertyValueFactory<>("customerName"));

        TableColumn<ReturnData, String> productCol = new TableColumn<>("Product");
        productCol.setCellValueFactory(new PropertyValueFactory<>("productName"));

        TableColumn<ReturnData, Integer> quantityCol = new TableColumn<>("Quantity");
        quantityCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        TableColumn<ReturnData, String> reasonCol = new TableColumn<>("Reason");
        reasonCol.setCellValueFactory(new PropertyValueFactory<>("reason"));

        TableColumn<ReturnData, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableColumn<ReturnData, Double> refundCol = new TableColumn<>("Refund Amount");
        refundCol.setCellValueFactory(new PropertyValueFactory<>("refundAmount"));

        TableColumn<ReturnData, Timestamp> returnDateCol = new TableColumn<>("Return Date");
        returnDateCol.setCellValueFactory(new PropertyValueFactory<>("returnDate"));

        TableColumn<ReturnData, Timestamp> processedDateCol = new TableColumn<>("Processed Date");
        processedDateCol.setCellValueFactory(new PropertyValueFactory<>("processedDate"));

        table.getColumns().addAll(returnIdCol, orderIdCol, customerCol, productCol,
                quantityCol, reasonCol, statusCol, refundCol, returnDateCol, processedDateCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void loadReturns() {
        returnList.clear();
        double totalRefund = 0;
        int pending = 0;
        int processed = 0;

        String query = "SELECT r.return_id, r.order_id, u.name AS customer_name, p.name AS product_name, " +
                "oi.quantity, r.reason, r.status, r.refund_amount, r.return_date, r.processed_date " +
                "FROM Returns r " +
                "JOIN Orders o ON r.order_id = o.order_id " +
                "JOIN Users u ON o.user_id = u.user_id " +
                "JOIN Order_Item oi ON r.order_item_id = oi.order_item_id " +
                "JOIN ProductVariant pv ON oi.variant_id = pv.variant_id " +
                "JOIN Products p ON pv.product_id = p.product_id " +
                "ORDER BY r.return_date DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                ReturnData r = new ReturnData(
                        rs.getInt("return_id"),
                        rs.getInt("order_id"),
                        rs.getString("customer_name"),
                        rs.getString("product_name"),
                        rs.getInt("quantity"),
                        rs.getString("reason"),
                        rs.getString("status"),
                        rs.getDouble("refund_amount"),
                        rs.getTimestamp("return_date"),
                        rs.getTimestamp("processed_date")
                );
                returnList.add(r);
                totalRefund += r.getRefundAmount();
                if (r.getStatus().equalsIgnoreCase("Pending")) pending++;
                else processed++;
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        table.setItems(returnList);

        totalReturnsLabel.setText(String.valueOf(returnList.size()));
        totalRefundLabel.setText(String.format("%.2f", totalRefund));
        pendingLabel.setText(String.valueOf(pending));
        processedLabel.setText(String.valueOf(processed));
    }

    private void exportPDF() {
        if (returnList.isEmpty()) { showAlert("No data to export!"); return; }

        File file = chooseFile("Save PDF File", "*.pdf", "ReturnsReport.pdf");
        if (file == null) return;

        Document doc = new Document();
        try {
            PdfWriter.getInstance(doc, new FileOutputStream(file));
            doc.open();
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            doc.add(new Paragraph("Returns Report - ZAF Apparels", headerFont));
            doc.add(new Paragraph("\n"));

            PdfPTable pdfTable = new PdfPTable(table.getColumns().size());
            pdfTable.setWidthPercentage(100);

            for (TableColumn<?, ?> col : table.getColumns()) {
                pdfTable.addCell(new PdfPCell(new Phrase(col.getText(), headerFont)));
            }

            DecimalFormat df = new DecimalFormat("#.00");
            for (ReturnData r : returnList) {
                pdfTable.addCell(new PdfPCell(new Phrase(String.valueOf(r.getReturnId()), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(String.valueOf(r.getOrderId()), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(r.getCustomerName(), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(r.getProductName(), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(String.valueOf(r.getQuantity()), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(r.getReason(), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(r.getStatus(), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(df.format(r.getRefundAmount()), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(String.valueOf(r.getReturnDate()), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(String.valueOf(r.getProcessedDate()), cellFont)));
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
        if (returnList.isEmpty()) { showAlert("No data to export!"); return; }

        File file = chooseFile("Save Excel File", "*.xlsx", "ReturnsReport.xlsx");
        if (file == null) return;

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Returns Report");

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < table.getColumns().size(); i++) {
                headerRow.createCell(i).setCellValue(table.getColumns().get(i).getText());
            }

            for (int i = 0; i < returnList.size(); i++) {
                ReturnData r = returnList.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(r.getReturnId());
                row.createCell(1).setCellValue(r.getOrderId());
                row.createCell(2).setCellValue(r.getCustomerName());
                row.createCell(3).setCellValue(r.getProductName());
                row.createCell(4).setCellValue(r.getQuantity());
                row.createCell(5).setCellValue(r.getReason());
                row.createCell(6).setCellValue(r.getStatus());
                row.createCell(7).setCellValue(r.getRefundAmount());
                row.createCell(8).setCellValue(String.valueOf(r.getReturnDate()));
                row.createCell(9).setCellValue(String.valueOf(r.getProcessedDate()));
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
        File file = chooser.showSaveDialog(table.getScene().getWindow());
        return file;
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

    public static class ReturnData {
        private int returnId;
        private int orderId;
        private String customerName;
        private String productName;
        private int quantity;
        private String reason;
        private String status;
        private double refundAmount;
        private Timestamp returnDate;
        private Timestamp processedDate;

        public ReturnData(int returnId, int orderId, String customerName, String productName, int quantity,
                          String reason, String status, double refundAmount, Timestamp returnDate, Timestamp processedDate) {
            this.returnId = returnId;
            this.orderId = orderId;
            this.customerName = customerName;
            this.productName = productName;
            this.quantity = quantity;
            this.reason = reason;
            this.status = status;
            this.refundAmount = refundAmount;
            this.returnDate = returnDate;
            this.processedDate = processedDate;
        }

        public int getReturnId() { return returnId; }
        public int getOrderId() { return orderId; }
        public String getCustomerName() { return customerName; }
        public String getProductName() { return productName; }
        public int getQuantity() { return quantity; }
        public String getReason() { return reason; }
        public String getStatus() { return status; }
        public double getRefundAmount() { return refundAmount; }
        public Timestamp getReturnDate() { return returnDate; }
        public Timestamp getProcessedDate() { return processedDate; }
    }
}
