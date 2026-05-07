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
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.*;

public class SalesSummaryReport {

    private TableView<SalesData> table = new TableView<>();
    private BarChart<String, Number> barChart;

    private Label totalRevenueLabel = new Label();
    private Label totalOrdersLabel = new Label();
    private Label avgOrderLabel = new Label();
    private Label totalItemsLabel = new Label();

    public void start(Stage stage) {

        stage.setTitle("ZAF Apparels – Sales Summary Report");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #f3e9dd, #e8d7c3);");

        // HEADER
        ImageView logo = new ImageView(new Image("file:D:\\ZAF\\logo.png"));
        logo.setFitHeight(55);
        logo.setPreserveRatio(true);

        Label title = new Label("Sales Summary Report");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #5e3e2c;");

        VBox topBanner = new VBox(3, logo, title);
        topBanner.setAlignment(Pos.CENTER);
        topBanner.setPadding(new Insets(10));

        // FILTER BAR
        DatePicker startDate = new DatePicker();
        DatePicker endDate = new DatePicker();
        Button loadBtn = new Button("Load Report");
        loadBtn.setStyle("-fx-background-color: #b68b5b; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 6 16; -fx-font-weight: bold;");

        HBox filters = new HBox(10, new Label("Start:"), startDate, new Label("End:"), endDate, loadBtn);
        filters.setAlignment(Pos.CENTER);
        filters.setPadding(new Insets(10));

        // CARDS
        HBox cards = new HBox(20,
                createCard("Total Revenue", totalRevenueLabel, "#e7c892"),
                createCard("Total Orders", totalOrdersLabel, "#cfb8a6"),
                createCard("Avg Order Value", avgOrderLabel, "#c8e6b5"),
                createCard("Total Items Sold", totalItemsLabel, "#f1a677")
        );
        cards.setAlignment(Pos.CENTER);
        cards.setPadding(new Insets(10));

        // TABLE
        setupTable();
        VBox tableBox = new VBox(table);
        VBox.setVgrow(table, Priority.ALWAYS);

        // BAR CHART
        setupChart();
        barChart.setMaxWidth(400);
        barChart.setMaxHeight(200);
        HBox chartBox = new HBox(barChart);
        chartBox.setAlignment(Pos.CENTER);
        chartBox.setPadding(new Insets(12));

        // CENTER PANEL
        VBox centerPanel = new VBox(8, topBanner, filters, cards, chartBox, tableBox);
        centerPanel.setPadding(new Insets(15));
        centerPanel.setAlignment(Pos.TOP_CENTER);
        centerPanel.setStyle(
                "-fx-background-color: rgba(255,245,230,0.92);" +
                        "-fx-background-radius: 12;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 12, 0, 0, 3);"
        );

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
        loadBtn.setOnAction(e -> loadSalesData(startDate, endDate));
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
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 3);");
        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #4b3621;");
        valueLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: #2d1f14; -fx-font-weight: bold;");
        card.getChildren().addAll(lblTitle, valueLabel);
        return card;
    }

    private void setupTable() {
        TableColumn<SalesData, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<SalesData, Double> revenueCol = new TableColumn<>("Revenue (Rs)");
        revenueCol.setCellValueFactory(new PropertyValueFactory<>("revenue"));

        table.getColumns().addAll(dateCol, revenueCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10,0,0,2);");
    }

    private void setupChart() {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Date");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Revenue (Rs)");
        barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Daily Sales");
        barChart.setLegendVisible(false);
    }

    private void loadSalesData(DatePicker start, DatePicker end) {
        if (start.getValue() == null || end.getValue() == null) {
            showAlert("Please select both start and end dates!");
            return;
        }

        ObservableList<SalesData> list = FXCollections.observableArrayList();
        double totalRevenue = 0;
        int totalOrders = 0;

        String query = "SELECT o.order_date, SUM(oi.total_price) AS revenue, COUNT(DISTINCT o.order_id) AS orders, " +
                "SUM(oi.quantity) AS items_sold " +
                "FROM Orders o JOIN OrderItems oi ON o.order_id = oi.order_id " +
                "WHERE o.order_status='Completed' AND o.order_date BETWEEN ? AND ? " +
                "GROUP BY o.order_date ORDER BY o.order_date";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setDate(1, java.sql.Date.valueOf(start.getValue()));
            stmt.setDate(2, java.sql.Date.valueOf(end.getValue()));
            ResultSet rs = stmt.executeQuery();

            int totalItems = 0;
            while (rs.next()) {
                String date = rs.getDate("order_date").toString();
                double revenue = rs.getDouble("revenue");
                int orders = rs.getInt("orders");
                int items = rs.getInt("items_sold");

                list.add(new SalesData(date, revenue));
                totalRevenue += revenue;
                totalOrders += orders;
                totalItems += items;
            }

            totalRevenueLabel.setText(String.format("%.2f", totalRevenue));
            totalOrdersLabel.setText(String.valueOf(totalOrders));
            avgOrderLabel.setText(String.format("%.2f", totalOrders == 0 ? 0 : totalRevenue / totalOrders));
            totalItemsLabel.setText(String.valueOf(totalItems));

        } catch (SQLException e) {
            e.printStackTrace();
        }

        table.setItems(list);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        list.forEach(d -> series.getData().add(new XYChart.Data<>(d.getDate(), d.getRevenue())));
        barChart.getData().clear();
        barChart.getData().add(series);
    }

    private void exportPDF() {
        if (table.getItems().isEmpty()) {
            showAlert("No data to export!");
            return;
        }

        File file = chooseFile("Save PDF File", "*.pdf", "SalesSummary.pdf");
        if (file == null) return;

        Document doc = new Document();
        try {
            PdfWriter.getInstance(doc, new FileOutputStream(file));
            doc.open();
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

            doc.add(new Paragraph("Sales Summary Report - ZAF Apparels", headerFont));
            doc.add(new Paragraph("\n"));

            PdfPTable pdfTable = new PdfPTable(table.getColumns().size());
            pdfTable.setWidthPercentage(100);

            for (TableColumn<?, ?> col : table.getColumns()) {
                pdfTable.addCell(new PdfPCell(new Phrase(col.getText(), headerFont)));
            }

            for (SalesData data : table.getItems()) {
                pdfTable.addCell(data.getDate());
                pdfTable.addCell(String.valueOf(data.getRevenue()));
            }

            doc.add(pdfTable);
            doc.close();

            showAlert("PDF exported successfully!\nSaved at: " + file.getAbsolutePath());
            Desktop.getDesktop().open(file.getParentFile());

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error exporting PDF!");
        }
    }

    private void exportExcel() {
        if (table.getItems().isEmpty()) {
            showAlert("No data to export!");
            return;
        }

        File file = chooseFile("Save Excel File", "*.xlsx", "SalesSummary.xlsx");
        if (file == null) return;

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Sales Summary");

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < table.getColumns().size(); i++) {
                headerRow.createCell(i).setCellValue(table.getColumns().get(i).getText());
            }

            int rowIndex = 1;
            for (SalesData data : table.getItems()) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(data.getDate());
                row.createCell(1).setCellValue(data.getRevenue());
            }

            FileOutputStream fos = new FileOutputStream(file);
            workbook.write(fos);
            fos.close();

            showAlert("Excel exported successfully!\nSaved at: " + file.getAbsolutePath());
            Desktop.getDesktop().open(file.getParentFile());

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
        if (file == null) return null;

        while (file.exists()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setHeaderText(null);
            alert.setContentText("File already exists:\n" + file.getAbsolutePath() + "\nOverwrite?");
            ButtonType yes = new ButtonType("Yes", ButtonBar.ButtonData.YES);
            ButtonType no = new ButtonType("No", ButtonBar.ButtonData.NO);
            alert.getButtonTypes().setAll(yes, no);
            ButtonType result = alert.showAndWait().orElse(no);
            if (result == yes) break;
            file = chooser.showSaveDialog(table.getScene().getWindow());
            if (file == null) return null;
        }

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
}
