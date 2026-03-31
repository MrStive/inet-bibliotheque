package inet.bibliotheque.adapter.outbound.persistence.jpa.repository;

import inet.bibliotheque.adapter.outbound.persistence.jpa.entity.BookJpa;
import inet.bibliotheque.domain.book.view.BookView.BookView_1;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface BookSpringRepository extends JpaRepository<BookJpa, UUID> {

    @Query("""
            select new inet.bibliotheque.domain.book.view.BookView$BookView_1(
                   b.id,
                   b.title,
                   b.author,
                   b.publicationDate,
                   b.summary,
                   count(c.id),
                   b.minThreshold
            )
            from BookJpa b
            left join b.copies c
            group by b.id, b.title, b.author, b.publicationDate, b.summary, b.minThreshold
            order by b.title asc
            """)
    List<BookView_1> findAllAsView_1();

    @Query("""
            select new inet.bibliotheque.domain.book.view.BookView$BookView_1(
                   b.id,
                   b.title,
                   b.author,
                   b.publicationDate,
                   b.summary,
                   count(c.id),
                   b.minThreshold
            )
            from BookJpa b
            left join b.copies c
            where b.id = :bookId
            group by b.id, b.title, b.author, b.publicationDate, b.summary, b.minThreshold
            """)
    Optional<BookView_1> findByIdAsView_1(@Param("bookId") UUID bookId);

    @Query("""
            select distinct b
            from BookJpa b
            left join fetch b.copies
            where b.id = :bookId
            """)
    Optional<BookJpa> findByIdWithCopies(@Param("bookId") UUID bookId);

    @Modifying
    @Transactional
    @Query("DELETE FROM CopyJpa c WHERE c.book.id = :bookId AND c.id NOT IN :copyIds")
    void deleteOrphanCopies(@Param("bookId") UUID bookId, @Param("copyIds") List<UUID> copyIds);
}
