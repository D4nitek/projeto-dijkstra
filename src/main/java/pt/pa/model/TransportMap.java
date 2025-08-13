package pt.pa.model;

import com.brunomnsilva.smartgraph.graph.*;
import pt.pa.memento.Memento;
import pt.pa.memento.Originator;
import pt.pa.observer.Subject;
import pt.pa.utils.OptimizationType;
import pt.pa.utils.TransportationType;

import java.util.*;

/**
 * Represents a transport map with stops and routes.
 */
public class TransportMap extends Subject implements Originator {

    private final Graph<Stop, Route> graph;

    /**
     * Constructs an empty transport map.
     */
    public TransportMap() {
        super();
        this.graph = new GraphEdgeList<>();
    }

    /**
     * Constructs a transport map with the given stops and routes.
     *
     * @param stops  the stops to add to the map
     * @param routes the routes to add to the map
     */
    public TransportMap(List<Stop> stops, List<Route> routes) {
        super();
        this.graph = new GraphEdgeList<>();
        for (Stop stop : stops) {
            addStop(stop);
        }
        for (Route route : routes) {
            addRoute(route);
        }
    }

    /**
     * @return the graph
     */
    public Graph<Stop, Route> getGraph() {
        return graph;
    }

    /**
     * Gets the stop with the given stop code.
     *
     * @param stopCode [String] the stop code of the stop to get
     * @param graph [Graph]
     * @return the stop with the given stop code or null if no stop with that stop code exists
     */
    public static Vertex<Stop> getStop(String stopCode, Graph<Stop, Route> graph) throws InvalidVertexException {
        try {
            return graph.vertices().stream().filter(stop -> stop.element().getStopCode().equals(stopCode)).findFirst().orElse(null);
        } catch (Exception e) {
            throw new InvalidVertexException("Invalid stop code: " + stopCode);
        }
    }

    /**
     * Gets the route with the given start and end stop codes.
     *
     * @param stopCodeStart the start stop code of the route to get
     * @param stopCodeEnd   the end stop code of the route to get
     * @return the route with the given start and end stop codes or null if no route with that start and end stop codes exists
     */
    public Edge<Route, Stop> getRoute(String stopCodeStart, String stopCodeEnd) throws InvalidEdgeException {
        try {
            return this.getRoutes().stream().filter(route -> route.element().getStopCodeStart().equals(stopCodeStart) && route.element().getStopCodeEnd().equals(stopCodeEnd)).findFirst().orElse(this.getRoutes().stream().filter(route -> route.element().getStopCodeStart().equals(stopCodeEnd) && route.element().getStopCodeEnd().equals(stopCodeStart)).findFirst().orElse(null));
        } catch (Exception e) {
            throw new InvalidEdgeException("Route does not exist: " + stopCodeStart + " -> " + stopCodeEnd);
        }
    }

    /**
     * Adds a stop to the map.
     *
     * @param stop the stop to add
     */
    public void addStop(Stop stop) throws InvalidVertexException {
        try {
            graph.insertVertex(stop);
            super.notifyObservers(this);
        } catch (Exception e) {
            throw new InvalidVertexException("Invalid stop: " + stop);
        }
    }

    /**
     * Removes a stop from the map and returns it.
     *
     * @param stopCode the stop code of the stop to remove
     * @return the stop with the given stop code or null if no stop with that stop code exists
     */
    public Stop removeStop(String stopCode) throws InvalidVertexException {

        try {
            Stop stop = graph.removeVertex(getStop(stopCode, graph));
            super.notifyObservers(this);
            return stop;
        } catch (Exception e) {
            throw new InvalidVertexException("Stop does not exist: " + stopCode);
        }


    }

    /**
     * Gets all stops in the map.
     *
     * @return a collection with all stops in the map
     */
    public Collection<Vertex<Stop>> getStops() throws InvalidVertexException {
        try {
            return graph.vertices();
        } catch (Exception e) {
            throw new InvalidVertexException("No stops found");
        }
    }

    /**
     * Adds a route to the map.
     *
     * @param route the route to add
     */
    public void addRoute(Route route) throws InvalidEdgeException {
        try {
            graph.insertEdge(getStop(route.getStopCodeStart(), graph), getStop(route.getStopCodeEnd(), graph), route);
            super.notifyObservers(this);
        } catch (Exception e) {
            throw new InvalidEdgeException("Invalid route: " + route);
        }
    }

