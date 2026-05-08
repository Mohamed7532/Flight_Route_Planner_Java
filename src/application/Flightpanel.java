package application;

import graph.FlightGraph;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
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
import utils.Csvreader;

import java.util.List;
import java.util.function.Consumer;

/**
 * FlightPanel.java - Fresh Light Theme Redesign
 */
public class Flightpanel {

    private final FlightGraph graph;
    private final Consumer<String> statusCallback;

    private TableView<Flight> flightTable;
    private ObservableList<Flight> flightData;

    private ComboBox<String> srcBox;
    private ComboBox<String> dstBox;
    private TextField costField;
    private TextField durationField;
    private TextField airlineField;

    private ComboBox<String> filterBox;
    private TextField filterField;

    public Flightpanel(FlightGraph graph, Consumer<String> statusCallback) {
        this.graph = graph;
        this.statusCallback = statusCallback;
    }

    public ScrollPane buildPanel() {
        VBox root = new VBox(24);
        root.setPadding(new Insets(32, 40, 40, 40));
        root.getStyleClass().add("page-content");

        Label title = new Label("Flight Management");
        title.getStyleClass().add("page-title");

        VBox filterSection = buildFilterSection();
        applySoftShadow(filterSection);

        flightTable = buildFlightTable();
        VBox.setVgrow(flightTable, Priority.ALWAYS);
        applySoftShadow(flightTable);

        TitledPane addPane = buildAddFlightPane();
        applySoftShadow(addPane);

        HBox actionButtons = buildActionButtons();

        root.getChildren().addAll(title, filterSection, flightTable, addPane, actionButtons);
        refreshTable();

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("edge-to-edge");
        return scroll;
    }

