package inet.bibliotheque.adapter.inbound.rest;

import static org.springframework.http.HttpStatus.CREATED;

import inet.bibliotheque.application.inbound.usecase.BorrowBookUseCase;
import inet.bibliotheque.application.inbound.usecase.ReturnLoanUseCase;
import inet.generated.bibliotheque.adapter.inbound.rest.api.LoanApi;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.BorrowBookDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.LoanDTO;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoanController implements LoanApi {

    private final BorrowBookUseCase borrowBookUseCase;
    private final ReturnLoanUseCase returnLoanUseCase;
    private final LoanRestMapper loanRestMapper;

    public LoanController(
            BorrowBookUseCase borrowBookUseCase,
            ReturnLoanUseCase returnLoanUseCase,
            LoanRestMapper loanRestMapper) {
        this.borrowBookUseCase = borrowBookUseCase;
        this.returnLoanUseCase = returnLoanUseCase;
        this.loanRestMapper = loanRestMapper;
    }

    @Override
    public ResponseEntity<LoanDTO> borrowBook(UUID id, BorrowBookDTO borrowBookDTO) {
        LoanDTO response =
                loanRestMapper.fromDomain(borrowBookUseCase.execute(loanRestMapper.toBorrowBook(id, borrowBookDTO)));
        return ResponseEntity.status(CREATED).body(response);
    }

    @Override
    public ResponseEntity<LoanDTO> returnLoan(UUID loanId) {
        LoanDTO response = loanRestMapper.fromDomain(returnLoanUseCase.execute(loanId));
        return ResponseEntity.ok(response);
    }
}
