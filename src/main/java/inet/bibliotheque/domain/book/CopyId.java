package inet.bibliotheque.domain.book;

import java.util.Objects;
import java.util.UUID;

public record CopyId(UUID value) {

    public CopyId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public CopyId() {
        this(UUID.randomUUID());
    }
}
