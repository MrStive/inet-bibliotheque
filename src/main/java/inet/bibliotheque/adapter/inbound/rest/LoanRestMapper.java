package inet.bibliotheque.adapter.inbound.rest;

import inet.bibliotheque.application.inbound.usecase.BorrowBookUseCase.BorrowBookCommand;
import inet.bibliotheque.domain.loans.Loan;
import inet.bibliotheque.domain.loans.view.LoanView;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.BookLoanHistoryDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.BorrowBookDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.LoanDTO;
import java.util.UUID;
import org.mapstruct.BeanMapping;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LoanRestMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "bookId", source = "bookId")
    @Mapping(target = "userIdentifier", source = "request.userIdentifier")
    BorrowBookCommand toBorrowBook(UUID bookId, BorrowBookDTO request);

    default LoanDTO fromDomain(Loan loan) {
        return new LoanDTO()
                .id(loan.getId().value())
                .bookId(loan.getBookId().value())
                .copyId(loan.getCopyId().value())
                .userIdentifier(loan.getUserIdentifier().value())
                .loanDate(loan.getLoanDate())
                .returnDate(loan.getReturnDate())
                .status(loan.getStatus().name());
    }

    default BookLoanHistoryDTO fromDomain(LoanView loanView) {
        return switch (loanView) {
            case LoanView.LoanView_1 loanView1 -> new BookLoanHistoryDTO()
                    .id(loanView1.loanId())
                    .bookId(loanView1.bookId())
                    .bookTitle(loanView1.bookTitle())
                    .status(loanView1.status().name())
                    .actionDate(loanView1.actionDate())
                    .userIdentifier(loanView1.userIdentifier());
        };
    }
}
