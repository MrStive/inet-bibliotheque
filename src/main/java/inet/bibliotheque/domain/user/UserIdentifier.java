package inet.bibliotheque.domain.user;

import java.util.Objects;

public record UserIdentifier(String value) {

    public UserIdentifier {
        Objects.requireNonNull(value, "value must not be null");
        value = value.trim();
        if (value.isBlank()) {
            throw new IllegalArgumentException("value must not be blank");
        }
    }
}
