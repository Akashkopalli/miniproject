package exceptions;

public class KeyNotFoundException extends DatabaseException {
    public KeyNotFoundException(String message) {
        super(message);
    }
}