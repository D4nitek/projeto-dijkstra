package pt.pa.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.*;
import pt.pa.controller.TransportMapController;
import javafx.geometry.Insets;
import pt.pa.memento.Caretaker;
import pt.pa.model.TransportMap;
import pt.pa.utils.TransportationType;

/**
 * Represents the user interface of the Integrated Transportation System
 */
public class TransportMapView extends BorderPane implements TransportMapUI {

    private Button addStopButton, removeStopButton, addRouteButton, removeRouteButton;
    private Button leastCostButton, stopsByLimitButton, personalizePathButton, showMetricsButton;
    private Button undoButton;
    private Label totalStopCountLabel, isolatedStopCountLabel, nonIsolatedStopCountLabel, routeCountLabel, busRoutesCountLabel, trainRoutesCountLabel, walkingRoutesCountLabel, boatRoutesCountLabel, bicycleRoutesCountLabel;

    private ListView<String> mementoList;

    private MapView mapView;

    private TransportMap model;

    /**
     * Constructs the TransportMapView
     * @param model [TransportMap]
     */
    public TransportMapView(TransportMap model) {
        this.model = model;
        createLayout();
        updateMetrics();
    }

    /**
     * Generates the layout of the stage.
     */
    private void createLayout() {
        this.setPadding(new Insets(20, 50, 20, 50));

        this.getStyleClass().add("background");

        addStopButton = new Button("Add Stop");
        removeStopButton = new Button("Remove Stop");
        addRouteButton = new Button("Add Route");
        removeRouteButton = new Button("Remove Route");
        leastCostButton = new Button("Least Cost Path");
        stopsByLimitButton = new Button("Stops by Limit");
        personalizePathButton = new Button("Personalize Path");
        showMetricsButton = new Button("Show Metrics");

        totalStopCountLabel = new Label("Number of Stops: " + model.getStops().size());
        routeCountLabel = new Label("Number of Routes: " + model.getRoutes().size());
        isolatedStopCountLabel = new Label("Number of Isolated Stops: " + model.getIsolatedStopCount());
        nonIsolatedStopCountLabel = new Label("Number of Non-Isolated Stops: " + model.getNonIsolatedStopCount());
        busRoutesCountLabel = new Label("Number of Bus Routes: " + model.getRoutesPerTransportCount(TransportationType.BUS));
        trainRoutesCountLabel = new Label("Number of Train Routes: " + model.getRoutesPerTransportCount(TransportationType.TRAIN));
        walkingRoutesCountLabel = new Label("Number of Walking Routes: " + model.getRoutesPerTransportCount(TransportationType.WALKING));
        boatRoutesCountLabel = new Label("Number of Boat Routes: " + model.getRoutesPerTransportCount(TransportationType.BOAT));
        bicycleRoutesCountLabel = new Label("Number of Bicycle Routes: " + model.getRoutesPerTransportCount(TransportationType.BICYCLE));

        VBox buttonVBox = new VBox();
        buttonVBox.setSpacing(10);
        buttonVBox.setStyle("-fx-padding: 20 0 0 0;");
        buttonVBox.setAlignment(Pos.TOP_CENTER);
        buttonVBox.getChildren().addAll(addStopButton, removeStopButton, addRouteButton, removeRouteButton, leastCostButton, stopsByLimitButton, personalizePathButton);

        buttonVBox.getChildren().forEach(button -> {
            ((Button) button).setPrefWidth(250);
            ((Button) button).setPrefHeight(50);
            ((Button) button).getStyleClass().add("button");
        });

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Stops");
        yAxis.setLabel("Degree");

        VBox metricsVBox = new VBox();
        metricsVBox.setSpacing(15);
        metricsVBox.setAlignment(Pos.CENTER);
        metricsVBox.getChildren().addAll(totalStopCountLabel, isolatedStopCountLabel, nonIsolatedStopCountLabel, routeCountLabel, busRoutesCountLabel, trainRoutesCountLabel, walkingRoutesCountLabel, boatRoutesCountLabel, bicycleRoutesCountLabel, showMetricsButton);

        showMetricsButton.getStyleClass().add("button");
        showMetricsButton.setPrefWidth(250);
        showMetricsButton.setPrefHeight(50);

        metricsVBox.getChildren().forEach(item -> {
            if (item instanceof Label) {
                ((Label) item).getStyleClass().add("label");
            }
        });

        buttonVBox.getChildren().add(metricsVBox);
        setLeft(buttonVBox);

        mapView = new MapView(model);
        setCenter(mapView);

        mementoList = new ListView<>();
        ObservableList<String> mementoItems = FXCollections.observableArrayList();
        mementoList.setItems(mementoItems);

        undoButton = new Button("Undo");
        undoButton.setDisable(true);

        VBox mementoVbox = new VBox(10);
        mementoVbox.getChildren().addAll(new Label("History"), mementoList, undoButton);

        setRight(mementoVbox);

    }

