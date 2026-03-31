package inet.bibliotheque.adapter.outbound.persistence.jpa.repository.mapper;

import inet.bibliotheque.adapter.outbound.persistence.jpa.entity.LoanJpa;
import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.book.CopyId;
import inet.bibliotheque.domain.loans.Loan;
import inet.bibliotheque.domain.loans.LoanId;
import inet.bibliotheque.domain.user.UserIdentifier;
import org.mapstruct.BeanMapping;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LoanJpaMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id.value")
    @Mapping(target = "bookId", source = "bookId.value")
    @Mapping(target = "copyId", source = "copyId.value")
    @Mapping(target = "userIdentifier", source = "userIdentifier.value")
    @Mapping(target = "loanDate", source = "loanDate")
    @Mapping(target = "returnDate", source = "returnDate")
    @Mapping(target = "status", source = "status")
    LoanJpa fromDomain(Loan loan);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "loan.id.value")
    @Mapping(target = "bookId", source = "loan.bookId.value")
    @Mapping(target = "copyId", source = "loan.copyId.value")
    @Mapping(target = "userIdentifier", source = "loan.userIdentifier.value")
    @Mapping(target = "loanDate", source = "loan.loanDate")
    @Mapping(target = "returnDate", source = "loan.returnDate")
    @Mapping(target = "status", source = "loan.status")
    void fromDomain(@MappingTarget LoanJpa target, Loan loan);

    default Loan toDomain(LoanJpa value) {
        return Loan.reconstitute(
                new LoanId(value.getId()),
                new BookId(value.getBookId()),
                new CopyId(value.getCopyId()),
                new UserIdentifier(value.getUserIdentifier()),
                value.getLoanDate(),
                value.getReturnDate(),
                value.getStatus());
    }
}
