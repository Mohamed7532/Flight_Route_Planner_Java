package application;

import graph.FlightGraph;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Airport;
import model.Flight;
import utils.Csvreader;

import java.util.List;

/**
 * MainDashboard.java - Fresh Light Theme Redesign
 * Focus: High readability, clean lines, and modern enterprise layout.
 */
public class Maindashboard extends javafx.application.Application {

    private FlightGraph graph;
    private Label statusLabel;
    private BorderPane contentWrapper;

    @Override
    public void start(Stage primaryStage) {
        // Initialize graph
        graph = new FlightGraph();
        loadDataFromCSV();

        // 1. Root Layout: Sidebar on Left, Content on Right
        HBox root = new HBox();
        root.getStyleClass().add("root-pane");

        // 2. Build Sidebar
        VBox sidebar = buildSidebar();
        
        // 3. Build Main Content Area
        contentWrapper = new BorderPane();
        contentWrapper.getStyleClass().add("main-content-wrapper");
        HBox.setHgrow(contentWrapper, Priority.ALWAYS);

        // Top Bar (Status & Title)
        contentWrapper.setTop(buildTopBar());

        root.getChildren().addAll(sidebar, contentWrapper);

        // 4. Scene Setup
        Scene scene = new Scene(root, 1400, 900);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        primaryStage.setTitle("Flight Route Planner");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1200);
        primaryStage.setMinHeight(800);
        primaryStage.show();

