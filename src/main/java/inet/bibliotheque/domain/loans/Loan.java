package inet.bibliotheque.domain.loans;

import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.book.CopyId;
import inet.bibliotheque.domain.user.UserIdentifier;
import java.time.LocalDateTime;
import java.util.Objects;

public final class Loan {

    private final LoanId id;
    private final BookId bookId;
    private final CopyId copyId;
    private final UserIdentifier userIdentifier;
    private final LocalDateTime loanDate;
    private LocalDateTime returnDate;
    private LoanStatus status;

    private Loan(
            LoanId id,
            BookId bookId,
            CopyId copyId,
            UserIdentifier userIdentifier,
            LocalDateTime loanDate,
            LocalDateTime returnDate,
            LoanStatus status) {
        this.id = id;
        this.bookId = bookId;
        this.copyId = copyId;
        this.userIdentifier = userIdentifier;
        this.loanDate = loanDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    public static Loan borrow(BookId bookId, CopyId copyId, UserIdentifier userIdentifier) {
        return new Loan(
                new LoanId(),
                Objects.requireNonNull(bookId, "bookId must not be null"),
                Objects.requireNonNull(copyId, "copyId must not be null"),
                Objects.requireNonNull(userIdentifier, "userIdentifier must not be null"),
                LocalDateTime.now(),
                null,
                LoanStatus.BORROW);
    }

    public static Loan reconstitute(
            LoanId id,
            BookId bookId,
            CopyId copyId,
            UserIdentifier userIdentifier,
            LocalDateTime loanDate,
            LocalDateTime returnDate,
            LoanStatus status) {
        return new Loan(id, bookId, copyId, userIdentifier, loanDate, returnDate, status);
    }

    public void returnLoan() {
        if (returnDate != null) {
            throw new LoanAlreadyReturnedException(id.value());
        }
        returnDate = LocalDateTime.now();
        status = LoanStatus.RETURNED;
    }

    public LoanId getId() {
        return id;
    }

    public BookId getBookId() {
        return bookId;
    }

    public CopyId getCopyId() {
        return copyId;
    }

    public UserIdentifier getUserIdentifier() {
        return userIdentifier;
    }

    public LocalDateTime getLoanDate() {
        return loanDate;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public LoanStatus getStatus() {
        return status;
    }
}
