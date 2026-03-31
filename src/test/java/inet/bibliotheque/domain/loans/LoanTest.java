package inet.bibliotheque.domain.loans;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.book.CopyId;
import inet.bibliotheque.domain.user.UserIdentifier;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class LoanTest {

    @Test
    void shouldReturnLoan() {
        UUID loanId = UUID.randomUUID();
        Loan loan = Loan.reconstitute(
                new LoanId(loanId),
                new BookId(UUID.randomUUID()),
                new CopyId(UUID.randomUUID()),
                new UserIdentifier("USER123"),
                LocalDateTime.parse("2026-03-26T10:15:30"),
                null,
                LoanStatus.BORROW);

        loan.returnLoan();

        assertThat(loan.getReturnDate()).isNotNull();
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.RETURNED);
    }

    @Test
    void shouldRejectReturnWhenLoanIsAlreadyReturned() {
        UUID loanId = UUID.randomUUID();
        Loan loan = Loan.reconstitute(
                new LoanId(loanId),
                new BookId(UUID.randomUUID()),
                new CopyId(UUID.randomUUID()),
                new UserIdentifier("USER123"),
                LocalDateTime.parse("2026-03-26T10:15:30"),
                LocalDateTime.parse("2026-03-27T09:45:00"),
                LoanStatus.RETURNED);

        assertThatThrownBy(loan::returnLoan)
                .isInstanceOf(LoanAlreadyReturnedException.class)
                .hasMessage("loan already returned for id " + loanId);
    }
}
