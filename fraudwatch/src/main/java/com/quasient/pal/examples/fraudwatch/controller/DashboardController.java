package com.quasient.pal.examples.fraudwatch.controller;

import com.quasient.pal.examples.fraudwatch.model.RiskAssessment;
import com.quasient.pal.examples.fraudwatch.model.RiskLevel;
import com.quasient.pal.examples.fraudwatch.model.Transaction;
import com.quasient.pal.examples.fraudwatch.service.FileImportService;
import com.quasient.pal.examples.fraudwatch.service.TransactionService;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Builds the dashboard UI and bridges user actions to the domain layer.
 */
public class DashboardController {

    private static DashboardController instance;

    public static DashboardController getInstance() {
        return instance;
    }

    // ── Services ─────────────────────────────────────────────────────
    private final TransactionService txService = new TransactionService();
    private final FileImportService importService = new FileImportService();

    // ── Root container (StackPane so overlays sit on top) ────────────
    private final StackPane root = new StackPane();
    private final BorderPane dashboard = new BorderPane();

    // ── Metric labels ────────────────────────────────────────────────
    private final Label processedValue = new Label("0");
    private final Label flaggedValue   = new Label("0");
    private final Label approvalValue  = new Label("—");
    private final Label avgScoreValue  = new Label("0.00");

    // ── Feed ─────────────────────────────────────────────────────────
    private final VBox feedBox = new VBox(6);

    // ── Charts ───────────────────────────────────────────────────────
    private XYChart.Series<String, Number> riskDistSeries;
    private XYChart.Series<String, Number> ruleActSeries;

    // ── Status bar ───────────────────────────────────────────────────
    private final Label statusImported = new Label("Imported: 0");
    private final Label statusManual   = new Label("Manual: 0");
    private final Label statusLast     = new Label("");

    // ── Available sample files ────────────────────────────────────────
    private static final String[][] SAMPLE_FILES = {
            {"/transactions-2025-10.csv", "October 2025"},
            {"/transactions-2025-11.csv", "November 2025"},
            {"/transactions-2025-12.csv", "December 2025"},
    };

    // ── Overlay: import preview ──────────────────────────────────────
    private VBox importOverlay;
    private VBox importPreviewList;
    private VBox fileListBox;

    // ── Overlay: manual entry form ───────────────────────────────────
    private VBox formOverlay;
    private TextField amountField;
    private TextField merchantField;
    private ComboBox<String> categoryBox;
    private Label formMessage;

    // Staged import data (between preview and confirm)
    private List<Transaction> stagedTransactions;

    // ================================================================
    //  PUBLIC: Build the complete UI — called once from Application
    // ================================================================

    public StackPane buildUI() {
        instance = this;
        dashboard.setTop(buildToolbar());
        dashboard.setCenter(buildBody());
        dashboard.setBottom(buildStatusBar());

        importOverlay = buildImportOverlay();
        formOverlay   = buildFormOverlay();

        importOverlay.setVisible(false);
        importOverlay.setManaged(false);
        formOverlay.setVisible(false);
        formOverlay.setManaged(false);

        root.getChildren().addAll(dashboard, importOverlay, formOverlay);
        return root;
    }

    // ================================================================
    //  PUBLIC ENTRY POINTS
    // ================================================================

    /**
     * Load and preview a specific sample transaction file.
     * Called from the "Load Sample Data" menu.
     */
    public void loadSampleData(String resourcePath) {
        // Highlight the selected file in the list
        for (int i = 0; i < SAMPLE_FILES.length; i++) {
            Node item = fileListBox.getChildren().get(i);
            item.getStyleClass().remove("file-list-item-selected");
            if (SAMPLE_FILES[i][0].equals(resourcePath)) {
                item.getStyleClass().add("file-list-item-selected");
            }
        }

        List<Transaction> parsed = importService.parseResource(resourcePath);
        showImportPreview(parsed);
    }

    /** Open the import overlay with file selection. */
    public void openImportOverlay() {
        importPreviewList.getChildren().clear();
        Label hint = new Label("Select a file to preview");
        hint.setStyle("-fx-text-fill: #5d6d7e;");
        importPreviewList.getChildren().add(hint);
        stagedTransactions = null;

        for (Node item : fileListBox.getChildren()) {
            item.getStyleClass().remove("file-list-item-selected");
        }

        importOverlay.setVisible(true);
        importOverlay.setManaged(true);
        importOverlay.requestFocus();
    }

