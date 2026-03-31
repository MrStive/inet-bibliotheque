package inet.bibliotheque.adapter.inbound.rest;

import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import inet.bibliotheque.adapter.exception.BookNotFoundException;
import inet.bibliotheque.adapter.exception.LoanNotFoundException;
import inet.bibliotheque.application.inbound.usecase.BorrowBookUseCase;
import inet.bibliotheque.application.inbound.usecase.ReturnLoanUseCase;
import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.book.BookMinimumThresholdReachedException;
import inet.bibliotheque.domain.book.CopyId;
import inet.bibliotheque.domain.loans.Loan;
import inet.bibliotheque.domain.loans.LoanAlreadyReturnedException;
import inet.bibliotheque.domain.loans.LoanId;
import inet.bibliotheque.domain.loans.LoanStatus;
import inet.bibliotheque.domain.user.UserIdentifier;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.BorrowBookDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.ErrorResponseDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.LoanDTO;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

@ExtendWith(MockitoExtension.class)
class LoanControllerTest {

    @Mock
    private BorrowBookUseCase borrowBookUseCase;

    @Mock
    private ReturnLoanUseCase returnLoanUseCase;

    @Mock
    private LoanRestMapper loanRestMapper;

    private LoanController loanController;

    @BeforeEach
    void setUp() {
        loanController = new LoanController(borrowBookUseCase, returnLoanUseCase, loanRestMapper);
    }

    @Test
    void borrowBookShouldReturnCreatedLoan() {
        UUID bookId = UUID.randomUUID();
        String userIdentifier = "USER123";
        UUID loanId = UUID.randomUUID();
        UUID copyId = UUID.randomUUID();
        LocalDateTime loanDate = LocalDateTime.parse("2026-03-26T10:15:30");
        BorrowBookDTO request = new BorrowBookDTO().userIdentifier(userIdentifier);
        BorrowBookUseCase.BorrowBookCommand command = new BorrowBookUseCase.BorrowBookCommand(bookId, userIdentifier);
        Loan loan = Loan.reconstitute(
                new LoanId(loanId),
                new BookId(bookId),
                new CopyId(copyId),
                new UserIdentifier(userIdentifier),
                loanDate,
                null,
                LoanStatus.BORROW);
        LoanDTO expected = new LoanDTO()
                .id(loanId)
                .bookId(bookId)
                .copyId(copyId)
                .userIdentifier(userIdentifier)
                .loanDate(loanDate)
                .returnDate(null)
                .status("BORROW");

        given(loanRestMapper.toBorrowBook(bookId, request)).willReturn(command);
        given(borrowBookUseCase.execute(command)).willReturn(loan);
        given(loanRestMapper.fromDomain(loan)).willReturn(expected);

        var response =
                given()
                        .standaloneSetup(loanController)
                        .pathParam("id", bookId)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .body(request)
                .when()
                        .post("/books/{id}/loans")
                .then()
                        .statusCode(HttpStatus.CREATED.value())
                        .extract()
                        .as(LoanDTO.class);

        assertThat(response).isEqualTo(expected);
    }

    @Test
    void borrowBookShouldReturnNotFoundWhenBookDoesNotExist() {
        UUID bookId = UUID.randomUUID();
        String userIdentifier = "USER123";
        BorrowBookDTO request = new BorrowBookDTO().userIdentifier(userIdentifier);

        given(loanRestMapper.toBorrowBook(bookId, request))
                .willReturn(new BorrowBookUseCase.BorrowBookCommand(bookId, userIdentifier));
        given(borrowBookUseCase.execute(any(BorrowBookUseCase.BorrowBookCommand.class)))
                .willThrow(new BookNotFoundException(bookId));

        var response =
                given()
                        .standaloneSetup(loanController, new DefaultDomainToHttpExceptionTranslator())
                        .pathParam("id", bookId)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .body(request)
                .when()
                        .post("/books/{id}/loans")
                .then()
                        .statusCode(HttpStatus.NOT_FOUND.value())
                        .extract()
                        .as(ErrorResponseDTO.class);

        assertThat(response.getCode()).isEqualTo("BOOK_NOT_FOUND");
        assertThat(response.getMessage()).isEqualTo("book not found for id " + bookId);
    }

