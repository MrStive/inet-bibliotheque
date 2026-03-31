package inet.bibliotheque.adapter.exception;

import inet.bibliotheque.common.exception.ResourceNotFoundException;
import java.util.UUID;

public class LoanNotFoundException extends ResourceNotFoundException {

    public LoanNotFoundException(UUID loanId) {
        super("LOAN_NOT_FOUND", "Loan", loanId);
    }
}
