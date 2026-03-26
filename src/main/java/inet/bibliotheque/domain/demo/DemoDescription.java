package inet.bibliotheque.domain.demo;

import java.util.Objects;

public record DemoDescription(String value) {

    public DemoDescription {
        Objects.requireNonNull(value, "value must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("demo description must not be blank");
        }
        if (value.length() > 500) {
            throw new IllegalArgumentException("demo description must not exceed 500 characters");
        }
    }
}
