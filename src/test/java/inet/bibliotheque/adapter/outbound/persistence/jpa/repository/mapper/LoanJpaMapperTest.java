package inet.bibliotheque.adapter.outbound.persistence.jpa.repository.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import inet.bibliotheque.adapter.outbound.persistence.jpa.entity.LoanJpa;
import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.book.CopyId;
import inet.bibliotheque.domain.loans.Loan;
import inet.bibliotheque.domain.loans.LoanId;
import inet.bibliotheque.domain.loans.LoanStatus;
import inet.bibliotheque.domain.user.UserIdentifier;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class LoanJpaMapperTest {

    private final LoanJpaMapper loanJpaMapper = new LoanJpaMapperImpl();

    @Test
    void fromDomainShouldMapLoanToLoanJpa() {
        UUID loanId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();
        UUID copyId = UUID.randomUUID();
        String userIdentifier = "USER123";
        LocalDateTime loanDate = LocalDateTime.parse("2026-03-26T10:15:30");
        Loan loan = Loan.reconstitute(
                new LoanId(loanId),
                new BookId(bookId),
                new CopyId(copyId),
                new UserIdentifier(userIdentifier),
                loanDate,
                null,
                LoanStatus.BORROW);

        LoanJpa loanJpa = loanJpaMapper.fromDomain(loan);

        assertThat(loanJpa.getId()).isEqualTo(loanId);
        assertThat(loanJpa.getBookId()).isEqualTo(bookId);
        assertThat(loanJpa.getCopyId()).isEqualTo(copyId);
        assertThat(loanJpa.getUserIdentifier()).isEqualTo(userIdentifier);
        assertThat(loanJpa.getLoanDate()).isEqualTo(loanDate);
        assertThat(loanJpa.getReturnDate()).isNull();
        assertThat(loanJpa.getStatus()).isEqualTo(LoanStatus.BORROW);
    }

    @Test
    void toDomainShouldMapLoanJpaToLoan() {
        UUID loanId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();
        UUID copyId = UUID.randomUUID();
        String userIdentifier = "USER123";
        LocalDateTime loanDate = LocalDateTime.parse("2026-03-26T10:15:30");
        LoanJpa loanJpa = new LoanJpa();
        loanJpa.setId(loanId);
        loanJpa.setBookId(bookId);
        loanJpa.setCopyId(copyId);
        loanJpa.setUserIdentifier(userIdentifier);
        loanJpa.setLoanDate(loanDate);
        loanJpa.setReturnDate(null);
        loanJpa.setStatus(LoanStatus.BORROW);

        Loan loan = loanJpaMapper.toDomain(loanJpa);

        assertThat(loan.getId()).isEqualTo(new LoanId(loanId));
        assertThat(loan.getBookId()).isEqualTo(new BookId(bookId));
        assertThat(loan.getCopyId()).isEqualTo(new CopyId(copyId));
        assertThat(loan.getUserIdentifier()).isEqualTo(new UserIdentifier(userIdentifier));
        assertThat(loan.getLoanDate()).isEqualTo(loanDate);
        assertThat(loan.getReturnDate()).isNull();
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.BORROW);
    }

    @Test
    void fromDomainShouldUpdateExistingLoanJpa() {
        UUID loanId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();
        UUID copyId = UUID.randomUUID();
        Loan loan = Loan.reconstitute(
                new LoanId(loanId),
                new BookId(bookId),
                new CopyId(copyId),
                new UserIdentifier("USER123"),
                LocalDateTime.parse("2026-03-26T10:15:30"),
                LocalDateTime.parse("2026-03-27T09:45:00"),
                LoanStatus.RETURNED);
        LoanJpa loanJpa = new LoanJpa();
        loanJpa.setId(loanId);

        loanJpaMapper.fromDomain(loanJpa, loan);

        assertThat(loanJpa.getId()).isEqualTo(loanId);
        assertThat(loanJpa.getBookId()).isEqualTo(bookId);
        assertThat(loanJpa.getCopyId()).isEqualTo(copyId);
        assertThat(loanJpa.getUserIdentifier()).isEqualTo("USER123");
        assertThat(loanJpa.getLoanDate()).isEqualTo(LocalDateTime.parse("2026-03-26T10:15:30"));
        assertThat(loanJpa.getReturnDate()).isEqualTo(LocalDateTime.parse("2026-03-27T09:45:00"));
        assertThat(loanJpa.getStatus()).isEqualTo(LoanStatus.RETURNED);
    }
}