    /**
     * Removes a route from the map and returns it.
     *
     * @param stopCodeStart the start stop code of the route to remove
     * @param stopCodeEnd   the end stop code of the route to remove
     * @return the route with the given start and end stop codes or null if no route with that start and end stop codes exists
     */
    public Route removeRoute(String stopCodeStart, String stopCodeEnd) throws InvalidEdgeException {
        try {
            Route route = graph.removeEdge(getRoute(stopCodeStart, stopCodeEnd));
            super.notifyObservers(this);
            return route;
        } catch (Exception e) {
            throw new InvalidEdgeException("Route does not exist: " + stopCodeStart + " -> " + stopCodeEnd);
        }
    }

    /**
     * @return a copy of the Transport Map
     */
    public TransportMap copy() {
        TransportMap copy = new TransportMap();
        for (Vertex<Stop> stop : this.getStops()) {
            copy.addStop(new Stop(stop.element()));
        }
        for (Edge<Route, Stop> route : this.getRoutes()) {
            copy.addRoute(new Route(route.element()));
        }
        return copy;
    }

    /**
     * Removes all vertices and edges.
     */
    public void removeAll() {
        for (Vertex<Stop> stop : this.getStops()) {
            graph.removeVertex(stop);
        }
        for (Edge<Route, Stop> route : this.getRoutes()) {
            graph.removeEdge(route);
        }
        super.notifyObservers(this);
    }

    /**
     * Gets all routes in the map.
     *
     * @return a collection with all routes in the map
     */
    public Collection<Edge<Route, Stop>> getRoutes() throws InvalidEdgeException {
        try {
            return graph.edges();
        } catch (Exception e) {
            throw new InvalidEdgeException("No routes found");
        }
    }

    /**
     * @return the number of isolated stops.
     * @throws InvalidVertexException if it does not exist isolated stops
     */
    public int getIsolatedStopCount() throws InvalidVertexException {
        try {
            int count = 0;
            for (Vertex<Stop> stop : graph.vertices()) {
                if (graph.incidentEdges(stop).isEmpty()) {
                    count++;
                }
            }
            return count;
        } catch (Exception e) {
            throw new InvalidVertexException("No stops found");
        }
    }

    /**
     * @return the number of non-isolated stops.
     * @throws InvalidVertexException if there are no uninsulated stops
     */
    public int getNonIsolatedStopCount() throws InvalidVertexException {
        try {
            return graph.numVertices() - getIsolatedStopCount();
        } catch (Exception e) {
            throw new InvalidVertexException("No stops found");
        }
    }

    /**
     * @return a list with the name of the stops
     * @throws InvalidVertexException if there are no stops
     */
    public List<String> getStopViewList() throws InvalidVertexException {
        try {
            List<String> stopList = new ArrayList<>();
            for (Vertex<Stop> stop : graph.vertices()) {
                stopList.add(stop.element().getStopName() + " (" + graph.incidentEdges(stop).size() + ")");
            }
            stopList.sort((s1, s2) -> {
                int degree1 = Integer.parseInt(s1.substring(s1.indexOf("(") + 1, s1.indexOf(")")));
                int degree2 = Integer.parseInt(s2.substring(s2.indexOf("(") + 1, s2.indexOf(")")));
                return degree2 - degree1;
            });
            return stopList;
        } catch (Exception e) {
            throw new InvalidVertexException("No stops found");
        }
    }

    /**
     * @return the five most connected stops in the map.
     * @throws InvalidVertexException if there are no stops
     */
    public List<Stop> getFiveMostConnectedStops() throws InvalidVertexException {
        try {
            List<Stop> stopList = new ArrayList<>();
            for (Vertex<Stop> stop : graph.vertices()) {
                stopList.add(stop.element());
            }
            stopList.sort((s1, s2) -> {
                int degree1 = graph.incidentEdges(getStop(s1.getStopCode(), graph)).size();
                int degree2 = graph.incidentEdges(getStop(s2.getStopCode(), graph)).size();
                return degree2 - degree1;
            });
            return stopList.subList(0, 5);
        } catch (Exception e) {
            throw new InvalidVertexException("No stops found");
        }
    }

    /**
     * @param transportationType TransportationType
     * @return the number of routes that have the chosen type of transport.
     * @throws InvalidEdgeException if there are no routes
     */
    public int getRoutesPerTransportCount(TransportationType transportationType) throws InvalidEdgeException {
        try {
            int count = 0;
            for (Edge<Route, Stop> route : graph.edges()) {
                if (route.element().getCost(transportationType) != null && route.element().getCost(transportationType) > 0) {
                    count++;
                }
            }
            return count;
        } catch (Exception e) {
            throw new InvalidEdgeException("No routes found");
        }
    }

