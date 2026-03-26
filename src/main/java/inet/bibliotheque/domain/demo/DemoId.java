package inet.bibliotheque.domain.demo;

import java.util.Objects;
import java.util.UUID;

public record DemoId(UUID value) {

    public DemoId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public DemoId() {
        this(UUID.randomUUID());
    }
}
