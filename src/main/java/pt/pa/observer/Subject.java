package pt.pa.observer;


import java.util.ArrayList;
import java.util.List;

/**
 * Abstract class that contains functionality for
 * add/remove instances of Observer.
 */
public abstract class Subject implements Observable {
    private List<Observer> observerList;

    /**
     * Constructor of Subject initializing observers list
     */
    public Subject() {
        this.observerList = new ArrayList<>();
    }

    /**
     * Attach  observers to the subject.
     * @param observers  to be attached
     */
    @Override
    public void addObservers(Observer... observers) {
        for (Observer obs : observers) {
            if (!observerList.contains(obs))
                this.observerList.add(obs);
        }

    }

    /**
     * Attach  observers to the subject.
     * @param observer to be removed
     */
    @Override
    public void removeObservers(Observer observer) {
        this.observerList.remove(observer);
    }

    /**
     * notify all observer
     * @param obj, object to be passed to update method
     */
    @Override
    public void notifyObservers(Object obj) {
        for (Observer observer : this.observerList)
            observer.update(obj);

    }
}