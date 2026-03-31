package inet.bibliotheque.domain.book;

import inet.bibliotheque.domain.exception.ConflictDomainException;

public class CopyNotAvailableException extends ConflictDomainException {

    public CopyNotAvailableException() {
        super("COPY_NOT_AVAILABLE", "copy is not available");
    }

    public CopyNotAvailableException(CopyId copyId) {
        super("COPY_NOT_AVAILABLE", "copy is not available for id " + copyId.value());
    }
}
