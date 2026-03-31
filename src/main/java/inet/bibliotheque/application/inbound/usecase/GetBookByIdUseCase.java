package inet.bibliotheque.application.inbound.usecase;

import inet.bibliotheque.domain.book.BookRepository;
import inet.bibliotheque.domain.book.view.BookView.BookView_1;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetBookByIdUseCase {

    private final BookRepository bookRepository;

    public BookView_1 execute(BookQuery input) {
        return bookRepository.loadBookByIdView_1(input.bookId());
    }

    public record BookQuery(UUID bookId) {}
}
