package inet.bibliotheque.domain.book;

import inet.bibliotheque.domain.exception.ConflictDomainException;

public class CopyAlreadyReturnedException extends ConflictDomainException {

    public CopyAlreadyReturnedException(CopyId copyId) {
        super("COPY_ALREADY_RETURNED", "copy is already available for id " + copyId.value());
    }
}
