package inet.bibliotheque.domain.exception;

public abstract class BadRequestDomainException extends DomainException {

    protected BadRequestDomainException(String code, String message) {
        super(code, message);
    }
}
