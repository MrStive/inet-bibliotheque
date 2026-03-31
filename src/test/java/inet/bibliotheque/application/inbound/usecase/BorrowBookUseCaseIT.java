package inet.bibliotheque.application.inbound.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import inet.bibliotheque.domain.book.Book;
import inet.bibliotheque.domain.book.BookRepository;
import inet.bibliotheque.domain.book.CopyStatus;
import inet.bibliotheque.domain.loans.Loan;
import inet.bibliotheque.domain.loans.LoanRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

@SpringBootTest(properties = "bibliotheque.demo.seed-enabled=false")
class BorrowBookUseCaseIT {

    @Autowired
    private CreateBookUseCase createBookUseCase;

    @Autowired
    private BorrowBookUseCase borrowBookUseCase;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Test
    void executeShouldPersistBorrowedCopy() {
        Book createdBook = createBookUseCase.execute(new CreateBookUseCase.CreateBookCommand(
                "Clean Architecture",
                "Robert C. Martin",
                LocalDate.parse("2017-09-20"),
                "Architecture logicielle.",
                3,
                1));

        Loan loan = borrowBookUseCase.execute(
                new BorrowBookUseCase.BorrowBookCommand(createdBook.getId().value(), "user-001"));

        Book updatedBook = bookRepository.findById(createdBook.getId());
        Loan savedLoan = loanRepository.findById(loan.getId());

        assertThat(savedLoan.getBookId()).isEqualTo(loan.getBookId());
        assertThat(savedLoan.getCopyId()).isEqualTo(loan.getCopyId());
        assertThat(savedLoan.getUserIdentifier()).isEqualTo(loan.getUserIdentifier());
        assertThat(updatedBook.getCopies())
                .filteredOn(copy -> copy.getId().equals(loan.getCopyId()))
                .singleElement()
                .extracting(copy -> copy.getStatus())
                .isEqualTo(CopyStatus.BORROW);
    }
}
