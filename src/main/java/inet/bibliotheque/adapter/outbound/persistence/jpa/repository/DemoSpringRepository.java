package inet.bibliotheque.adapter.outbound.persistence.jpa.repository;

import inet.bibliotheque.adapter.outbound.persistence.jpa.entity.DemoJpa;
import inet.bibliotheque.domain.demo.view.DemoView.DemoView_1;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DemoSpringRepository extends JpaRepository<DemoJpa, UUID> {

    @Query("""
            select new inet.bibliotheque.domain.demo.view.DemoView$DemoView_1(
                   d.id,
                   d.name,
                   d.description,
                   d.createdAt,
                   d.updatedAt
            )
            from DemoJpa d
            order by d.updatedAt desc
            """)
    List<DemoView_1> findAllAsView_1();

    @Query("""
            select new inet.bibliotheque.domain.demo.view.DemoView$DemoView_1(
                   d.id,
                   d.name,
                   d.description,
                   d.createdAt,
                   d.updatedAt
            )
            from DemoJpa d
            where d.id = :demoId
            """)
    Optional<DemoView_1> findByIdAsView_1(@Param("demoId") UUID demoId);
}
