package inet.bibliotheque.domain.book;

import inet.bibliotheque.domain.exception.BadRequestDomainException;

public class InvalidCopyCountException extends BadRequestDomainException {

    public InvalidCopyCountException(int totalCopies, int borrowedCopies) {
        super(
                "INVALID_COPY_COUNT",
                "totalCopies (%d) must be greater than or equal to borrowed copies (%d)"
                        .formatted(totalCopies, borrowedCopies));
    }
}
