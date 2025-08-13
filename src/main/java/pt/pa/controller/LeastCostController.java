package pt.pa.controller;

import com.brunomnsilva.smartgraph.graph.Edge;
import com.brunomnsilva.smartgraph.graph.InvalidEdgeException;
import com.brunomnsilva.smartgraph.graph.Vertex;
import javafx.scene.control.Alert;
import pt.pa.LoggerManager;
import pt.pa.model.Route;
import pt.pa.model.Stop;
import pt.pa.model.TransportMap;
import pt.pa.utils.OptimizationType;
import pt.pa.utils.TransportationType;
import pt.pa.view.leastcost.LeastCostView;

import java.util.*;

/**
 * Represents the synchronization of user actions and the manipulation of data
 * to calculate least-cost paths between two stops.
 *
 * @author Miguel Macedo
 */
public class LeastCostController {
    private final LeastCostView view;
    private final TransportMap model;
    private final TransportMap representationModel;

    /**
     * Constructor of LeastCostController to create the connection between
     * model, view and controller.
     * @param view LeastCostView
     * @param model TransportMap
     */
    public LeastCostController(LeastCostView view, TransportMap model) {
        this.view = view;
        this.model = model.copy();
        this.representationModel = model;

        initializeView();
    }

    /**
     * Initializes the view and model observers.
     */
    private void initializeView() {
        this.view.setTriggers(this);
        this.representationModel.addObservers(view);
    }


    /**
     * Removes all stops and edges from graph.
     */
    public void doRemoveAll() {
        representationModel.removeAll();
    }

    /**
     * Adds a stop to the graph.
     * @param stop [Stop]
     */
    public void doAddStop(Stop stop) {
        representationModel.addStop(stop);
    }

    /**
     * This method finds a path from a source to a destination, indicate them, as well the transportation type and
     * the optimization type, using Dijkstra algorithm.
     *
     * @param source [Vertex]
     * @param destination [Vertex]
     * @param transportationTypes [List]
     * @param optimizationType [OptimizationType]
     */
    public void doFindPath(Vertex<Stop> source, Vertex<Stop> destination, List<TransportationType> transportationTypes, OptimizationType optimizationType) {
        doRemoveAll();

        TransportMap.Dijkstra.Result result = TransportMap.Dijkstra.calculateShortestPath(
                source, destination, model.getGraph(), transportationTypes, optimizationType
        );

        if (result.getSuccessful()) {
            updateRepresentationModel(result);
            updateView(result);
        } else {
            showAlert("Error", "No path found", "No path found between the selected stops.");
        }
    }

    /**
     * Updates the representation model with the result of the pathfinding.
     *
     * @param result Result of Dijkstra's algorithm
     */
    private void updateRepresentationModel(TransportMap.Dijkstra.Result result) {
        result.getPath().forEach(stop -> representationModel.addStop(stop.element()));

        for (Map.Entry<TransportationType, List<Route>> entry : result.getRoutes().entrySet()) {
            for (Route route : entry.getValue()) {
                try {
                    representationModel.addRoute(route);
                } catch (InvalidEdgeException e) {
                    LoggerManager.logError("Error adding route to representation model: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Updates the view with the routes and total cost.
     *
     * @param result Result of Dijkstra's algorithm
     */
    private void updateView(TransportMap.Dijkstra.Result result) {
        view.paintRoutes(result.getRoutes());
        view.updateCost(result.getTotalCost());
    }

    /**
     * Displays an alert with the given title, header, and content.
     *
     * @param title   Title of the alert
     * @param header  Header of the alert
     * @param content Content of the alert
     */
    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
