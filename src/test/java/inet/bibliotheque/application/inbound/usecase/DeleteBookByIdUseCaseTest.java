package inet.bibliotheque.application.inbound.usecase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import inet.bibliotheque.adapter.exception.BookNotFoundException;
import inet.bibliotheque.domain.book.BookHasActiveLoansException;
import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.book.BookRepository;
import inet.bibliotheque.domain.loans.LoanRepository;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DeleteBookByIdUseCaseTest {

    @Test
    void shouldDeleteBookWhenItExistsAndHasNoActiveLoans() {
        BookRepository bookRepository = mock(BookRepository.class);
        LoanRepository loanRepository = mock(LoanRepository.class);
        DeleteBookByIdUseCase useCase = new DeleteBookByIdUseCase(bookRepository, loanRepository);
        UUID bookId = UUID.randomUUID();
        BookId id = new BookId(bookId);

        when(loanRepository.existsActiveLoanForBook(id)).thenReturn(false);

        useCase.execute(bookId);

        verify(loanRepository).existsActiveLoanForBook(id);
        verify(bookRepository).deleteById(id);
    }

    @Test
    void shouldThrowNotFoundWhenBookDoesNotExist() {
        BookRepository bookRepository = mock(BookRepository.class);
        LoanRepository loanRepository = mock(LoanRepository.class);
        DeleteBookByIdUseCase useCase = new DeleteBookByIdUseCase(bookRepository, loanRepository);
        UUID bookId = UUID.randomUUID();
        BookId id = new BookId(bookId);

        when(loanRepository.existsActiveLoanForBook(id)).thenReturn(false);
        doThrow(new BookNotFoundException(bookId)).when(bookRepository).deleteById(id);

        assertThatThrownBy(() -> useCase.execute(bookId))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessage("book not found for id " + bookId);

        verify(loanRepository).existsActiveLoanForBook(id);
        verify(bookRepository).deleteById(id);
    }

    @Test
    void shouldThrowConflictWhenBookHasActiveLoans() {
        BookRepository bookRepository = mock(BookRepository.class);
        LoanRepository loanRepository = mock(LoanRepository.class);
        DeleteBookByIdUseCase useCase = new DeleteBookByIdUseCase(bookRepository, loanRepository);
        UUID bookId = UUID.randomUUID();
        BookId id = new BookId(bookId);

        when(loanRepository.existsActiveLoanForBook(id)).thenReturn(true);

        assertThatThrownBy(() -> useCase.execute(bookId))
                .isInstanceOf(BookHasActiveLoansException.class)
                .hasMessage("book cannot be deleted because it has active loans for id " + bookId);
    }
}