    /**
     * @param origin Vertex
     * @return a List of routes incident on the chosen vertex.
     */
    public List<Edge<Route, Stop>> incident(Vertex<Stop> origin) {
        List<Edge<Route, Stop>> incidentEdges = new ArrayList<>();
        for (Edge<Route, Stop> route : graph.edges()) {
            if (route.element().getStopCodeStart().equals(origin.element().getStopCode()) || route.element().getStopCodeEnd().equals(origin.element().getStopCode())) {
                incidentEdges.add(route);
            }
        }
        return incidentEdges;
    }

    /**
     * @param origin Vertex
     * @return a List of vertices opposite the chosen vertex.
     */
    public List<Vertex<Stop>> opposite(Vertex<Stop> origin) {
        List<Vertex<Stop>> oppositeVertex = new ArrayList<>();
        for (Edge<Route, Stop> route : incident(origin)) {
            oppositeVertex.add(graph.opposite(getStop(origin.element().getStopCode(), graph), route));
        }
        return oppositeVertex;
    }

    /**
     * @param stop  [Stop]
     * @param limit [int]
     * @return a Set of vertices, from a limited number of routes away from another stop.
     */
    public Set<Vertex<Stop>> getStopsByLimit(Stop stop, int limit) {
        Set<Vertex<Stop>> stops = new HashSet<>();
        Vertex<Stop> origin = getStop(stop.getStopCode(), graph);

        Set<Vertex<Stop>> visited = new HashSet<>();
        getStopsByLimitHelper(origin, limit, stops, visited);

        return stops;
    }

    /**
     * Using recursion, it helps to get a Set of vertices, from a limited number of routes away from another stop.
     *
     * @param origin  [Vertex<Stop>]
     * @param limit   [int]
     * @param stops   [Set<Vertex<Stop>>]
     * @param visited [Set<Vertex<Stop>>]
     */
    private void getStopsByLimitHelper(Vertex<Stop> origin, int limit, Set<Vertex<Stop>> stops, Set<Vertex<Stop>> visited) {
        if (limit == 0) {
            stops.add(origin);
            return;
        }

        visited.add(origin);

        for (Vertex<Stop> opposite : opposite(origin)) {
            if (!visited.contains(opposite)) {
                getStopsByLimitHelper(opposite, limit - 1, stops, visited);
            }
        }
    }

    //------------------------------------------------------------------------------------------------------------------

    /**
     * Represents the Dijkstra Algorithm.
     */
    public static class Dijkstra {
        /**
         * Represents the result of calculating the shortest path
         * between two stops, taken into account against certain factors.
         */
        public static class Result {
            Map<String, Double> costs;
            Map<String, Vertex<Stop>> predecessors;
            List<Vertex<Stop>> path;
            Map<TransportationType, List<Route>> routes = new HashMap<>();
            Boolean successful;

            /**
             * Constructs the result
             *
             * @param costs        [Map]
             * @param predecessors [Map]
             * @param path         [List]
             * @param routes       [Map]
             * @param successful   [Boolean]
             */
            public Result(Map<String, Double> costs, Map<String, Vertex<Stop>> predecessors, List<Vertex<Stop>> path, Map<TransportationType, List<Route>> routes, Boolean successful) {
                this.costs = costs;
                this.predecessors = predecessors;
                this.path = path;
                this.routes = routes;
                this.successful = successful;

                /*
                for (String stopCode : costs.keySet()) {
                    costs.compute(stopCode, (k, cost) -> Util.applyOffset(cost));
                }

                 */
            }

            /**
             * @return the distances
             */
            public Map<String, Double> getDistances() {
                return costs;
            }

            /**
             * @return the predecessors of the stop
             */
            public Map<String, Vertex<Stop>> getPredecessors() {
                return predecessors;
            }

            /**
             * @return the list of vertices that compose the path
             */
            public List<Vertex<Stop>> getPath() {
                return path;
            }

            /**
             * @return the map with the list of routes, with a certain type of transport.
             */
            public Map<TransportationType, List<Route>> getRoutes() {
                return routes;
            }

            /**
             * @return if the calculation of the shortest path was successful
             */
            public Boolean getSuccessful() {
                return successful;
            }

            /**
             * @return the total cost of the path
             */
            public Double getTotalCost() {
                System.out.println(costs);
                return costs.get(path.get(path.size() - 1).element().toString());
            }

            @Override
            public String toString() {
                return "Distâncias: " + costs + "\nPredecessores: " + predecessors + "\nCaminho: " + path + "\nSucesso: " + successful;
            }
        }

