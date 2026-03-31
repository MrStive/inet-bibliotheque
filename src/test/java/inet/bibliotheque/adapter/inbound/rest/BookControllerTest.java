package inet.bibliotheque.adapter.inbound.rest;

import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;

import inet.bibliotheque.adapter.exception.BookNotFoundException;
import inet.bibliotheque.application.inbound.usecase.CreateBookUseCase;
import inet.bibliotheque.application.inbound.usecase.DeleteBookByIdUseCase;
import inet.bibliotheque.application.inbound.usecase.GetAllBookUseCase;
import inet.bibliotheque.application.inbound.usecase.GetBookByIdUseCase;
import inet.bibliotheque.application.inbound.usecase.GetBookLoanHistoryUseCase;
import inet.bibliotheque.application.inbound.usecase.UpdateBookUseCase;
import inet.bibliotheque.domain.book.Book;
import inet.bibliotheque.domain.book.BookHasActiveLoansException;
import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.book.view.BookView.BookView_1;
import inet.bibliotheque.domain.loans.LoanStatus;
import inet.bibliotheque.domain.loans.view.LoanView.LoanView_1;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.BookDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.BookLoanHistoryDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.CreateBookDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.ErrorResponseDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.UpdateBookDTO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

@ExtendWith(MockitoExtension.class)
class BookControllerTest {

    @Mock
    private CreateBookUseCase createBookUseCase;

    @Mock
    private DeleteBookByIdUseCase deleteBookByIdUseCase;

    @Mock
    private GetAllBookUseCase getAllBookUseCase;

    @Mock
    private GetBookByIdUseCase getBookByIdUseCase;

    @Mock
    private GetBookLoanHistoryUseCase getBookLoanHistoryUseCase;

    @Mock
    private UpdateBookUseCase updateBookUseCase;

    @Mock
    private BookRestMapper bookRestMapper;

    @Mock
    private LoanRestMapper loanRestMapper;

    private BookController bookController;

    @BeforeEach
    void setUp() {
        bookController =
                new BookController(
                        createBookUseCase,
                        deleteBookByIdUseCase,
                        getAllBookUseCase,
                        getBookByIdUseCase,
                        getBookLoanHistoryUseCase,
                        updateBookUseCase,
                        bookRestMapper,
                        loanRestMapper);
    }

    @Test
    void createBookShouldReturnCreatedBook() {
        LocalDate publicationDate = LocalDate.parse("2021-03-12");
        UUID bookId = UUID.randomUUID();
        CreateBookDTO request = new CreateBookDTO()
                .title("Implementing Domain-Driven Design")
                .author("Vaughn Vernon")
                .publicationDate(publicationDate)
                .summary("DDD implementation reference.")
                .totalCopies(4)
                .minThreshold(1);
        CreateBookUseCase.CreateBookCommand command = new CreateBookUseCase.CreateBookCommand(
                "Implementing Domain-Driven Design",
                "Vaughn Vernon",
                publicationDate,
                "DDD implementation reference.",
                4,
                1);
        Book createdBook = Book.of(
                new BookId(bookId),
                "Implementing Domain-Driven Design",
                "Vaughn Vernon",
                publicationDate,
                "DDD implementation reference.",
                4,
                1);
        BookDTO expected = new BookDTO()
                .id(bookId)
                .title("Implementing Domain-Driven Design")
                .author("Vaughn Vernon")
                .publicationDate(publicationDate)
                .summary("DDD implementation reference.")
                .totalCopies(4)
                .minThreshold(1);

        given(bookRestMapper.toCreateBook(request)).willReturn(command);
        given(createBookUseCase.execute(command)).willReturn(createdBook);
        given(bookRestMapper.fromDomain(createdBook)).willReturn(expected);

        var response =
                given()
                        .standaloneSetup(bookController)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .body(request)
                .when()
                        .post("/books")
                .then()
                        .statusCode(HttpStatus.CREATED.value())
                        .extract()
                        .as(BookDTO.class);

        assertThat(response).isEqualTo(expected);
    }

