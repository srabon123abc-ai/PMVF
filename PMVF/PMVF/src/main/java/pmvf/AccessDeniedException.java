package pmvf;

// EXCEPTION HANDLING: our own exception for every "403" case
public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) {
        super(message);
    }
}
