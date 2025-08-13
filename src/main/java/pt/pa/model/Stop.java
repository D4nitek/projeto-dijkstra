package pt.pa.model;

import com.brunomnsilva.smartgraph.graph.Vertex;

/**
 * Represents a stop in a transport network.
 * A stop has a code, a name, a latitude and a longitude.
 *
 * @author Daniel Varela (Danitek)
 */
public class Stop {

    private String stopCode;
    private String stopName;
    private Position position;

    /**
     * Creates a new stop with the given parameters.
     *
     * @param stopCode  the code of the stop
     * @param stopName  the name of the stop
     * @param latitude  the latitude of the stop
     * @param longitude the longitude of the stop
     * @param pos_x     the x position of the stop
     * @param pos_y     the y position of the stop
     */
    public Stop(String stopCode, String stopName, Double latitude, Double longitude, Integer pos_x, Integer pos_y) {
        this.stopCode = stopCode;
        this.stopName = stopName;
        this.position = new Position(latitude, longitude, pos_x, pos_y);
    }

    /**
     * Copy constructor for a Stop object.
     *
     * @param stop the stop to copy
     */
    public Stop(Stop stop) {
        this.stopCode = stop.getStopCode();
        this.stopName = stop.getStopName();
        this.position = new Position(stop.getPosition().getLatitude(), stop.getPosition().getLongitude(), stop.getPosition().getPos_x(), stop.getPosition().getPos_y());
    }

    /**
     * Returns the code of the stop.
     *
     * @return the code of the stop
     */
    public String getStopCode() {
        return stopCode;
    }

    /**
     * Sets the code of the stop.
     *
     * @param stopCode the code of the stop
     */
    public void setStopCode(String stopCode) {
        this.stopCode = stopCode;
    }

    /**
     * Returns the name of the stop.
     *
     * @return the name of the stop
     */
    public String getStopName() {
        return stopName;
    }

    /**
     * Sets the name of the stop.
     *
     * @param stopName the name of the stop
     */
    public void setStopName(String stopName) {
        this.stopName = stopName;
    }

    /**
     * Returns the latitude of the stop.
     *
     * @return the latitude of the stop
     */
    public Double getLatitude() {
        return position.latitude;
    }

    /**
     * Sets the latitude of the stop.
     *
     * @param latitude the latitude of the stop
     */
    public void setLatitude(Double latitude) {
        position.latitude = latitude;
    }

    /**
     * Returns the longitude of the stop.
     *
     * @return the longitude of the stop
     */
    public Double getLongitude() {
        return position.longitude;
    }

    /**
     * Sets the longitude of the stop.
     *
     * @param longitude the longitude of the stop
     */
    public void setLongitude(Double longitude) {
        position.longitude = longitude;
    }

    /**
     * Returns the x position of the stop.
     *
     * @return the x position of the stop
     */
    public Integer getPos_x() {
        return position.pos_x;
    }

    /**
     * Sets the x position of the stop.
     *
     * @param pos_x the x position of the stop
     */
    public void setPos_x(Integer pos_x) {
        position.pos_x = pos_x;
    }

    /**
     * Returns the y position of the stop.
     *
     * @return the y position of the stop
     */
    public Integer getPos_y() {
        return position.pos_y;
    }

    /**
     * Sets the y position of the stop.
     *
     * @param pos_y the y position of the stop
     */
    public void setPos_y(Integer pos_y) {
        position.pos_y = pos_y;
    }

    /**
     * Returns the name of the stop.
     *
     * @return a string representation of the stop
     */
    @Override
    public String toString() {
        return this.stopName;
    }

    /**
     * Equals method for a Stop object.
     *
     * @param obj the object to compare
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Stop stop = (Stop) obj;
        return stopCode.equals(stop.stopCode);
    }

    /**
     * Returns the position of the stop.
     *
     * @return the position of the stop
     */
    public Position getPosition() {
        return position;
    }

    /**
     * Sets the position of the stop.
     *
     * @param position the position of the stop
     */
    public void setPosition(Position position) {
        this.position = position;
    }

    /**
     * Represents the geographical position and screen coordinates of a stop.
     */
    public static class Position {

        private Double latitude;
        private Double longitude;
        private Integer pos_x;
        private Integer pos_y;

        /**
         * Creates a new position with the given parameters.
         *
         * @param latitude  the latitude of the position
         * @param longitude the longitude of the position
         * @param pos_x     the x position (screen coordinate)
         * @param pos_y     the y position (screen coordinate)
         */
        public Position(Double latitude, Double longitude, Integer pos_x, Integer pos_y) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.pos_x = pos_x;
            this.pos_y = pos_y;
        }

        /**
         * Returns the latitude of the position.
         *
         * @return the latitude of the position
         */
        public Double getLatitude() {
            return latitude;
        }

        /**
         * Sets the latitude of the position.
         *
         * @param latitude the latitude of the position
         */
        public void setLatitude(Double latitude) {
            this.latitude = latitude;
        }

        /**
         * Returns the longitude of the position.
         *
         * @return the longitude of the position
         */
        public Double getLongitude() {
            return longitude;
        }

        /**
         * Sets the longitude of the position.
         *
         * @param longitude the longitude of the position
         */
        public void setLongitude(Double longitude) {
            this.longitude = longitude;
        }

        /**
         * Returns the x position of the position.
         *
         * @return the x position of the position
         */
        public Integer getPos_x() {
            return pos_x;
        }

        /**
         * Sets the x position of the position.
         *
         * @param pos_x the x position of the position
         */
        public void setPos_x(Integer pos_x) {
            this.pos_x = pos_x;
        }

        /**
         * Returns the y position of the position.
         *
         * @return the y position of the position
         */
        public Integer getPos_y() {
            return pos_y;
        }

        /**
         * Sets the y position of the position.
         *
         * @param pos_y the y position of the position
         */
        public void setPos_y(Integer pos_y) {
            this.pos_y = pos_y;
        }
    }
}
