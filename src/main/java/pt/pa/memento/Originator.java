package pt.pa.memento;

/**
 * Represents the memento of the memento pattern.
 * It is responsible for saving the state of the originator.
 */
public interface Originator {

    /**
     * Creates a memento with the current state of the originator.
     *
     * @param description a description of the memento.
     * @return the memento created.
     */
    Memento createMemento(String description);

    /**
     * Restores the state of the originator with the state saved in the memento.
     *
     * @param savedState the memento with the saved state.
     */
    void setMemento(Memento savedState);
}
