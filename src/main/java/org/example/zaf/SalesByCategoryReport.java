package org.example.zaf;

import com.itextpdf.text.Font;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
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
import java.time.format.DateTimeFormatter;

public class SalesByCategoryReport {

    private TableView<CategorySalesData> table = new TableView<>();
    private BarChart<String, Number> barChart;

    private Label totalCategoriesLabel = new Label();
    private Label totalRevenueLabel = new Label();

    public void start(Stage stage) {

        stage.setTitle("ZAF Apparels – Category Sales Report");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #f3e9dd, #e8d7c3);");

        ImageView logo = new ImageView(new Image("file:D:\\ZAF\\logo.png"));
        logo.setFitHeight(55);
        logo.setPreserveRatio(true);

        Label title = new Label("Sales by Category");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #5e3e2c;");

        VBox topBanner = new VBox(3, logo, title);
        topBanner.setAlignment(Pos.CENTER);
        topBanner.setPadding(new Insets(10));

        DatePicker startDate = new DatePicker();
        DatePicker endDate = new DatePicker();

        Button loadBtn = new Button("Load Report");
        loadBtn.setStyle("-fx-background-color: #b68b5b; -fx-text-fill: white; "
                + "-fx-background-radius: 10; -fx-padding: 6 16; -fx-font-weight: bold;");

        HBox filters = new HBox(10,
                new Label("Start:"), startDate,
                new Label("End:"), endDate,
                loadBtn
        );
        filters.setAlignment(Pos.CENTER);
        filters.setPadding(new Insets(10));

        HBox cards = new HBox(20,
                createCard("Categories", totalCategoriesLabel, "#cfb8a6"),
                createCard("Total Revenue", totalRevenueLabel, "#e7c892")
        );
        cards.setAlignment(Pos.CENTER);
        cards.setPadding(new Insets(10));

        setupTable();

        VBox tableBox = new VBox(table);
        VBox.setVgrow(table, Priority.ALWAYS);

        setupChart();
        barChart.setMaxWidth(350);
        barChart.setMaxHeight(200);

        HBox chartBox = new HBox(barChart);
        chartBox.setAlignment(Pos.CENTER);
        chartBox.setPadding(new Insets(12));

        VBox centerPanel = new VBox(8,
                topBanner,
                filters,
                cards,
                chartBox,
                tableBox
        );

        centerPanel.setPadding(new Insets(15));
        centerPanel.setAlignment(Pos.TOP_CENTER);
        centerPanel.setStyle(
                "-fx-background-color: rgba(255,245,230,0.92);" +
                        "-fx-background-radius: 12;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 12, 0, 0, 3);"
        );

        root.setCenter(centerPanel);

        Button pdfBtn = new Button("Export PDF");
        Button excelBtn = new Button("Export Excel");
        Button printBtn = new Button("Print");

        for (Button b : new Button[]{pdfBtn, excelBtn, printBtn}) {
            b.setStyle("-fx-background-color: #5e3e2c; -fx-text-fill: white; "
                    + "-fx-background-radius: 8; -fx-padding: 6 12; -fx-font-weight: bold;");
        }

        HBox bottomBar = new HBox(10, pdfBtn, excelBtn, printBtn);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.setPadding(new Insets(12));
        root.setBottom(bottomBar);

        Scene scene = new Scene(root, 1100, 620);
        stage.setScene(scene);
        stage.show();

        loadBtn.setOnAction(e -> loadData(startDate, endDate));
        pdfBtn.setOnAction(e -> exportPDF());
        excelBtn.setOnAction(e -> exportExcel());
        printBtn.setOnAction(e -> printTable());
    }

    private VBox createCard(String title, Label valueLabel, String color) {

        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(15));

