package pt.pa.memento;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * Represents the caretaker of the memento pattern.
 * It is responsible for saving and restoring the state of the originator.
 */
public class Caretaker {
    private Stack<Memento> memento;
    private final Originator originator;

    /**
     * Constructor of Caretaker to create the connection between
     * originator and caretaker.
     *
     * @param originator Originator
     */
    public Caretaker(Originator originator) {
        this.originator = originator;
        this.memento = new Stack<>();
    }

    /**
     * Saves the state of the originator.
     *
     * @param description String
     */
    public void saveState(String description) {
        memento.push(this.originator.createMemento(description));
    }

    /**
     * Restores the state of the originator.
     *
     */
    public void restoreState() throws NoMementoException {
        if (memento == null) {
            throw new NoMementoException();
        }
        try {
            this.originator.setMemento(this.memento.pop());
        } catch (Exception e) {
            e.printStackTrace();
            throw new NoMementoException();
        }
    }

    /**
     * Returns the descriptions of the mementos.
     *
     * @return List of Strings
     */
    public List<String> getMementoDescriptions() {
        List<String> names = new ArrayList<>();
        for (int i = memento.size() - 1; i >= 0; i--) {
            names.add(memento.get(i).description());
        }
        return names;
    }

    /**
     * Resets the caretaker.
     */
    public void reset() {
        memento = new Stack<>();
    }
}
