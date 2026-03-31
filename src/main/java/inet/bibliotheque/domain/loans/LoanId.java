package inet.bibliotheque.domain.loans;

import java.util.Objects;
import java.util.UUID;

public record LoanId(UUID value) {

    public LoanId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public LoanId() {
        this(UUID.randomUUID());
    }
}
