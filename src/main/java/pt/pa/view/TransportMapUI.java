package pt.pa.view;

import pt.pa.controller.TransportMapController;
import pt.pa.observer.Observer;

/**
 * Defines a user view interface, knowing the model and delegating to the controller
 * (TransportMapController) the manipulation of the model, interacting with the user.
 */
public interface TransportMapUI extends Observer {

    /**
     * Updates the stop count label.
     */
    void updateStopCountLabel();

    /**
     * Updates the route count label.
     */
    void updateRouteCountLabel();

    /**
     * The link between the View class and the controller class is performed here, which for each
     *  trigger in the view associates an operation with the controller.
     *
     * @param controller [TransportMapController]
     */
    void setTriggers(TransportMapController controller);

    /**
     * Updates the Metrics.
     */
    void updateMetrics();
}
