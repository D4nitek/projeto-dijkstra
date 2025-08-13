package pt.pa.view.dialogs;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pt.pa.controller.TransportMapController;
import pt.pa.model.Route;
import pt.pa.model.TransportMap;
import pt.pa.utils.TransportationType;

import java.util.function.Consumer;
import java.util.function.Function;

import static pt.pa.model.TransportMap.getStop;

/**
 * Represents the dialog with all information of a route.
 */
public class RouteInfoDialog {
    private final TransportMapController controller;
    private final boolean isBoatRoute;

    /**
     * Constructor for the RouteInfoDialog class.
     *
     * @param route      The route to show the information.
     * @param model      The model of the application.
     * @param controller The controller of the application.
     */
    public RouteInfoDialog(Route route, TransportMap model, TransportMapController controller) {
        this.controller = controller;
        this.isBoatRoute = route.getTransportEnabled(TransportationType.BOAT);
        String fontStyle = "-fx-font-size: 16";

        Stage popup = new Stage();
        popup.setWidth(600);
        popup.setHeight(400);
        popup.setResizable(false);

        popup.setTitle("Route Information - " + route.getStopCodeStart() + " to " + route.getStopCodeEnd());

        // Route Information Labels
        Label startStop = new Label(
                "Route Start: " + getStop(route.getStopCodeStart(), model.getGraph()).element().getStopName()
                        + " (" + route.getStopCodeStart() + ")\n");
        Label endStop = new Label(
                "Route End: " + getStop(route.getStopCodeEnd(), model.getGraph()).element().getStopName()
                        + " (" + route.getStopCodeEnd() + ")\n");

        startStop.setStyle(fontStyle);
        endStop.setStyle(fontStyle);

        Button saveButton = new Button("Save");

        TableView<RouteRow> routeCostTable = new TableView<>();

        TableColumn<RouteRow, Boolean> enabledCol = getCol();

        // Other Columns
        TableColumn<RouteRow, String> costTypeCol = new TableColumn<>("Transportation Type");
        costTypeCol.setCellValueFactory(new PropertyValueFactory<>("transportationType"));

        TableColumn<RouteRow, Double> costValueCol = new TableColumn<>("Route Cost");
        costValueCol.setCellValueFactory(new PropertyValueFactory<>("cost"));

        TableColumn<RouteRow, Double> routeDurationCol = new TableColumn<>("Route Duration");
        routeDurationCol.setCellValueFactory(new PropertyValueFactory<>("duration"));

        TableColumn<RouteRow, Double> routeDistanceCol = new TableColumn<>("Route Distance");
        routeDistanceCol.setCellValueFactory(new PropertyValueFactory<>("distance"));

        if (this.controller != null) {
            routeCostTable.getColumns().add(enabledCol);
        }

        costValueCol.setCellFactory(col -> createEditableDoubleCell(row -> row::setCost));
        routeDurationCol.setCellFactory(col -> createEditableDoubleCell(row -> row::setDuration));
        routeDistanceCol.setCellFactory(col -> createEditableDoubleCell(row -> row::setDistance));


        routeCostTable.getColumns().addAll(costTypeCol, costValueCol, routeDurationCol, routeDistanceCol);

        if (this.controller != null) {
            routeCostTable.setEditable(true);
        }

        routeCostTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Populate the TableView with data
        for (TransportationType transportType : TransportationType.values()) {
            RouteRow row = new RouteRow(
                    transportType.toString(),
                    route.getCost(transportType),
                    route.getDuration(transportType),
                    route.getDistance(transportType),
                    route.getTransportEnabled(transportType) ? new SimpleBooleanProperty(true) : new SimpleBooleanProperty(false)
            );
            routeCostTable.getItems().add(row);
        }

        saveButton.setOnAction(event -> {

            if (controller != null) {
                controller.doSave("Route Information Updated - " + getStop(route.getStopCodeStart(), model.getGraph()).element().getStopName() + " to " +getStop(route.getStopCodeEnd(), model.getGraph()).element().getStopName());
            }

            if (isBoatRoute) {
                for (RouteRow row : routeCostTable.getItems()) {
                    if (row.getTransportationType().equals(TransportationType.BOAT.toString())) {
                        route.setTransportEnabled(TransportationType.BOAT, row.isEnabled());
                        route.setTransportCost(TransportationType.BOAT, row.getCost());
                        route.setTransportDuration(TransportationType.BOAT, row.getDuration());
                        route.setTransportDistance(TransportationType.BOAT, row.getDistance());
                    }
                }
            } else {
                for (RouteRow row : routeCostTable.getItems()) {
                    if (!row.getTransportationType().equals(TransportationType.BOAT.toString())) {
                        TransportationType transportType = TransportationType.valueOf(row.getTransportationType());
                        route.setTransportEnabled(transportType, row.isEnabled());
                        route.setTransportCost(transportType, row.getCost());
                        route.setTransportDuration(transportType, row.getDuration());
                        route.setTransportDistance(transportType, row.getDistance());
                    }
                }
            }

            popup.close();
        });


        // Layout
        VBox mainLayout = new VBox(30);
        mainLayout.setStyle("-fx-padding: 20;");
        mainLayout.getChildren().addAll(startStop, endStop);
        if (this.controller != null) {
            mainLayout.getChildren().add(saveButton);
        }
        mainLayout.getChildren().add(routeCostTable);

        Scene scene = new Scene(mainLayout);
        popup.setScene(scene);
        popup.showAndWait();
    }

