package pt.pa;

import com.brunomnsilva.smartgraph.graph.Edge;
import com.brunomnsilva.smartgraph.graph.InvalidVertexException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.pa.model.Route;
import pt.pa.model.Stop;
import pt.pa.model.TransportMap;
import pt.pa.utils.TransportationType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * This testing class does the unit tests for the methods of the TransportMap class
 * @author Margarida Maunu
 */
class TransportMapTest {

    private Stop s1;
    private Stop s2;
    private Stop s3;
    private Stop s4;
    private Stop s5;
    private Route r1, r2, r3, r4;

    List<Stop> stops;
    List<Route> routes;

    TransportMap transportMap;

    /**
     * Initializes all instances before each test method.
     */
    @BeforeEach
    void setUp() {
        s1 = new Stop("SIN001", "Sintra", 38.800956, -9.378895,168,63);
        s2 = new Stop("MEM002","Mem Martins",38.78722,-9.35957,196,88);
        s3 = new Stop("RIO003", "Rio de Mouro",38.768321,-9.351234,207,122);
        s4 = new Stop("CAC004", "Cacém", 38.762421,-9.297929,282,132);
        s5 = new Stop("QUE005", "Queluz", 38.754161,-9.256475,341,147);
        stops = new ArrayList<>();
        stops.add(s1);
        stops.add(s2);
        stops.add(s3);
        stops.add(s4);
        stops.add(s5);

        Map<TransportationType, Route.TransportDetails> staticDetails = new EnumMap<>(TransportationType.class);
        for (TransportationType type : TransportationType.values()) {
            staticDetails.put(type, new Route.TransportDetails(10.0, 15.0, 2.5));
            // 10 km, 15 minutes, €2.50 for all modes
        }

        r1 = new Route("SIN001", "MEM002", staticDetails);
        r2 = new Route("MEM002", "RIO003", staticDetails);
        r3 = new Route("RIO003", "CAC004", staticDetails);
        r4 = new Route("CAC004", "QUE005", staticDetails);
        routes = new ArrayList<>();
        routes.add(r1);
        routes.add(r2);
        routes.add(r3);
        routes.add(r4);
        transportMap = new TransportMap(stops, routes);
    }

    /**
     * Tests if the getStop method return the correct Stop.
     */
    @Test
    void getStop() {
        assertEquals(s1, TransportMap.getStop("SIN001", transportMap.getGraph()).element());
        assertEquals(s4, TransportMap.getStop("CAC004", transportMap.getGraph()).element());
        assertNull(TransportMap.getStop("INVALID", transportMap.getGraph())); // Not found
    }

    /**
     * Tests if the getRoute method return the correct Route.
     */
    @Test
    void getRoute() {
        assertEquals(r1, transportMap.getRoute("SIN001", "MEM002").element());
        assertEquals(r3, transportMap.getRoute("RIO003", "CAC004").element());
    }

    /**
     * Tests if the addStop method add correctly the Stop.
     */
    @Test
    void addStop() {
        assertEquals(5, transportMap.getStops().size());
        transportMap.addStop(new Stop("SIN001", "Sintra", 38.800956, -9.378895,168,63));
        transportMap.addStop(new Stop("SIN002", "Sintra", 38.800956, -9.378895,168,63));
        assertEquals(7, transportMap.getStops().size());
    }

    /**
     * Tests whether the addStop method correctly throws the exception when an invalid Stop is added.
     */
    @Test
    void addStopInvalid() {
        assertThrows(InvalidVertexException.class, () -> transportMap.addStop(s1));
    }

    /**
     * Tests if the removeStop method removes correctly the Stop.
     */
    @Test
    void removeStop() {
        assertEquals(s1, transportMap.removeStop("SIN001"));
        assertEquals(4, transportMap.getStops().size());
    }

    /**
     * Tests if the getStops method return correctly a collection containing all stops.
     */
    @Test
    void getStops() {
        assertEquals(5, transportMap.getStops().size());

        transportMap.removeStop(s1.getStopCode());
        transportMap.removeStop(s2.getStopCode());

        assertFalse(transportMap.getStops().contains(
                TransportMap.getStop(s1.getStopCode(), transportMap.getGraph())
        ));
        assertFalse(transportMap.getStops().contains(
                TransportMap.getStop(s2.getStopCode(), transportMap.getGraph())
        ));
        assertEquals(3, transportMap.getStops().size());
    }

    /**
     * Tests if the addRoute method add correctly the Route.
     */
    @Test
    void addRoute() {
        assertEquals(4, transportMap.getRoutes().size());

        Map<TransportationType, Route.TransportDetails> staticDetails = new EnumMap<>(TransportationType.class);
        for (TransportationType type : TransportationType.values()) {
            staticDetails.put(type, new Route.TransportDetails(10.0, 15.0, 2.5)); // distance, duration, cost
        }

        transportMap.addRoute(new Route("SIN001", "MEM002", staticDetails));
        transportMap.addRoute(new Route("CAC004", "QUE005", staticDetails));

        assertEquals(6, transportMap.getRoutes().size());
    }

    /**
     * Tests whether the addRoute method correctly throws the exception when an invalid Route is added.
     */
    @Test
    void addRouteInvalid(){
        Map<TransportationType, Route.TransportDetails> staticDetails = new EnumMap<>(TransportationType.class);
        for (TransportationType type : TransportationType.values()) {
            staticDetails.put(type, new Route.TransportDetails(10.0, 15.0, 2.5));
        }

        assertThrows(Exception.class, () -> transportMap.addRoute(r1));

        Route invalidRoute = new Route("ODO008", "LOU009", staticDetails);
        assertThrows(Exception.class, () -> transportMap.addRoute(invalidRoute));
    }

    /**
     * Tests if the removeRoute method removes correctly the Route.
     */
    @Test
    void removeRoute() {
        assertEquals(4, transportMap.getRoutes().size());
        assertEquals(r1, transportMap.removeRoute("SIN001", "MEM002"));
        assertEquals(3, transportMap.getRoutes().size());
        transportMap.removeRoute("MEM002", "RIO003");
        transportMap.removeRoute("RIO003", "CAC004");
        transportMap.removeRoute("CAC004", "QUE005");
        assertTrue(transportMap.getRoutes().isEmpty());
    }

    /**
     * Tests if the getRoutes method return correctly a collection containing all routes.
     */
    @Test
    void getRoutes() {
        assertEquals(4, transportMap.getRoutes().size());

        Edge<Route, Stop> e = transportMap.getRoute("SIN001","MEM002"); //r1
        assertTrue(transportMap.getRoutes().contains(e));
        e = transportMap.getRoute("SIN001","LALA"); //rota não existente
        assertFalse(transportMap.getRoutes().contains(e));
    }
}