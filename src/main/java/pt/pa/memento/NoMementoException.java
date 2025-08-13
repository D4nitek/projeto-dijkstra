package pt.pa.memento;

/**
 * Represents the memento of the memento pattern.
 * It is responsible for saving the state of the originator.
 */
public class NoMementoException extends RuntimeException {
    /**
     * Constructs a new NoMementoException with a default message.
     */
    public NoMementoException() {
        super("There is no Memento");
    }

    /**
     * Constructs a new NoMementoException with a custom message.
     *
     * @param s the custom message.
     */
    public NoMementoException(String s) {
        super(s);
    }
}