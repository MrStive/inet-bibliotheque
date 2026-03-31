package inet.bibliotheque.adapter.inbound.rest;

import static org.assertj.core.api.Assertions.assertThat;

import inet.bibliotheque.application.inbound.usecase.CreateBookUseCase.CreateBookCommand;
import inet.bibliotheque.application.inbound.usecase.UpdateBookUseCase.UpdateBookCommand;
import inet.bibliotheque.domain.book.Book;
import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.book.view.BookView.BookView_1;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.CreateBookDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.UpdateBookDTO;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class BookRestMapperTest {

    private final BookRestMapper bookRestMapper = new BookRestMapperImpl(new IdMappersImpl());

    @Test
    void shouldMapCreateDtoToCommand() {
        LocalDate publicationDate = LocalDate.parse("2020-08-21");
        CreateBookDTO dto = new CreateBookDTO()
                .title("Patterns of Enterprise Application Architecture")
                .author("Martin Fowler")
                .publicationDate(publicationDate)
                .summary("Catalog of application patterns.")
                .totalCopies(3)
                .minThreshold(1);

        CreateBookCommand command = bookRestMapper.toCreateBook(dto);

        assertThat(command.title()).isEqualTo("Patterns of Enterprise Application Architecture");
        assertThat(command.author()).isEqualTo("Martin Fowler");
        assertThat(command.publicationDate()).isEqualTo(publicationDate);
        assertThat(command.summary()).isEqualTo("Catalog of application patterns.");
        assertThat(command.totalCopies()).isEqualTo(3);
        assertThat(command.minThreshold()).isEqualTo(1);
    }

    @Test
    void shouldMapUpdateDtoToCommand() {
        UUID bookId = UUID.randomUUID();
        LocalDate publicationDate = LocalDate.parse("2021-01-13");
        UpdateBookDTO dto = new UpdateBookDTO()
                .title("Continuous Delivery")
                .author("Jez Humble")
                .publicationDate(publicationDate)
                .summary("Practices for reliable software delivery.")
                .totalCopies(4)
                .minThreshold(1);

        UpdateBookCommand command = bookRestMapper.toUpdateBook(bookId, dto);

        assertThat(command.bookId()).isEqualTo(bookId);
        assertThat(command.title()).isEqualTo("Continuous Delivery");
        assertThat(command.author()).isEqualTo("Jez Humble");
        assertThat(command.publicationDate()).isEqualTo(publicationDate);
        assertThat(command.summary()).isEqualTo("Practices for reliable software delivery.");
        assertThat(command.totalCopies()).isEqualTo(4);
        assertThat(command.minThreshold()).isEqualTo(1);
    }

    @Test
    void shouldMapDomainBookToGeneratedDto() {
        LocalDate publicationDate = LocalDate.parse("2019-11-05");
        UUID bookId = UUID.randomUUID();
        Book book = Book.of(
                new BookId(bookId),
                "Working Effectively with Legacy Code",
                "Michael Feathers",
                publicationDate,
                "Guide to working with existing code.",
                2,
                1);

        var dto = bookRestMapper.fromDomain(book);

        assertThat(dto.getId()).isEqualTo(bookId);
        assertThat(dto.getTitle()).isEqualTo("Working Effectively with Legacy Code");
        assertThat(dto.getAuthor()).isEqualTo("Michael Feathers");
        assertThat(dto.getPublicationDate()).isEqualTo(publicationDate);
        assertThat(dto.getSummary()).isEqualTo("Guide to working with existing code.");
        assertThat(dto.getTotalCopies()).isEqualTo(2);
        assertThat(dto.getMinThreshold()).isEqualTo(1);
    }

    @Test
    void shouldMapBookViewToGeneratedDto() {
        UUID bookId = UUID.randomUUID();
        LocalDate publicationDate = LocalDate.parse("2022-06-15");
        BookView_1 view = new BookView_1(
                bookId,
                "Clean Architecture",
                "Robert C. Martin",
                publicationDate,
                "Guide to application structuring.",
                5L,
                2);

        var dto = bookRestMapper.fromDomain(view);

        assertThat(dto.getId()).isEqualTo(bookId);
        assertThat(dto.getTitle()).isEqualTo("Clean Architecture");
        assertThat(dto.getAuthor()).isEqualTo("Robert C. Martin");
        assertThat(dto.getPublicationDate()).isEqualTo(publicationDate);
        assertThat(dto.getSummary()).isEqualTo("Guide to application structuring.");
        assertThat(dto.getTotalCopies()).isEqualTo(5);
        assertThat(dto.getMinThreshold()).isEqualTo(2);
    }
}