    /**
     * Get the TableColumn that contains the CheckBoxes to enable/disable the route.
     *
     * @return The TableColumn that contains the CheckBoxes to enable/disable the route.
     */
    private static TableColumn<RouteRow, Boolean> getCol() {
        TableColumn<RouteRow, Boolean> enabledCol = new TableColumn<>("Enabled");
        enabledCol.setCellValueFactory(cellData -> cellData.getValue().enabledProperty());
        enabledCol.setCellFactory(CheckBoxTableCell.forTableColumn(enabledCol));

        enabledCol.setCellFactory(col -> {
            CheckBox checkBox = new CheckBox();
            TableCell<RouteRow, Boolean> cell = new TableCell<RouteRow, Boolean>() {
                @Override
                public void updateItem(Boolean item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        setGraphic(checkBox);
                        RouteRow row = getTableView().getItems().get(getIndex());
                        checkBox.setSelected(row.isEnabled());

                        checkBox.setOnAction(event -> {
                            row.toggleEnabled();
                        });

                    }
                }
            };

            cell.setAlignment(Pos.CENTER);
            return cell;
        });
        return enabledCol;
    }

    /**
     * Create a TableCell that allows editing a Double value.
     *
     * @param valueSetter The function that sets the value in the RouteRow object.
     * @return The TableCell that allows editing a Double value.
     */
    private TableCell<RouteRow, Double> createEditableDoubleCell(Function<RouteRow, Consumer<Double>> valueSetter) {
        return new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() < 0) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item != null ? String.format("%.2f", item) : null);
                    if (getIndex() == getTableView().getItems().size() - 1) {
                        if (controller != null) {
                            setEditable(true);
                            setOnMouseClicked(event -> {
                                if (event.getClickCount() == 2) {
                                    startEdit();
                                }
                            });
                        }
                    } else {
                        setEditable(false);
                    }
                }
            }

            /**
             * This method is called when the user starts editing the cell.
             */
            @Override
            public void startEdit() {
                if (isEditable() && getIndex() == getTableView().getItems().size() - 1) {
                    super.startEdit();
                    TextField textField = new TextField(getItem() != null ? getItem().toString() : "");
                    textField.setOnAction(e -> {
                        try {
                            String input = textField.getText().trim();
                            Double newValue = input.isEmpty() ? null : Double.valueOf(input);
                            commitEdit(newValue);
                        } catch (NumberFormatException ex) {
                            cancelEdit();
                        }
                    });
                    setGraphic(textField);
                    setText(null);
                }
            }

            /**
             * This method is called when the user cancels the edit.
             */
            @Override
            public void cancelEdit() {
                super.cancelEdit();
                setText(getItem() != null ? String.format("%.2f", getItem()) : null);
                setGraphic(null);
            }

            /**
             * This method is called when the user commits the edit.
             * @param newValue The new value to be commited.
             */
            @Override
            public void commitEdit(Double newValue) {
                super.commitEdit(newValue);
                RouteRow row = getTableView().getItems().get(getIndex());
                valueSetter.apply(row).accept(newValue);
            }
        };
    }

    /**
     * Represents a row in the TableView of the Route Information dialog.
     * Contains the transportation type, cost, duration, distance and a boolean property to enable/disable the route.
     */
    public static class RouteRow {
        private final String transportationType;
        private Double cost;
        private Double duration;
        private Double distance;
        /**
         * Enables or disables a route
         */
        private final BooleanProperty enabled;

        /**
         * Constructor for the RouteRow class.
         *
         * @param transportationType The transportation type.
         * @param cost               The cost of the route.
         * @param duration           The duration of the route.
         * @param distance           The distance of the route.
         * @param enabled            The boolean property to enable/disable the route.
         */
        public RouteRow(String transportationType, Double cost, Double duration, Double distance, SimpleBooleanProperty enabled) {
            this.transportationType = transportationType;
            this.cost = cost;
            this.duration = duration;
            this.distance = distance;
            this.enabled = enabled;
        }

        /**
         * Get the transportation type.
         *
         * @return the transportation type.
         */
        public String getTransportationType() {
            return transportationType;
        }

        /**
         * Get the cost of the route.
         *
         * @return the cost of the route.
         */
        public Double getCost() {
            return cost;
        }

        /**
         * Get the duration of the route.
         *
         * @return the duration of the route.
         */
        public Double getDuration() {
            return duration;
        }

        /**
         * Get the distance of the route.
         *
         * @return the distance of the route.
         */
        public Double getDistance() {
            return distance;
        }

        /**
         * Get the boolean property to enable/disable the route.
         *
         * @return the boolean property to enable/disable the route.
         */
        public boolean isEnabled() {
            return enabled.get();
        }

        /**
         * Toggle the enabled property.
         */
        public void toggleEnabled() {
            enabled.set(!enabled.get());
        }

        /**
         * Get the boolean property to enable/disable the route.
         *
         * @return the boolean property to enable/disable the route.
         */
        public BooleanProperty enabledProperty() {
            return enabled;
        }

        /**
         * Set the cost of the route.
         *
         * @param cost the cost of the route.
         */
        public void setCost(Double cost) {
            this.cost = cost;
        }

        /**
         * Set the duration of the route.
         *
         * @param duration the duration of the route.
         */
        public void setDuration(Double duration) {
            this.duration = duration;
        }

        /**
         * Set the distance of the route.
         *
         * @param distance the distance of the route.
         */
        public void setDistance(Double distance) {
            this.distance = distance;
        }
    }
}