    @Test
    void fetchAllBooksShouldReturnAllMappedBooks() {
        UUID firstId = UUID.randomUUID();
        UUID secondId = UUID.randomUUID();
        LocalDate firstPublicationDate = LocalDate.parse("2020-01-10");
        LocalDate secondPublicationDate = LocalDate.parse("2021-05-18");
        BookView_1 firstView =
                new BookView_1(
                        firstId,
                        "Domain-Driven Design",
                        "Eric Evans",
                        firstPublicationDate,
                        "Domain design reference.",
                        4L,
                        1);
        BookView_1 secondView =
                new BookView_1(
                        secondId,
                        "Effective Java",
                        "Joshua Bloch",
                        secondPublicationDate,
                        "Java best practices.",
                        2L,
                        1);
        BookDTO firstDto = new BookDTO()
                .id(firstId)
                .title("Domain-Driven Design")
                .author("Eric Evans")
                .publicationDate(firstPublicationDate)
                .summary("Domain design reference.")
                .totalCopies(4)
                .minThreshold(1);
        BookDTO secondDto = new BookDTO()
                .id(secondId)
                .title("Effective Java")
                .author("Joshua Bloch")
                .publicationDate(secondPublicationDate)
                .summary("Java best practices.")
                .totalCopies(2)
                .minThreshold(1);

        given(getAllBookUseCase.execute()).willReturn(List.of(firstView, secondView));
        given(bookRestMapper.fromDomain(firstView)).willReturn(firstDto);
        given(bookRestMapper.fromDomain(secondView)).willReturn(secondDto);

        var response =
                given()
                        .standaloneSetup(bookController)
                .when()
                        .get("/books")
                .then()
                        .statusCode(HttpStatus.OK.value())
                        .extract()
                        .body()
                        .jsonPath()
                        .getList("$", BookDTO.class);

        assertThat(response).containsExactly(firstDto, secondDto);
    }

    @Test
    void fetchBookByIdShouldReturnMappedBook() {
        UUID bookId = UUID.randomUUID();
        LocalDate publicationDate = LocalDate.parse("2018-09-01");
        BookView_1 view = new BookView_1(
                bookId,
                "Refactoring",
                "Martin Fowler",
                publicationDate,
                "Catalog of refactoring techniques.",
                3L,
                1);
        BookDTO expected = new BookDTO()
                .id(bookId)
                .title("Refactoring")
                .author("Martin Fowler")
                .publicationDate(publicationDate)
                .summary("Catalog of refactoring techniques.")
                .totalCopies(3)
                .minThreshold(1);

        given(getBookByIdUseCase.execute(any(GetBookByIdUseCase.BookQuery.class))).willReturn(view);
        given(bookRestMapper.fromDomain(view)).willReturn(expected);

        var response =
                given()
                        .standaloneSetup(bookController)
                        .pathParam("id", bookId)
                .when()
                        .get("/books/{id}")
                .then()
                        .statusCode(HttpStatus.OK.value())
                        .extract()
                        .as(BookDTO.class);

        assertThat(response).isEqualTo(expected);
    }

    @Test
    void fetchBookByIdShouldReturnNotFoundWhenBookDoesNotExist() {
        UUID bookId = UUID.randomUUID();

        given(getBookByIdUseCase.execute(any(GetBookByIdUseCase.BookQuery.class)))
                .willThrow(new BookNotFoundException(bookId));

        var response =
                given()
                        .standaloneSetup(bookController, new DefaultDomainToHttpExceptionTranslator())
                        .pathParam("id", bookId)
                .when()
                        .get("/books/{id}")
                .then()
                        .statusCode(HttpStatus.NOT_FOUND.value())
                        .extract()
                        .as(ErrorResponseDTO.class);

        assertThat(response.getCode()).isEqualTo("BOOK_NOT_FOUND");
        assertThat(response.getMessage()).isEqualTo("book not found for id " + bookId);
    }

