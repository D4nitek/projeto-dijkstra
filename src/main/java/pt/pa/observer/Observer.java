package pt.pa.observer;

/**
 * Defines an interface that "forces" the implementation of the
 * method update() ; this will be invoked by ConcreteSubject
 * and stands for "notification".
 */
public interface Observer {
    /**Updates the object
     * @param o [Object]
     */
    void update(Object o);
}
