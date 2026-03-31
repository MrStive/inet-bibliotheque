package inet.bibliotheque.adapter.outbound.persistence.jpa.entity;

import inet.bibliotheque.domain.loans.LoanStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "t_loan")
public class LoanJpa implements Serializable {

    @Id
    @Column(name = "c_id", nullable = false)
    private UUID id;

    @Column(name = "c_book_id", nullable = false)
    private UUID bookId;

    @Column(name = "c_copy_id", nullable = false)
    private UUID copyId;

    @Column(name = "c_user_identifier", nullable = false, length = 100)
    private String userIdentifier;

    @Column(name = "c_loan_date", nullable = false)
    private LocalDateTime loanDate;

    @Column(name = "c_return_date")
    private LocalDateTime returnDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "c_status", nullable = false, length = 20)
    private LoanStatus status;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getBookId() {
        return bookId;
    }

    public void setBookId(UUID bookId) {
        this.bookId = bookId;
    }

    public UUID getCopyId() {
        return copyId;
    }

    public void setCopyId(UUID copyId) {
        this.copyId = copyId;
    }

    public String getUserIdentifier() {
        return userIdentifier;
    }

    public void setUserIdentifier(String userIdentifier) {
        this.userIdentifier = userIdentifier;
    }

    public LocalDateTime getLoanDate() {
        return loanDate;
    }

    public void setLoanDate(LocalDateTime loanDate) {
        this.loanDate = loanDate;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public void setStatus(LoanStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof LoanJpa loanJpa)) {
            return false;
        }
        return Objects.equals(id, loanJpa.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
