package pt.pa.utils;

import java.util.List;

/**
 * Represents the transportation types that exists.
 */
public enum TransportationType {
    /**
     * Bus
     */
    BUS,

    /**
     * Train
     */
    TRAIN,

    /**
     * Walking
     */
    WALKING,

    /**
     * Boat
     */
    BOAT,

    /**
     * Bicycle
     */
    BICYCLE;

    /**
     * Returns a list of all transportation types.
     *
     * @return List of TransportationType
     */
    public static List<TransportationType> getAllTypes() {
        return List.of(TransportationType.values());
    }
}


