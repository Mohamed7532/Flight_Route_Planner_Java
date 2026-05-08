package application;

import algorithms.*;
import graph.FlightGraph;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.Airport;
import model.Flight;
import model.Route;
import utils.Csvreader;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Stack;
import java.util.function.Consumer;

/**
 * RouteFinderPanel.java - Fresh Light Theme Redesign
 */
public class Routefinderpanel {

    private FlightGraph graph;
    private Consumer<String> statusCallback;

    private DijkstraCheapest dijkstraCheapest = new DijkstraCheapest();
    private Dijkstrafastest dijkstraFastest = new Dijkstrafastest();
    private Bfslayover bfsLayover = new Bfslayover();
    private Dfstraversal dfsTraversal = new Dfstraversal();
    private Balancedroutefinder balancedFinder = new Balancedroutefinder();

    private ComboBox<String> sourceBox;
    private ComboBox<String> destBox;
    private ComboBox<String> modeBox;
    private Slider costWeightSlider;
    private Slider timeWeightSlider;
    private Label costWeightLabel;
    private Label timeWeightLabel;

    private TextArea resultArea;
    private TextArea historyArea;
    private TextArea dfsOutputArea;

    private TableView<String[]> compTable;
    private ObservableList<String[]> compData;
    
    private Route lastRoute = null;

    public Routefinderpanel(FlightGraph graph, Consumer<String> statusCallback) {
        this.graph = graph;
        this.statusCallback = statusCallback;
    }

    public ScrollPane buildPanel() {
        VBox root = new VBox(24);
        root.setPadding(new Insets(32, 40, 40, 40));
        root.getStyleClass().add("page-content");

        Label title = new Label("Route Finder & Analysis");
        title.getStyleClass().add("page-title");

        VBox searchForm = buildSearchForm();
        applySoftShadow(searchForm);
        
        TitledPane resultsPane = buildResultsPane();
        applySoftShadow(resultsPane);
        
        TitledPane compPane = buildComparisonPane();
        applySoftShadow(compPane);
        
        TitledPane dfsPane = buildDFSPane();
        applySoftShadow(dfsPane);
        
        TitledPane historyPane = buildHistoryPane();
        applySoftShadow(historyPane);

        root.getChildren().addAll(title, searchForm, resultsPane, compPane, dfsPane, historyPane);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("edge-to-edge");
        return scroll;
    }

    private VBox buildSearchForm() {
        VBox box = new VBox(16);
        box.setPadding(new Insets(24));
        box.getStyleClass().add("info-card"); // Applies the white card with border

        // Airport selection
        HBox airportRow = new HBox(16);
        airportRow.setAlignment(Pos.CENTER_LEFT);

        List<Airport> airports = graph.getAllAirports();
        ObservableList<String> codes = FXCollections.observableArrayList();
        airports.stream().map(a -> a.getCode() + " - " + a.getCity()).sorted().forEach(codes::add);

        sourceBox = new ComboBox<>(codes);
        sourceBox.setPromptText("Departure");
        sourceBox.setPrefWidth(220);
        sourceBox.setStyle(getComboStyle());

        destBox = new ComboBox<>(codes);
        destBox.setPromptText("Arrival");
        destBox.setPrefWidth(220);
        destBox.setStyle(getComboStyle());

        airportRow.getChildren().addAll(new Label("From:"), sourceBox, new Label("To:"), destBox);
        styleLabels(airportRow);

        // Mode selection
        HBox modeRow = new HBox(16);
        modeRow.setAlignment(Pos.CENTER_LEFT);

        modeBox = new ComboBox<>();
        modeBox.getItems().addAll(
            "💰 Cheapest",
            "⚡ Fastest",
            "🔁 Fewest Layovers",
            "⚖ Balanced"
        );
        modeBox.setValue("💰 Cheapest");
        modeBox.setPrefWidth(250);
        modeBox.setStyle(getComboStyle());

        VBox balancedBox = buildBalancedControls();
        balancedBox.setVisible(false);
        balancedBox.setManaged(false);

        modeBox.setOnAction(e -> {
            boolean isBalanced = modeBox.getValue().contains("Balanced");
            balancedBox.setVisible(isBalanced);
            balancedBox.setManaged(isBalanced);
        });

        modeRow.getChildren().addAll(new Label("Optimization:"), modeBox);
        styleLabels(modeRow);

        // Buttons
        Button findBtn = new Button("✈ FIND ROUTE");
        findBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 24 10 24; -fx-background-radius: 6; -fx-cursor: hand;");
        findBtn.setOnAction(e -> findRoute());

        Button compareBtn = new Button("📊 COMPARE ALL");
        compareBtn.setStyle("-fx-background-color: #059669; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 24 10 24; -fx-background-radius: 6; -fx-cursor: hand;");
        compareBtn.setOnAction(e -> compareAllModes());

        HBox btnRow = new HBox(12, findBtn, compareBtn);
        btnRow.setAlignment(Pos.CENTER_LEFT);
        btnRow.setPadding(new Insets(8, 0, 0, 0));

        box.getChildren().addAll(airportRow, modeRow, balancedBox, btnRow);
        return box;
    }

