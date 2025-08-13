package pt.pa.model;

import pt.pa.utils.OptimizationType;
import pt.pa.utils.TransportationType;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a route between two stops.
 * A route has a start stop, an end stop, and the distance, duration and cost of the different types of transportation.
 * The distance is in kilometers, the duration in minutes and the cost in euros.
 * The different types of transportation are: train, bus, boat, walk and bicycle.
 *
 * @author Daniel Varela (Danitek)
 */
public class Route {
    private String stopCodeStart;
    private String stopCodeEnd;
    private Boolean enabled;

    private final Map<TransportationType, TransportDetails> transportDetailsMap;
    private final Map<TransportationType, Boolean> transportEnabled;


    /**
     * Constructor for a Route object.
     *
     * @param stopCodeStart    the start stop code
     * @param stopCodeEnd      the end stop code
     * @param transportDetails a map with the details of the different types of transportation
     */
    public Route(String stopCodeStart, String stopCodeEnd, Map<TransportationType, TransportDetails> transportDetails) {
        this.stopCodeStart = stopCodeStart;
        this.stopCodeEnd = stopCodeEnd;

        this.transportDetailsMap = new EnumMap<>(TransportationType.class);
        this.transportEnabled = new EnumMap<>(TransportationType.class);

        for (TransportationType type : TransportationType.values()) {
            TransportDetails details = transportDetails.getOrDefault(type, new TransportDetails());
            transportDetailsMap.put(type, details);
            transportEnabled.put(type, details.distance != null);
        }
    }

    /**
     * Copy constructor for a Route object.
     *
     * @param route the route to copy
     */
    public Route(Route route) {
        this.stopCodeStart = route.stopCodeStart;
        this.stopCodeEnd = route.stopCodeEnd;
        this.enabled = route.enabled;

        this.transportDetailsMap = new EnumMap<>(TransportationType.class);
        for (Map.Entry<TransportationType, TransportDetails> entry : route.transportDetailsMap.entrySet()) {
            TransportationType type = entry.getKey();
            TransportDetails details = entry.getValue();
            this.transportDetailsMap.put(type, new TransportDetails(details.distance, details.duration, details.cost));
        }

        this.transportEnabled = new EnumMap<>(route.transportEnabled);
    }

    /**
     * Get the start stop code.
     *
     * @return the start stop code
     */
    public String getStopCodeStart() {
        return stopCodeStart;
    }

    /**
     * Set the start stop code.
     *
     * @param stopCodeStart the start stop code
     */
    public void setStopCodeStart(String stopCodeStart) {
        this.stopCodeStart = stopCodeStart;
    }

    /**
     * Get the end stop code.
     *
     * @return the end stop code
     */
    public String getStopCodeEnd() {
        return stopCodeEnd;
    }

    /**
     * Set the end stop code.
     *
     * @param stopCodeEnd the end stop code
     */
    public void setStopCodeEnd(String stopCodeEnd) {
        this.stopCodeEnd = stopCodeEnd;
    }

    /**
     * Get the cost of the transportation type.
     *
     * @param type the transportation type
     * @return the cost of the transportation type
     */
    public Double getCost(TransportationType type) {
        return transportDetailsMap.get(type).cost;
    }

    /**
     * Set the duration of the transportation type.
     *
     * @param type the transportation type
     * @return the duration of the transportation type
     */
    public Double getDuration(TransportationType type) {
        return transportDetailsMap.get(type).duration;
    }

    /**
     * Get the distance of the transportation type.
     *
     * @param type the transportation type
     * @return the distance of the transportation type
     */
    public Double getDistance(TransportationType type) {
        return transportDetailsMap.get(type).distance;
    }

    /**
     * Get the enabled status.
     *
     * @param type the transportation type
     * @return the enabled status of the transportation type
     */
    public Boolean isTransportEnabled(TransportationType type) {
        return transportEnabled.get(type);
    }

    /**
     * Toggle the enabled status.
     */
    public void toggleEnabled() {
        enabled = !enabled;
    }

    /**
     * Set the enabled status.
     *
     * @param type    the transportation type
     * @param enabled the enabled status of the transportation type
     */
    public void setTransportEnabled(TransportationType type, Boolean enabled) {
        transportEnabled.put(type, enabled);
    }

    /**
     * Set the cost of the transportation type.
     *
     * @param type the transportation type
     * @param cost the cost of the transportation type
     */
    public void setTransportCost(TransportationType type, Double cost) {
        transportDetailsMap.get(type).cost = cost;
    }

    /**
     * Set the duration of the transportation type.
     *
     * @param type     the transportation type
     * @param duration the duration of the transportation type
     */
    public void setTransportDuration(TransportationType type, Double duration) {
        transportDetailsMap.get(type).duration = duration;
    }

    /**
     * Set the distance of the transportation type.
     *
     * @param type     the transportation type
     * @param distance the distance of the transportation type
     */
    public void setTransportDistance(TransportationType type, Double distance) {
        transportDetailsMap.get(type).distance = distance;
    }

    /**
     * Gets if the transportation type is enabled.
     *
     * @param type the transportation type
     * @return a boolean indicating if the transportation type is enabled
     */
    public Boolean getTransportEnabled(TransportationType type) {
        return transportEnabled.get(type);
    }

    /**
     * Returns the lowest cost of the transportation types.
     *
     * @param types            the list of transportation types
     * @param optimizationType the optimization type
     * @return the lowest cost of the transportation types
     */
    public RepresentationRoute returnLowest(List<TransportationType> types, OptimizationType optimizationType) {
        double lowest = Double.MAX_VALUE;
        TransportationType lowestType = null;

        for (TransportationType type : types) {

            if (!getTransportEnabled(type)) {
                continue;
            }

            Double value = switch (optimizationType) {
                case DURATION -> getDuration(type);
                case DISTANCE -> getDistance(type);
                case SUSTAINABILITY -> getCost(type);
            };
            if (value != null && value < lowest) {
                lowest = value;
                lowestType = type;
            }
        }
        return new RepresentationRoute(lowest, lowestType);
    }

    /**
     * Returns a string representation of the Route object.
     *
     * @return a string representation of the Route object
     */
    @Override
    public String toString() {
        return "Route: " + stopCodeStart + " -> " + stopCodeEnd;
    }

    /**
     * Represents a route between two stops.
     * A route has a start stop, an end stop, and the distance, duration and cost of the different types of transportation.
     * The distance is in kilometers, the duration in minutes and the cost in euros.
     * The different types of transportation are: train, bus, boat, walk and bicycle.
     *
     * @param cost the cost of the transportation type
     * @param type the transportation type
     */
    public record RepresentationRoute(Double cost, TransportationType type) {
    }

    /**
     * Represents the details of a transportation type.
     * The distance is in kilometers, the duration in minutes and the cost in euros.
     */
    public static class TransportDetails {
        /**
         * Distance of Transport
         */
        public Double distance;
        /**
         * Duration of Transport
         */
        public Double duration;
        /**
         * Cost of Transport
         */
        public Double cost;

        /**
         * Constructor for a TransportDetails object.
         */
        public TransportDetails() {
            this(0.0, 0.0, 0.0);
        }

        /**
         * Constructor for a TransportDetails object.
         *
         * @param distance the distance of the transportation type
         * @param duration the duration of the transportation type
         * @param cost     the cost of the transportation type
         */
        public TransportDetails(Double distance, Double duration, Double cost) {
            this.distance = distance;
            this.duration = duration;
            this.cost = cost;
        }
    }
}
