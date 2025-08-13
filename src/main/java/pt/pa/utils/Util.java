package pt.pa.utils;

import com.brunomnsilva.smartgraph.graph.Vertex;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import javafx.scene.control.ComboBox;
import javafx.util.StringConverter;
import pt.pa.model.Route;
import pt.pa.model.Stop;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Class Util
 */
public class Util {

    /**
     * Reads a CSV file and returns a list of String arrays, each array representing a line of the CSV file.
     *
     * @param filePath the path to the CSV file
     * @return a list of String arrays, each array representing a line of the CSV file
     * @throws IOException if an I/O error occurs
     * @author Daniel Varela (Danitek)
     */
    public static List<String[]> readCSV(String filePath) throws IOException {
        List<String[]> list = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            reader.readNext();
            String[] line;
            while ((line = reader.readNext()) != null) {
                list.add(line);
            }
            return list;
        } catch (CsvValidationException e) {
            throw new IOException(e);
        }
    }


    /**
     * Parses a string to a double or returns null if the string is null or empty.
     *
     * @param str the string to parse
     * @return the double value of the string or null if the string is null or empty
     */
    public static Double parseDoubleOrNull(String str) {
        return (str == null || str.isEmpty()) ? null : Double.valueOf(str);
    }

    /**
     * Parses a string to an integer or returns null if the string is null or empty.
     *
     * @param str the string to parse
     * @return the integer value of the string or null if the string is null or empty
     */
    public static Integer parseIntOrNull(String str) {
        return (str == null || str.isEmpty()) ? null : Integer.valueOf(str);
    }

    /**
     * Imports the stops from the CSV file and returns a list of Stop instances.
     *
     * @return a list of Stop instances
     * @author Daniel Varela (Danitek)
     */
    public static List<Stop> importStops() {
        System.out.println("Importing stops...");
        List<Stop> stopList = new ArrayList<Stop>();
        try {
            List<String[]> stops = readCSV("src/main/resources/dataset/stops.csv");
            List<String[]> stopCoordinates = readCSV("src/main/resources/dataset/xy.csv");
            for (String[] stop : stops) {
                int x = 0;
                int y = 0;

                for (String[] coordinate : stopCoordinates) {
                    if (coordinate[0].equals(stop[0])) {
                        x = parseIntOrNull(coordinate[1]);
                        y = parseIntOrNull(coordinate[2]);
                        break;
                    }
                }

                Stop stopInstance = new Stop(stop[0], stop[1], parseDoubleOrNull(stop[2]), parseDoubleOrNull(stop[3]), x, y);
                stopList.add(stopInstance);
            }
            return stopList;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Imports the routes from the CSV file and returns a list of Route instances.
     *
     * @return a list of Route instances
     * @author Daniel Varela (Danitek)
     */
    public static List<Route> importRoutes() {
        System.out.println("Importing routes...");
        List<Route> routeList = new ArrayList<>();

        try {
            List<String[]> routes = readCSV("src/main/resources/dataset/routes.csv");
            for (String[] route : routes) {
                Map<TransportationType, Route.TransportDetails> transportDetailsMap = createTransportDetailsMap(route);

                Route routeInstance = new Route(route[0], route[1], transportDetailsMap);

                routeList.add(routeInstance);
            }
            return routeList;
        } catch (IOException e) {
            throw new RuntimeException("Error reading CSV file", e);
        }
    }

    /**
     * Creates a map with the transport details of a route.
     * @param route the route
     * @return a map with the transport details of a route
     */
    public static Map<TransportationType, Route.TransportDetails> createTransportDetailsMap(String[] route) {
        Map<TransportationType, Route.TransportDetails> transportDetailsMap = new EnumMap<>(TransportationType.class);

        transportDetailsMap.put(TransportationType.TRAIN, createTransportDetails(route, 2, 7, 12));
        transportDetailsMap.put(TransportationType.BUS, createTransportDetails(route, 3, 8, 13));
        transportDetailsMap.put(TransportationType.BOAT, createTransportDetails(route, 4, 9, 14));
        transportDetailsMap.put(TransportationType.WALKING, createTransportDetails(route, 5, 10, 15));
        transportDetailsMap.put(TransportationType.BICYCLE, createTransportDetails(route, 6, 11, 16));

        return transportDetailsMap;
    }

    /**
     * Creates details object with the distance, duration and cost of a route.
     * @param route the route
     * @param distanceIndex the index of the distance in the route array
     * @param durationIndex the index of the duration in the route array
     * @param costIndex the index of the cost in the route array
     * @return a details object with the distance, duration and cost of a route
     */
    private static Route.TransportDetails createTransportDetails(String[] route, int distanceIndex, int durationIndex, int costIndex) {
        return new Route.TransportDetails(
                parseDoubleOrNull(route[distanceIndex]),
                parseDoubleOrNull(route[durationIndex]),
                parseDoubleOrNull(route[costIndex])
        );
    }

    /**
     * Sets the converter of a ComboBox to convert a Vertex to a String.
     * @param originStopCombobox [ComboBox]
     */
    public static void setConverter(ComboBox<Vertex<Stop>> originStopCombobox) {
        originStopCombobox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Vertex<Stop> object) {
                if (object != null && object.element() != null) {
                    return object.element().getStopName();
                }
                return "";
            }

            @Override
            public Vertex<Stop> fromString(String string) {
                return null;
            }
        });
    }
}


