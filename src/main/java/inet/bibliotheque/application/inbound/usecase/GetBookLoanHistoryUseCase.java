package inet.bibliotheque.application.inbound.usecase;

import inet.bibliotheque.domain.book.BookRepository;
import inet.bibliotheque.domain.loans.LoanRepository;
import inet.bibliotheque.domain.loans.view.LoanView.LoanView_1;
import java.util.List;
import java.util.UUID;

public class GetBookLoanHistoryUseCase {

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;

    public GetBookLoanHistoryUseCase(BookRepository bookRepository, LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
    }

    public List<LoanView_1> execute(BookLoanHistoryQuery input) {
        bookRepository.loadBookByIdView_1(input.bookId());
        return loanRepository.loadBookLoanHistoryView_1(input.bookId());
    }

    public record BookLoanHistoryQuery(UUID bookId) {}
}
