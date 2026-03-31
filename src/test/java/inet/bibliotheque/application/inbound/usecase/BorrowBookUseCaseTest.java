package inet.bibliotheque.application.inbound.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import inet.bibliotheque.adapter.exception.BookNotFoundException;
import inet.bibliotheque.domain.book.Book;
import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.book.BookMinimumThresholdReachedException;
import inet.bibliotheque.domain.book.BookRepository;
import inet.bibliotheque.domain.book.Copy;
import inet.bibliotheque.domain.book.CopyId;
import inet.bibliotheque.domain.book.CopyStatus;
import inet.bibliotheque.domain.loans.Loan;
import inet.bibliotheque.domain.loans.LoanRepository;
import inet.bibliotheque.domain.loans.LoanStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class BorrowBookUseCaseTest {

    @Test
    void shouldBorrowBookWhenAvailableCopiesStayAboveMinimumThreshold() {
        BookRepository bookRepository = mock(BookRepository.class);
        LoanRepository loanRepository = mock(LoanRepository.class);
        BorrowBookUseCase useCase = new BorrowBookUseCase(bookRepository, loanRepository);
        UUID bookId = UUID.randomUUID();
        String userIdentifier = "USER123";
        BookId domainBookId = new BookId(bookId);
        Book book = Book.reconstitute(
                domainBookId,
                "Domain-Driven Design",
                "Eric Evans",
                LocalDate.parse("2003-08-30"),
                "Strategic design book.",
                List.of(
                        Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.BORROW),
                        Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.BORROW),
                        Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.RETURN),
                        Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.RETURN)),
                1);
        CopyId expectedCopyId = book.getCopies().get(2).getId();

        when(bookRepository.findById(domainBookId)).thenReturn(book);

        Loan result = useCase.execute(new BorrowBookUseCase.BorrowBookCommand(bookId, userIdentifier));

        assertThat(result.getId().value()).isNotNull();
        assertThat(result.getBookId()).isEqualTo(domainBookId);
        assertThat(result.getCopyId()).isEqualTo(expectedCopyId);
        assertThat(result.getUserIdentifier().value()).isEqualTo(userIdentifier);
        assertThat(result.getLoanDate()).isNotNull();
        assertThat(result.getReturnDate()).isNull();
        assertThat(result.getStatus()).isEqualTo(LoanStatus.BORROW);
        assertThat(book.getCopies().get(2).getStatus()).isEqualTo(CopyStatus.BORROW);
        verify(bookRepository).update(book);
        verify(loanRepository).insert(argThat(loan -> loan == result
                && loan.getBookId().equals(domainBookId)
                && loan.getCopyId().equals(expectedCopyId)
                && loan.getUserIdentifier().value().equals(userIdentifier)
                && loan.getStatus() == LoanStatus.BORROW
                && loan.getReturnDate() == null));
    }

    @Test
    void shouldThrowNotFoundWhenBookDoesNotExist() {
        BookRepository bookRepository = mock(BookRepository.class);
        LoanRepository loanRepository = mock(LoanRepository.class);
        BorrowBookUseCase useCase = new BorrowBookUseCase(bookRepository, loanRepository);
        UUID bookId = UUID.randomUUID();
        String userIdentifier = "USER123";
        BookId domainBookId = new BookId(bookId);

        when(bookRepository.findById(domainBookId)).thenThrow(new BookNotFoundException(bookId));

        assertThatThrownBy(() -> useCase.execute(new BorrowBookUseCase.BorrowBookCommand(bookId, userIdentifier)))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessage("book not found for id " + bookId);
    }

    @Test
    void shouldThrowConflictWhenMinimumThresholdIsReached() {
        BookRepository bookRepository = mock(BookRepository.class);
        LoanRepository loanRepository = mock(LoanRepository.class);
        BorrowBookUseCase useCase = new BorrowBookUseCase(bookRepository, loanRepository);
        UUID bookId = UUID.randomUUID();
        String userIdentifier = "USER123";
        BookId domainBookId = new BookId(bookId);
        Book book = Book.reconstitute(
                domainBookId,
                "Refactoring",
                "Martin Fowler",
                LocalDate.parse("2018-11-19"),
                "Improving the design of existing code.",
                List.of(
                        Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.BORROW),
                        Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.BORROW),
                        Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.RETURN)),
                1);

        when(bookRepository.findById(domainBookId)).thenReturn(book);

        assertThatThrownBy(() -> useCase.execute(new BorrowBookUseCase.BorrowBookCommand(bookId, userIdentifier)))
                .isInstanceOf(BookMinimumThresholdReachedException.class)
                .hasMessage("Minimum copy threshold reached, borrowing is not allowed");
    }
}
