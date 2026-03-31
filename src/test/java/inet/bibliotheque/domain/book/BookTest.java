package inet.bibliotheque.domain.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import inet.bibliotheque.domain.loans.Loan;
import inet.bibliotheque.domain.loans.LoanStatus;
import inet.bibliotheque.domain.user.UserIdentifier;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class BookTest {

    @Test
    void shouldAllowBorrowWhenAvailableCopiesStayAboveMinimumThreshold() {
        BookId bookId = new BookId(UUID.randomUUID());
        UserIdentifier userIdentifier = new UserIdentifier("USER123");
        Book book = Book.reconstitute(
                bookId,
                "Clean Code",
                "Robert C. Martin",
                LocalDate.parse("2008-08-01"),
                "A handbook of agile software craftsmanship.",
                List.of(
                        Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.BORROW),
                        Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.BORROW),
                        Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.RETURN),
                        Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.RETURN)),
                1);
        CopyId expectedCopyId = book.getCopies().get(2).getId();

        Loan loan = book.borrow(userIdentifier);

        assertThat(loan.getBookId()).isEqualTo(bookId);
        assertThat(loan.getCopyId()).isEqualTo(expectedCopyId);
        assertThat(loan.getUserIdentifier()).isEqualTo(userIdentifier);
        assertThat(loan.getLoanDate()).isNotNull();
        assertThat(loan.getReturnDate()).isNull();
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.BORROW);
        assertThat(book.getCopies().get(2).getStatus()).isEqualTo(CopyStatus.BORROW);
    }

    @Test
    void shouldRejectBorrowWhenMinimumThresholdIsReached() {
        Book book = Book.reconstitute(
                new BookId(UUID.randomUUID()),
                "Refactoring",
                "Martin Fowler",
                LocalDate.parse("2018-11-19"),
                "Improving the design of existing code.",
                List.of(
                        Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.BORROW),
                        Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.BORROW),
                        Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.RETURN)),
                1);

        assertThatThrownBy(() -> book.borrow(new UserIdentifier("USER123")))
                .isInstanceOf(BookMinimumThresholdReachedException.class)
                .hasMessage("Minimum copy threshold reached, borrowing is not allowed");
    }

    @Test
    void shouldUpdateDetailsSuccessfully() {
        BookId bookId = new BookId(UUID.randomUUID());
        Book book = Book.reconstitute(
                bookId,
                "Old Title",
                "Old Author",
                LocalDate.parse("2020-01-01"),
                "Old summary.",
                3,
                1);

        book.updateDetails(
                "New Title",
                "New Author",
                LocalDate.parse("2021-01-01"),
                "New summary.",
                2);

        assertThat(book.getTitle()).isEqualTo("New Title");
        assertThat(book.getAuthor()).isEqualTo("New Author");
        assertThat(book.getPublicationDate()).isEqualTo(LocalDate.parse("2021-01-01"));
        assertThat(book.getSummary()).isEqualTo("New summary.");
        assertThat(book.getMinThreshold()).isEqualTo(2);
        assertThat(book.getTotalCopies()).isEqualTo(3);
    }

    @Test
    void shouldUpdateTotalCopiesSuccessfully() {
        BookId bookId = new BookId(UUID.randomUUID());
        Book book = Book.reconstitute(
                bookId,
                "Title",
                "Author",
                LocalDate.parse("2020-01-01"),
                "Summary.",
                3,
                1);

        book.updateTotalCopies(5);

        assertThat(book.getTotalCopies()).isEqualTo(5);
    }

    @Test
    void shouldRejectTotalCopiesLessThanBorrowedCopies() {
        BookId bookId = new BookId(UUID.randomUUID());
        Book book = Book.reconstitute(
                bookId,
                "Title",
                "Author",
                LocalDate.parse("2020-01-01"),
                "Summary.",
                List.of(
                        Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.BORROW),
                        Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.BORROW),
                        Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.RETURN)),
                1);

        assertThatThrownBy(() -> book.updateTotalCopies(1))
                .isInstanceOf(InvalidCopyCountException.class)
                .hasMessage("totalCopies (1) must be greater than or equal to borrowed copies (2)");
    }

    @Test
    void shouldReturnOrphanCopyIds() {
        BookId bookId = new BookId(UUID.randomUUID());
        CopyId copyId1 = new CopyId(UUID.randomUUID());
        CopyId copyId2 = new CopyId(UUID.randomUUID());
        CopyId copyId3 = new CopyId(UUID.randomUUID());
        
        Book book = Book.reconstitute(
                bookId,
                "Title",
                "Author",
                LocalDate.parse("2020-01-01"),
                "Summary.",
                List.of(
                        Copy.reconstitute(copyId1, CopyStatus.RETURN),
                        Copy.reconstitute(copyId2, CopyStatus.RETURN),
                        Copy.reconstitute(copyId3, CopyStatus.RETURN)),
                1);
        
        List<Copy> currentCopies = List.of(
                Copy.reconstitute(copyId1, CopyStatus.RETURN),
                Copy.reconstitute(copyId2, CopyStatus.RETURN));
        
        List<CopyId> orphanCopyIds = book.getOrphanCopyIds(currentCopies);
        
        assertThat(orphanCopyIds).hasSize(1);
        assertThat(orphanCopyIds.get(0)).isEqualTo(copyId3);
    }
}
