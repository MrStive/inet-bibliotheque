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
import inet.bibliotheque.domain.book.BookRepository;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UpdateBookUseCaseTest {

    @Test
    void shouldUpdateAndPersistBookWhenBookExists() {
        BookRepository bookRepository = mock(BookRepository.class);
        UpdateBookUseCase useCase = new UpdateBookUseCase(bookRepository);
        UUID bookId = UUID.randomUUID();
        Book existingBook = Book.of(
                new BookId(bookId),
                "Existing Title",
                "Existing Author",
                LocalDate.parse("2020-01-01"),
                "Existing summary.",
                2,
                1);

        when(bookRepository.findById(new BookId(bookId))).thenReturn(existingBook);

        Book result = useCase.execute(new UpdateBookUseCase.UpdateBookCommand(
                bookId,
                "Updated Title",
                "Updated Author",
                LocalDate.parse("2021-06-15"),
                "Updated summary.",
                4,
                2));

        assertThat(result).isSameAs(existingBook);
        assertThat(result.getId().value()).isEqualTo(bookId);
        verify(bookRepository).update(argThat(book -> book == existingBook && isExpectedBook(book, bookId)));
    }

    @Test
    void shouldThrowNotFoundWhenBookDoesNotExist() {
        BookRepository bookRepository = mock(BookRepository.class);
        UpdateBookUseCase useCase = new UpdateBookUseCase(bookRepository);
        UUID bookId = UUID.randomUUID();

        when(bookRepository.findById(new BookId(bookId))).thenThrow(new BookNotFoundException(bookId));

        assertThatThrownBy(() -> useCase.execute(new UpdateBookUseCase.UpdateBookCommand(
                        bookId,
                        "Updated Title",
                        "Updated Author",
                        LocalDate.parse("2021-06-15"),
                        "Updated summary.",
                        4,
                        2)))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessage("book not found for id " + bookId);
    }

    private boolean isExpectedBook(Book book, UUID bookId) {
        return book != null
                && book.getId().value().equals(bookId)
                && book.getTitle().equals("Updated Title")
                && book.getAuthor().equals("Updated Author")
                && book.getPublicationDate().equals(LocalDate.parse("2021-06-15"))
                && book.getSummary().equals("Updated summary.")
                && book.getTotalCopies() == 4
                && book.getMinThreshold() == 2;
    }
}
