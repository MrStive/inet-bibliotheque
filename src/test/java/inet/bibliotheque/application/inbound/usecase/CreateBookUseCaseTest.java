package inet.bibliotheque.application.inbound.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import inet.bibliotheque.domain.book.Book;
import inet.bibliotheque.domain.book.BookRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class CreateBookUseCaseTest {

    @Test
    void shouldCreateAndPersistBook() {
        BookRepository bookRepository = mock(BookRepository.class);
        CreateBookUseCase useCase = new CreateBookUseCase(bookRepository);
        LocalDate publicationDate = LocalDate.parse("2021-04-14");

        Book result = useCase.execute(new CreateBookUseCase.CreateBookCommand(
                "Test-Driven Development",
                "Kent Beck",
                publicationDate,
                "TDD practice reference.",
                5,
                2));

        assertThat(result.getId().value()).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Test-Driven Development");
        verify(bookRepository).insert(argThat(book -> book == result && isExpectedBook(book, publicationDate)));
    }

    @Test
    void shouldRejectFuturePublicationDate() {
        BookRepository bookRepository = mock(BookRepository.class);
        CreateBookUseCase useCase = new CreateBookUseCase(bookRepository);

        assertThatThrownBy(() -> useCase.execute(new CreateBookUseCase.CreateBookCommand(
                        "Future Book",
                        "Author",
                        LocalDate.now().plusDays(1),
                        "Resume",
                        1,
                        0)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("publicationDate must not be in the future");

        verifyNoInteractions(bookRepository);
    }

    @Test
    void shouldRejectThresholdGreaterThanTotalCopies() {
        BookRepository bookRepository = mock(BookRepository.class);
        CreateBookUseCase useCase = new CreateBookUseCase(bookRepository);

        assertThatThrownBy(() -> useCase.execute(new CreateBookUseCase.CreateBookCommand(
                        "Invalid Threshold",
                        "Author",
                        LocalDate.parse("2020-01-01"),
                        "Resume",
                        2,
                        3)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("minThreshold must be less than or equal to totalCopies");

        verifyNoInteractions(bookRepository);
    }

    private boolean isExpectedBook(Book book, LocalDate publicationDate) {
        return book != null
                && book.getId().value() != null
                && book.getTitle().equals("Test-Driven Development")
                && book.getAuthor().equals("Kent Beck")
                && book.getPublicationDate().equals(publicationDate)
                && book.getSummary().equals("TDD practice reference.")
                && book.getTotalCopies() == 5
                && book.getMinThreshold() == 2;
    }
}