    @Test
    void borrowBookShouldReturnConflictWhenMinimumThresholdIsReached() {
        UUID bookId = UUID.randomUUID();
        String userIdentifier = "USER123";
        BorrowBookDTO request = new BorrowBookDTO().userIdentifier(userIdentifier);

        given(loanRestMapper.toBorrowBook(bookId, request))
                .willReturn(new BorrowBookUseCase.BorrowBookCommand(bookId, userIdentifier));
        given(borrowBookUseCase.execute(any(BorrowBookUseCase.BorrowBookCommand.class)))
                .willThrow(new BookMinimumThresholdReachedException());

        var response =
                given()
                        .standaloneSetup(loanController, new DefaultDomainToHttpExceptionTranslator())
                        .pathParam("id", bookId)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .body(request)
                .when()
                        .post("/books/{id}/loans")
                .then()
                        .statusCode(HttpStatus.CONFLICT.value())
                        .extract()
                        .as(ErrorResponseDTO.class);

        assertThat(response.getCode()).isEqualTo("BOOK_MINIMUM_THRESHOLD_REACHED");
        assertThat(response.getMessage()).isEqualTo("Minimum copy threshold reached, borrowing is not allowed");
    }

    @Test
    void returnLoanShouldReturnUpdatedLoan() {
        UUID loanId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();
        UUID copyId = UUID.randomUUID();
        String userIdentifier = "USER123";
        LocalDateTime loanDate = LocalDateTime.parse("2026-03-26T10:15:30");
        LocalDateTime returnDate = LocalDateTime.parse("2026-03-28T09:45:00");
        Loan loan = Loan.reconstitute(
                new LoanId(loanId),
                new BookId(bookId),
                new CopyId(copyId),
                new UserIdentifier(userIdentifier),
                loanDate,
                returnDate,
                LoanStatus.RETURNED);
        LoanDTO expected = new LoanDTO()
                .id(loanId)
                .bookId(bookId)
                .copyId(copyId)
                .userIdentifier(userIdentifier)
                .loanDate(loanDate)
                .returnDate(returnDate)
                .status("RETURNED");

        given(returnLoanUseCase.execute(loanId)).willReturn(loan);
        given(loanRestMapper.fromDomain(loan)).willReturn(expected);

        var response =
                given()
                        .standaloneSetup(loanController)
                        .pathParam("loanId", loanId)
                .when()
                        .post("/loans/{loanId}/return")
                .then()
                        .statusCode(HttpStatus.OK.value())
                        .extract()
                        .as(LoanDTO.class);

        assertThat(response).isEqualTo(expected);
    }

    @Test
    void returnLoanShouldReturnNotFoundWhenLoanDoesNotExist() {
        UUID loanId = UUID.randomUUID();

        given(returnLoanUseCase.execute(loanId)).willThrow(new LoanNotFoundException(loanId));

        var response =
                given()
                        .standaloneSetup(loanController, new DefaultDomainToHttpExceptionTranslator())
                        .pathParam("loanId", loanId)
                .when()
                        .post("/loans/{loanId}/return")
                .then()
                        .statusCode(HttpStatus.NOT_FOUND.value())
                        .extract()
                        .as(ErrorResponseDTO.class);

        assertThat(response.getCode()).isEqualTo("LOAN_NOT_FOUND");
        assertThat(response.getMessage()).isEqualTo("loan not found for id " + loanId);
    }

    @Test
    void returnLoanShouldReturnConflictWhenLoanIsAlreadyReturned() {
        UUID loanId = UUID.randomUUID();

        given(returnLoanUseCase.execute(loanId)).willThrow(new LoanAlreadyReturnedException(loanId));

        var response =
                given()
                        .standaloneSetup(loanController, new DefaultDomainToHttpExceptionTranslator())
                        .pathParam("loanId", loanId)
                .when()
                        .post("/loans/{loanId}/return")
                .then()
                        .statusCode(HttpStatus.CONFLICT.value())
                        .extract()
                        .as(ErrorResponseDTO.class);

        assertThat(response.getCode()).isEqualTo("LOAN_ALREADY_RETURNED");
        assertThat(response.getMessage()).isEqualTo("loan already returned for id " + loanId);
    }
}