    @Test
    void fetchBookLoanHistoryShouldReturnMappedHistory() {
        UUID bookId = UUID.randomUUID();
        UUID firstLoanId = UUID.randomUUID();
        UUID secondLoanId = UUID.randomUUID();
        String firstUserIdentifier = "USER123";
        String secondUserIdentifier = "USER456";
        LocalDateTime firstLoanDate = LocalDateTime.parse("2026-03-28T09:00:00");
        LocalDateTime secondLoanDate = LocalDateTime.parse("2026-03-26T10:15:30");
        LoanView_1 firstView =
                new LoanView_1(
                        firstLoanId, bookId, "The Little Prince", firstUserIdentifier, firstLoanDate, LoanStatus.BORROW);
        LoanView_1 secondView = new LoanView_1(
                secondLoanId,
                bookId,
                "The Little Prince",
                secondUserIdentifier,
                secondLoanDate,
                LoanStatus.RETURNED);
        BookLoanHistoryDTO firstDto = new BookLoanHistoryDTO()
                .id(firstLoanId)
                .bookId(bookId)
                .bookTitle("The Little Prince")
                .status("BORROW")
                .actionDate(firstLoanDate)
                .userIdentifier(firstUserIdentifier);
        BookLoanHistoryDTO secondDto = new BookLoanHistoryDTO()
                .id(secondLoanId)
                .bookId(bookId)
                .bookTitle("The Little Prince")
                .status("RETURNED")
                .actionDate(secondLoanDate)
                .userIdentifier(secondUserIdentifier);

        given(getBookLoanHistoryUseCase.execute(any(GetBookLoanHistoryUseCase.BookLoanHistoryQuery.class)))
                .willReturn(List.of(firstView, secondView));
        given(loanRestMapper.fromDomain(firstView)).willReturn(firstDto);
        given(loanRestMapper.fromDomain(secondView)).willReturn(secondDto);

        var response =
                given()
                        .standaloneSetup(bookController)
                        .pathParam("bookId", bookId)
                .when()
                        .get("/books/{bookId}/loans")
                .then()
                        .statusCode(HttpStatus.OK.value())
                        .extract()
                        .body()
                        .jsonPath()
                        .getList("$", BookLoanHistoryDTO.class);

        assertThat(response).containsExactly(firstDto, secondDto);
    }

    @Test
    void fetchBookLoanHistoryShouldReturnNotFoundWhenBookDoesNotExist() {
        UUID bookId = UUID.randomUUID();

        given(getBookLoanHistoryUseCase.execute(any(GetBookLoanHistoryUseCase.BookLoanHistoryQuery.class)))
                .willThrow(new BookNotFoundException(bookId));

        var response =
                given()
                        .standaloneSetup(bookController, new DefaultDomainToHttpExceptionTranslator())
                        .pathParam("bookId", bookId)
                .when()
                        .get("/books/{bookId}/loans")
                .then()
                        .statusCode(HttpStatus.NOT_FOUND.value())
                        .extract()
                        .as(ErrorResponseDTO.class);

        assertThat(response.getCode()).isEqualTo("BOOK_NOT_FOUND");
        assertThat(response.getMessage()).isEqualTo("book not found for id " + bookId);
    }

    @Test
    void updateBookShouldReturnUpdatedBook() {
        UUID bookId = UUID.randomUUID();
        LocalDate publicationDate = LocalDate.parse("2022-02-17");
        UpdateBookDTO request = new UpdateBookDTO()
                .title("Release It!")
                .author("Michael T. Nygard")
                .publicationDate(publicationDate)
                .summary("Stability patterns for production systems.")
                .totalCopies(6)
                .minThreshold(2);
        UpdateBookUseCase.UpdateBookCommand command = new UpdateBookUseCase.UpdateBookCommand(
                bookId,
                "Release It!",
                "Michael T. Nygard",
                publicationDate,
                "Stability patterns for production systems.",
                6,
                2);
        Book updatedBook = Book.of(
                new BookId(bookId),
                "Release It!",
                "Michael T. Nygard",
                publicationDate,
                "Stability patterns for production systems.",
                6,
                2);
        BookDTO expected = new BookDTO()
                .id(bookId)
                .title("Release It!")
                .author("Michael T. Nygard")
                .publicationDate(publicationDate)
                .summary("Stability patterns for production systems.")
                .totalCopies(6)
                .minThreshold(2);

        given(bookRestMapper.toUpdateBook(bookId, request)).willReturn(command);
        given(updateBookUseCase.execute(command)).willReturn(updatedBook);
        given(bookRestMapper.fromDomain(updatedBook)).willReturn(expected);

        var response =
                given()
                        .standaloneSetup(bookController)
                        .pathParam("id", bookId)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .body(request)
                .when()
                        .put("/books/{id}")
                .then()
                        .statusCode(HttpStatus.OK.value())
                        .extract()
                        .as(BookDTO.class);

        assertThat(response).isEqualTo(expected);
    }