        card.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, " + color + ", white);" +
                        "-fx-background-radius: 15;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 3);"
        );

        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #4b3621;");

        valueLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: #2d1f14; -fx-font-weight: bold;");

        card.getChildren().addAll(lblTitle, valueLabel);
        return card;
    }

    private void setupTable() {

        table.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 2);");

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<CategorySalesData, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<CategorySalesData, Double> revenueCol = new TableColumn<>("Revenue (Rs)");
        revenueCol.setCellValueFactory(new PropertyValueFactory<>("revenue"));

        table.getColumns().addAll(categoryCol, revenueCol);
    }

    private void setupChart() {

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Category");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Revenue (Rs)");

        barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Category Revenue Distribution");
        barChart.setLegendVisible(false);
    }

    private void loadData(DatePicker start, DatePicker end) {

        if (start.getValue() == null || end.getValue() == null) {
            showAlert("Please select both start and end dates!");
            return;
        }

        ObservableList<CategorySalesData> list = FXCollections.observableArrayList();
        double totalRevenue = 0;

        // Fixed query
        String query =
                "SELECT c.name AS category, SUM(oi.quantity * oi.price_at_time) AS revenue " +
                        "FROM Category c " +
                        "JOIN Products p ON c.category_id = p.category_id " +
                        "JOIN ProductVariant pv ON p.product_id = pv.product_id " +
                        "JOIN Order_Item oi ON pv.variant_id = oi.variant_id " +
                        "JOIN Orders o ON oi.order_id = o.order_id " +
                        "WHERE o.order_status IN ('Pending','Processing','Completed') " +
                        "AND CAST(o.order_date AS DATE) BETWEEN ? AND ? " +
                        "GROUP BY c.name " +
                        "ORDER BY revenue DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setDate(1, java.sql.Date.valueOf(start.getValue()));
            stmt.setDate(2, java.sql.Date.valueOf(end.getValue()));

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String category = rs.getString("category");
                double revenue = rs.getDouble("revenue");

                totalRevenue += revenue;
                list.add(new CategorySalesData(category, revenue));
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert("Error loading report data!");
        }

        table.setItems(list);

        totalCategoriesLabel.setText(String.valueOf(list.size()));
        totalRevenueLabel.setText(String.format("%.2f", totalRevenue));

        // Update chart
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        barChart.getData().clear();
        list.forEach(d -> series.getData().add(new XYChart.Data<>(d.getCategory(), d.getRevenue())));
        barChart.getData().add(series);
    }


    // =====================================================================
    // EXPORT PDF
    // =====================================================================

    private void exportPDF() {

        if (table.getItems().isEmpty()) {
            showAlert("No data to export!");
            return;
        }

        File file = chooseFile("Save PDF File", "*.pdf", "SalesByCategory.pdf");
        if (file == null) return;

        Document doc = new Document();

        try {

            PdfWriter.getInstance(doc, new FileOutputStream(file));
            doc.open();

            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

            Paragraph title = new Paragraph("Sales By Category - ZAF Apparels", headerFont);
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);

            doc.add(new Paragraph("\n"));

            PdfPTable pdfTable = new PdfPTable(2);
            pdfTable.setWidthPercentage(100);

            pdfTable.addCell(new PdfPCell(new Phrase("Category", headerFont)));
            pdfTable.addCell(new PdfPCell(new Phrase("Revenue (Rs)", headerFont)));

            for (CategorySalesData d : table.getItems()) {
                pdfTable.addCell(new PdfPCell(new Phrase(d.getCategory(), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(String.valueOf(d.getRevenue()), cellFont)));
            }

            doc.add(pdfTable);

            showAlert("PDF exported successfully!\nSaved at: " + file.getAbsolutePath());
            openFolder(file);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error exporting PDF!");
        } finally {
            doc.close();
        }
    }

    // =====================================================================
    // EXPORT EXCEL
    // =====================================================================

    private void exportExcel() {

        if (table.getItems().isEmpty()) {
            showAlert("No data to export!");
            return;
        }

        File file = chooseFile("Save Excel File", "*.xlsx", "SalesByCategory.xlsx");
        if (file == null) return;

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Sales By Category");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Category");
            header.createCell(1).setCellValue("Revenue (Rs)");

            int rowIndex = 1;
            for (CategorySalesData d : table.getItems()) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(d.getCategory());
                row.createCell(1).setCellValue(d.getRevenue());
            }

            for (int i = 0; i < 2; i++) sheet.autoSizeColumn(i);

            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }

            showAlert("Excel exported successfully!\nSaved at: " + file.getAbsolutePath());
            openFolder(file);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error exporting Excel!");
        }
    }

    // =====================================================================
    // PRINT
    // =====================================================================

    private void printTable() {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(table.getScene().getWindow())) {
            boolean success = job.printPage(table);
            if (success) job.endJob();
        }
    }

    // =====================================================================
    // FILE CHOOSER + HELPER METHODS (same as OrdersReport)
    // =====================================================================

    private File chooseFile(String title, String extension, String defaultName) {

        FileChooser fc = new FileChooser();
        fc.setTitle(title);
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter(extension + " Files", extension));
        fc.setInitialFileName(defaultName);

        File file = fc.showSaveDialog(table.getScene().getWindow());
        if (file == null) return null;

        while (file.exists()) {

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("File Exists");
            alert.setContentText("File already exists:\n" + file.getAbsolutePath() + "\nOverwrite?");

            ButtonType yes = new ButtonType("Yes", ButtonBar.ButtonData.YES);
            ButtonType no = new ButtonType("No", ButtonBar.ButtonData.NO);

            alert.getButtonTypes().setAll(yes, no);

            ButtonType result = alert.showAndWait().orElse(no);

            if (result == yes) break;

            file = fc.showSaveDialog(table.getScene().getWindow());
            if (file == null) return null;
        }

        return file;
    }

    private void openFolder(File file) {
        try {
            Desktop.getDesktop().open(file.getParentFile());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setTitle("Message");
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
