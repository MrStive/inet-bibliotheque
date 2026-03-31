package inet.bibliotheque.adapter.inbound.rest;

import static org.assertj.core.api.Assertions.assertThat;

import inet.bibliotheque.application.inbound.usecase.BorrowBookUseCase.BorrowBookCommand;
import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.book.CopyId;
import inet.bibliotheque.domain.loans.Loan;
import inet.bibliotheque.domain.loans.LoanId;
import inet.bibliotheque.domain.loans.LoanStatus;
import inet.bibliotheque.domain.loans.view.LoanView.LoanView_1;
import inet.bibliotheque.domain.user.UserIdentifier;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.BookLoanHistoryDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.BorrowBookDTO;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class LoanRestMapperTest {

    private final LoanRestMapper loanRestMapper = new LoanRestMapperImpl();

    @Test
    void shouldMapBorrowDtoToCommand() {
        UUID bookId = UUID.randomUUID();
        String userIdentifier = "USER123";
        BorrowBookDTO dto = new BorrowBookDTO().userIdentifier(userIdentifier);

        BorrowBookCommand command = loanRestMapper.toBorrowBook(bookId, dto);

        assertThat(command.bookId()).isEqualTo(bookId);
        assertThat(command.userIdentifier()).isEqualTo(userIdentifier);
    }

    @Test
    void shouldMapLoanToGeneratedDto() {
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

        var dto = loanRestMapper.fromDomain(loan);

        assertThat(dto.getId()).isEqualTo(loanId);
        assertThat(dto.getBookId()).isEqualTo(bookId);
        assertThat(dto.getCopyId()).isEqualTo(copyId);
        assertThat(dto.getUserIdentifier()).isEqualTo(userIdentifier);
        assertThat(dto.getLoanDate()).isEqualTo(loanDate);
        assertThat(dto.getReturnDate()).isNull();
        assertThat(dto.getStatus()).isEqualTo("BORROW");
    }

    @Test
    void shouldMapLoanViewToHistoryDto() {
        UUID loanId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();
        String userIdentifier = "USER123";
        LocalDateTime actionDate = LocalDateTime.parse("2026-03-28T09:00:00");
        LoanView_1 view =
                new LoanView_1(loanId, bookId, "The Little Prince", userIdentifier, actionDate, LoanStatus.BORROW);

        BookLoanHistoryDTO dto = loanRestMapper.fromDomain(view);

        assertThat(dto.getId()).isEqualTo(loanId);
        assertThat(dto.getBookId()).isEqualTo(bookId);
        assertThat(dto.getBookTitle()).isEqualTo("The Little Prince");
        assertThat(dto.getStatus()).isEqualTo("BORROW");
        assertThat(dto.getActionDate()).isEqualTo(actionDate);
        assertThat(dto.getUserIdentifier()).isEqualTo(userIdentifier);
    }
}
