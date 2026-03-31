package inet.bibliotheque.application.inbound.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import inet.bibliotheque.adapter.exception.LoanNotFoundException;
import inet.bibliotheque.domain.book.Book;
import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.book.BookRepository;
import inet.bibliotheque.domain.book.Copy;
import inet.bibliotheque.domain.book.CopyId;
import inet.bibliotheque.domain.book.CopyStatus;
import inet.bibliotheque.domain.loans.Loan;
import inet.bibliotheque.domain.loans.LoanAlreadyReturnedException;
import inet.bibliotheque.domain.loans.LoanId;
import inet.bibliotheque.domain.loans.LoanRepository;
import inet.bibliotheque.domain.loans.LoanStatus;
import inet.bibliotheque.domain.user.UserIdentifier;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ReturnLoanUseCaseTest {

    @Test
    void shouldReturnLoanAndReleaseCopy() {
        LoanRepository loanRepository = mock(LoanRepository.class);
        BookRepository bookRepository = mock(BookRepository.class);
        ReturnLoanUseCase useCase = new ReturnLoanUseCase(loanRepository, bookRepository);
        UUID loanId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();
        UUID copyId = UUID.randomUUID();
        Loan loan = Loan.reconstitute(
                new LoanId(loanId),
                new BookId(bookId),
                new CopyId(copyId),
                new UserIdentifier("USER123"),
                LocalDateTime.parse("2026-03-26T10:15:30"),
                null,
                LoanStatus.BORROW);
        Book book = Book.reconstitute(
                new BookId(bookId),
                "Domain-Driven Design",
                "Eric Evans",
                LocalDate.parse("2003-08-30"),
                "Strategic design book.",
                List.of(Copy.reconstitute(new CopyId(copyId), CopyStatus.BORROW)),
                0);

        when(loanRepository.findById(new LoanId(loanId))).thenReturn(loan);
        when(bookRepository.findById(new BookId(bookId), new CopyId(copyId))).thenReturn(book);

        Loan result = useCase.execute(loanId);

        assertThat(result).isSameAs(loan);
        assertThat(result.getReturnDate()).isNotNull();
        assertThat(result.getStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(book.getCopies().getFirst().getStatus()).isEqualTo(CopyStatus.RETURN);
        verify(bookRepository).update(book);
        verify(loanRepository).update(loan);
    }

    @Test
    void shouldThrowNotFoundWhenLoanDoesNotExist() {
        LoanRepository loanRepository = mock(LoanRepository.class);
        BookRepository bookRepository = mock(BookRepository.class);
        ReturnLoanUseCase useCase = new ReturnLoanUseCase(loanRepository, bookRepository);
        UUID loanId = UUID.randomUUID();

        when(loanRepository.findById(new LoanId(loanId))).thenThrow(new LoanNotFoundException(loanId));

        assertThatThrownBy(() -> useCase.execute(loanId))
                .isInstanceOf(LoanNotFoundException.class)
                .hasMessage("loan not found for id " + loanId);
    }

    @Test
    void shouldThrowConflictWhenLoanIsAlreadyReturned() {
        LoanRepository loanRepository = mock(LoanRepository.class);
        BookRepository bookRepository = mock(BookRepository.class);
        ReturnLoanUseCase useCase = new ReturnLoanUseCase(loanRepository, bookRepository);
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
        Book book = Book.reconstitute(
                new BookId(bookId),
                "Refactoring",
                "Martin Fowler",
                LocalDate.parse("2018-11-19"),
                "Improving the design of existing code.",
                List.of(Copy.reconstitute(new CopyId(copyId), CopyStatus.RETURN)),
                0);

        when(loanRepository.findById(new LoanId(loanId))).thenReturn(loan);
        when(bookRepository.findById(new BookId(bookId), new CopyId(copyId))).thenReturn(book);

        assertThatThrownBy(() -> useCase.execute(loanId))
                .isInstanceOf(LoanAlreadyReturnedException.class)
                .hasMessage("loan already returned for id " + loanId);
    }
}
