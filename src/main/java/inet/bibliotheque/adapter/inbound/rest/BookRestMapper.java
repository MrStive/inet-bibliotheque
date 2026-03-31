package inet.bibliotheque.adapter.inbound.rest;

import inet.bibliotheque.application.inbound.usecase.CreateBookUseCase.CreateBookCommand;
import inet.bibliotheque.application.inbound.usecase.UpdateBookUseCase.UpdateBookCommand;
import inet.bibliotheque.domain.book.Book;
import inet.bibliotheque.domain.book.view.BookView;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.CreateBookDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.BookDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.UpdateBookDTO;
import org.mapstruct.BeanMapping;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.UUID;

@Mapper(
        componentModel = "spring",
        uses = {IdMappers.class},
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BookRestMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "title", source = "title")
    @Mapping(target = "author", source = "author")
    @Mapping(target = "publicationDate", source = "publicationDate")
    @Mapping(target = "summary", source = "summary")
    @Mapping(target = "totalCopies", source = "totalCopies")
    @Mapping(target = "minThreshold", source = "minThreshold")
    CreateBookCommand toCreateBook(CreateBookDTO request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "bookId", source = "bookId")
    @Mapping(target = "title", source = "request.title")
    @Mapping(target = "author", source = "request.author")
    @Mapping(target = "publicationDate", source = "request.publicationDate")
    @Mapping(target = "summary", source = "request.summary")
    @Mapping(target = "totalCopies", source = "request.totalCopies")
    @Mapping(target = "minThreshold", source = "request.minThreshold")
    UpdateBookCommand toUpdateBook(UUID bookId, UpdateBookDTO request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "title", source = "title")
    @Mapping(target = "author", source = "author")
    @Mapping(target = "publicationDate", source = "publicationDate")
    @Mapping(target = "summary", source = "summary")
    @Mapping(target = "totalCopies", source = "totalCopies")
    @Mapping(target = "minThreshold", source = "minThreshold")
    BookDTO fromDomain(Book book);

    default BookDTO fromDomain(BookView bookView) {
        return switch (bookView) {
            case BookView.BookView_1 bookView1 -> new BookDTO()
                    .id(bookView1.bookId())
                    .title(bookView1.bookTitle())
                    .author(bookView1.author())
                    .publicationDate(bookView1.publicationDate())
                    .summary(bookView1.summary())
                    .totalCopies(Math.toIntExact(bookView1.totalCopies()))
                    .minThreshold(bookView1.minThreshold());
        };
    }
}
