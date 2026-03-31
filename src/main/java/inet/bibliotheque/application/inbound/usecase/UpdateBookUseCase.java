package inet.bibliotheque.application.inbound.usecase;

import inet.bibliotheque.domain.book.Book;
import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.book.BookRepository;
import inet.bibliotheque.domain.book.CopyId;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class UpdateBookUseCase {

    private final BookRepository bookRepository;

    public UpdateBookUseCase(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Book execute(UpdateBookCommand input) {
        BookId bookId = new BookId(input.bookId());
        Book book = bookRepository.findById(bookId);

        List<CopyId> orphanCopyIds = book.getOrphanCopyIds(book.getCopies());

        book.updateDetails(
                input.title(),
                input.author(),
                input.publicationDate(),
                input.summary(),
                input.minThreshold());

        book.updateTotalCopies(input.totalCopies());

        bookRepository.update(book);

        if (!orphanCopyIds.isEmpty()) {
            bookRepository.deleteOrphanCopies(bookId, orphanCopyIds);
        }

        return book;
    }

    public record UpdateBookCommand(
            UUID bookId,
            String title,
            String author,
            LocalDate publicationDate,
            String summary,
            int totalCopies,
            int minThreshold) {}
}
