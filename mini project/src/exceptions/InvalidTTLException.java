package exceptions;

public class InvalidTTLException extends DatabaseException {
    public InvalidTTLException(String message) {
        super(message);
    }
}