package pt.pa.view.leastcost;

import pt.pa.controller.LeastCostController;
import pt.pa.observer.Observer;

/**
 * Defines a user view interface, knowing the model and delegating to the controller
 * (LeastCostController) the manipulation of the model, interacting with the user.
 */
public interface LeastCostUI extends Observer {
    /**
     * The link between the View class and the controller class is performed here, which for each
     *  trigger in the view associates an operation with the controller.
     *
     * @param controller [LeastCostController]
     */
    void setTriggers(LeastCostController controller);
}
