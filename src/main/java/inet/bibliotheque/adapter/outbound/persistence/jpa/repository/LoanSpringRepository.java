package inet.bibliotheque.adapter.outbound.persistence.jpa.repository;

import inet.bibliotheque.adapter.outbound.persistence.jpa.entity.LoanJpa;
import inet.bibliotheque.domain.loans.LoanStatus;
import inet.bibliotheque.domain.loans.view.LoanView.LoanView_1;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface LoanSpringRepository extends JpaRepository<LoanJpa, UUID> {

    boolean existsByBookIdAndStatus(UUID bookId, LoanStatus status);

    @Query("""
            select new inet.bibliotheque.domain.loans.view.LoanView$LoanView_1(
                   l.id,
                   b.id,
                   b.title,
                   l.userIdentifier,
                   l.loanDate,
                   l.status
            )
            from LoanJpa l
            join BookJpa b on b.id = l.bookId
            where l.bookId = :bookId
            order by l.loanDate desc
            """)
    List<LoanView_1> findBookLoanHistoryAsView_1(@Param("bookId") UUID bookId);
}
