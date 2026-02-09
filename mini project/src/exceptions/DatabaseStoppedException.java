package exceptions;

public class DatabaseStoppedException extends DatabaseException {
    public DatabaseStoppedException(String message) {
        super(message);
    }
}