    private VBox buildFilterSection() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(16));
        box.setStyle(
            "-fx-background-color: #ffffff; " +
            "-fx-border-color: #e2e8f0; " +
            "-fx-border-width: 1; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8;"
        );

        Label filterLabel = new Label("Filter Flights");
        filterLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        filterLabel.setTextFill(Color.web("#0f172a"));

        HBox filterRow = new HBox(12);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        filterBox = new ComboBox<>();
        filterBox.getItems().addAll("All Flights", "By Source", "By Destination");
        filterBox.setValue("All Flights");
        filterBox.setPrefWidth(160);
        filterBox.setStyle(getComboStyle());

        filterField = new TextField();
        filterField.setPromptText("Airport code...");
        filterField.setPrefWidth(220);
        filterField.setStyle(getInputStyle());

        Button filterBtn = styledButton("🔍 Filter", "#2563eb"); // Blue
        filterBtn.setOnAction(e -> applyFilter());

        Button clearBtn = styledButton("✕ Show All", "#64748b"); // Slate
        clearBtn.setOnAction(e -> {
            filterField.clear();
            filterBox.setValue("All Flights");
            refreshTable();
        });

        filterRow.getChildren().addAll(filterBox, filterField, filterBtn, clearBtn);
        box.getChildren().addAll(filterLabel, filterRow);

        return box;
    }

    private TableView<Flight> buildFlightTable() {
        TableView<Flight> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(300);
        table.setStyle(
            "-fx-border-color: #e2e8f0; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8;"
        );
        table.setPlaceholder(new Label("No flights found"));

        TableColumn<Flight, String> srcCol = new TableColumn<>("From");
        srcCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSource()));
        srcCol.setPrefWidth(80);

        TableColumn<Flight, String> dstCol = new TableColumn<>("To");
        dstCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDestination()));
        dstCol.setPrefWidth(80);

        TableColumn<Flight, Double> costCol = new TableColumn<>("Cost ($)");
        costCol.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getCost()).asObject());
        costCol.setPrefWidth(100);

        TableColumn<Flight, String> durCol = new TableColumn<>("Duration");
        durCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormattedDuration()));
        durCol.setPrefWidth(110);

        TableColumn<Flight, String> airlineCol = new TableColumn<>("Airline");
        airlineCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAirline()));

        flightData = FXCollections.observableArrayList();
        table.setItems(flightData);
        table.getColumns().addAll(srcCol, dstCol, costCol, durCol, airlineCol);

        return table;
    }

    private TitledPane buildAddFlightPane() {
        VBox formBox = new VBox(16);
        formBox.setPadding(new Insets(16));
        formBox.setStyle("-fx-background-color: #ffffff;");

        GridPane form = new GridPane();
        form.setHgap(16);
        form.setVgap(12);

        List<Airport> airports = graph.getAllAirports();
        ObservableList<String> codes = FXCollections.observableArrayList();
        airports.stream().map(Airport::getCode).sorted().forEach(codes::add);

        srcBox = new ComboBox<>(codes);
        srcBox.setPromptText("Select source");
        srcBox.setPrefWidth(220);
        srcBox.setStyle(getComboStyle());

        dstBox = new ComboBox<>(codes);
        dstBox.setPromptText("Select destination");
        dstBox.setPrefWidth(220);
        dstBox.setStyle(getComboStyle());

        costField = inputField("e.g., 450");
        durationField = inputField("e.g., 180");
        airlineField = inputField("e.g., Emirates");

        addFormRow(form, 0, "Source *", srcBox);
        addFormRow(form, 1, "Destination *", dstBox);
        addFormRow(form, 2, "Cost (USD) *", costField);
        addFormRow(form, 3, "Duration (min) *", durationField);
        addFormRow(form, 4, "Airline", airlineField);

        Button addBtn = styledButton("➕ Add Flight", "#059669"); // Green
        addBtn.setOnAction(e -> addFlight());

        Button clearBtn = styledButton("✕ Clear", "#64748b"); // Slate
        clearBtn.setOnAction(e -> clearForm());

        form.add(new HBox(12, addBtn, clearBtn), 1, 5);
        formBox.getChildren().add(form);

        TitledPane pane = new TitledPane("➕  Add New Flight", formBox);
        pane.setExpanded(false);
        pane.setStyle("-fx-background-color: transparent; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        return pane;
    }

    private HBox buildActionButtons() {
        HBox box = new HBox(12);
        box.setAlignment(Pos.CENTER_LEFT);

        Button removeBtn = styledButton("🗑 Remove Selected", "#ef4444"); // Red
        removeBtn.setOnAction(e -> removeSelectedFlight());

        Button saveBtn = styledButton("💾 Save to CSV", "#475569");
        saveBtn.setOnAction(e -> saveFlights());

        Button loadBtn = styledButton("📂 Reload from CSV", "#94a3b8");
        loadBtn.setOnAction(e -> loadFlights());

        box.getChildren().addAll(removeBtn, saveBtn, loadBtn);
        return box;
    }

    // ════════════════════════════════════════════
    //   ACTIONS (Logic remains identical)
    // ════════════════════════════════════════════

    private void addFlight() {
        String src = srcBox.getValue();
        String dst = dstBox.getValue();
        String costStr = costField.getText().trim();
        String durStr = durationField.getText().trim();
        String airline = airlineField.getText().trim();

        if (src == null || dst == null || costStr.isEmpty() || durStr.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Fields", "Fill all required fields.");
            return;
        }

        if (src.equals(dst)) {
            showAlert(Alert.AlertType.WARNING, "Invalid", "Source and destination cannot be the same.");
            return;
        }

        try {
            double cost = Double.parseDouble(costStr);
            int duration = Integer.parseInt(durStr);

            if (cost <= 0 || duration <= 0) {
                showAlert(Alert.AlertType.WARNING, "Invalid Values", "Cost and duration must be positive.");
                return;
            }

            Flight flight = new Flight(src, dst, cost, duration, airline.isEmpty() ? "Unknown" : airline);

            if (graph.addFlight(flight)) {
                refreshTable();
                clearForm();
                statusCallback.accept("Flight added: " + src + " → " + dst);
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Could not add flight.");
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input", "Cost and duration must be numeric.");
        }
    }

    private void removeSelectedFlight() {
        Flight selected = flightTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a flight to remove.");
            return;
        }

        if (graph.removeFlight(selected.getSource(), selected.getDestination())) {
            refreshTable();
            statusCallback.accept("Flight removed: " + selected.getSource() + " → " + selected.getDestination());
        }
    }

    private void applyFilter() {
        String type = filterBox.getValue();
        String query = filterField.getText().trim().toUpperCase();

        if (type.equals("All Flights") || query.isEmpty()) {
            refreshTable();
            return;
        }

        List<Flight> filtered = graph.getAllFlights().stream()
            .filter(f -> type.equals("By Source") ? f.getSource().equalsIgnoreCase(query) 
                       : f.getDestination().equalsIgnoreCase(query))
            .toList();

        flightData.setAll(filtered);
        statusCallback.accept("Filtered: " + filtered.size() + " flight(s)");
    }

    private void saveFlights() {
        Csvreader.saveFlights(graph.getAllFlights(), Csvreader.FLIGHTS_FILE);
        showAlert(Alert.AlertType.INFORMATION, "Saved", "Flights saved successfully.");
        statusCallback.accept("Flights saved");
    }

    private void loadFlights() {
        List<Flight> flights = Csvreader.readFlights(Csvreader.FLIGHTS_FILE);
        for (Flight f : flights) graph.addFlight(f);
        refreshTable();
        statusCallback.accept("Flights reloaded: " + graph.getFlightCount());
    }

    private void refreshTable() {
        flightData.setAll(graph.getAllFlights());
    }

    private void clearForm() {
        srcBox.setValue(null);
        dstBox.setValue(null);
        costField.clear();
        durationField.clear();
        airlineField.clear();
    }

    private void addFormRow(GridPane grid, int row, String labelText, javafx.scene.Node field) {
        Label label = new Label(labelText);
        label.setTextFill(Color.web("#475569"));
        label.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        grid.add(label, 0, row);
        grid.add(field, 1, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
    }

    // ════════════════════════════════════════════
    //   STYLING HELPERS
    // ════════════════════════════════════════════

    private TextField inputField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(getInputStyle());
        return tf;
    }

    private Button styledButton(String text, String bgColor) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: " + bgColor + "; " +
            "-fx-text-fill: white; " +
            "-fx-background-radius: 6; " +
            "-fx-padding: 8 16 8 16; " +
            "-fx-font-weight: bold; " +
            "-fx-cursor: hand;"
        );
        return btn;
    }

    private String getInputStyle() {
        return "-fx-background-color: #f8fafc; " +
               "-fx-text-fill: #0f172a; " +
               "-fx-prompt-text-fill: #94a3b8; " +
               "-fx-border-color: #e2e8f0; " +
               "-fx-border-radius: 6; " +
               "-fx-padding: 8;";
    }

    private String getComboStyle() {
        return "-fx-background-color: #f8fafc; " +
               "-fx-text-fill: #0f172a; " +
               "-fx-border-color: #e2e8f0; " +
               "-fx-border-radius: 6;";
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