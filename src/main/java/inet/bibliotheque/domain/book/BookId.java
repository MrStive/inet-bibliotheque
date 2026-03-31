package inet.bibliotheque.domain.book;

import java.util.Objects;
import java.util.UUID;

public record BookId(UUID value) {

    public BookId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public BookId() {
        this(UUID.randomUUID());
    }
}
