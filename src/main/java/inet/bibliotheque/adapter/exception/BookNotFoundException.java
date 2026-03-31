package inet.bibliotheque.adapter.exception;

import inet.bibliotheque.common.exception.ResourceNotFoundException;
import java.util.UUID;

public class BookNotFoundException extends ResourceNotFoundException {

    public BookNotFoundException(UUID bookId) {
        super("BOOK_NOT_FOUND", "Book", bookId);
    }
}
