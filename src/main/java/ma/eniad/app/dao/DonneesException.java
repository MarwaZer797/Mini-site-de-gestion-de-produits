package ma.eniad.app.dao;

public class DonneesException extends RuntimeException {
    public DonneesException(String message) {
        super(message);
    }

    public DonneesException(String message, Throwable cause) {
        super(message, cause);
    }
}