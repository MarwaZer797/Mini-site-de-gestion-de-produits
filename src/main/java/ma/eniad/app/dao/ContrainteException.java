package ma.eniad.app.dao;

public class ContrainteException extends DonneesException {
    public ContrainteException(String message) {
        super(message);
    }

    public ContrainteException(String message, Throwable cause) {
        super(message, cause);
    }
}