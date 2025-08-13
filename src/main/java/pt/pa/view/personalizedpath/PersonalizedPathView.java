package pt.pa.view.personalizedpath;

import com.brunomnsilva.smartgraph.graph.Edge;
import com.brunomnsilva.smartgraph.graph.Vertex;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pt.pa.LoggerManager;
import pt.pa.controller.PersonalizedPathController;
import pt.pa.model.Route;
import pt.pa.model.Stop;
import pt.pa.model.TransportMap;
import pt.pa.utils.OptimizationType;
import pt.pa.utils.TransportationType;
import pt.pa.view.MapView;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

import static pt.pa.utils.Util.setConverter;

/**
 * Represents the User Interface, implementing PersonalizedPathUI,
 * allowing the interaction with the user.
 */
public class PersonalizedPathView extends BorderPane implements PersonalizedPathUI {

    private final TransportMap model;
    private TransportMap representationModel;
    private MapView mapView;

    private ComboBox<Vertex<Stop>> originStopCombobox;
    private ToggleGroup optimizationGroup;
    private Button okStartButton;
    private Button okAddButton;
    private Button showButton;
    private Button cancelAgainButton;
    private Label listStopsChosen;
    private Label originLabel;
    private Label costLabel;
    private final HashSet<String> stopAvailableSet = new HashSet<>();

    /**
     * Constructs the PersonalizedPathView
     * @param model [TransportMap]
     */
    public PersonalizedPathView(TransportMap model) {
        this.model = model.copy();
        this.representationModel = model;

        doLayout();
    }

    /**
     * Sets the triggers for the buttons
     * @param controller [PersonalizedPathController] the controller to set the triggers to.
     */
    public void setTriggers(PersonalizedPathController controller) {


        okStartButton.setOnAction(event -> {
            try {
                getStart(controller);
                okStartButton.setDisable(true); okAddButton.setDisable(false);
            } catch (Exception e) {
                LoggerManager.logError(e.getMessage());
            }

        });

        okAddButton.setOnAction(event -> {
            try {
                getStart(controller);
            } catch (Exception e) {
                LoggerManager.logError(e.getMessage());
            }

        });

        showButton.setOnAction(event -> {
            try {
                controller.newView(controller.getListStops());
                OptimizationType optimization = (OptimizationType) optimizationGroup.getSelectedToggle().getUserData();
                for (Edge<Route,Stop> route : controller.getListEdges()){
                    Route.RepresentationRoute representationRoute = route.element().returnLowest(TransportationType.getAllTypes(), optimization);
                    mapView.paintRoute(route.element(), representationRoute.type());
                    controller.setCost(representationRoute.cost());
                    updateCost(route, controller);
                }
                showButton.setDisable(true); okAddButton.setDisable(true);
            } catch (Exception e) {
                LoggerManager.logError(e.getMessage());
            }
        });

        cancelAgainButton.setOnAction(event -> {
            Stage stage = (Stage) cancelAgainButton.getScene().getWindow();
            stage.close();
            controller.redoPersonalizedPath();
        });
    }

    /**
     * Prepares the scenery of the stage when starts.
     * @param controller [PersonalizedPathController]
     */
    private void getStart(PersonalizedPathController controller) {
        Vertex<Stop> v = originStopCombobox.getSelectionModel().getSelectedItem();
        stopAvailableSet.add(v.element().getStopCode());
        originLabel.setText("Choose next stop near to " + v.element().getStopName() + ":");
        controller.chosenStops(v);
        listStopsChosen.setText(listStopsChosen.getText() + v.element().getStopName() + " - ");
        originStopCombobox.getItems().clear();
        nextStops(controller.availableNextStops(v, stopAvailableSet));
    }

    /**
     * Updates the observers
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
     * Puts on origin stops combo box the list of next stops that user can choose.
     * @param list [List]
     */
    public void nextStops(List<Vertex<Stop>> list) {
        for (Vertex<Stop> v : list) {
                originStopCombobox.getItems().add(v);
        }
    }

    /**
     * Generates the layout of the stage.
     */
    public void doLayout() {
        VBox originBox = new VBox(10);
        originBox.setAlignment(Pos.CENTER);
        originLabel = new Label("Choose start stop:");
        originLabel.setPrefWidth(200);
        originLabel.setWrapText(true);
        originLabel.setAlignment(Pos.CENTER_LEFT);
        originStopCombobox = new ComboBox<>();
        originBox.getChildren().addAll(originLabel, originStopCombobox);

        okStartButton = new Button("OK");
        okStartButton.getStyleClass().add("ok-button");

        okAddButton = new Button("Add Stop");
        okAddButton.getStyleClass().add("exp-button");
        okAddButton.setDisable(true);

        for (Vertex<Stop> stop : model.getStops().stream().sorted(Comparator.comparing(s -> s.element().getStopName())).toList()) {
            originStopCombobox.getItems().add(stop);
        }
        listStopsChosen = new Label("Chosen Stops:\n");
        listStopsChosen.setPrefWidth(200);
        listStopsChosen.setWrapText(true);
        listStopsChosen.setAlignment(Pos.CENTER_RIGHT);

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

        showButton = new Button("Show Personalized Path");
        showButton.getStyleClass().add("show-button");

        costLabel = new Label("Costs\n");

        cancelAgainButton = new Button("Cancel/Again");
        cancelAgainButton.getStyleClass().add("cancel-button");

        VBox left = new VBox(15);
        left.setAlignment(Pos.CENTER);
        left.getChildren().addAll(optimizationTypes, new Separator(), originBox, okStartButton, okAddButton, listStopsChosen, new Separator(), showButton, costLabel, cancelAgainButton);

        mapView = new MapView(representationModel);
        this.setRight(mapView);

        setConverter(originStopCombobox);

        this.setLeft(left);
        this.setPadding(new Insets(10,10,10,10));
        this.getStyleClass().add("background");
    }

    /**
     * Updates the Map view.
     */
    private void updateMap() {
        mapView = new MapView(representationModel);
        this.setRight(mapView);
    }

    /**
     * Updates the costLabel with the cost value of a route, received by an action
     * captured by the controller.
     *
     * @param e [Edge]
     * @param controller [PersonalizedPathController]
     */
    public void updateCost(Edge<Route,Stop> e, PersonalizedPathController controller) {
        costLabel.setText(costLabel.getText() + "Cost of " + e.element().toString() + ": " + controller.getCost() + "\n");
    }
}