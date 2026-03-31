package inet.bibliotheque.application.inbound.usecase;

import inet.bibliotheque.domain.book.BookRepository;
import inet.bibliotheque.domain.book.view.BookView.BookView_1;
import lombok.RequiredArgsConstructor;

import java.util.List;
@RequiredArgsConstructor
public class GetAllBookUseCase {
    private final BookRepository bookRepository;

    public List<BookView_1> execute() {
        return bookRepository.loadAllView_1();
    }
}
