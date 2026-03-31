package inet.bibliotheque.application.inbound.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import inet.bibliotheque.adapter.exception.BookNotFoundException;
import inet.bibliotheque.domain.book.BookRepository;
import inet.bibliotheque.domain.book.view.BookView.BookView_1;
import inet.bibliotheque.domain.loans.LoanRepository;
import inet.bibliotheque.domain.loans.LoanStatus;
import inet.bibliotheque.domain.loans.view.LoanView.LoanView_1;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class GetBookLoanHistoryUseCaseTest {

    @Test
    void shouldReturnBookLoanHistoryWhenBookExists() {
        BookRepository bookRepository = mock(BookRepository.class);
        LoanRepository loanRepository = mock(LoanRepository.class);
        GetBookLoanHistoryUseCase useCase = new GetBookLoanHistoryUseCase(bookRepository, loanRepository);
        UUID bookId = UUID.randomUUID();
        BookView_1 bookView = new BookView_1(
                bookId,
                "Refactoring",
                "Martin Fowler",
                LocalDate.parse("2018-11-19"),
                "Improving the design of existing code.",
                3L,
                1);
        LoanView_1 firstLoan = new LoanView_1(
                UUID.randomUUID(),
                bookId,
                "Refactoring",
                "USER123",
                LocalDateTime.parse("2026-03-28T09:00:00"),
                LoanStatus.BORROW);
        LoanView_1 secondLoan = new LoanView_1(
                UUID.randomUUID(),
                bookId,
                "Refactoring",
                "USER456",
                LocalDateTime.parse("2026-03-26T10:15:30"),
                LoanStatus.RETURNED);

        when(bookRepository.loadBookByIdView_1(bookId)).thenReturn(bookView);
        when(loanRepository.loadBookLoanHistoryView_1(bookId)).thenReturn(List.of(firstLoan, secondLoan));

        List<LoanView_1> result = useCase.execute(new GetBookLoanHistoryUseCase.BookLoanHistoryQuery(bookId));

        assertThat(result).containsExactly(firstLoan, secondLoan);
        verify(bookRepository).loadBookByIdView_1(bookId);
        verify(loanRepository).loadBookLoanHistoryView_1(bookId);
    }

    @Test
    void shouldThrowNotFoundWhenBookDoesNotExist() {
        BookRepository bookRepository = mock(BookRepository.class);
        LoanRepository loanRepository = mock(LoanRepository.class);
        GetBookLoanHistoryUseCase useCase = new GetBookLoanHistoryUseCase(bookRepository, loanRepository);
        UUID bookId = UUID.randomUUID();

        when(bookRepository.loadBookByIdView_1(bookId)).thenThrow(new BookNotFoundException(bookId));

        assertThatThrownBy(() -> useCase.execute(new GetBookLoanHistoryUseCase.BookLoanHistoryQuery(bookId)))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessage("book not found for id " + bookId);
    }
}