    /**
     * Set the triggers for the buttons.
     * @param controller [TransportMapController] Controller to set the triggers.
     */
    @Override
    public void setTriggers(TransportMapController controller) {

        addStopButton.setOnAction(event -> {
            controller.doAddStopToMap();
        });

        removeStopButton.setOnAction(event -> {
            controller.doRemoveStopFromMap();
        });

        addRouteButton.setOnAction(event -> {
            controller.doAddRouteToMap();
        });

        removeRouteButton.setOnAction(event -> {
            controller.doRemoveRouteFromMap();
        });

        showMetricsButton.setOnAction(event -> {
            controller.doShowMetrics();
        });

        leastCostButton.setOnAction(event -> {
            controller.doLeastCostPath();
        });

        stopsByLimitButton.setOnAction(event -> {
            controller.doStopsByLimit();
        });

        personalizePathButton.setOnAction(event -> {
            controller.doPersonalizePath();
        });

        undoButton.setOnAction(event -> {
            controller.doUndo();
        });

        mapView.setTriggers(controller);
    }

    /**
     * Updates the view.
     * @param o the object to update.
     */
    @Override
    public void update(Object o) {
        if (o instanceof TransportMap model) {
            this.model = model;
            updateMap();
            updateMetrics();
        }
    }

    /**
     * Updates the memento list.
     * @param caretaker [Caretaker] Caretaker to update the memento list.
     */
    public void updateMementoList(Caretaker caretaker) {
        mementoList.getItems().clear();
        mementoList.getItems().addAll(caretaker.getMementoDescriptions());
        undoButton.setDisable(mementoList.getItems().isEmpty());
    }

    /**
     * Updates the map.
     */
    public void updateMap() {
        this.mapView.update(this.model);
    }

    /**
     * Updates the stop count label.
     */
    @Override
    public void updateStopCountLabel() {
        totalStopCountLabel.setText("Number of Stops: " + model.getStops().size());
        isolatedStopCountLabel.setText("Number of Isolated Stops: " + model.getIsolatedStopCount());
        nonIsolatedStopCountLabel.setText("Number of Non-Isolated Stops: " + model.getNonIsolatedStopCount());
    }

    /**
     * Updates the route count label.
     */
    @Override
    public void updateRouteCountLabel() {
        routeCountLabel.setText("Number of Routes: " + model.getRoutes().size());
        busRoutesCountLabel.setText("Number of Bus Routes: " + model.getRoutesPerTransportCount(TransportationType.BUS));
        trainRoutesCountLabel.setText("Number of Train Routes: " + model.getRoutesPerTransportCount(TransportationType.TRAIN));
        walkingRoutesCountLabel.setText("Number of Walking Routes: " + model.getRoutesPerTransportCount(TransportationType.WALKING));
        boatRoutesCountLabel.setText("Number of Boat Routes: " + model.getRoutesPerTransportCount(TransportationType.BOAT));
        bicycleRoutesCountLabel.setText("Number of Bicycle Routes: " + model.getRoutesPerTransportCount(TransportationType.BICYCLE));
    }

    /**
     * Updates the metrics.
     */
    @Override
    public void updateMetrics() {
        updateStopCountLabel();
        updateRouteCountLabel();
    }
}