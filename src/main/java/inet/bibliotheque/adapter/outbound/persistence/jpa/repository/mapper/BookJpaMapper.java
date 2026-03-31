package inet.bibliotheque.adapter.outbound.persistence.jpa.repository.mapper;

import inet.bibliotheque.adapter.outbound.persistence.jpa.entity.BookJpa;
import inet.bibliotheque.adapter.outbound.persistence.jpa.entity.CopyJpa;
import inet.bibliotheque.domain.book.Book;
import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.book.Copy;
import inet.bibliotheque.domain.book.CopyId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BookJpaMapper {

    default BookJpa fromDomain(Book book) {
        BookJpa bookJpa = new BookJpa();
        fromDomain(bookJpa, book);
        return bookJpa;
    }

    default void fromDomain(BookJpa bookJpa, Book book) {
        bookJpa.setId(book.getId().value());
        bookJpa.setTitle(book.getTitle());
        bookJpa.setAuthor(book.getAuthor());
        bookJpa.setPublicationDate(book.getPublicationDate());
        bookJpa.setSummary(book.getSummary());
        bookJpa.setMinThreshold(book.getMinThreshold());
        bookJpa.setCopies(toCopyJpaList(bookJpa, book.getCopies()));
    }

    default Book toDomain(BookJpa value) {
        return Book.reconstitute(
                new BookId(value.getId()),
                value.getTitle(),
                value.getAuthor(),
                value.getPublicationDate(),
                value.getSummary(),
                toCopyList(value.getCopies()),
                value.getMinThreshold());
    }

    default CopyJpa toCopyJpa(Copy copy) {
        CopyJpa copyJpa = new CopyJpa();
        copyJpa.setId(copy.getId().value());
        copyJpa.setStatus(copy.getStatus());
        return copyJpa;
    }

    default List<CopyJpa> toCopyJpaList(BookJpa bookJpa, List<Copy> copies) {
        List<CopyJpa> copyJpas = new ArrayList<>(copies.size());
        for (Copy copy : copies) {
            CopyJpa copyJpa = toCopyJpa(copy);
            copyJpa.setBook(bookJpa);
            copyJpas.add(copyJpa);
        }
        return copyJpas;
    }

    default Copy toCopy(CopyJpa copyJpa) {
        return Copy.reconstitute(new CopyId(copyJpa.getId()), copyJpa.getStatus());
    }

    default List<Copy> toCopyList(List<CopyJpa> copyJpas) {
        if (copyJpas == null) {
            return List.of();
        }
        return copyJpas.stream()
                .map(this::toCopy)
                .toList();
    }

    default UUID toUUID(CopyId copyId) {
        return copyId != null ? copyId.value() : null;
    }

    default CopyId toCopyId(UUID uuid) {
        return uuid != null ? new CopyId(uuid) : null;
    }
}
