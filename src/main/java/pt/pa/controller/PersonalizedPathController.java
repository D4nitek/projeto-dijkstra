package pt.pa.controller;

import com.brunomnsilva.smartgraph.graph.Edge;
import com.brunomnsilva.smartgraph.graph.Vertex;
import pt.pa.model.Route;
import pt.pa.model.Stop;
import pt.pa.model.TransportMap;
import pt.pa.utils.OptimizationType;
import pt.pa.utils.TransportationType;
import pt.pa.view.personalizedpath.PersonalizedPathView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Represents the synchronization of user actions and the manipulation of data
 * to customize a path by choosing stops
 *
 * @author Margarida Maunu
 */
public class PersonalizedPathController {
    private final PersonalizedPathView view;
    private final TransportMap model;
    private final TransportMap representation;

    private final List<Vertex<Stop>> list = new ArrayList<>();
    private final List<Edge<Route,Stop>> listEdges = new ArrayList<>();
    private Double cost;

    /**
     * Constructor of PersonalizedPathController to create the connection between
     * model, view and controller.
     * @param model TransportMap
     * @param view PersonalizedPathView
     */
    public PersonalizedPathController(TransportMap model, PersonalizedPathView view){
        this.view = view;
        this.model = model.copy();
        this.representation = model;

        initializeView();
    }

    /**
     * Initializes the view and adds observers.
     */
    private void initializeView() {
        this.view.setTriggers(this);
        this.representation.addObservers(view);
    }

    /**
     * Removes everything from the graph.
     */
    public void doRemoveAll() {
        representation.removeAll();
    }

    /**
     * Returns the available next stops after choosing a stop.
     *
     * @param origin Vertex
     * @param visited HashSet
     * @return List of the available vertices
     */
    public List<Vertex<Stop>> availableNextStops(Vertex<Stop> origin, HashSet<String> visited){
        List<Vertex<Stop>> stops = new ArrayList<>();
        for (Vertex<Stop> vertex : representation.opposite(origin)){
            if (!visited.contains(vertex.element().getStopCode())){
                stops.add(vertex);
            }
        }
        return stops;
    }

    /**
     * Adds the chosen stops to a list, and the routes as well.
     * @param v Vertex
     */
    public void chosenStops(Vertex<Stop> v){
        if (list.isEmpty()){
            list.add(v);
        } else {
            list.add(v);
            for (Edge<Route, Stop> edge : representation.incident(v)){
                if (edge.element().getStopCodeStart().equals(list.get(list.indexOf(v)-1).element().getStopCode()) || edge.element().getStopCodeEnd().equals(list.get(list.indexOf(v)-1).element().getStopCode()))
                        listEdges.add(edge);
            }
        }
    }

    /**
     * Once all the stops have been chosen, it generates a new TransportMap view,
     * adding the chosen stops and routes to the map.
     *
     * @param stops List
     */
    public void newView(List<Vertex<Stop>> stops){
        this.doRemoveAll();

        for(Vertex<Stop> v : stops){
            representation.addStop(v.element());
        }

        for (Edge<Route,Stop> e : listEdges){
            representation.addRoute(e.element());
        }
    }

    /**
     * @return the cost of a transportation type.
     */
    public Double getCost(){
        return cost;
    }

    /**
     * Sets the cost of a transportation type.
     * @param cost Double
     */
    public void setCost(Double cost){
        this.cost = cost;
    }

    /**
     * @return a list of Stops.
     */
    public List<Vertex<Stop>> getListStops() {
        return list;
    }

    /**
     * @return a list of Edges/Routes
     */
    public List<Edge<Route, Stop>> getListEdges() {
        return listEdges;
    }

    /**
     * Action that allows to generate de the space to create and see a personalized path by the user.
     * This one is used on PersonalizedPathView, when restarting the stage/scene.
     */
    public void redoPersonalizedPath(){
        TransportMapController.doPersonalizedPath(this.model);
    }
}