package inet.bibliotheque.adapter.outbound.persistence.jpa.repository;

import inet.bibliotheque.adapter.exception.LoanNotFoundException;
import inet.bibliotheque.adapter.outbound.persistence.jpa.repository.mapper.LoanJpaMapper;
import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.loans.Loan;
import inet.bibliotheque.domain.loans.LoanId;
import inet.bibliotheque.domain.loans.LoanRepository;
import inet.bibliotheque.domain.loans.LoanStatus;
import inet.bibliotheque.domain.loans.view.LoanView.LoanView_1;
import java.util.List;

public class JpaLoanRepository implements LoanRepository {

    private final LoanSpringRepository loanSpringRepository;
    private final LoanJpaMapper loanJpaMapper;

    public JpaLoanRepository(LoanSpringRepository loanSpringRepository, LoanJpaMapper loanJpaMapper) {
        this.loanSpringRepository = loanSpringRepository;
        this.loanJpaMapper = loanJpaMapper;
    }

    @Override
    public void insert(Loan loan) {
        loanSpringRepository.save(loanJpaMapper.fromDomain(loan));
    }

    @Override
    public void update(Loan loan) {
        var loanJpa = loanSpringRepository
                .findById(loan.getId().value())
                .orElseThrow(() -> new LoanNotFoundException(loan.getId().value()));
        loanJpaMapper.fromDomain(loanJpa, loan);
        loanSpringRepository.save(loanJpa);
    }

    @Override
    public Loan findById(LoanId loanId) {
        return loanSpringRepository
                .findById(loanId.value())
                .map(loanJpaMapper::toDomain)
                .orElseThrow(() -> new LoanNotFoundException(loanId.value()));
    }

    @Override
    public boolean existsActiveLoanForBook(BookId bookId) {
        return loanSpringRepository.existsByBookIdAndStatus(bookId.value(), LoanStatus.BORROW);
    }

    @Override
    public List<LoanView_1> loadBookLoanHistoryView_1(java.util.UUID bookId) {
        return loanSpringRepository.findBookLoanHistoryAsView_1(bookId);
    }
}
