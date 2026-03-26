package inet.bibliotheque.domain.demo;

import java.util.Objects;

public record DemoName(String value) {

    public DemoName {
        Objects.requireNonNull(value, "value must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("demo name must not be blank");
        }
        if (value.length() > 120) {
            throw new IllegalArgumentException("demo name must not exceed 120 characters");
        }
    }
}
