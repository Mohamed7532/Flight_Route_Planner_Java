package application;

import graph.FlightGraph;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.Airport;
import utils.AirportSearch;
import utils.Csvreader;

import java.util.List;
import java.util.function.Consumer;

/**
 * AirportPanel.java - Fresh Light Theme Redesign
 */
public class AirportPanel {

    private final FlightGraph graph;
    private final Consumer<String> statusCallback;

    private TableView<Airport> airportTable;
    private ObservableList<Airport> airportData;

    private TextField codeField;
    private TextField nameField;
    private TextField cityField;
    private TextField countryField;
    private TextField searchField;
    private ComboBox<String> searchTypeBox;

    public AirportPanel(FlightGraph graph, Consumer<String> statusCallback) {
        this.graph = graph;
        this.statusCallback = statusCallback;
    }

    public ScrollPane buildPanel() {
        VBox root = new VBox(24);
        root.setPadding(new Insets(32, 40, 40, 40));
        root.getStyleClass().add("page-content");

        // Title
        Label title = new Label("Airport Management");
        title.getStyleClass().add("page-title");

        // Search section
        VBox searchSection = buildSearchSection();
        applySoftShadow(searchSection);

        // Table
        airportTable = buildAirportTable();
        VBox.setVgrow(airportTable, Priority.ALWAYS);
        applySoftShadow(airportTable);

        // Add airport form
        TitledPane addPane = buildAddAirportPane();
        applySoftShadow(addPane);

        // Action buttons
        HBox actionButtons = buildActionButtons();

        root.getChildren().addAll(title, searchSection, airportTable, addPane, actionButtons);
        refreshTable();

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("edge-to-edge");
        return scroll;
    }

