package inet.bibliotheque.application.inbound.usecase;

import inet.bibliotheque.domain.book.Book;
import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.book.BookRepository;
import inet.bibliotheque.domain.loans.Loan;
import inet.bibliotheque.domain.loans.LoanRepository;
import inet.bibliotheque.domain.user.UserIdentifier;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
@RequiredArgsConstructor
public class BorrowBookUseCase {

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;

    @Transactional
    public Loan execute(BorrowBookCommand input) {
        BookId bookId = new BookId(input.bookId());
        Book book = bookRepository.findById(bookId);

        Loan loan = book.borrow(new UserIdentifier(input.userIdentifier()));
        bookRepository.update(book);
        loanRepository.insert(loan);
        return loan;
    }

    public record BorrowBookCommand(UUID bookId, String userIdentifier) {}
}
