package mazequest.level;

/** Reports a layout that cannot be read or is not valid. */
public class LevelLoadException extends Exception {
    private static final long serialVersionUID = 1L;

    public LevelLoadException(String message) { super(message); }

    public LevelLoadException(String message, Throwable cause) { super(message, cause); }
}
