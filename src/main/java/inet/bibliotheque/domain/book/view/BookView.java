package inet.bibliotheque.domain.book.view;

import java.time.LocalDate;
import java.util.UUID;

public sealed interface BookView permits BookView.BookView_1 {

    record BookView_1(
            UUID bookId,
            String bookTitle,
            String author,
            LocalDate publicationDate,
            String summary,
            long totalCopies,
            int minThreshold)
            implements BookView {}
}