    private VBox buildBalancedControls() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(10, 0, 0, 0));

        costWeightSlider = new Slider(0, 1, 0.5);
        costWeightSlider.setShowTickMarks(true);
        costWeightSlider.setPrefWidth(250);

        timeWeightSlider = new Slider(0, 1, 0.5);
        timeWeightSlider.setPrefWidth(250);

        costWeightLabel = new Label("Cost: 50%");
        costWeightLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        costWeightLabel.setTextFill(Color.web("#0f172a"));

        timeWeightLabel = new Label("Time: 50%");
        timeWeightLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        timeWeightLabel.setTextFill(Color.web("#0f172a"));

        costWeightSlider.valueProperty().addListener((obs, old, newVal) -> {
            double cw = newVal.doubleValue();
            double tw = 1.0 - cw;
            timeWeightSlider.setValue(tw);
            costWeightLabel.setText(String.format("Cost: %.0f%%", cw * 100));
            timeWeightLabel.setText(String.format("Time: %.0f%%", tw * 100));
        });

        HBox row1 = new HBox(16, costWeightLabel, costWeightSlider);
        row1.setAlignment(Pos.CENTER_LEFT);

        HBox row2 = new HBox(16, timeWeightLabel, timeWeightSlider);
        row2.setAlignment(Pos.CENTER_LEFT);

        box.getChildren().addAll(row1, row2);
        return box;
    }

    private TitledPane buildResultsPane() {
        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setWrapText(true);
        resultArea.setPrefHeight(200);
        resultArea.setStyle(
            "-fx-control-inner-background: #f8fafc; " +
            "-fx-text-fill: #0f172a; " +
            "-fx-font-family: 'Consolas', monospace; " +
            "-fx-font-size: 13; " +
            "-fx-border-color: #e2e8f0; " +
            "-fx-border-radius: 6;"
        );
        resultArea.setText("Results will appear here...");
        VBox.setVgrow(resultArea, Priority.ALWAYS);

        Button saveBtn = new Button("💾 Save to History");
        saveBtn.setStyle("-fx-background-color: #475569; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16 8 16; -fx-background-radius: 6;");
        saveBtn.setOnAction(e -> saveLastRoute());

        VBox content = new VBox(12, resultArea, saveBtn);
        content.setPadding(new Insets(16));
        content.setStyle("-fx-background-color: #ffffff;");

        TitledPane pane = new TitledPane("📋  Route Results", content);
        pane.setExpanded(true);
        return pane;
    }

    @SuppressWarnings("unchecked")
    private TitledPane buildComparisonPane() {
        compTable = new TableView<>();
        compTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        compTable.setPrefHeight(180);
        compTable.setStyle("-fx-border-color: #e2e8f0; -fx-border-radius: 6;");

        TableColumn<String[], String> modeCol = new TableColumn<>("Mode");
        modeCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue()[0]));

        TableColumn<String[], String> pathCol = new TableColumn<>("Path");
        pathCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue()[1]));

        TableColumn<String[], String> costCol = new TableColumn<>("Cost");
        costCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue()[2]));

        TableColumn<String[], String> durCol = new TableColumn<>("Duration");
        durCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue()[3]));

        TableColumn<String[], String> layoverCol = new TableColumn<>("Hops");
        layoverCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue()[4]));

        compData = FXCollections.observableArrayList();
        compTable.setItems(compData);
        compTable.getColumns().addAll(modeCol, pathCol, costCol, durCol, layoverCol);

        VBox content = new VBox(compTable);
        content.setPadding(new Insets(16));
        content.setStyle("-fx-background-color: #ffffff;");

        TitledPane pane = new TitledPane("📊  Comparison", content);
        pane.setExpanded(false);
        return pane;
    }

    private TitledPane buildDFSPane() {
        VBox content = new VBox(16);
        content.setPadding(new Insets(16));
        content.setStyle("-fx-background-color: #ffffff;");

        String boxStyle = "-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 12;";

        // Reachability
        VBox reachBox = new VBox(10);
        reachBox.setStyle(boxStyle);

        Label reachLabel = new Label("Reachability Check");
        reachLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        reachLabel.setTextFill(Color.web("#0f172a"));

        HBox reachControls = new HBox(12);
        reachControls.setAlignment(Pos.CENTER_LEFT);
        ComboBox<String> reachSrc = new ComboBox<>(FXCollections.observableArrayList(graph.getAllAirportCodes()));
        ComboBox<String> reachDst = new ComboBox<>(FXCollections.observableArrayList(graph.getAllAirportCodes()));
        if (!reachSrc.getItems().isEmpty()) reachSrc.setValue(reachSrc.getItems().get(0));
        if (reachDst.getItems().size() > 1) reachDst.setValue(reachDst.getItems().get(1));
        reachSrc.setStyle(getComboStyle());
        reachDst.setStyle(getComboStyle());
        reachSrc.setPrefWidth(120);
        reachDst.setPrefWidth(120);

        Button reachBtn = new Button("✓ Check");
        reachBtn.setStyle(getButtonStyle("#2563eb"));
        reachBtn.setOnAction(e -> checkReachability(reachSrc, reachDst));

        reachControls.getChildren().addAll(new Label("From:"), reachSrc, new Label("To:"), reachDst, reachBtn);
        styleLabels(reachControls);
        reachBox.getChildren().addAll(reachLabel, reachControls);

        // Traversal
        VBox traversalBox = new VBox(10);
        traversalBox.setStyle(boxStyle);

        Label traversalLabel = new Label("Full Traversal");
        traversalLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        traversalLabel.setTextFill(Color.web("#0f172a"));

        HBox traversalControls = new HBox(12);
        traversalControls.setAlignment(Pos.CENTER_LEFT);
        ComboBox<String> traversalSrc = new ComboBox<>(FXCollections.observableArrayList(graph.getAllAirportCodes()));
        if (!traversalSrc.getItems().isEmpty()) traversalSrc.setValue(traversalSrc.getItems().get(0));
        traversalSrc.setStyle(getComboStyle());
        traversalSrc.setPrefWidth(120);

        Button traversalBtn = new Button("✓ Traverse");
        traversalBtn.setStyle(getButtonStyle("#475569"));
        traversalBtn.setOnAction(e -> runTraversal(traversalSrc));

        traversalControls.getChildren().addAll(new Label("From:"), traversalSrc, traversalBtn);
        styleLabels(traversalControls);
        traversalBox.getChildren().addAll(traversalLabel, traversalControls);

        // Cycle detection
        VBox cycleBox = new VBox(10);
        cycleBox.setStyle(boxStyle);

        Label cycleLabel = new Label("Cycle Detection");
        cycleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        cycleLabel.setTextFill(Color.web("#0f172a"));

        HBox cycleControls = new HBox(12);
        cycleControls.setAlignment(Pos.CENTER_LEFT);
        ComboBox<String> cycleSrc = new ComboBox<>(FXCollections.observableArrayList(graph.getAllAirportCodes()));
        if (!cycleSrc.getItems().isEmpty()) cycleSrc.setValue(cycleSrc.getItems().get(0));
        cycleSrc.setStyle(getComboStyle());
        cycleSrc.setPrefWidth(120);

        Button cycleBtn = new Button("✓ Detect");
        cycleBtn.setStyle(getButtonStyle("#dc2626")); // Red for analysis/warnings
        cycleBtn.setOnAction(e -> detectCycles(cycleSrc));

        cycleControls.getChildren().addAll(new Label("From:"), cycleSrc, cycleBtn);
        styleLabels(cycleControls);
        cycleBox.getChildren().addAll(cycleLabel, cycleControls);

        // Output
        dfsOutputArea = new TextArea();
        dfsOutputArea.setEditable(false);
        dfsOutputArea.setWrapText(true);
        dfsOutputArea.setPrefHeight(160);
        dfsOutputArea.setStyle(
            "-fx-control-inner-background: #f8fafc; " +
            "-fx-text-fill: #0f172a; " +
            "-fx-font-family: 'Consolas', monospace; " +
            "-fx-font-size: 12; " +
            "-fx-border-color: #e2e8f0; " +
            "-fx-border-radius: 6;"
        );
        dfsOutputArea.setText("Output...");

        Label outLabel = new Label("Analysis Output:");
        outLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
        content.getChildren().addAll(reachBox, traversalBox, cycleBox, outLabel, dfsOutputArea);
        
        TitledPane pane = new TitledPane("🔍  Graph Analysis (DFS)", content);
        pane.setExpanded(false);
        return pane;
    }

    private TitledPane buildHistoryPane() {
        historyArea = new TextArea();
        historyArea.setEditable(false);
        historyArea.setWrapText(true);
        historyArea.setPrefHeight(140);
        historyArea.setStyle(
            "-fx-control-inner-background: #f8fafc; " +
            "-fx-text-fill: #475569; " +
            "-fx-font-family: 'Consolas', monospace; " +
            "-fx-font-size: 12; " +
            "-fx-border-color: #e2e8f0; " +
            "-fx-border-radius: 6;"
        );

        Button loadBtn = new Button("📂 Load History");
        loadBtn.setStyle(getButtonStyle("#475569"));
        loadBtn.setOnAction(e -> loadHistory());

        Button clearBtn = new Button("✕ Clear View");
        clearBtn.setStyle(getButtonStyle("#94a3b8"));
        clearBtn.setOnAction(e -> historyArea.clear());

        HBox btnRow = new HBox(12, loadBtn, clearBtn);
        VBox content = new VBox(12, btnRow, historyArea);
        content.setPadding(new Insets(16));
        content.setStyle("-fx-background-color: #ffffff;");

        TitledPane pane = new TitledPane("📜  Saved Routes", content);
        pane.setExpanded(false);
        return pane;
    }

    // ════════════════════════════════════════════
    //   ACTIONS (Logic remains unchanged)
    // ════════════════════════════════════════════

    private void findRoute() {
        String srcEntry = sourceBox.getValue();
        String dstEntry = destBox.getValue();

        if (srcEntry == null || dstEntry == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Input", "Select both airports.");
            return;
        }

        String src = srcEntry.split(" - ")[0];
        String dst = dstEntry.split(" - ")[0];

        if (src.equals(dst)) {
            showAlert(Alert.AlertType.WARNING, "Same Airport", "Select different airports.");
            return;
        }

        String mode = modeBox.getValue();
        Route route = null;

        if (mode.contains("Cheapest")) {
            route = dijkstraCheapest.findCheapestRoute(graph, src, dst);
        } else if (mode.contains("Fastest")) {
            route = dijkstraFastest.findFastestRoute(graph, src, dst);
        } else if (mode.contains("Fewest")) {
            route = bfsLayover.findMinLayoverRoute(graph, src, dst);
        } else if (mode.contains("Balanced")) {
            double cw = costWeightSlider.getValue();
            route = new Balancedroutefinder(cw, 1.0 - cw).findBalancedRoute(graph, src, dst);
        }

        if (route == null || !route.isValid()) {
            resultArea.setText("❌ No route found: " + src + " → " + dst);
            statusCallback.accept("No route: " + src + " → " + dst);
            return;
        }

        lastRoute = route;

        StringBuilder sb = new StringBuilder();
        sb.append("✅ ROUTE FOUND\n");
        sb.append("════════════════════════════════════════\n\n");
        sb.append("Path:    ").append(route.getPathString()).append("\n");
        sb.append("Cost:    $").append(String.format("%.2f", route.getTotalCost())).append("\n");
        sb.append("Time:    ").append(route.getFormattedDuration()).append("\n");
        sb.append("Hops:    ").append(route.getLayovers()).append("\n\n");

        sb.append("Flights:\n");
        List<String> path = route.getPath();
        for (int i = 0; i < path.size() - 1; i++) {
            Flight leg = findFlight(path.get(i), path.get(i + 1));
            if (leg != null) {
                sb.append(String.format("  %d. %s→%s  $%.0f  %s\n", i + 1, path.get(i), path.get(i + 1), leg.getCost(), leg.getFormattedDuration()));
            }
        }

        resultArea.setText(sb.toString());
        statusCallback.accept("Route: " + src + " → " + dst + " | $" + (int)route.getTotalCost());
    }

    private void compareAllModes() {
        String srcEntry = sourceBox.getValue();
        String dstEntry = destBox.getValue();

        if (srcEntry == null || dstEntry == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Input", "Select both airports.");
            return;
        }

        String src = srcEntry.split(" - ")[0];
        String dst = dstEntry.split(" - ")[0];

        compData.clear();

        Route r1 = dijkstraCheapest.findCheapestRoute(graph, src, dst);
        Route r2 = dijkstraFastest.findFastestRoute(graph, src, dst);
        Route r3 = bfsLayover.findMinLayoverRoute(graph, src, dst);
        Route r4 = new Balancedroutefinder().findBalancedRoute(graph, src, dst);

        addCompRow("Cheapest", r1);
        addCompRow("Fastest", r2);
        addCompRow("Min Layovers", r3);
        addCompRow("Balanced", r4);

        statusCallback.accept("Comparison complete");
    }

    private void addCompRow(String mode, Route route) {
        if (route != null && route.isValid()) {
            compData.add(new String[]{
                mode,
                route.getPathString(),
                "$" + String.format("%.0f", route.getTotalCost()),
                route.getFormattedDuration(),
                String.valueOf(route.getLayovers())
            });
        } else {
            compData.add(new String[]{mode, "N/A", "-", "-", "-"});
        }
    }

    private void checkReachability(ComboBox<String> srcBox, ComboBox<String> dstBox) {
        String src = srcBox.getValue();
        String dst = dstBox.getValue();

        if (src == null || dst == null) {
            dfsOutputArea.setText("⚠ Select both airports");
            return;
        }

        Dfstraversal.ReachabilityResult result = dfsTraversal.isReachableDetailed(graph, src, dst);

        StringBuilder sb = new StringBuilder();
        sb.append("Reachability: ").append(src).append(" → ").append(dst).append("\n");
        sb.append("═".repeat(50)).append("\n\n");

        if (result.reachable) {
            sb.append("✅ REACHABLE\n\n");
            sb.append("Path:\n");
            for (int i = 0; i < result.path.size(); i++) {
                sb.append("  ").append(result.path.get(i));
                if (i < result.path.size() - 1) sb.append(" →\n");
                else sb.append("\n");
            }
            sb.append("\nHops: ").append(result.path.size() - 1);
        } else {
            sb.append("❌ NOT REACHABLE\n");
        }

        sb.append("\nNodes Explored: ").append(result.nodesExplored);
        dfsOutputArea.setText(sb.toString());
    }

    private void runTraversal(ComboBox<String> srcBox) {
        String src = srcBox.getValue();
        if (src == null) {
            dfsOutputArea.setText("⚠ Select source");
            return;
        }

        Dfstraversal.DFSResult result = dfsTraversal.traverseWithMetrics(graph, src);

        StringBuilder sb = new StringBuilder();
        sb.append("Full Graph Traversal (DFS from ").append(src).append(")\n");
        sb.append("═".repeat(50)).append("\n\n");
        sb.append("Reachable from ").append(src).append(": ").append(result.nodesExplored).append(" / ").append(result.totalNodes).append("\n");
        sb.append("Unreachable: ").append(result.unreachable).append("\n");
        sb.append("Connected Graph: ").append(result.isConnected() ? "✅ YES" : "❌ NO").append("\n");
        sb.append("Cycles Detected: ").append(result.hasCycles() ? "⚠ YES" : "✅ NO").append("\n\n");

        sb.append("Visit Order from ").append(src).append(":\n");
        for (int i = 0; i < result.visitOrder.size(); i++) {
            sb.append((i + 1)).append(". ").append(result.visitOrder.get(i)).append("\n");
        }

        if (result.unreachable > 0) {
            sb.append("\nUnreachable nodes: ").append(result.unreachable);
        }

        dfsOutputArea.setText(sb.toString());
    }

    private void detectCycles(ComboBox<String> srcBox) {
        String src = srcBox.getValue();
        if (src == null) {
            dfsOutputArea.setText("⚠ Select source");
            return;
        }

        Dfstraversal.DFSResult result = dfsTraversal.traverseWithMetrics(graph, src);

        StringBuilder sb = new StringBuilder();
        sb.append("Cycle Detection Analysis\n");
        sb.append("═".repeat(50)).append("\n\n");

        sb.append("Analysis from: ").append(src).append("\n");
        sb.append("Reachable Nodes: ").append(result.nodesExplored).append(" / ").append(result.totalNodes).append("\n");
        sb.append("Unreachable: ").append(result.unreachable).append("\n");
        sb.append("Graph Connected: ").append(result.isConnected() ? "✅ YES" : "❌ NO").append("\n\n");

        sb.append("Tree Edges: ").append(result.treeEdges.size()).append("\n");
        sb.append("Back Edges: ").append(result.backEdges.size()).append("\n\n");

        if (result.hasCycles()) {
            sb.append("⚠️ CYCLES DETECTED\n\n");
            sb.append("Back Edges (indicating cycles):\n");
            int count = 0;
            for (String edge : result.backEdges) {
                if (count < 10) {  
                    sb.append("• ").append(edge).append("\n");
                    count++;
                }
            }
            if (result.backEdges.size() > 10) {
                sb.append("... and ").append(result.backEdges.size() - 10).append(" more\n");
            }
        } else {
            sb.append("✅ NO CYCLES DETECTED\n\n");
            sb.append("Graph is acyclic (DAG) from ").append(src);
        }

        dfsOutputArea.setText(sb.toString());
    }

    private int countConnectedComponents() {
        Set<String> visited = new HashSet<>();
        int components = 0;
        
        for (String node : graph.getAllAirportCodes()) {
            if (!visited.contains(node)) {
                components++;
                Stack<String> stack = new Stack<>();
                stack.push(node);
                visited.add(node);
                
                while (!stack.isEmpty()) {
                    String u = stack.pop();
                    for (Flight flight : graph.getFlightsFrom(u)) {
                        String v = flight.getDestination();
                        if (!visited.contains(v)) {
                            visited.add(v);
                            stack.push(v);
                        }
                    }
                }
            }
        }
        return components;
    }

    private void saveLastRoute() {
        if (lastRoute == null) {
            showAlert(Alert.AlertType.WARNING, "No Route", "Find a route first.");
            return;
        }
        Csvreader.appendRouteHistory(lastRoute, Csvreader.HISTORY_FILE);
        showAlert(Alert.AlertType.INFORMATION, "Saved", "Route saved to history.");
        statusCallback.accept("Route saved");
    }

    private void loadHistory() {
        List<String> history = Csvreader.readRouteHistory(Csvreader.HISTORY_FILE);
        if (history.isEmpty()) {
            historyArea.setText("No history");
        } else {
            StringBuilder sb = new StringBuilder();
            for (String line : history) {
                sb.append(line).append("\n");
            }
            historyArea.setText(sb.toString());
        }
    }

    private Flight findFlight(String src, String dst) {
        for (Flight f : graph.getFlightsFrom(src)) {
            if (f.getDestination().equals(dst)) return f;
        }
        return null;
    }

    // ════════════════════════════════════════════
    //   STYLING HELPERS
    // ════════════════════════════════════════════

    private void styleLabels(javafx.scene.Node node) {
        if (node instanceof Labeled) {
            ((Labeled) node).setTextFill(Color.web("#475569"));
            ((Labeled) node).setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        }
    }

    private void styleLabels(javafx.collections.ObservableList<javafx.scene.Node> children) {
        for (javafx.scene.Node node : children) {
            styleLabels(node);
        }
    }

    private String getComboStyle() {
        return "-fx-background-color: #ffffff; " +
               "-fx-text-fill: #0f172a; " +
               "-fx-border-color: #e2e8f0; " +
               "-fx-border-radius: 4; " +
               "-fx-background-radius: 4;";
    }
    
    private String getButtonStyle(String bgColor) {
        return "-fx-background-color: " + bgColor + "; " +
               "-fx-text-fill: white; " +
               "-fx-font-weight: bold; " +
               "-fx-padding: 8 16 8 16; " +
               "-fx-background-radius: 6; " +
               "-fx-cursor: hand;";
    }

    private void applySoftShadow(Node node) {
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 0, 0, 0.05));
        shadow.setRadius(15);
        shadow.setOffsetY(4);
        node.setEffect(shadow);
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}