    @Test
    void updateBookShouldReturnNotFoundWhenBookDoesNotExist() {
        UUID bookId = UUID.randomUUID();
        LocalDate publicationDate = LocalDate.parse("2020-01-01");
        UpdateBookDTO request = new UpdateBookDTO()
                .title("Missing Book")
                .author("Unknown")
                .publicationDate(publicationDate)
                .summary("Missing.")
                .totalCopies(1)
                .minThreshold(0);
        UpdateBookUseCase.UpdateBookCommand command = new UpdateBookUseCase.UpdateBookCommand(
                bookId, "Missing Book", "Unknown", publicationDate, "Missing.", 1, 0);

        given(bookRestMapper.toUpdateBook(bookId, request)).willReturn(command);
        given(updateBookUseCase.execute(any(UpdateBookUseCase.UpdateBookCommand.class)))
                .willThrow(new BookNotFoundException(bookId));

        var response =
                given()
                        .standaloneSetup(bookController, new DefaultDomainToHttpExceptionTranslator())
                        .pathParam("id", bookId)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .body(request)
                .when()
                        .put("/books/{id}")
                .then()
                        .statusCode(HttpStatus.NOT_FOUND.value())
                        .extract()
                        .as(ErrorResponseDTO.class);

        assertThat(response.getCode()).isEqualTo("BOOK_NOT_FOUND");
        assertThat(response.getMessage()).isEqualTo("book not found for id " + bookId);
    }

    @Test
    void deleteBookShouldReturnNoContent() {
        UUID bookId = UUID.randomUUID();

        given()
                .standaloneSetup(bookController)
                .pathParam("id", bookId)
        .when()
                .delete("/books/{id}")
        .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        verify(deleteBookByIdUseCase).execute(bookId);
    }

    @Test
    void deleteBookShouldReturnConflictWhenBookHasActiveLoans() {
        UUID bookId = UUID.randomUUID();

        willThrow(new BookHasActiveLoansException(bookId))
                .given(deleteBookByIdUseCase)
                .execute(bookId);

        var response =
                given()
                        .standaloneSetup(bookController, new DefaultDomainToHttpExceptionTranslator())
                        .pathParam("id", bookId)
                .when()
                        .delete("/books/{id}")
                .then()
                        .statusCode(HttpStatus.CONFLICT.value())
                        .extract()
                        .as(ErrorResponseDTO.class);

        assertThat(response.getCode()).isEqualTo("BOOK_HAS_ACTIVE_LOANS");
        assertThat(response.getMessage()).isEqualTo("book cannot be deleted because it has active loans for id " + bookId);
    }

    @Test
    void deleteBookShouldReturnNotFoundWhenBookDoesNotExist() {
        UUID bookId = UUID.randomUUID();

        willThrow(new BookNotFoundException(bookId))
                .given(deleteBookByIdUseCase)
                .execute(bookId);

        var response =
                given()
                        .standaloneSetup(bookController, new DefaultDomainToHttpExceptionTranslator())
                        .pathParam("id", bookId)
                .when()
                        .delete("/books/{id}")
                .then()
                        .statusCode(HttpStatus.NOT_FOUND.value())
                        .extract()
                        .as(ErrorResponseDTO.class);

        assertThat(response.getCode()).isEqualTo("BOOK_NOT_FOUND");
        assertThat(response.getMessage()).isEqualTo("book not found for id " + bookId);
    }
}