    private VBox buildSearchSection() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(16));
        box.setStyle(
            "-fx-background-color: #ffffff; " +
            "-fx-border-color: #e2e8f0; " +
            "-fx-border-width: 1; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8;"
        );

        Label searchLabel = new Label("Search Airports");
        searchLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        searchLabel.setTextFill(Color.web("#0f172a"));

        HBox searchRow = new HBox(12);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        searchTypeBox = new ComboBox<>();
        searchTypeBox.getItems().addAll("Keyword", "City", "Country");
        searchTypeBox.setValue("Keyword");
        searchTypeBox.setPrefWidth(140);
        searchTypeBox.setStyle(getComboStyle());

        searchField = new TextField();
        searchField.setPromptText("Enter search query...");
        searchField.setPrefWidth(350);
        searchField.setStyle(getInputStyle());
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button searchBtn = styledButton("🔍 Search", "#2563eb"); // Primary Blue
        searchBtn.setOnAction(e -> performSearch());

        Button clearBtn = styledButton("✕ Clear", "#64748b"); // Slate
        clearBtn.setOnAction(e -> {
            searchField.clear();
            refreshTable();
        });

        searchRow.getChildren().addAll(searchTypeBox, searchField, searchBtn, clearBtn);
        box.getChildren().addAll(searchLabel, searchRow);

        return box;
    }

    private TableView<Airport> buildAirportTable() {
        TableView<Airport> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(300);
        table.setStyle(
            "-fx-border-color: #e2e8f0; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8;"
        );
        table.setPlaceholder(new Label("No airports found in database"));

        TableColumn<Airport, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("code"));
        codeCol.setPrefWidth(100);

        TableColumn<Airport, String> nameCol = new TableColumn<>("Airport Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Airport, String> cityCol = new TableColumn<>("City");
        cityCol.setCellValueFactory(new PropertyValueFactory<>("city"));

        TableColumn<Airport, String> countryCol = new TableColumn<>("Country");
        countryCol.setCellValueFactory(new PropertyValueFactory<>("country"));

        airportData = FXCollections.observableArrayList();
        table.setItems(airportData);
        table.getColumns().addAll(codeCol, nameCol, cityCol, countryCol);

        return table;
    }

    private TitledPane buildAddAirportPane() {
        VBox formBox = new VBox(16);
        formBox.setPadding(new Insets(16));
        formBox.setStyle("-fx-background-color: #ffffff;");

        GridPane form = new GridPane();
        form.setHgap(16);
        form.setVgap(12);

        codeField = inputField("e.g., LGA");
        nameField = inputField("e.g., LaGuardia Airport");
        cityField = inputField("e.g., New York");
        countryField = inputField("e.g., USA");

        addFormRow(form, 0, "IATA Code *", codeField);
        addFormRow(form, 1, "Airport Name *", nameField);
        addFormRow(form, 2, "City *", cityField);
        addFormRow(form, 3, "Country *", countryField);

        Button addBtn = styledButton("➕ Add Airport", "#059669"); // Green
        addBtn.setOnAction(e -> addAirport());

        Button clearBtn = styledButton("✕ Clear Form", "#64748b"); // Slate
        clearBtn.setOnAction(e -> clearForm());

        HBox btnRow = new HBox(12, addBtn, clearBtn);
        form.add(btnRow, 1, 4);

        formBox.getChildren().add(form);

        TitledPane pane = new TitledPane("➕  Add New Airport", formBox);
        pane.setExpanded(false);
        pane.setStyle("-fx-background-color: transparent; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        return pane;
    }

    private HBox buildActionButtons() {
        HBox box = new HBox(12);
        box.setAlignment(Pos.CENTER_LEFT);

        Button removeBtn = styledButton("🗑 Remove Selected", "#ef4444"); // Red
        removeBtn.setOnAction(e -> removeSelectedAirport());

        Button saveBtn = styledButton("💾 Save to CSV", "#475569");
        saveBtn.setOnAction(e -> saveAirports());

        Button loadBtn = styledButton("📂 Reload from CSV", "#94a3b8");
        loadBtn.setOnAction(e -> loadAirports());

        box.getChildren().addAll(removeBtn, saveBtn, loadBtn);
        return box;
    }

    // ════════════════════════════════════════════
    //   ACTIONS (Logic remains identical)
    // ════════════════════════════════════════════

    private void addAirport() {
        String code = codeField.getText().trim().toUpperCase();
        String name = nameField.getText().trim();
        String city = cityField.getText().trim();
        String country = countryField.getText().trim();

        if (code.isEmpty() || name.isEmpty() || city.isEmpty() || country.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Fields", "Please fill all required fields.");
            return;
        }

        if (code.length() < 2 || code.length() > 4) {
            showAlert(Alert.AlertType.WARNING, "Invalid Code", "IATA code should be 2–4 characters.");
            return;
        }

        Airport airport = new Airport(code, name, city, country);
        if (graph.addAirport(airport)) {
            refreshTable();
            clearForm();
            statusCallback.accept("Airport added: " + code);
        } else {
            showAlert(Alert.AlertType.WARNING, "Duplicate", "Airport '" + code + "' already exists.");
        }
    }

    private void removeSelectedAirport() {
        Airport selected = airportTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select an airport to remove.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Removal");
        confirm.setHeaderText(null);
        confirm.setContentText("Remove '" + selected.getCode() + "'? All connected flights will be removed.");
        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                graph.removeAirport(selected.getCode());
                refreshTable();
                statusCallback.accept("Removed: " + selected.getCode());
            }
        });
    }

    private void performSearch() {
        String query = searchField.getText().trim();
        String type = searchTypeBox.getValue();
        List<Airport> results;

        switch (type) {
            case "City": results = AirportSearch.searchByCity(graph.getAllAirports(), query); break;
            case "Country": results = AirportSearch.searchByCountry(graph.getAllAirports(), query); break;
            default: results = AirportSearch.searchByKeyword(graph.getAllAirports(), query);
        }

        airportData.setAll(results);
        statusCallback.accept("Found " + results.size() + " airport(s).");
    }

    private void saveAirports() {
        Csvreader.saveAirports(graph.getAllAirports(), Csvreader.AIRPORTS_FILE);
        showAlert(Alert.AlertType.INFORMATION, "Saved", "Airports saved successfully.");
        statusCallback.accept("Airports saved");
    }

    private void loadAirports() {
        List<Airport> airports = Csvreader.readAirports(Csvreader.AIRPORTS_FILE);
        for (Airport a : airports) graph.addAirport(a);
        refreshTable();
        statusCallback.accept("Airports reloaded: " + graph.getAirportCount());
    }

    private void refreshTable() {
        airportData.setAll(graph.getAllAirports());
    }

    private void clearForm() {
        codeField.clear();
        nameField.clear();
        cityField.clear();
        countryField.clear();
    }

    private void addFormRow(GridPane grid, int row, String labelText, TextField field) {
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