        /**
         * Calculates the shortest path between two stops.
         *
         * @param source             [Vertex]
         * @param destination        [Vertex]
         * @param graph              [Graph]
         * @param transportationType [List]
         * @param optimizationType   [OptimizationType]
         * @return the Result of the calculation
         */
        public static Result calculateShortestPath(Vertex<Stop> source, Vertex<Stop> destination, Graph<Stop, Route> graph, List<TransportationType> transportationType, OptimizationType optimizationType) {
            
            Map<String, Double> costs = initializeCosts(graph);
            Map<String, Vertex<Stop>> predecessors = initializePredecessors(graph);
            Map<String, Integer> edgeCounts = initializeEdgeCounts(graph);
            Set<Vertex<Stop>> unvisited = new HashSet<>(graph.vertices());
            List<Vertex<Stop>> path = new ArrayList<>();
            Map<TransportationType, List<Route>> routes = new HashMap<>();

            costs.put(source.element().toString(), 0.0);

            while (!unvisited.isEmpty()) {
                Vertex<Stop> currentVertex = getClosestVertex(unvisited, costs);
                unvisited.remove(currentVertex);

                for (Edge<Route, Stop> edge : graph.incidentEdges(currentVertex)) {
                    processEdge(edge, currentVertex, graph, costs, predecessors, edgeCounts, transportationType, optimizationType);
                }
            }

            Vertex<Stop> destinationVertex = findVertex(graph, destination);
            tracePath(destinationVertex, predecessors, path, routes, graph, transportationType, optimizationType);

            adjustFinalCosts(costs, edgeCounts);

            return new Result(costs, predecessors, path, routes, path.size() > 1);
        }

        /**
         * Initializes the costs of the stops.
         *
         * @param graph [Graph<Stop, Route>]
         * @return a Map with the costs of the stops
         */
        private static Map<String, Double> initializeCosts(Graph<Stop, Route> graph) {
            Map<String, Double> costs = new HashMap<>();
            for (Vertex<Stop> vertex : graph.vertices()) {
                costs.put(vertex.element().toString(), Double.MAX_VALUE);
            }
            return costs;
        }

        /**
         * Initializes the predecessors of the stops.
         *
         * @param graph [Graph<Stop, Route>]
         * @return a Map with the predecessors of the stops
         */
        private static Map<String, Vertex<Stop>> initializePredecessors(Graph<Stop, Route> graph) {
            Map<String, Vertex<Stop>> predecessors = new HashMap<>();
            for (Vertex<Stop> vertex : graph.vertices()) {
                predecessors.put(vertex.element().toString(), null);
            }
            return predecessors;
        }

        /**
         * Initializes the edge counts of the stops.
         *
         * @param graph [Graph<Stop, Route>]
         * @return a Map with the edge counts of the stops
         */
        private static Map<String, Integer> initializeEdgeCounts(Graph<Stop, Route> graph) {
            Map<String, Integer> edgeCounts = new HashMap<>();
            for (Vertex<Stop> vertex : graph.vertices()) {
                edgeCounts.put(vertex.element().toString(), 0);
            }
            return edgeCounts;
        }

        /**
         * Gets the closest vertex from a set of unvisited vertices.
         *
         * @param unvisited [Set<Vertex<Stop>>]
         * @param costs     [Map<String, Double>]
         * @return the closest vertex
         */
        private static Vertex<Stop> getClosestVertex(Set<Vertex<Stop>> unvisited, Map<String, Double> costs) {
            Vertex<Stop> closest = null;
            for (Vertex<Stop> vertex : unvisited) {
                if (closest == null || costs.get(vertex.element().toString()) < costs.get(closest.element().toString())) {
                    closest = vertex;
                }
            }
            return closest;
        }

        /**
         * Processes an edge.
         *
         * @param edge               [Edge<Route, Stop>]
         * @param currentVertex      [Vertex<Stop>]
         * @param graph              [Graph<Stop, Route>]
         * @param costs              [Map<String, Double>]
         * @param predecessors       [Map<String, Vertex<Stop>]
         * @param edgeCounts         [Map<String, Integer>]
         * @param transportationType [List<TransportationType>]
         * @param optimizationType   [OptimizationType]
         */
        private static void processEdge(Edge<Route, Stop> edge, Vertex<Stop> currentVertex, Graph<Stop, Route> graph, Map<String, Double> costs, Map<String, Vertex<Stop>> predecessors, Map<String, Integer> edgeCounts, List<TransportationType> transportationType, OptimizationType optimizationType) {
            Vertex<Stop> neighbor = graph.opposite(currentVertex, edge);
            Route.RepresentationRoute route = edge.element().returnLowest(transportationType, optimizationType);

            if (route.cost() != null) {
                double newCost = costs.get(currentVertex.element().toString()) + route.cost() + 5.0;
                if (newCost < costs.get(neighbor.element().toString())) {
                    costs.put(neighbor.element().toString(), newCost);
                    edgeCounts.put(neighbor.element().toString(), edgeCounts.get(currentVertex.element().toString()) + 1);
                    predecessors.put(neighbor.element().toString(), currentVertex);
                }
            }
        }

