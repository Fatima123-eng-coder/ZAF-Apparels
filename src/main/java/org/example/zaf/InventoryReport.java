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
import javafx.scene.control.TextField;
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

public class InventoryReport {

    private TableView<InventoryData> table = new TableView<>();
    private ObservableList<InventoryData> inventoryList = FXCollections.observableArrayList();

    // Summary Labels
    private Label totalProductsLabel = new Label("0");
    private Label lowStockLabel = new Label("0");
    private Label totalVariantsLabel = new Label("0");
    private Label totalValueLabel = new Label("0");

    public void start(Stage stage) {
        stage.setTitle("Inventory Report - ZAF Apparels");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #f3f3f3, #e0e0e0);");

        // HEADER
        Label title = new Label("Inventory Report");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #333;");
        VBox topBanner = new VBox(title);
        topBanner.setAlignment(Pos.CENTER);
        topBanner.setPadding(new Insets(10));

        // FILTERS
        TextField searchField = new TextField();
        searchField.setPromptText("Search Product Name");
        Button loadBtn = new Button("Load Report");
        loadBtn.setStyle("-fx-background-color: #5c6bc0; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 14; -fx-background-radius: 10;");
        HBox topBox = new HBox(15, new Label("Product:"), searchField, loadBtn);
        topBox.setPadding(new Insets(10));
        topBox.setAlignment(Pos.CENTER_LEFT);

        // CARDS
        HBox cards = new HBox(15,
                createCard("Total Products", totalProductsLabel, "#ffd54f"),
                createCard("Low Stock (≤10)", lowStockLabel, "#ff8a65"),
                createCard("Total Variants", totalVariantsLabel, "#4db6ac"),
                createCard("Total Inventory Value", totalValueLabel, "#7986cb")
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
            b.setStyle("-fx-background-color: #5c6bc0; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 8;");
        }
        HBox bottomBar = new HBox(10, pdfBtn, excelBtn, printBtn);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.setPadding(new Insets(12));
        root.setBottom(bottomBar);

        Scene scene = new Scene(root, 1100, 650);
        stage.setScene(scene);
        stage.show();

        // BUTTON ACTIONS
        loadBtn.setOnAction(e -> loadData(searchField.getText().trim()));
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
        TableColumn<InventoryData, String> productCol = new TableColumn<>("Product Name");
        productCol.setCellValueFactory(c -> c.getValue().productNameProperty());

        TableColumn<InventoryData, String> variantCol = new TableColumn<>("Variant (Color/Size)");
        variantCol.setCellValueFactory(c -> c.getValue().variantProperty());

        TableColumn<InventoryData, Double> priceCol = new TableColumn<>("Price (Rs)");
        priceCol.setCellValueFactory(c -> c.getValue().priceProperty().asObject());

        TableColumn<InventoryData, Double> discountCol = new TableColumn<>("Discount Price (Rs)");
        discountCol.setCellValueFactory(c -> c.getValue().discountPriceProperty().asObject());

        TableColumn<InventoryData, Integer> quantityCol = new TableColumn<>("Quantity In Stock");
        quantityCol.setCellValueFactory(c -> c.getValue().quantityProperty().asObject());

        table.getColumns().addAll(productCol, variantCol, priceCol, discountCol, quantityCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void loadData(String search) {
        inventoryList.clear();
        int lowStock = 0;
        int totalVariants = 0;
        double totalValue = 0;

        String query = "SELECT p.name AS product, pv.color, pv.size, pv.price, pv.discount_price, pv.quantity_in_stock " +
                "FROM Products p JOIN ProductVariant pv ON p.product_id = pv.product_id " +
                (search.isEmpty() ? "" : "WHERE p.name LIKE ? ") +
                "ORDER BY p.name";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            if (!search.isEmpty()) stmt.setString(1, "%" + search + "%");

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String product = rs.getString("product");
                String variant = rs.getString("color") + "/" + rs.getString("size");
                double price = rs.getDouble("price");
                double discount = rs.getDouble("discount_price");
                int quantity = rs.getInt("quantity_in_stock");

                inventoryList.add(new InventoryData(product, variant, price, discount, quantity));
                totalVariants++;
                totalValue += discount * quantity;
                if (quantity <= 10) lowStock++;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        table.setItems(inventoryList);
        totalProductsLabel.setText(String.valueOf(inventoryList.size()));
        lowStockLabel.setText(String.valueOf(lowStock));
        totalVariantsLabel.setText(String.valueOf(totalVariants));
        totalValueLabel.setText(String.format("%.2f", totalValue));

        // Highlight low stock rows
        table.setRowFactory(tv -> new TableRow<InventoryData>() {
            @Override
            protected void updateItem(InventoryData item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else if (item.getQuantity() <= 10) {
                    setStyle("-fx-background-color: #ffcccc;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    private void exportPDF() {
        if (inventoryList.isEmpty()) { showAlert("No data to export!"); return; }

        File file = chooseFile("Save PDF File", "*.pdf", "InventoryReport.pdf");
        if (file == null) return;

        try {
            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream(file));
            doc.open();
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            doc.add(new Paragraph("Inventory Report - ZAF Apparels", headerFont));
            doc.add(new Paragraph("\n"));

            PdfPTable pdfTable = new PdfPTable(table.getColumns().size());
            pdfTable.setWidthPercentage(100);

            for (TableColumn<?, ?> col : table.getColumns()) {
                pdfTable.addCell(new PdfPCell(new Phrase(col.getText(), headerFont)));
            }

            for (InventoryData d : inventoryList) {
                pdfTable.addCell(new PdfPCell(new Phrase(d.getProductName(), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(d.getVariant(), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(String.valueOf(d.getPrice()), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(String.valueOf(d.getDiscountPrice()), cellFont)));
                pdfTable.addCell(new PdfPCell(new Phrase(String.valueOf(d.getQuantity()), cellFont)));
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
        if (inventoryList.isEmpty()) { showAlert("No data to export!"); return; }

        File file = chooseFile("Save Excel File", "*.xlsx", "InventoryReport.xlsx");
        if (file == null) return;

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Inventory Report");

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < table.getColumns().size(); i++) {
                headerRow.createCell(i).setCellValue(table.getColumns().get(i).getText());
            }

            for (int i = 0; i < inventoryList.size(); i++) {
                InventoryData d = inventoryList.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(d.getProductName());
                row.createCell(1).setCellValue(d.getVariant());
                row.createCell(2).setCellValue(d.getPrice());
                row.createCell(3).setCellValue(d.getDiscountPrice());
                row.createCell(4).setCellValue(d.getQuantity());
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
}
