package pt.pa.view;

import com.brunomnsilva.smartgraph.graph.Graph;
import com.brunomnsilva.smartgraph.graph.Vertex;
import com.brunomnsilva.smartgraph.graphview.*;
import javafx.scene.layout.BorderPane;
import pt.pa.LoggerManager;
import pt.pa.controller.TransportMapController;
import pt.pa.model.Route;
import pt.pa.model.Stop;
import pt.pa.model.TransportMap;
import pt.pa.utils.PropertiesUtil;
import pt.pa.utils.TransportationType;
import pt.pa.view.dialogs.RouteInfoDialog;
import pt.pa.view.dialogs.StopInfoDialog;

import java.io.InputStream;
import java.net.URL;

/**
 * Represents the visualization of the map with the stops and routes.
 */
public class MapView extends BorderPane {
    private SmartGraphPanel<Stop, Route> graphView;
    private Graph<Stop, Route> graph;

    private TransportMap model;

    /**
     * Constructs a Map View with the given graph.
     *
     * @param model the model to be represented.
     */
    public MapView(TransportMap model) {
        this.model = model;
        this.graph = this.model.getGraph();

        InputStream smartgraphProperties = getClass().getClassLoader().getResourceAsStream("smartgraph.properties");
        URL css = TransportMapView.class.getClassLoader().getResource("styles/smartgraph.css");
        try {
            assert css != null;
            this.graphView = new SmartGraphPanel<>(this.graph, new SmartGraphProperties(smartgraphProperties), new SmartRandomPlacementStrategy(), css.toURI());
            graphView.setMaxHeight(Integer.parseInt(PropertiesUtil.getInstance().getProperty("map.height")));
            graphView.setMaxWidth(Integer.parseInt(PropertiesUtil.getInstance().getProperty("map.width")));
            doLayout();
        } catch (Exception e) {
            e.printStackTrace();
            LoggerManager.logError("Error loading the map view.");
        }
    }

    /**
     * Sketches the graph that shows the arrangement and organization of stops and routes.
     */
    private void doLayout() {

        for (Vertex<Stop> v : graph.vertices()) {
            this.graphView.setVertexPosition(v, v.element().getPos_x(), v.element().getPos_y());
        }

        this.setPrefWidth(1024);
        this.setPrefHeight(720);
        setCenter(this.graphView);

    }

    /**
     * Allows to generate a dialog by double-click on a vertex or an edge.
     * @param controller [TransportMapController]
     */
    public void setTriggers(TransportMapController controller) {
        graphView.setVertexDoubleClickAction(v -> {
            new StopInfoDialog(v.getUnderlyingVertex().element());
        });
        graphView.setEdgeDoubleClickAction(e -> {
            new RouteInfoDialog(e.getUnderlyingEdge().element(), model, controller);
        });
    }

    /**
     * @param model [TransportMap]
     */
    public void update(TransportMap model) {
        this.model = model;
        this.graph = this.model.getGraph();

        try {
            this.graphView.init();
        } catch (Exception ignored) {
        }

        this.graphView.updateAndWait();
        doLayout();
    }

    /**
     * Paints a route according a transportation type.
     *
     * @param route [Route]
     * @param type  [TransportationType]
     */
    public void paintRoute(Route route, TransportationType type) {

        switch (type) {
            case BUS -> graphView.getStylableEdge(route).setStyleClass("edge-bus");
            case TRAIN -> graphView.getStylableEdge(route).setStyleClass("edge-train");
            case WALKING -> graphView.getStylableEdge(route).setStyleClass("edge-walking");
            case BOAT -> graphView.getStylableEdge(route).setStyleClass("edge-boat");
            case BICYCLE -> graphView.getStylableEdge(route).setStyleClass("edge-bicycle");
        }
    }
}
