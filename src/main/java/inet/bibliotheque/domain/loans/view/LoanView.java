package inet.bibliotheque.domain.loans.view;

import inet.bibliotheque.domain.loans.LoanStatus;
import java.time.LocalDateTime;
import java.util.UUID;

public sealed interface LoanView permits LoanView.LoanView_1 {

    record LoanView_1(
            UUID loanId,
            UUID bookId,
            String bookTitle,
            String userIdentifier,
            LocalDateTime actionDate,
            LoanStatus status)
            implements LoanView {}
}
