package com.quasient.pal.examples.cafeflow;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The JavaFX UI for CafeFlow.
 *
 * <p>Layout:
 * <pre>
 * +-- Header ---------------------- stats ---------------------+
 * +-- Left panel --+-- Pipeline --------------------------------+
 * |  Menu tiles    |  NEW | PREPARING | READY | COMPLETED       |
 * |  Current ord   |  cards move left-to-right as advanced      |
 * |  Top sellers   |                                            |
 * +----------------+--------------------------------------------+
 * |  Activity Log (scrolling, newest on top)                    |
 * +-------------------------------------------------------------+
 * </pre>
 *
 * <p>All public methods that mutate the UI are called by
 * {@link CafeFlowController} and use {@link #runOnFxThread} for
 * thread safety.
 */
public class CafeFlowApp extends Application {

    // -- Colour palette --
    private static final String BG         = "#1a1a2e";
    private static final String PANEL_BG   = "#16213e";
    private static final String CARD_BG    = "#1f4068";
    private static final String ACCENT     = "#e8630a";
    private static final String TEXT       = "#f0e6d3";
    private static final String TEXT_DIM   = "#8888a0";

    private static final String COL_NEW    = "#4fc3f7";
    private static final String COL_PREP   = "#ff8a65";
    private static final String COL_READY  = "#81c784";
    private static final String COL_DONE   = "#90a4ae";

    // -- Controller --
    private CafeFlowController controller;

    // -- Pipeline card containers --
    private VBox newColumnCards;
    private VBox preparingColumnCards;
    private VBox readyColumnCards;
    private VBox completedColumnCards;

    // -- Current-order display --
    private VBox currentOrderItemsBox;
    private Label currentOrderTotalLabel;
    private Button placeOrderBtn;

    // -- Header stats --
    private Label completedCountLabel;
    private Label revenueLabel;
    private Label avgOrderLabel;

    // -- Top sellers --
    private VBox topSellersBox;

    // -- Activity log --
    private VBox activityLogBox;

    // -- Order-card node lookup (for moving between columns) --
    private final Map<Integer, VBox> orderCardNodes = new HashMap<>();

    // ----------------------------------------------------------------
    // Application lifecycle
    // ----------------------------------------------------------------

    @Override
    public void start(Stage stage) {
        controller = new CafeFlowController();
        controller.setApp(this);

        VBox root = new VBox();
        root.setStyle("-fx-background-color: " + BG + ";");

        HBox mainContent = new HBox(10);
        mainContent.setPadding(new Insets(10));
        VBox.setVgrow(mainContent, Priority.ALWAYS);
        mainContent.getChildren().addAll(buildLeftPanel(), buildPipeline());

        root.getChildren().addAll(buildHeader(), mainContent, buildActivityLog());

        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(
                getClass().getResource("styles.css").toExternalForm());
        stage.setTitle("CafeFlow");
        stage.setScene(scene);
        stage.show();
    }

    // ----------------------------------------------------------------
    // Header
    // ----------------------------------------------------------------

    private HBox buildHeader() {
        HBox header = new HBox();
        header.setPadding(new Insets(15, 20, 15, 20));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: " + PANEL_BG + ";");

        Label title = new Label("CafeFlow");
        title.setStyle(css("-fx-text-fill", TEXT,
                "-fx-font-size", "24px", "-fx-font-weight", "bold"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        completedCountLabel = new Label("0");
        revenueLabel        = new Label("$0.00");
        avgOrderLabel       = new Label("--");

        HBox stats = new HBox(20,
                statBox("COMPLETED", completedCountLabel),
                verticalSep(),
                statBox("REVENUE", revenueLabel),
                verticalSep(),
                statBox("AVG ORDER", avgOrderLabel));
        stats.setAlignment(Pos.CENTER);

        header.getChildren().addAll(title, spacer, stats);
        return header;
    }

    private VBox statBox(String label, Label valueLabel) {
        Label lbl = new Label(label);
        lbl.setStyle(css("-fx-text-fill", TEXT_DIM, "-fx-font-size", "10px"));
        valueLabel.setStyle(css("-fx-text-fill", TEXT,
                "-fx-font-size", "22px", "-fx-font-weight", "bold"));
        VBox box = new VBox(2, lbl, valueLabel);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private Separator verticalSep() {
        Separator sep = new Separator(Orientation.VERTICAL);
        sep.setPrefHeight(35);
        return sep;
    }

    // ----------------------------------------------------------------
    // Left panel: Menu - Current Order - Top Sellers
    // ----------------------------------------------------------------

    private VBox buildLeftPanel() {
        VBox panel = new VBox(8);
        panel.setPadding(new Insets(10));
        panel.setMinWidth(240);
        panel.setMaxWidth(240);
        panel.setStyle("-fx-background-color: " + PANEL_BG
                + "; -fx-background-radius: 8;");

        // -- Menu --
        Label menuTitle = sectionTitle("MENU");
        VBox menuBtns = new VBox(5);
        for (MenuItem item : MenuItem.values()) {
            menuBtns.getChildren().add(menuButton(item));
        }

        // -- Current order --
        Label orderTitle = sectionTitle("CURRENT ORDER");
        orderTitle.setPadding(new Insets(6, 0, 0, 0));

        currentOrderItemsBox = new VBox(3);
        currentOrderItemsBox.setMinHeight(60);

        currentOrderTotalLabel = new Label("");
        currentOrderTotalLabel.setStyle(css("-fx-text-fill", ACCENT,
                "-fx-font-size", "22px", "-fx-font-weight", "bold"));

        placeOrderBtn = new Button("Place Order");
        placeOrderBtn.setDisable(true);
        placeOrderBtn.setMaxWidth(Double.MAX_VALUE);
        placeOrderBtn.setStyle(css("-fx-background-color", ACCENT,
                "-fx-text-fill", "white", "-fx-font-size", "13px",
                "-fx-font-weight", "bold", "-fx-background-radius", "8",
                "-fx-padding", "8 16", "-fx-cursor", "hand"));
        placeOrderBtn.setOnAction(e -> controller.placeOrder());

        Button clearBtn = new Button("Clear");
        clearBtn.setMaxWidth(Double.MAX_VALUE);
        clearBtn.setStyle(css("-fx-background-color", "#2d2d44",
                "-fx-text-fill", TEXT_DIM, "-fx-font-size", "11px",
                "-fx-background-radius", "8", "-fx-padding", "6 12",
                "-fx-cursor", "hand"));
        clearBtn.setOnAction(e -> controller.clearOrder());

        HBox orderBtns = new HBox(8, placeOrderBtn, clearBtn);
        HBox.setHgrow(placeOrderBtn, Priority.ALWAYS);

        // -- Top sellers --
        Label topTitle = sectionTitle("TOP SELLERS");
        topTitle.setPadding(new Insets(6, 0, 0, 0));
        topSellersBox = new VBox(3);
        Label noSales = new Label("No completed orders yet");
        noSales.setStyle(css("-fx-text-fill", TEXT_DIM,
                "-fx-font-size", "11px", "-fx-font-style", "italic"));
        topSellersBox.getChildren().add(noSales);

        panel.getChildren().addAll(
                menuTitle, menuBtns,
                separator(),
                orderTitle, currentOrderItemsBox,
                currentOrderTotalLabel, orderBtns,
                separator(),
                topTitle, topSellersBox);

        return panel;
    }

    private Button menuButton(MenuItem item) {
        String label = item.getIcon() + "  " + item.getDisplayName()
                + "    $" + String.format("%.2f", item.getPrice());
        Button btn = new Button(label);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);

        String normal = css("-fx-background-color", CARD_BG,
                "-fx-text-fill", TEXT, "-fx-font-size", "13px",
                "-fx-background-radius", "6", "-fx-padding", "8 12",
                "-fx-cursor", "hand");
        String hover = css("-fx-background-color", "#2a5298",
                "-fx-text-fill", TEXT, "-fx-font-size", "13px",
                "-fx-background-radius", "6", "-fx-padding", "8 12",
                "-fx-cursor", "hand");

        btn.setStyle(normal);
        btn.setOnMousePressed(e -> btn.setStyle(hover));
        btn.setOnMouseReleased(e -> btn.setStyle(normal));
        btn.setOnAction(e -> controller.addItem(item));
        return btn;
    }

    // ----------------------------------------------------------------
    // Pipeline: four columns
    // ----------------------------------------------------------------

    private HBox buildPipeline() {
        newColumnCards       = new VBox(8);
        preparingColumnCards = new VBox(8);
        readyColumnCards     = new VBox(8);
        completedColumnCards = new VBox(8);

        HBox pipeline = new HBox(10,
                pipelineColumn("NEW",       "\u25B6",  COL_NEW,   newColumnCards),
                pipelineColumn("PREPARING", "\u2699", COL_PREP,  preparingColumnCards),
                pipelineColumn("READY",     "\u2713", COL_READY, readyColumnCards),
                pipelineColumn("COMPLETED", "\u2714", COL_DONE,  completedColumnCards));
        HBox.setHgrow(pipeline, Priority.ALWAYS);
        return pipeline;
    }

    private VBox pipelineColumn(String title, String icon,
                                String color, VBox cards) {
        VBox col = new VBox(8);
        col.setPadding(new Insets(10));
        col.setStyle("-fx-background-color: " + PANEL_BG
                + "; -fx-background-radius: 8;");
        HBox.setHgrow(col, Priority.ALWAYS);

        Label header = new Label(icon + " " + title);
        header.setStyle(css("-fx-text-fill", color,
                "-fx-font-size", "13px", "-fx-font-weight", "bold"));

        Region bar = new Region();
        bar.setMinHeight(3);
        bar.setMaxHeight(3);
        bar.setStyle("-fx-background-color: " + color
                + "; -fx-background-radius: 2;");

        cards.setPadding(new Insets(4, 0, 0, 0));

        ScrollPane scroll = new ScrollPane(cards);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        col.getChildren().addAll(header, bar, scroll);
        return col;
    }

    // ----------------------------------------------------------------
    // Activity log
    // ----------------------------------------------------------------

    private VBox buildActivityLog() {
        VBox logPanel = new VBox(5);
        logPanel.setPadding(new Insets(10, 10, 10, 10));
        logPanel.setMinHeight(165);
        logPanel.setMaxHeight(165);
        logPanel.setStyle("-fx-background-color: " + PANEL_BG + ";");

        Label title = sectionTitle("ACTIVITY LOG");

        activityLogBox = new VBox(2);
        activityLogBox.setPadding(new Insets(4, 0, 0, 0));

        ScrollPane scroll = new ScrollPane(activityLogBox);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        logPanel.getChildren().addAll(title, scroll);
        return logPanel;
    }

    // ----------------------------------------------------------------
    // Order card widget
    // ----------------------------------------------------------------

    private VBox createOrderCard(Order order) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(10));

        String borderCol = columnColor(order.getStatus());
        card.setStyle("-fx-background-color: " + CARD_BG
                + "; -fx-background-radius: 8"
                + "; -fx-border-color: " + borderCol
                + "; -fx-border-radius: 8"
                + "; -fx-border-width: 0 0 0 3;");

        // -- header row: #ID  ...  $total --
        Label idLbl = new Label("#" + String.format("%03d", order.getId()));
        idLbl.setStyle(css("-fx-text-fill", TEXT,
                "-fx-font-size", "14px", "-fx-font-weight", "bold"));

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label priceLbl = new Label("$" + String.format("%.2f", order.getTotal()));
        priceLbl.setStyle(css("-fx-text-fill", ACCENT,
                "-fx-font-size", "16px", "-fx-font-weight", "bold"));

        HBox hdr = new HBox(idLbl, sp, priceLbl);

        // -- item summary --
        Label summaryLbl = new Label(order.getSummary());
        summaryLbl.setWrapText(true);
        summaryLbl.setStyle(css("-fx-text-fill", TEXT_DIM, "-fx-font-size", "12px"));

        card.getChildren().addAll(hdr, summaryLbl);

        // -- "Next >" button (not shown for COMPLETED) --
        if (order.getStatus() != OrderStatus.COMPLETED) {
            Button next = new Button("Next >");
            next.setStyle(css(
                    "-fx-background-color", borderCol + "33",
                    "-fx-text-fill", borderCol,
                    "-fx-font-size", "11px",
                    "-fx-background-radius", "4",
                    "-fx-padding", "4 10",
                    "-fx-cursor", "hand",
                    "-fx-border-color", borderCol,
                    "-fx-border-radius", "4",
                    "-fx-border-width", "1"));
            next.setOnAction(e -> controller.advanceOrder(order.getId()));
            card.getChildren().add(next);
        }

        return card;
    }

    // ----------------------------------------------------------------
    // Public methods called by CafeFlowController
    //
    // These are the visual side-effects of domain operations.
    // ----------------------------------------------------------------

    /** Refreshes the "Current Order" panel in the left sidebar. */
    public void refreshCurrentOrder(List<String> displayItems, double total) {
        runOnFxThread(() -> {
            currentOrderItemsBox.getChildren().clear();
            for (String item : displayItems) {
                Label lbl = new Label(item);
                lbl.setStyle(css("-fx-text-fill", TEXT, "-fx-font-size", "16px"));
                currentOrderItemsBox.getChildren().add(lbl);
                fadeIn(lbl, 150);
            }
            if (total > 0) {
                currentOrderTotalLabel.setText(
                        String.format("Total: $%.2f", total));
            } else {
                currentOrderTotalLabel.setText("");
            }
            placeOrderBtn.setDisable(displayItems.isEmpty());
        });
    }

    /** Adds a new order card to the NEW column with a fade-in animation. */
    public void addOrderCard(Order order) {
        runOnFxThread(() -> {
            VBox card = createOrderCard(order);
            orderCardNodes.put(order.getId(), card);
            newColumnCards.getChildren().add(card);

            // Entrance animation: fade + scale
            card.setOpacity(0);
            card.setScaleX(0.9);
            card.setScaleY(0.9);

            FadeTransition fade = new FadeTransition(Duration.millis(350), card);
            fade.setFromValue(0);
            fade.setToValue(1);

            ScaleTransition scale = new ScaleTransition(Duration.millis(350), card);
            scale.setFromX(0.9);
            scale.setFromY(0.9);
            scale.setToX(1);
            scale.setToY(1);

            fade.play();
            scale.play();
        });
    }

    /**
     * Moves an order card to the column matching its current status.
     * The old card is removed; a new card (with updated styling and
     * button state) is created in the target column.
     */
    public void moveOrderCard(Order order) {
        runOnFxThread(() -> {
            VBox old = orderCardNodes.get(order.getId());
            if (old != null && old.getParent() instanceof Pane parent) {
                parent.getChildren().remove(old);
            }

            VBox card = createOrderCard(order);
            orderCardNodes.put(order.getId(), card);

            VBox column = columnForStatus(order.getStatus());
            column.getChildren().add(card);

            // Slide-in animation
            card.setOpacity(0);
            fadeIn(card, 300);
        });
    }

    /** Updates the three header stat labels and the top-sellers panel. */
    public void refreshStats(RevenueTracker tracker) {
        runOnFxThread(() -> {
            int completed = tracker.getCompletedOrders();
            completedCountLabel.setText(String.valueOf(completed));
            revenueLabel.setText(String.format("$%.2f", tracker.getTotalRevenue()));
            avgOrderLabel.setText(completed > 0
                    ? String.format("$%.2f", tracker.getAverageOrderValue())
                    : "--");

            // Flash the revenue label briefly
            revenueLabel.setStyle(css("-fx-text-fill", ACCENT,
                    "-fx-font-size", "22px", "-fx-font-weight", "bold"));
            FadeTransition flash = new FadeTransition(Duration.millis(600), revenueLabel);
            flash.setFromValue(0.5);
            flash.setToValue(1);
            flash.setOnFinished(e -> revenueLabel.setStyle(css("-fx-text-fill", TEXT,
                    "-fx-font-size", "22px", "-fx-font-weight", "bold")));
            flash.play();

            // Refresh top sellers
            refreshTopSellers(tracker);
        });
    }

    /** Prepends a timestamped entry to the activity log. */
    public void addActivityEntry(String message) {
        runOnFxThread(() -> {
            String time = LocalTime.now().format(
                    DateTimeFormatter.ofPattern("HH:mm:ss"));
            Label entry = new Label(time + "  >  " + message);
            entry.setStyle(css("-fx-text-fill", TEXT_DIM, "-fx-font-size", "12px"));
            activityLogBox.getChildren().add(0, entry);
            // Trim to 50 entries
            if (activityLogBox.getChildren().size() > 50) {
                activityLogBox.getChildren().remove(
                        50, activityLogBox.getChildren().size());
            }
            fadeIn(entry, 200);
        });
    }

    // ----------------------------------------------------------------
    // Private helpers
    // ----------------------------------------------------------------

    private void refreshTopSellers(RevenueTracker tracker) {
        topSellersBox.getChildren().clear();
        var topItems = tracker.getTopItems(5);
        if (topItems.isEmpty()) {
            Label empty = new Label("No completed orders yet");
            empty.setStyle(css("-fx-text-fill", TEXT_DIM,
                    "-fx-font-size", "11px", "-fx-font-style", "italic"));
            topSellersBox.getChildren().add(empty);
        } else {
            for (var entry : topItems) {
                MenuItem mi = entry.getKey();
                Label lbl = new Label(mi.getIcon() + " "
                        + mi.getDisplayName() + "  x" + entry.getValue());
                lbl.setStyle(css("-fx-text-fill", TEXT, "-fx-font-size", "12px"));
                topSellersBox.getChildren().add(lbl);
            }
        }
    }

    private VBox columnForStatus(OrderStatus status) {
        return switch (status) {
            case NEW       -> newColumnCards;
            case PREPARING -> preparingColumnCards;
            case READY     -> readyColumnCards;
            case COMPLETED -> completedColumnCards;
        };
    }

    private String columnColor(OrderStatus status) {
        return switch (status) {
            case NEW       -> COL_NEW;
            case PREPARING -> COL_PREP;
            case READY     -> COL_READY;
            case COMPLETED -> COL_DONE;
        };
    }

    private void runOnFxThread(Runnable action) {
        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            Platform.runLater(action);
        }
    }

    private void fadeIn(javafx.scene.Node node, int millis) {
        FadeTransition ft = new FadeTransition(Duration.millis(millis), node);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    private Label sectionTitle(String text) {
        Label lbl = new Label(text);
        lbl.setStyle(css("-fx-text-fill", TEXT_DIM,
                "-fx-font-size", "11px", "-fx-font-weight", "bold"));
        return lbl;
    }

    private Separator separator() {
        Separator sep = new Separator();
        sep.setPadding(new Insets(4, 0, 4, 0));
        return sep;
    }

    /** Builds a JavaFX inline CSS string from key-value pairs. */
    private static String css(String... kvPairs) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kvPairs.length; i += 2) {
            sb.append(kvPairs[i]).append(": ").append(kvPairs[i + 1]).append("; ");
        }
        return sb.toString();
    }
}
