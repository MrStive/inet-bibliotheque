package inet.bibliotheque.adapter.inbound.rest;

import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.demo.DemoId;
import java.util.Optional;
import java.util.UUID;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.springframework.lang.Nullable;

@Mapper(
        componentModel = "spring",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IdMappers {

    @Nullable
    default UUID toUuid(@Nullable DemoId id) {
        return Optional.ofNullable(id).map(DemoId::value).orElse(null);
    }

    @Nullable
    default DemoId uuidToDemoId(@Nullable UUID uuid) {
        return Optional.ofNullable(uuid).map(DemoId::new).orElse(null);
    }

    @Nullable
    default UUID bookIdToUuid(@Nullable BookId id) {
        return Optional.ofNullable(id).map(BookId::value).orElse(null);
    }

    @Nullable
    default BookId uuidToBookId(@Nullable UUID value) {
        return Optional.ofNullable(value).map(BookId::new).orElse(null);
    }
}
