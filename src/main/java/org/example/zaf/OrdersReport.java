package org.example.zaf;

import com.itextpdf.text.*;
import com.itextpdf.text.Font;
import com.itextpdf.text.pdf.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.BoxBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OrdersReport {

    private TableView<Order> table = new TableView<>();
    private ObservableList<Order> orderList = FXCollections.observableArrayList();

    private Label totalOrdersLabel = new Label();
    private Label salesLabel = new Label();
    private Label purchasesLabel = new Label();
    private Label cashLabel = new Label();

    private PieChart pieChart;
    private BarChart<String, Number> barChart;

    // =====================================================================
    // MAIN START METHOD — FULLY REDESIGNED & ELEGANT
    // =====================================================================
    public void start(Stage stage) {

        stage.setTitle("ZAF Apparels – Orders Report");

        // ROOT BACKGROUND COLOR (beige boutique)
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #f3e9dd, #e8d7c3);");

        // ---------- HEADER ----------
        ImageView logo = new ImageView(new Image("file:D:\\ZAF\\logo.png"));
        logo.setFitHeight(55);
        logo.setPreserveRatio(true);

        Label title = new Label("Orders Report");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #5e3e2c;");

        VBox topBanner = new VBox(3, logo, title);
        topBanner.setAlignment(Pos.CENTER);
        topBanner.setPadding(new Insets(5));


        // ---------- FILTER BAR ----------
        DatePicker startDate = new DatePicker();
        DatePicker endDate = new DatePicker();

        Button loadBtn = new Button("Load Orders");
        loadBtn.setStyle("-fx-background-color: #b68b5b; -fx-text-fill: white;"
                + "-fx-background-radius: 10; -fx-padding: 6 16; -fx-font-weight: bold;");

        HBox filters = new HBox(10,
                new Label("Start:"), startDate,
                new Label("End:"), endDate,
                loadBtn
        );
        filters.setAlignment(Pos.CENTER);
        filters.setPadding(new Insets(6));


        // ---------- CARDS (Compact) ----------
        HBox cards = new HBox(20,
                createCard("Total Orders", totalOrdersLabel, "#cfb8a6"),
                createCard("Sales", salesLabel, "#e7c892"),
                createCard("Profit", purchasesLabel, "#c8e6b5"), // updated
                createCard("Cash", cashLabel, "#f1a677")
        );

        cards.setAlignment(Pos.CENTER);
        cards.setPadding(new Insets(6));


        // ---------- TABLE + CHARTS ----------
        setupTable();
        setupCharts();

        // Shrink charts to save vertical space
        pieChart.setMaxWidth(200);
        pieChart.setMaxHeight(160);

        barChart.setMaxWidth(320);
        barChart.setMaxHeight(160);

        HBox chartsBox = new HBox(20, pieChart, barChart);
        chartsBox.setAlignment(Pos.CENTER);
        chartsBox.setPadding(new Insets(6));

        // Table expands fully
        VBox tableBox = new VBox(table);
        VBox.setVgrow(table, Priority.ALWAYS);


        // ---------- CENTER PANEL ----------
        VBox centerPanel = new VBox(8,
                topBanner,
                filters,
                cards,
                chartsBox,
                tableBox
        );

        centerPanel.setPadding(new Insets(10));
        centerPanel.setAlignment(Pos.TOP_CENTER);
        centerPanel.setStyle(
                "-fx-background-color: rgba(255,245,230,0.92);"
                        + "-fx-background-radius: 12;"
                        + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 12, 0, 0, 3);"
        );

        root.setCenter(centerPanel);


        // ---------- FOOTER ----------
        Button pdfBtn = new Button("Export PDF");
        Button excelBtn = new Button("Export Excel");
        Button printBtn = new Button("Print");

        for (Button b : new Button[]{pdfBtn, excelBtn, printBtn}) {
            b.setStyle("-fx-background-color: #5e3e2c; -fx-text-fill: white;"
                    + "-fx-background-radius: 8; -fx-padding: 6 12; -fx-font-weight: bold;");
        }

        HBox bottomBar = new HBox(10, pdfBtn, excelBtn, printBtn);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.setPadding(new Insets(8));

        root.setBottom(bottomBar);


        // ---------- FINAL SCENE SIZE ----------
        Scene scene = new Scene(root, 1100, 620);
        stage.setScene(scene);
        stage.show();

        // ---------- FIX: Load Orders button works ----------
        loadBtn.setOnAction(e -> loadOrders(startDate, endDate));
    }


    // =====================================================================
    // CARD CREATION (ELEGANT BOUTIQUE STYLE)
    // =====================================================================
    private VBox createCard(String title, Label valueLabel, String color) {

        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(15));

        card.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, " + color + ", white);"
                        + "-fx-background-radius: 15;"
                        + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 3);"
        );

        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #4b3621;");

        valueLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: #2d1f14; -fx-font-weight: bold;");

        card.getChildren().addAll(lblTitle, valueLabel);
        return card;
    }

    // =====================================================================
    // TABLE SETUP
    // =====================================================================
    private void setupTable() {

        table.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 2);");

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Order, Integer> idCol = new TableColumn<>("Order ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("orderId"));

        TableColumn<Order, String> customerCol = new TableColumn<>("Customer");
        customerCol.setCellValueFactory(new PropertyValueFactory<>("userName"));

        TableColumn<Order, LocalDateTime> dateCol = new TableColumn<>("Order Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("orderDate"));

        dateCol.setCellFactory(col -> new TableCell<>() {
            private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.format(fmt));
            }
        });

        TableColumn<Order, String> paymentMethodCol = new TableColumn<>("Payment Method");
        paymentMethodCol.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));

        TableColumn<Order, String> statusCol = new TableColumn<>("Order Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("orderStatus"));

        TableColumn<Order, String> paymentStatusCol = new TableColumn<>("Payment Status");
        paymentStatusCol.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));

        TableColumn<Order, Double> totalCol = new TableColumn<>("Total Amount");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));

        table.getColumns().addAll(
                idCol, customerCol, dateCol, paymentMethodCol,
                statusCol, paymentStatusCol, totalCol
        );
    }

    // =====================================================================
    // CHART SETUP
    // =====================================================================
    private void setupCharts() {

        pieChart = new PieChart();
        pieChart.setTitle("Order Status Distribution");
        pieChart.setLegendSide(Side.BOTTOM);

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Date");
        yAxis.setLabel("Sales Amount");

        barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Sales Over Time");
        barChart.setLegendVisible(false);
    }

    // =====================================================================
    // LOADING ORDERS
    // =====================================================================
    private void loadOrders(DatePicker start, DatePicker end) {

        if (start.getValue() == null || end.getValue() == null) {
            showAlert("Please select both start and end dates!");
            return;
        }

        orderList.clear();

        String query = "SELECT o.order_id, o.user_id, u.name AS userName, o.address_id, " +
                "o.order_status, o.payment_status, o.payment_method, o.shipping_fee, o.total_amount, o.final_amount, o.order_date " +
                "FROM Orders o JOIN Users u ON o.user_id = u.user_id " +
                "WHERE o.order_date BETWEEN ? AND ? ORDER BY o.order_date";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setTimestamp(1, Timestamp.valueOf(start.getValue().atStartOfDay()));
            stmt.setTimestamp(2, Timestamp.valueOf(end.getValue().atTime(23, 59, 59)));

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Order order = new Order(
                        rs.getInt("order_id"),
                        rs.getInt("user_id"),
                        rs.getString("userName"),
                        rs.getInt("address_id"),
                        rs.getString("order_status"),
                        rs.getString("payment_status"),
                        rs.getString("payment_method"),
                        rs.getDouble("shipping_fee"),
                        rs.getDouble("total_amount"),
                        rs.getDouble("final_amount"),
                        rs.getTimestamp("order_date").toLocalDateTime()
                );
                orderList.add(order);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        table.setItems(orderList);
        updateDashboard();
    }

    // =====================================================================
    // UPDATE DASHBOARD VALUES & CHARTS
    // =====================================================================
    private void updateDashboard() {

        // TOTAL ORDERS
        totalOrdersLabel.setText(String.valueOf(orderList.size()));

        // SALES = sum of final_amount (what customers actually paid)
        double sales = orderList.stream()
                .mapToDouble(Order::getFinalAmount)
                .sum();
        salesLabel.setText(String.format("%.2f", sales));

        // PROFIT = final_amount - total_amount

        double profit = orderList.stream()
                .mapToDouble(o -> o.getFinalAmount() - o.getTotalAmount())
                .sum();

// make profit non-negative
        profit = Math.max(profit, 0);

        purchasesLabel.setText(String.format("%.2f", profit));

        purchasesLabel.setText(String.format("%.2f", profit)); // now PROFIT card

        // CASH = sum of cash payments
        double cash = orderList.stream()
                .filter(o -> "Cash".equalsIgnoreCase(o.getPaymentMethod()))
                .mapToDouble(Order::getFinalAmount)
                .sum();
        cashLabel.setText(String.format("%.2f", cash));

        // ------- PIE CHART -------
        long pending = orderList.stream().filter(o -> "Pending".equalsIgnoreCase(o.getOrderStatus())).count();
        long completed = orderList.stream().filter(o -> "Completed".equalsIgnoreCase(o.getOrderStatus())).count();
        long cancelled = orderList.stream().filter(o -> "Cancelled".equalsIgnoreCase(o.getOrderStatus())).count();

        pieChart.setData(FXCollections.observableArrayList(
                new PieChart.Data("Pending", pending),
                new PieChart.Data("Completed", completed),
                new PieChart.Data("Cancelled", cancelled)
        ));

        // ------- BAR CHART -------
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        orderList.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        o -> o.getOrderDate().toLocalDate().toString(),
                        java.util.stream.Collectors.summingDouble(Order::getFinalAmount)
                ))
                .forEach((date, total) -> series.getData().add(new XYChart.Data<>(date, total)));

        barChart.getData().clear();
        barChart.getData().add(series);
    }

    // =====================================================================
    // EXPORT PDF
    // =====================================================================
    private void exportPDF() {

        if (orderList.isEmpty()) {
            showAlert("No orders to export!");
            return;
        }

        File file = chooseFile("Save PDF File", "*.pdf", "OrdersReport.pdf");
        if (file == null) return;

        Document doc = new Document();

        try {
            PdfWriter.getInstance(doc, new FileOutputStream(file));
            doc.open();

            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

            Paragraph title = new Paragraph("Orders Report - ZAF Apparels", headerFont);
            title.setAlignment(Element.ALIGN_CENTER);

            doc.add(title);
            doc.add(new Paragraph("\n"));

            PdfPTable pdfTable = new PdfPTable(table.getColumns().size());
            pdfTable.setWidthPercentage(100);

            for (TableColumn<?, ?> col : table.getColumns()) {
                pdfTable.addCell(new PdfPCell(new Phrase(col.getText(), headerFont)));
            }

            for (Order order : orderList) {
                pdfTable.addCell(String.valueOf(order.getOrderId()));
                pdfTable.addCell(order.getUserName());
                pdfTable.addCell(order.getOrderDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                pdfTable.addCell(order.getPaymentMethod());
                pdfTable.addCell(order.getOrderStatus());
                pdfTable.addCell(order.getPaymentStatus());
                pdfTable.addCell(String.valueOf(order.getTotalAmount()));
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

        if (orderList.isEmpty()) {
            showAlert("No orders to export!");
            return;
        }

        File file = chooseFile("Save Excel File", "*.xlsx", "OrdersReport.xlsx");
        if (file == null) return;

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Orders Report");
            Row headerRow = sheet.createRow(0);

            for (int i = 0; i < table.getColumns().size(); i++) {
                headerRow.createCell(i).setCellValue(table.getColumns().get(i).getText());
            }

            for (int i = 0; i < orderList.size(); i++) {
                Order o = orderList.get(i);
                Row row = sheet.createRow(i + 1);

                row.createCell(0).setCellValue(o.getOrderId());
                row.createCell(1).setCellValue(o.getUserName());
                row.createCell(2).setCellValue(o.getOrderDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                row.createCell(3).setCellValue(o.getPaymentMethod());
                row.createCell(4).setCellValue(o.getOrderStatus());
                row.createCell(5).setCellValue(o.getPaymentStatus());
                row.createCell(6).setCellValue(o.getTotalAmount());
            }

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
    // PRINT TABLE
    // =====================================================================
    private void printTable() {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(table.getScene().getWindow())) {
            boolean success = job.printPage(table);
            if (success) job.endJob();
        }
    }

    // =====================================================================
    // HELPER METHODS
    // =====================================================================
    private File chooseFile(String title, String extensionFilter, String defaultName) {

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(extensionFilter + " Files", extensionFilter)
        );
        fileChooser.setInitialFileName(defaultName);

        File file = fileChooser.showSaveDialog(table.getScene().getWindow());
        if (file == null) return null;

        while (file.exists()) {

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("File Exists");
            alert.setHeaderText(null);
            alert.setContentText("File already exists:\n" + file.getAbsolutePath() + "\nOverwrite?");

            ButtonType yes = new ButtonType("Yes", ButtonBar.ButtonData.YES);
            ButtonType no = new ButtonType("No", ButtonBar.ButtonData.NO);

            alert.getButtonTypes().setAll(yes, no);

            ButtonType result = alert.showAndWait().orElse(no);

            if (result == yes) break;

            file = fileChooser.showSaveDialog(table.getScene().getWindow());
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
        alert.setTitle("Info");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
