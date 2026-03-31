package inet.bibliotheque.domain.loans;

import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.loans.view.LoanView.LoanView_1;
import java.util.List;

public interface LoanRepository {

    void insert(Loan loan);

    void update(Loan loan);

    Loan findById(LoanId loanId);

    boolean existsActiveLoanForBook(BookId bookId);

    List<LoanView_1> loadBookLoanHistoryView_1(java.util.UUID bookId);
}