        showPage(buildDashboardPage());
        setStatus("System ready. " + graph.getAirportCount() + " airports loaded.");
    }

    // ════════════════════════════════════════════
    //   UI BUILDERS
    // ════════════════════════════════════════════

    private VBox buildSidebar() {
        VBox sidebar = new VBox(0);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(260);
        sidebar.setMinWidth(260);

        // Logo / App Title Area in Sidebar
        VBox brandBox = new VBox(4);
        brandBox.setPadding(new Insets(24, 20, 32, 20));
        Label brandTitle = new Label("Route Planner");
        brandTitle.getStyleClass().add("brand-title");
        Label brandSub = new Label("Network Analysis Tool");
        brandSub.getStyleClass().add("brand-subtitle");
        brandBox.getChildren().addAll(brandTitle, brandSub);

        Label navLabel = new Label("MAIN MENU");
        navLabel.getStyleClass().add("sidebar-nav-label");

        sidebar.getChildren().addAll(
            brandBox,
            navLabel,
            sidebarButton("Dashboard", () -> showPage(buildDashboardPage())),
            sidebarButton("Airports Database", () -> showPage(new AirportPanel(graph, this::setStatus).buildPanel())),
            sidebarButton("Flight Schedules", () -> showPage(new Flightpanel(graph, this::setStatus).buildPanel())),
            sidebarButton("Find Routes", () -> showPage(new Routefinderpanel(graph, this::setStatus).buildPanel())),
            sidebarButton("Graph Visualizer", () -> showPage(new GraphVisualizationPanel(graph).buildPanel())),
            sidebarButton("DFS Visualizer", () -> showPage(new DFSVisualizerPanel(graph, this::setStatus).buildPanel()))
        );

        // Push status to bottom if needed, or just let sidebar grow
        VBox.setVgrow(sidebar, Priority.ALWAYS);
        return sidebar;
    }

    private Button sidebarButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("sidebar-button");
        btn.setOnAction(e -> action.run());
        return btn;
    }

    private HBox buildTopBar() {
        HBox topBar = new HBox();
        topBar.getStyleClass().add("top-bar");
        topBar.setPadding(new Insets(16, 32, 16, 32));
        topBar.setAlignment(Pos.CENTER_LEFT);

        statusLabel = new Label("Ready");
        statusLabel.getStyleClass().add("status-label");

        // Push status to the right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBar.getChildren().addAll(spacer, statusLabel);
        return topBar;
    }

    // ════════════════════════════════════════════
    //   PAGE BUILDERS
    // ════════════════════════════════════════════

    private void showPage(Node pageContent) {
        contentWrapper.setCenter(pageContent);
        FadeTransition ft = new FadeTransition(Duration.millis(250), pageContent);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }

    private ScrollPane buildDashboardPage() {
        VBox content = new VBox(32);
        content.setPadding(new Insets(32, 40, 40, 40));
        content.getStyleClass().add("page-content");

        Label pageTitle = new Label("Overview");
        pageTitle.getStyleClass().add("page-title");

        // Fluid layout for stat cards
        FlowPane statsRow = new FlowPane(24, 24);
        statsRow.getChildren().addAll(
            buildStatCard("Total Airports", String.valueOf(graph.getAirportCount()), "#2563eb"), // Blue
            buildStatCard("Active Flights", String.valueOf(graph.getFlightCount()), "#059669"), // Green
            buildStatCard("Algorithms", "5", "#7c3aed"), // Purple
            buildStatCard("Data Structures", "3", "#ea580c") // Orange
        );

        HBox splitContent = new HBox(32);
        splitContent.getChildren().addAll(buildAlgorithmInfo(), buildDataStructuresInfo());
        HBox.setHgrow(splitContent.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(splitContent.getChildren().get(1), Priority.ALWAYS);

        content.getChildren().addAll(pageTitle, statsRow, splitContent);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("edge-to-edge");
        return scroll;
    }

    private VBox buildStatCard(String label, String value, String accentColor) {
        VBox card = new VBox(12);
        card.getStyleClass().add("stat-card");
        card.setPrefWidth(240);

        Label val = new Label(value);
        val.getStyleClass().add("stat-card-value");
        val.setStyle("-fx-text-fill: " + accentColor + ";");

        Label lbl = new Label(label.toUpperCase());
        lbl.getStyleClass().add("stat-card-title");

        card.getChildren().addAll(val, lbl);
        applySoftShadow(card);
        return card;
    }

    private VBox buildAlgorithmInfo() {
        VBox box = new VBox(16);
        box.getStyleClass().add("info-card");
        applySoftShadow(box);

        Label title = new Label("Algorithms");
        title.getStyleClass().add("info-card-header");
        box.getChildren().add(title);

        String[][] algos = {
            {"Dijkstra (Cost)", "O((V+E)logV)"},
            {"Dijkstra (Time)", "O((V+E)logV)"},
            {"Breadth-First Search", "O(V+E)"},
            {"Depth-First Search", "O(V+E)"},
        };

        for (String[] algo : algos) {
            HBox row = new HBox();
            Label name = new Label(algo[0]);
            name.getStyleClass().add("table-text-primary");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label complexity = new Label(algo[1]);
            complexity.getStyleClass().add("table-text-muted");

            row.getChildren().addAll(name, spacer, complexity);
            box.getChildren().add(row);
        }
        return box;
    }

    private VBox buildDataStructuresInfo() {
        VBox box = new VBox(16);
        box.getStyleClass().add("info-card");
        applySoftShadow(box);

        Label title = new Label("Architecture");
        title.getStyleClass().add("info-card-header");
        box.getChildren().add(title);

        String[][] ds = {
            {"Adjacency List", "Network Graph"},
            {"Priority Queue", "Pathfinding"},
            {"HashMap", "O(1) Lookups"},
        };

        for (String[] d : ds) {
            HBox row = new HBox();
            Label name = new Label(d[0]);
            name.getStyleClass().add("table-text-primary");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label purpose = new Label(d[1]);
            purpose.getStyleClass().add("table-text-muted");

            row.getChildren().addAll(name, spacer, purpose);
            box.getChildren().add(row);
        }
        return box;
    }

    // ════════════════════════════════════════════
    //   HELPERS
    // ════════════════════════════════════════════

    private void loadDataFromCSV() {
        List<Airport> airports = Csvreader.readAirports(Csvreader.AIRPORTS_FILE);
        List<Flight> flights = Csvreader.readFlights(Csvreader.FLIGHTS_FILE);
        for (Airport a : airports) graph.addAirport(a);
        for (Flight f : flights) graph.addFlight(f);
    }

    public void setStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }

    private void applySoftShadow(Node node) {
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 0, 0, 0.05)); // Extremely subtle shadow
        shadow.setRadius(15);
        shadow.setOffsetY(4);
        node.setEffect(shadow);
    }

    public static void main(String[] args) {
        launch(args);
    }
}