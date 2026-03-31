package inet.bibliotheque.application.inbound.usecase;

import inet.bibliotheque.domain.book.BookHasActiveLoansException;
import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.book.BookRepository;
import inet.bibliotheque.domain.loans.LoanRepository;
import java.util.UUID;

public class DeleteBookByIdUseCase {

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;

    public DeleteBookByIdUseCase(BookRepository bookRepository, LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
    }

    public void execute(UUID bookId) {
        BookId id = new BookId(bookId);
        if (loanRepository.existsActiveLoanForBook(id)) {
            throw new BookHasActiveLoansException(bookId);
        }
        bookRepository.deleteById(id);
    }
}
