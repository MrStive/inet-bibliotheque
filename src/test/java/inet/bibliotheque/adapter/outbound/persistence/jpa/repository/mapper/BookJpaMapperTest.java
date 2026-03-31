package inet.bibliotheque.adapter.outbound.persistence.jpa.repository.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import inet.bibliotheque.adapter.outbound.persistence.jpa.entity.BookJpa;
import inet.bibliotheque.adapter.outbound.persistence.jpa.entity.CopyJpa;
import inet.bibliotheque.domain.book.Book;
import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.book.Copy;
import inet.bibliotheque.domain.book.CopyId;
import inet.bibliotheque.domain.book.CopyStatus;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class BookJpaMapperTest {

    private final BookJpaMapper bookJpaMapper = new BookJpaMapperImpl();

    @Test
    void fromDomainShouldMapBookToBookJpa() {
        UUID bookId = UUID.randomUUID();
        Book book = Book.of(
                new BookId(bookId),
                "Clean Code",
                "Robert C. Martin",
                LocalDate.parse("2008-08-01"),
                "Code quality best practices.",
                3,
                1);

        BookJpa bookJpa = bookJpaMapper.fromDomain(book);

        assertThat(bookJpa.getId()).isEqualTo(bookId);
        assertThat(bookJpa.getTitle()).isEqualTo("Clean Code");
        assertThat(bookJpa.getAuthor()).isEqualTo("Robert C. Martin");
        assertThat(bookJpa.getPublicationDate()).isEqualTo(LocalDate.parse("2008-08-01"));
        assertThat(bookJpa.getSummary()).isEqualTo("Code quality best practices.");
        assertThat(bookJpa.getMinThreshold()).isEqualTo(1);
        assertThat(bookJpa.getCopies()).hasSize(3);
        assertThat(bookJpa.getCopies())
                .extracting(CopyJpa::getId)
                .containsExactlyElementsOf(book.getCopies().stream().map(copy -> copy.getId().value()).toList());
        assertThat(bookJpa.getCopies()).allSatisfy(copy -> {
            assertThat(copy.getStatus()).isEqualTo(CopyStatus.RETURN);
            assertThat(copy.getBook()).isSameAs(bookJpa);
        });
    }

    @Test
    void toDomainShouldMapBookJpaToBook() {
        UUID bookId = UUID.randomUUID();
        BookJpa bookJpa = new BookJpa();
        bookJpa.setId(bookId);
        bookJpa.setTitle("Refactoring");
        bookJpa.setAuthor("Martin Fowler");
        bookJpa.setPublicationDate(LocalDate.parse("2018-11-19"));
        bookJpa.setSummary("Code improvement techniques.");
        bookJpa.setMinThreshold(1);

        UUID firstCopyId = UUID.randomUUID();
        CopyJpa firstCopy = new CopyJpa();
        firstCopy.setId(firstCopyId);
        firstCopy.setBook(bookJpa);
        firstCopy.setStatus(CopyStatus.RETURN);
        UUID secondCopyId = UUID.randomUUID();
        CopyJpa secondCopy = new CopyJpa();
        secondCopy.setId(secondCopyId);
        secondCopy.setBook(bookJpa);
        secondCopy.setStatus(CopyStatus.BORROW);
        bookJpa.setCopies(List.of(firstCopy, secondCopy));

        Book book = bookJpaMapper.toDomain(bookJpa);

        assertThat(book.getId()).isEqualTo(new BookId(bookId));
        assertThat(book.getTitle()).isEqualTo("Refactoring");
        assertThat(book.getAuthor()).isEqualTo("Martin Fowler");
        assertThat(book.getPublicationDate()).isEqualTo(LocalDate.parse("2018-11-19"));
        assertThat(book.getSummary()).isEqualTo("Code improvement techniques.");
        assertThat(book.getTotalCopies()).isEqualTo(2);
        assertThat(book.getMinThreshold()).isEqualTo(1);
        assertThat(book.getCopies())
                .extracting(Copy::getId)
                .containsExactly(new CopyId(firstCopyId), new CopyId(secondCopyId));
        assertThat(book.getCopies())
                .extracting(Copy::getStatus)
                .containsExactly(CopyStatus.RETURN, CopyStatus.BORROW);
    }

    @Test
    void fromDomainShouldUpdateExistingBookJpa() {
        UUID bookId = UUID.randomUUID();
        Book book = Book.of(
                new BookId(bookId),
                "Updated Clean Code",
                "Robert Martin",
                LocalDate.parse("2009-01-01"),
                "Updated version.",
                2,
                1);
        BookJpa bookJpa = new BookJpa();
        bookJpa.setId(bookId);

        bookJpaMapper.fromDomain(bookJpa, book);

        assertThat(bookJpa.getId()).isEqualTo(bookId);
        assertThat(bookJpa.getTitle()).isEqualTo("Updated Clean Code");
        assertThat(bookJpa.getAuthor()).isEqualTo("Robert Martin");
        assertThat(bookJpa.getPublicationDate()).isEqualTo(LocalDate.parse("2009-01-01"));
        assertThat(bookJpa.getSummary()).isEqualTo("Updated version.");
        assertThat(bookJpa.getMinThreshold()).isEqualTo(1);
        assertThat(bookJpa.getCopies()).hasSize(2);
        assertThat(bookJpa.getCopies()).allSatisfy(copy -> assertThat(copy.getBook()).isSameAs(bookJpa));
    }

    @Test
    void fromDomainShouldKeepManagedCopiesCollectionReference() {
        UUID bookId = UUID.randomUUID();
        UUID firstCopyId = UUID.randomUUID();
        UUID secondCopyId = UUID.randomUUID();

        BookJpa bookJpa = new BookJpa();
        bookJpa.setId(bookId);

        CopyJpa firstCopy = new CopyJpa();
        firstCopy.setId(firstCopyId);
        firstCopy.setStatus(CopyStatus.RETURN);
        firstCopy.setBook(bookJpa);

        CopyJpa secondCopy = new CopyJpa();
        secondCopy.setId(secondCopyId);
        secondCopy.setStatus(CopyStatus.RETURN);
        secondCopy.setBook(bookJpa);

        bookJpa.setCopies(new ArrayList<>(List.of(firstCopy, secondCopy)));
        List<CopyJpa> managedCopies = bookJpa.getCopies();

        Book updatedBook = Book.reconstitute(
                new BookId(bookId),
                "Updated Clean Code",
                "Robert Martin",
                LocalDate.parse("2009-01-01"),
                "Updated version.",
                List.of(
                        Copy.reconstitute(new CopyId(firstCopyId), CopyStatus.BORROW),
                        Copy.reconstitute(new CopyId(secondCopyId), CopyStatus.RETURN)),
                1);

        bookJpaMapper.fromDomain(bookJpa, updatedBook);

        // The collection reference is replaced while keeping the copies synchronized
        assertThat(bookJpa.getCopies()).hasSize(2);
        assertThat(bookJpa.getCopies()).extracting(CopyJpa::getId)
                .containsExactly(firstCopyId, secondCopyId);
        assertThat(bookJpa.getCopies()).extracting(CopyJpa::getStatus)
                .containsExactly(CopyStatus.BORROW, CopyStatus.RETURN);
        assertThat(bookJpa.getCopies()).allSatisfy(copy -> assertThat(copy.getBook()).isSameAs(bookJpa));
    }
}
