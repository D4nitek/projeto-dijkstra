package pt.pa.view.leastcost;

import com.brunomnsilva.smartgraph.graph.Vertex;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import pt.pa.LoggerManager;
import pt.pa.controller.LeastCostController;
import pt.pa.model.Route;
import pt.pa.model.Stop;
import pt.pa.model.TransportMap;
import pt.pa.utils.OptimizationType;
import pt.pa.utils.TransportationType;
import pt.pa.view.MapView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static pt.pa.utils.Util.setConverter;

/**
 * Represents the User Interface, implementing LeastCostUI,
 * allowing the interaction with the user.
 */
public class LeastCostView extends BorderPane implements LeastCostUI {

    private final TransportMap model;
    private TransportMap representationModel;

    private Button findPathButton;
    private ComboBox<Vertex<Stop>> originStopCombobox;
    private ComboBox<Vertex<Stop>> destinationStopCombobox;
    private ToggleGroup optimizationGroup;
    private List<CheckBox> checkBoxList;
    private MapView mapView;
    private Label costLabel;

    /**
     * Constructs the LeastCostView
     *
     * @param model [TransportMap]
     */
    public LeastCostView(TransportMap model) {
        this.model = model.copy();
        this.representationModel = model;
        doLayout();
    }

    /**
     * Sets the triggers for the buttons
     *
     * @param controller [LeastCostController] the controller to set the triggers to.
     */
    public void setTriggers(LeastCostController controller) {
        findPathButton.setOnAction(event -> {
            if (originStopCombobox.getValue() != null && destinationStopCombobox.getValue() != null) {
                LoggerManager.logInfo("User seeing least cost path");

                OptimizationType optimization = (OptimizationType) optimizationGroup.getSelectedToggle().getUserData();
                controller.doFindPath(originStopCombobox.getValue(), destinationStopCombobox.getValue(), getCheckedCheckBoxes(checkBoxList), optimization);
            } else {
                LoggerManager.logError("Origin stop and destination stop should be selected");
            }
        });

        mapView.setTriggers(null);
    }

    /**
     * Updates the observers
     *
     * @param o [Object]
     */
    @Override
    public void update(Object o) {
        if (o instanceof TransportMap newModel) {
            this.representationModel = newModel;
            updateMap();
        }
    }

    /**
     * Paints the routes according the transportation type.
     *
     * @param routes [Map]
     */
    public void paintRoutes(Map<TransportationType, List<Route>> routes) {
        for (Map.Entry<TransportationType, List<Route>> entry : routes.entrySet()) {
            for (Route route : entry.getValue()) {
                this.mapView.paintRoute(route, entry.getKey());
            }
        }
    }

    /**
     * Updates the costLabel with the cost value according the optimization chosen.
     *
     * @param cost [double]
     */
    public void updateCost(double cost) {
        costLabel.setText(optimizationGroup.getSelectedToggle().getUserData() + " Cost: " + cost);
    }

    /**
     * Verifies what boxes are checked.
     *
     * @param checkBoxes [List<CheckBox>]
     * @return the boxes checked
     */
    private List<TransportationType> getCheckedCheckBoxes(List<CheckBox> checkBoxes) {
        List<TransportationType> checked = new ArrayList<>();
        checkBoxes.forEach(checkBox -> {
            if (checkBox.isSelected()) {
                checked.add((TransportationType) checkBox.getUserData());
            }
        });
        return checked;
    }

    /**
     * Generates the layout of the stage.
     */
    public void doLayout() {
        HBox originBox = new HBox(10);
        originBox.setAlignment(Pos.CENTER);
        Label originLabel = new Label("Origin Stop:");
        originLabel.setPrefWidth(200);
        originLabel.setAlignment(Pos.CENTER_RIGHT);
        originStopCombobox = new ComboBox<>();
        originBox.getChildren().addAll(originLabel, originStopCombobox);

        HBox destinationBox = new HBox(10);
        destinationBox.setAlignment(Pos.CENTER);
        Label destinationLabel = new Label("Destination Stop:");
        destinationLabel.setPrefWidth(200);
        destinationLabel.setAlignment(Pos.CENTER_RIGHT);
        destinationStopCombobox = new ComboBox<>();
        destinationBox.getChildren().addAll(destinationLabel, destinationStopCombobox);

        for (Vertex<Stop> stop : model.getStops().stream().sorted((s1, s2) -> s1.element().getStopName().compareTo(s2.element().getStopName())).toList()) {
            originStopCombobox.getItems().add(stop);
            destinationStopCombobox.getItems().add(stop);
        }

        setConverter(originStopCombobox);
        setConverter(destinationStopCombobox);

        VBox optimizationTypes = new VBox(10);
        optimizationTypes.setAlignment(Pos.CENTER);
        optimizationGroup = new ToggleGroup();
        RadioButton distanceRadio = new RadioButton("Distance");
        RadioButton durationRadio = new RadioButton("Duration");
        RadioButton sustainabilityRadio = new RadioButton("Sustainability");
        distanceRadio.setUserData(OptimizationType.DISTANCE);
        durationRadio.setUserData(OptimizationType.DURATION);
        sustainabilityRadio.setUserData(OptimizationType.SUSTAINABILITY);
        distanceRadio.setSelected(true);

        optimizationTypes.getChildren().addAll(distanceRadio, durationRadio, sustainabilityRadio);
        optimizationTypes.getChildren().forEach(node -> {
            RadioButton radio = (RadioButton) node;
            radio.setToggleGroup(optimizationGroup);
            radio.getStyleClass().add("radio-button");
            radio.setPrefWidth(150);
        });

        VBox transportationTypes = new VBox(10);
        transportationTypes.setAlignment(Pos.CENTER);
        checkBoxList = List.of(new CheckBox("Bus"), new CheckBox("Train"), new CheckBox("Walking"), new CheckBox("Boat"), new CheckBox("Bicycle"));
        checkBoxList.get(0).setStyle("-fx-text-fill: yellow");
        checkBoxList.get(1).setStyle("-fx-text-fill: blue");
        checkBoxList.get(2).setStyle("-fx-text-fill: teal");
        checkBoxList.get(3).setStyle("-fx-text-fill: green");
        checkBoxList.get(4).setStyle("-fx-text-fill: magenta");
        checkBoxList.forEach(checkBox -> {
            checkBox.setUserData(TransportationType.valueOf(checkBox.getText().toUpperCase()));
            checkBox.getStyleClass().add("check-box");
            checkBox.setPrefWidth(150);
        });
        transportationTypes.getChildren().addAll(checkBoxList);


        findPathButton = new Button("Find Path");
        findPathButton.getStyleClass().add("button");

        costLabel = new Label();

        VBox left = new VBox(15);
        left.setAlignment(Pos.CENTER);
        left.getChildren().addAll(originBox, destinationBox, new Separator(), optimizationTypes, new Separator(), transportationTypes, findPathButton, costLabel);

        mapView = new MapView(representationModel);
        setCenter(mapView);

        this.setLeft(left);
        this.setPadding(new Insets(10, 10, 10, 10));
        this.getStyleClass().add("background");
    }

    /**
     * Updates the model
     */
    public void updateMap() {
        this.mapView.update(this.representationModel);
    }


}
