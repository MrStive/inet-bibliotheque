package inet.bibliotheque.adapter.inbound.rest;

import static org.springframework.http.HttpStatus.CREATED;

import inet.bibliotheque.application.inbound.usecase.CreateBookUseCase;
import inet.bibliotheque.application.inbound.usecase.DeleteBookByIdUseCase;
import inet.bibliotheque.application.inbound.usecase.GetBookByIdUseCase;
import inet.bibliotheque.application.inbound.usecase.GetAllBookUseCase;
import inet.bibliotheque.application.inbound.usecase.GetBookLoanHistoryUseCase;
import inet.bibliotheque.application.inbound.usecase.UpdateBookUseCase;
import inet.generated.bibliotheque.adapter.inbound.rest.api.BookApi;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.BookDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.BookLoanHistoryDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.CreateBookDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.UpdateBookDTO;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BookController implements BookApi {

    private final CreateBookUseCase createBookUseCase;
    private final DeleteBookByIdUseCase deleteBookByIdUseCase;
    private final GetAllBookUseCase getAllBookUseCase;
    private final GetBookByIdUseCase getBookByIdUseCase;
    private final GetBookLoanHistoryUseCase getBookLoanHistoryUseCase;
    private final UpdateBookUseCase updateBookUseCase;
    private final BookRestMapper bookRestMapper;
    private final LoanRestMapper loanRestMapper;

    public BookController(
            CreateBookUseCase createBookUseCase,
            DeleteBookByIdUseCase deleteBookByIdUseCase,
            GetAllBookUseCase getAllBookUseCase,
            GetBookByIdUseCase getBookByIdUseCase,
            GetBookLoanHistoryUseCase getBookLoanHistoryUseCase,
            UpdateBookUseCase updateBookUseCase,
            BookRestMapper bookRestMapper,
            LoanRestMapper loanRestMapper) {
        this.createBookUseCase = createBookUseCase;
        this.deleteBookByIdUseCase = deleteBookByIdUseCase;
        this.getAllBookUseCase = getAllBookUseCase;
        this.getBookByIdUseCase = getBookByIdUseCase;
        this.getBookLoanHistoryUseCase = getBookLoanHistoryUseCase;
        this.updateBookUseCase = updateBookUseCase;
        this.bookRestMapper = bookRestMapper;
        this.loanRestMapper = loanRestMapper;
    }

    @Override
    public ResponseEntity<BookDTO> createBook(CreateBookDTO createBookDTO) {
        BookDTO response =
                bookRestMapper.fromDomain(
                        createBookUseCase.execute(bookRestMapper.toCreateBook(createBookDTO)));
        return ResponseEntity.status(CREATED).body(response);
    }

    @Override
    public ResponseEntity<List<BookDTO>> fetchAllBooks() {
        List<BookDTO> response =
                getAllBookUseCase.execute().stream().map(bookRestMapper::fromDomain).toList();
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<List<BookLoanHistoryDTO>> fetchBookLoanHistory(UUID bookId) {
        List<BookLoanHistoryDTO> response = getBookLoanHistoryUseCase.execute(
                        new GetBookLoanHistoryUseCase.BookLoanHistoryQuery(bookId))
                .stream()
                .map(loanRestMapper::fromDomain)
                .toList();
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<BookDTO> fetchBookById(UUID id) {
        BookDTO response =
                bookRestMapper.fromDomain(getBookByIdUseCase.execute(new GetBookByIdUseCase.BookQuery(id)));
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<BookDTO> updateBook(UUID id, UpdateBookDTO updateBookDTO) {
        BookDTO response =
                bookRestMapper.fromDomain(updateBookUseCase.execute(bookRestMapper.toUpdateBook(id, updateBookDTO)));
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<Void> deleteBook(UUID id) {
        deleteBookByIdUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
