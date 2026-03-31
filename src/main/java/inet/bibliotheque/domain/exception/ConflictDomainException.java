package inet.bibliotheque.domain.exception;

public abstract class ConflictDomainException extends DomainException {

    protected ConflictDomainException(String code, String message) {
        super(code, message);
    }
}