        /**
         * Finds a vertex in the graph.
         *
         * @param graph  [Graph<Stop, Route>]
         * @param target [Vertex<Stop>]
         * @return the vertex
         */
        private static Vertex<Stop> findVertex(Graph<Stop, Route> graph, Vertex<Stop> target) {
            for (Vertex<Stop> vertex : graph.vertices()) {
                if (vertex.element().equals(target.element())) {
                    return vertex;
                }
            }
            return null;
        }

        /**
         * Traces the path between two stops.
         *
         * @param destinationVertex  [Vertex<Stop>]
         * @param predecessors       [Map<String, Vertex<Stop>]
         * @param path               [List<Vertex<Stop>]
         * @param routes             [Map<TransportationType, List<Route>>]
         * @param graph              [Graph<Stop, Route>]
         * @param transportationType [List<TransportationType>]
         * @param optimizationType   [OptimizationType]
         */
        private static void tracePath(Vertex<Stop> destinationVertex, Map<String, Vertex<Stop>> predecessors, List<Vertex<Stop>> path, Map<TransportationType, List<Route>> routes, Graph<Stop, Route> graph, List<TransportationType> transportationType, OptimizationType optimizationType) {
            for (Vertex<Stop> vertex = destinationVertex; vertex != null; vertex = predecessors.get(vertex.element().toString())) {
                path.add(vertex);

                for (Edge<Route, Stop> edge : graph.incidentEdges(vertex)) {
                    Vertex<Stop> opposite = graph.opposite(vertex, edge);
                    if (predecessors.get(vertex.element().toString()) != null && opposite.equals(predecessors.get(vertex.element().toString()))) {
                        Route.RepresentationRoute route = edge.element().returnLowest(transportationType, optimizationType);

                        routes.computeIfAbsent(route.type(), k -> new ArrayList<>()).add(edge.element());
                    }
                }
            }
            Collections.reverse(path);
        }

        /**
         * Adjusts the final costs of the stops.
         *
         * @param costs      [Map<String, Double>]
         * @param edgeCounts [Map<String, Integer>]
         */
        private static void adjustFinalCosts(Map<String, Double> costs, Map<String, Integer> edgeCounts) {
            for (Map.Entry<String, Double> entry : costs.entrySet()) {
                if (!entry.getValue().equals(Double.MAX_VALUE)) {
                    int edgeCount = edgeCounts.get(entry.getKey());
                    entry.setValue(entry.getValue() - (5.0 * edgeCount));
                    entry.setValue(Math.round(entry.getValue() * 100.0) / 100.0);
                }
            }
        }
    }

    //------------------------------------------------------------------------------------------------------------------

    /**
     * Represents the Floyd-Warshall Algorithm.
     *
     * @param description the description of the memento
     */
    @Override
    public Memento createMemento(String description) {
        return new TransportMapMemento(this.graph, description);
    }

    /**
     * Sets the memento.
     *
     * @param savedState the saved state
     */
    @Override
    public void setMemento(Memento savedState) {
        if (!(savedState instanceof TransportMapMemento transportMapMemento))
            throw new IllegalArgumentException("Invalid memento");

        this.removeAll();

        for (Vertex<Stop> stop : transportMapMemento.graph().vertices()) {
            this.addStop(new Stop(stop.element()));
        }

        for (Edge<Route, Stop> route : transportMapMemento.graph().edges()) {
            this.addRoute(new Route(route.element()));
        }

        super.notifyObservers(this);
    }

    /**
     * Represents the memento of the Transport Map.
     */
    public record TransportMapMemento(Graph<Stop, Route> graph, String description) implements Memento {

        /**
         * Constructor of Transport Map Memento
         * @param graph [Graph]
         * @param description [String]
         */
        public TransportMapMemento(Graph<Stop, Route> graph, String description) {
            this.graph = new GraphEdgeList<>();

            for (Vertex<Stop> stop : graph.vertices()) {
                this.graph.insertVertex(new Stop(stop.element()));
            }

            for (Edge<Route, Stop> route : graph.edges()) {
                this.graph.insertEdge(getStop(route.element().getStopCodeStart(), this.graph), getStop(route.element().getStopCodeEnd(), this.graph), new Route(route.element()));
            }

            this.description = description;
        }
    }

}
