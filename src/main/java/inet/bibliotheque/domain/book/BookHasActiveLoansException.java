package inet.bibliotheque.domain.book;

import inet.bibliotheque.domain.exception.ConflictDomainException;
import java.util.UUID;

public class BookHasActiveLoansException extends ConflictDomainException {

    public BookHasActiveLoansException(UUID bookId) {
        super("BOOK_HAS_ACTIVE_LOANS", "book cannot be deleted because it has active loans for id " + bookId);
    }
}