    /**
     * Confirm the staged import: process every transaction through the
     * risk engine and update the dashboard.
     */
    public void confirmImport() {
        if (stagedTransactions == null || stagedTransactions.isEmpty()) return;

        for (Transaction tx : stagedTransactions) {
            RiskAssessment result = txService.processTransaction(tx);
            addFeedItem(result);
        }

        stagedTransactions = null;
        hideImportOverlay();
        refreshMetrics();
        refreshCharts();
    }

    /** Cancel an in-progress import preview. */
    public void cancelImport() {
        stagedTransactions = null;
        hideImportOverlay();
    }

    /** Show the manual-entry form. */
    public void openManualEntryForm() {
        amountField.setText("");
        merchantField.setText("");
        categoryBox.getSelectionModel().selectFirst();
        formMessage.setText("");
        formMessage.getStyleClass().removeAll("form-error", "form-success");
        showFormOverlay();
    }

    /**
     * Validate and submit a manually entered transaction.
     *
     * @param amountStr raw amount text
     * @param merchant  merchant name
     * @param category  category string
     */
    public void submitManualTransaction(String amountStr, String merchant,
                                        String category) {
        // Populate the visible form fields so the audience sees the data
        amountField.setText(amountStr);
        merchantField.setText(merchant);
        categoryBox.setValue(category);

        // ── Validation ───────────────────────────────────────────────
        if (amountStr == null || amountStr.isBlank()) {
            showFormError("Amount is required.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr.trim());
        } catch (NumberFormatException e) {
            showFormError("Amount must be a number.");
            return;
        }

        if (amount <= 0) {
            showFormError("Amount must be positive.");
            return;
        }

        if (merchant == null || merchant.isBlank()) {
            showFormError("Merchant name is required.");
            return;
        }

        // ── Process ──────────────────────────────────────────────────
        Transaction tx = txService.createManualTransaction(
                amount, merchant.trim(), category);
        RiskAssessment result = txService.processTransaction(tx);

        addFeedItem(result);
        refreshMetrics();
        refreshCharts();

        showFormSuccess(String.format("OK %s - %s %s  Score: %s",
                tx.getId(),
                result.getLevel().getEmoji(),
                result.getDecision(),
                result.getScoreFormatted()));
    }

    /** Close the manual entry form. */
    public void closeManualEntryForm() {
        hideFormOverlay();
    }

    // ================================================================
    //  UI CONSTRUCTION (private)
    // ================================================================

    private HBox buildToolbar() {
        Label title = new Label("FraudWatch");
        title.getStyleClass().add("app-title");

        Label subtitle = new Label("Transaction Risk Monitor");
        subtitle.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12;");

        VBox titleBox = new VBox(2, title, subtitle);

        Button loadBtn = new Button("Load Sample Data");
        loadBtn.getStyleClass().add("button-primary");
        loadBtn.setOnAction(e -> openImportOverlay());

        Button addBtn = new Button("+ Add Transaction");
        addBtn.setOnAction(e -> openManualEntryForm());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox toolbar = new HBox(12, titleBox, spacer, loadBtn, addBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("toolbar-bar");
        return toolbar;
    }

    private VBox buildBody() {
        HBox metrics = buildMetricsRow();
        HBox panels  = buildPanels();
        VBox.setVgrow(panels, Priority.ALWAYS);

        VBox body = new VBox(10, metrics, panels);
        body.setPadding(new Insets(10));
        return body;
    }

    // ── Metrics row ──────────────────────────────────────────────────

    private HBox buildMetricsRow() {
        HBox row = new HBox(12,
                metricCard(processedValue, "Processed"),
                metricCard(flaggedValue,   "Flagged"),
                metricCard(approvalValue,  "Approval Rate"),
                metricCard(avgScoreValue,  "Avg Risk Score"));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private VBox metricCard(Label value, String label) {
        value.getStyleClass().add("metric-value");
        Label lbl = new Label(label);
        lbl.getStyleClass().add("metric-label");
        VBox card = new VBox(2, value, lbl);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("metric-card");
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    // ── Left / right panels ──────────────────────────────────────────

    private HBox buildPanels() {
        VBox left  = buildFeedPanel();
        VBox right = buildChartsPanel();
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);

        HBox panels = new HBox(10, left, right);
        return panels;
    }

    private VBox buildFeedPanel() {
        Label heading = new Label("TRANSACTION FEED");
        heading.getStyleClass().add("section-title");

        feedBox.setPadding(new Insets(4));

        ScrollPane scroll = new ScrollPane(feedBox);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox panel = new VBox(4, heading, scroll);
        panel.getStyleClass().add("feed-panel");
        return panel;
    }

    private VBox buildChartsPanel() {
        Label heading = new Label("ANALYTICS");
        heading.getStyleClass().add("section-title");

        BarChart<String, Number> riskDistChart = buildRiskDistChart();
        BarChart<String, Number> ruleActChart  = buildRuleActChart();
        VBox.setVgrow(riskDistChart, Priority.ALWAYS);
        VBox.setVgrow(ruleActChart, Priority.ALWAYS);

        VBox panel = new VBox(8, heading, riskDistChart,
                new Separator(), ruleActChart);
        panel.setPadding(new Insets(8));
        return panel;
    }

    // ── Charts ───────────────────────────────────────────────────────

    private BarChart<String, Number> buildRiskDistChart() {
        CategoryAxis xAxis = new CategoryAxis(
            FXCollections.observableArrayList("Low", "Medium", "High", "Critical"));
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Count");
        yAxis.setMinorTickVisible(false);

        riskDistSeries = new XYChart.Series<>();
        riskDistSeries.setName("Risk Distribution");
        riskDistSeries.getData().add(new XYChart.Data<>("Low",      0));
        riskDistSeries.getData().add(new XYChart.Data<>("Medium",   0));
        riskDistSeries.getData().add(new XYChart.Data<>("High",     0));
        riskDistSeries.getData().add(new XYChart.Data<>("Critical", 0));

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.getData().add(riskDistSeries);
        chart.setLegendVisible(false);
        chart.setTitle("Risk Distribution");
        chart.getStyleClass().add("chart");
        chart.setPrefHeight(180);
        return chart;
    }

    private BarChart<String, Number> buildRuleActChart() {
        List<String> ruleNames = txService.getRiskEngine().getRuleNames();
        CategoryAxis xAxis = new CategoryAxis(
                FXCollections.observableArrayList(ruleNames));
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Activations");
        yAxis.setMinorTickVisible(false);

        ruleActSeries = new XYChart.Series<>();
        ruleActSeries.setName("Rule Activations");
        for (String name : ruleNames) {
            ruleActSeries.getData().add(new XYChart.Data<>(name, 0));
        }

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.getData().add(ruleActSeries);
        chart.setLegendVisible(false);
        chart.setTitle("Rule Activations");
        chart.getStyleClass().add("chart");
        chart.setPrefHeight(180);
        return chart;
    }

    // ── Status bar ───────────────────────────────────────────────────

    private HBox buildStatusBar() {
        statusImported.getStyleClass().add("status-label");
        statusManual.getStyleClass().add("status-label");
        statusLast.getStyleClass().add("status-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(20, statusImported, statusManual, spacer,
                statusLast);
        bar.getStyleClass().add("status-bar");
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    // ── Import overlay ───────────────────────────────────────────────

    private VBox buildImportOverlay() {
        Label title = new Label("Import Data");
        title.getStyleClass().add("overlay-title");

        // ── Left pane: file list ─────────────────────────────────
        Label filesHeading = new Label("AVAILABLE FILES");
        filesHeading.getStyleClass().add("section-title");

        fileListBox = new VBox(4);
        for (String[] file : SAMPLE_FILES) {
            Label item = new Label(file[1]);
            item.getStyleClass().add("file-list-item");
            item.setMaxWidth(Double.MAX_VALUE);
            item.setOnMouseClicked(e -> loadSampleData(file[0]));
            fileListBox.getChildren().add(item);
        }

        VBox filePanel = new VBox(6, filesHeading, fileListBox);
        filePanel.setMinWidth(160);
        filePanel.setPadding(new Insets(0, 16, 0, 0));

        // ── Right pane: transaction preview ──────────────────────
        importPreviewList = new VBox(4);
        Label hint = new Label("Select a file to preview");
        hint.setStyle("-fx-text-fill: #5d6d7e;");
        importPreviewList.getChildren().add(hint);

        ScrollPane scroll = new ScrollPane(importPreviewList);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(320);
        scroll.setMaxHeight(320);
        HBox.setHgrow(scroll, Priority.ALWAYS);

        HBox content = new HBox(0, filePanel, scroll);

        // ── Buttons ──────────────────────────────────────────────
        Button confirmBtn = new Button("Confirm Import");
        confirmBtn.getStyleClass().add("button-primary");
        confirmBtn.setOnAction(e -> confirmImport());

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setOnAction(e -> cancelImport());

        HBox buttons = new HBox(10, confirmBtn, cancelBtn);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        buttons.setPadding(new Insets(12, 0, 0, 0));

        VBox card = new VBox(8, title, content, buttons);
        card.getStyleClass().add("overlay-card");
        card.setMaxWidth(750);

        VBox overlay = new VBox(card);
        overlay.setAlignment(Pos.CENTER);
        overlay.getStyleClass().add("overlay");
        overlay.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                cancelImport();
                e.consume();
            }
        });
        return overlay;
    }

    // ── Manual entry form overlay ────────────────────────────────────

    private VBox buildFormOverlay() {
        Label title = new Label("Add Transaction");
        title.getStyleClass().add("overlay-title");

        amountField   = new TextField();
        amountField.setPromptText("Amount (e.g. 125.00)");

        merchantField = new TextField();
        merchantField.setPromptText("Merchant name");

        categoryBox = new ComboBox<>(FXCollections.observableArrayList(
                "GROCERY", "DINING", "ELECTRONICS", "ATM",
                "TRANSFER", "TRAVEL", "ENTERTAINMENT"));
        categoryBox.getSelectionModel().selectFirst();
        categoryBox.setMaxWidth(Double.MAX_VALUE);

        formMessage = new Label("");

        Button submitBtn = new Button("Submit");
        submitBtn.getStyleClass().add("button-primary");
        submitBtn.setOnAction(e -> submitManualTransaction(
                amountField.getText(),
                merchantField.getText(),
                categoryBox.getValue()));

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setOnAction(e -> closeManualEntryForm());

        HBox buttons = new HBox(10, submitBtn, cancelBtn);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        buttons.setPadding(new Insets(12, 0, 0, 0));

        VBox card = new VBox(10,
                title,
                new Label("Amount"),  amountField,
                new Label("Merchant"), merchantField,
                new Label("Category"), categoryBox,
                formMessage,
                buttons);
        card.getStyleClass().add("overlay-card");
        card.setMaxWidth(380);

        VBox overlay = new VBox(card);
        overlay.setAlignment(Pos.CENTER);
        overlay.getStyleClass().add("overlay");
        overlay.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                closeManualEntryForm();
                e.consume();
            }
        });
        return overlay;
    }

    // ================================================================
    //  INTERNAL UI UPDATES
    // ================================================================

    private void addFeedItem(RiskAssessment result) {
        Transaction tx = result.getTransaction();
        RiskLevel level = result.getLevel();

        // Row 1: emoji, amount, merchant
        Label indicator = new Label(level.getEmoji());
        indicator.setStyle("-fx-font-size: 16;");

        Label amtLabel = new Label(String.format("$%,.2f", tx.getAmount()));
        amtLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #ecf0f1;"
                + " -fx-font-size: 14;");

        Label merchantLabel = new Label(tx.getMerchant());
        merchantLabel.setStyle("-fx-text-fill: #bdc3c7;");

        Region row1Spacer = new Region();
        HBox.setHgrow(row1Spacer, Priority.ALWAYS);

        Label scoreLabel = new Label("Score: " + result.getScoreFormatted());
        scoreLabel.setStyle("-fx-text-fill: " + level.getColor() + ";"
                + " -fx-font-weight: bold;");

        HBox row1 = new HBox(8, indicator, amtLabel, merchantLabel,
                row1Spacer, scoreLabel);
        row1.setAlignment(Pos.CENTER_LEFT);

        // Row 2: category, decision, source
        Label catLabel = new Label(tx.getCategory());
        catLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11;");

        Label decLabel = new Label(result.getDecision().name());
        decLabel.setStyle("-fx-text-fill: " + level.getColor() + ";"
                + " -fx-font-size: 11; -fx-font-weight: bold;");

        String srcTag = tx.getSource() == Transaction.Source.MANUAL
                ? "[manual]" : "[import]";
        Label srcLabel = new Label(srcTag);
        srcLabel.setStyle("-fx-text-fill: #5d6d7e; -fx-font-size: 10;");

        Region row2Spacer = new Region();
        HBox.setHgrow(row2Spacer, Priority.ALWAYS);

        HBox row2 = new HBox(10, catLabel, decLabel, row2Spacer, srcLabel);
        row2.setAlignment(Pos.CENTER_LEFT);

        VBox item = new VBox(3, row1, row2);
        item.getStyleClass().addAll("feed-item",
                "feed-item-" + level.name().toLowerCase());

        // Triggered rules badge (if any)
        if (!result.getTriggeredRules().isEmpty()) {
            String ruleText = "! " + String.join(" + ",
                    result.getTriggeredRules());
            Label rulesLabel = new Label(ruleText);
            rulesLabel.setStyle("-fx-text-fill: " + level.getColor() + ";"
                    + " -fx-font-size: 11;");
            item.getChildren().add(rulesLabel);
        }

        // Insert at top
        feedBox.getChildren().add(0, item);

        // Update status bar
        statusLast.setText("Latest: " + tx.getId() + " "
                + level.getEmoji() + " $"
                + String.format("%,.2f", tx.getAmount()));
    }

    private void refreshMetrics() {
        processedValue.setText(String.valueOf(txService.getTotalProcessed()));
        flaggedValue.setText(String.valueOf(txService.getTotalFlagged()));
        approvalValue.setText(
                String.format("%.1f%%", txService.getApprovalRate()));
        avgScoreValue.setText(
                String.format("%.2f", txService.getAverageScore()));

        statusImported.setText(
                "Imported: " + txService.getTotalImported());
        statusManual.setText(
                "Manual: " + txService.getTotalManual());
    }

    private void refreshCharts() {
        // Risk distribution
        Map<RiskLevel, Integer> dist = txService.getRiskDistribution();
        for (XYChart.Data<String, Number> d : riskDistSeries.getData()) {
            RiskLevel level = switch (d.getXValue()) {
                case "Low"      -> RiskLevel.LOW;
                case "Medium"   -> RiskLevel.MEDIUM;
                case "High"     -> RiskLevel.HIGH;
                case "Critical" -> RiskLevel.CRITICAL;
                default -> RiskLevel.LOW;
            };
            d.setYValue(dist.getOrDefault(level, 0));
        }

        // Rule activations
        Map<String, Integer> acts = txService.getRuleActivations();
        for (XYChart.Data<String, Number> d : ruleActSeries.getData()) {
            d.setYValue(acts.getOrDefault(d.getXValue(), 0));
        }
    }

    // ── Import preview population ────────────────────────────────────

    private void showImportPreview(List<Transaction> transactions) {
        stagedTransactions = transactions;
        importPreviewList.getChildren().clear();

        // Column headers
        HBox header = previewRow("Amount", "Merchant", "Category", true);
        importPreviewList.getChildren().add(header);

        for (Transaction tx : transactions) {
            HBox row = previewRow(
                    String.format("$%,.2f", tx.getAmount()),
                    tx.getMerchant(),
                    tx.getCategory(),
                    false);
            importPreviewList.getChildren().add(row);
        }

        Label count = new Label(transactions.size() + " transactions ready to import");
        count.setStyle("-fx-text-fill: #7f8c8d; -fx-padding: 6 0 0 0;");
        importPreviewList.getChildren().add(count);

        importOverlay.setVisible(true);
        importOverlay.setManaged(true);
        importOverlay.requestFocus();
    }

    private HBox previewRow(String col1, String col2, String col3,
                            boolean isHeader) {
        String style = isHeader
                ? "-fx-font-weight: bold; -fx-text-fill: #7f8c8d; -fx-font-size: 11;"
                : "-fx-text-fill: #bdc3c7; -fx-font-size: 12;";

        Label l1 = new Label(col1);
        l1.setMinWidth(90);
        l1.setStyle(style);

        Label l2 = new Label(col2);
        l2.setMinWidth(180);
        l2.setStyle(style);

        Label l3 = new Label(col3);
        l3.setMinWidth(100);
        l3.setStyle(style);

        HBox row = new HBox(12, l1, l2, l3);
        row.setPadding(new Insets(2, 0, 2, 0));
        return row;
    }

    // ── Overlay visibility helpers ───────────────────────────────────

    private void hideImportOverlay() {
        importOverlay.setVisible(false);
        importOverlay.setManaged(false);
    }

    private void showFormOverlay() {
        formOverlay.setVisible(true);
        formOverlay.setManaged(true);
        amountField.requestFocus();
    }

    private void hideFormOverlay() {
        formOverlay.setVisible(false);
        formOverlay.setManaged(false);
    }

    private void showFormError(String msg) {
        formMessage.setText("X " + msg);
        formMessage.getStyleClass().removeAll("form-success");
        if (!formMessage.getStyleClass().contains("form-error")) {
            formMessage.getStyleClass().add("form-error");
        }
    }

    private void showFormSuccess(String msg) {
        formMessage.setText(msg);
        formMessage.getStyleClass().removeAll("form-error");
        if (!formMessage.getStyleClass().contains("form-success")) {
            formMessage.getStyleClass().add("form-success");
        }
    }
}
