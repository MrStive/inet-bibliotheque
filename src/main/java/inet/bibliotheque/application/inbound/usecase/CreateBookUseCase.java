package inet.bibliotheque.application.inbound.usecase;

import inet.bibliotheque.domain.book.Book;
import inet.bibliotheque.domain.book.BookRepository;
import java.time.LocalDate;

public class CreateBookUseCase {

    private final BookRepository bookRepository;

    public CreateBookUseCase(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Book execute(CreateBookCommand input) {
        Book book = Book.create(
                input.title(),
                input.author(),
                input.publicationDate(),
                input.summary(),
                input.totalCopies(),
                input.minThreshold());
        bookRepository.insert(book);
        return book;
    }

    public record CreateBookCommand(
            String title,
            String author,
            LocalDate publicationDate,
            String summary,
            int totalCopies,
            int minThreshold) {}
}
