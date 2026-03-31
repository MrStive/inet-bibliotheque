package inet.bibliotheque.domain.loans;

import inet.bibliotheque.domain.exception.ConflictDomainException;
import java.util.UUID;

public class LoanAlreadyReturnedException extends ConflictDomainException {

    public LoanAlreadyReturnedException(UUID loanId) {
        super("LOAN_ALREADY_RETURNED", "loan already returned for id " + loanId);
    }
}
