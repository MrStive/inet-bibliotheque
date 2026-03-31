package inet.bibliotheque.domain.book;

import inet.bibliotheque.domain.exception.ConflictDomainException;

public class BookMinimumThresholdReachedException extends ConflictDomainException {

    public BookMinimumThresholdReachedException() {
        super("BOOK_MINIMUM_THRESHOLD_REACHED", "Minimum copy threshold reached, borrowing is not allowed");
    }
}
