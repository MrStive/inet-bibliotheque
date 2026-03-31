package inet.bibliotheque.application.inbound.usecase;

import inet.bibliotheque.domain.book.Book;
import inet.bibliotheque.domain.book.BookRepository;
import inet.bibliotheque.domain.loans.Loan;
import inet.bibliotheque.domain.loans.LoanId;
import inet.bibliotheque.domain.loans.LoanRepository;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
@RequiredArgsConstructor
public class ReturnLoanUseCase {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;

    @Transactional
    public Loan execute(UUID loanId) {
        Loan loan = loanRepository.findById(new LoanId(loanId));
        Book book = bookRepository.findById(loan.getBookId(), loan.getCopyId());

        loan.returnLoan();
        book.returnCopy(loan.getCopyId());

        bookRepository.update(book);
        loanRepository.update(loan);
        return loan;
    }
}
