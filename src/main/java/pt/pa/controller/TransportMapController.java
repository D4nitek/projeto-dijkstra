package pt.pa.controller;

import com.brunomnsilva.smartgraph.graph.Edge;
import com.brunomnsilva.smartgraph.graph.Vertex;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import pt.pa.LoggerManager;
import pt.pa.memento.Caretaker;
import pt.pa.model.Route;
import pt.pa.model.Stop;
import pt.pa.model.TransportMap;
import pt.pa.view.leastcost.LeastCostView;
import pt.pa.view.dialogs.*;
import pt.pa.view.TransportMapView;
import pt.pa.view.personalizedpath.PersonalizedPathView;

import java.util.Collection;

/**
 * Represents the synchronization of the user actions and the manipulation of the data
 * to be presented in TransportMapView.
 *
 * @author Daniel Varela
 */
public class TransportMapController {

    private final TransportMapView view;
    private final TransportMap model;
    private final Caretaker caretaker;

    /**
     * Constructor of TransportMapController to create the connection between
     * model, view and controller.
     *
     * @param view TransportMapView
     * @param model TransportMap
     */
    public TransportMapController(TransportMapView view, TransportMap model) {
        this.view = view;
        this.model = model;
        this.caretaker = new Caretaker(model);

        this.view.setTriggers(this);
        this.model.addObservers(view);
    }

    /**
     * Action that makes it possible to add a route to the map.
     */
    public void doAddRouteToMap() {
        Route route = AddRouteDialog.showAddRouteDialog(model.getStops().stream().sorted( (s1, s2) -> s1.element().getStopName().compareTo(s2.element().getStopName())).toList());
        if(route != null) {
            doSave("Added route between " + route.getStopCodeStart() + " and " + route.getStopCodeEnd());
            model.addRoute(route);
            LoggerManager.logInfo("User added a route to the map");
        }
        LoggerManager.logError("Occurred a error adding a route to the map");
    }

    /**
     * Action that makes it possible to remove a route from the map.
     */
    public void doRemoveRouteFromMap() {
        String[] routeCodes = RemoveRouteDialog.showRemoveRouteDialog(model.getRoutes(), model);
        if(routeCodes[0] != null) {
            doSave("Removed route between " + routeCodes[0] + " and " + routeCodes[1]);
            model.removeRoute(routeCodes[0], routeCodes[1]);
            LoggerManager.logInfo("User removed a route from the map");
        }
        LoggerManager.logError("Occurred a error removing a route from the map");
    }

    /**
     * Action that makes it possible to add a stop from the map.
     */
    public void doAddStopToMap() {
        Stop stop = AddStopDialog.showAddStopDialog();
        if(stop != null) {
            doSave("Added stop " + stop.getStopCode());
            model.addStop(stop);
            LoggerManager.logInfo("User added a stop to the map");
        }
        LoggerManager.logError("Occurred a error adding a stop to the map");
    }

    /**
     * Action that makes it possible to remove a stop from the map.
     */
    public void doRemoveStopFromMap() {
        String stopCode = RemoveStopDialog.showAddStopDialog(model.getStops().stream().sorted( (s1, s2) -> s1.element().getStopName().compareTo(s2.element().getStopName())).toList());
        if(stopCode != null) {
            doSave("Removed stop " + stopCode);
            model.removeStop(stopCode);
            LoggerManager.logInfo("User removed a stop from the map");
        }
        LoggerManager.logError("Occurred a error removing a stop from the map");
    }

    /**
     * Action that makes it possible to show the metrics to user about the number of stops, routes,
     * centrality of the stops and top 5 of the most central stops.
     */
    public void doShowMetrics() {
        MetricsDialog dialog = new MetricsDialog(model);
        this.model.addObservers(dialog);
        dialog.showAndWait();
        this.model.removeObservers(dialog);
        LoggerManager.logInfo("Showing metrics to user");
    }

    /**
     * This action opens a new scene/stage for the calculation of the lowest cost between two stops.
     */
    public void doLeastCostPath() {
        TransportMap modelCopy = this.model.copy();
        LeastCostView leastCostView = new LeastCostView(modelCopy);
        LeastCostController leastCostController = new LeastCostController(leastCostView, modelCopy);

        Scene scene = new Scene(leastCostView, 1500, 770);
        scene.getStylesheets().add("styles/interface.css");

        Stage stage = new Stage();
        stage.setTitle("Least Cost Path");
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setResizable(false);

        stage.setScene(scene);
        stage.show();
        LoggerManager.logInfo("User calculating the least cost path");
    }

    /**
     * Shows the stops that are 'n' routes away from the stop 'e'
     */
    public void doStopsByLimit() {
        StopsByLimit stopsByLimit = new StopsByLimit(model);
        stopsByLimit.showAndWait();
        LoggerManager.logInfo("Showing stops by limit to user");
    }

    /**
     * Action that allows to generate de the space to create and see a personalized path by the user.
     * This one is used on TransportMapView.
     */
    public void doPersonalizePath() {
        doPersonalizedPath(this.model);
    }

    /**
     * Action that allows to generate de the space to create and see a personalized path by the user.
     *
     * @param model TransportMap
     */
    static void doPersonalizedPath(TransportMap model) {
        TransportMap modelCopy = model.copy();
        PersonalizedPathView view = new PersonalizedPathView(modelCopy);
        PersonalizedPathController controller = new PersonalizedPathController(modelCopy, view);

        Scene scene = new Scene(view, 1500, 770);
        scene.getStylesheets().add("styles/interface.css");

        Stage stage = new Stage();
        stage.setTitle("Personilize Path");
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
        LoggerManager.logInfo("User personalizing a path");
    }

    /**
     * @return a Collection containing the vertices that represents the stops.
     */
    public Collection<Vertex<Stop>> getStops() {
        return model.getStops();
    }

    /**
     * @return a Collection containing the edges that represents the routes.
     */
    public Collection<Edge<Route, Stop>> getRoutes() {
        return model.getRoutes();
    }

    /**
     * Return a route from the indication of the stop code start and the stop code end
     * @param stopCodeStart String
     * @param stopCodeEnd String
     * @return a Route
     */
    public Edge<Route, Stop> getRoute(String stopCodeStart, String stopCodeEnd) {
        return model.getRoute(stopCodeStart, stopCodeEnd);
    }

    /**
     * Action that allows to undo the last action.
     * This one is used on TransportMapView.
     */
    public void doUndo() {
        caretaker.restoreState();
        view.updateMementoList(caretaker);
    }

    /**
     * Action that allows to save the last action.
     * This one is used on TransportMapView.
     * @param description String
     */
    public void doSave(String description) {
        caretaker.saveState(description);
        view.updateMementoList(caretaker);
    }
}
