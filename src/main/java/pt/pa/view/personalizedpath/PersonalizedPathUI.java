package pt.pa.view.personalizedpath;

import pt.pa.controller.PersonalizedPathController;
import pt.pa.observer.Observer;

/**
 * Defines a user view interface, knowing the model and delegating to the controller
 * (PersonalizedPathController) the manipulation of the model, interacting with the user.
 */
public interface PersonalizedPathUI extends Observer {
    /**
     * The link between the View class and the controller class is performed here, which for each
     *  trigger in the view associates an operation with the controller.
     *
     * @param controller [PersonalizedPathController]
     */
    void setTriggers(PersonalizedPathController controller);
}
