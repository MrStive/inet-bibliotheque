package inet.bibliotheque.adapter.outbound.persistence.jpa.repository.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import inet.bibliotheque.adapter.outbound.persistence.jpa.entity.DemoJpa;
import inet.bibliotheque.domain.demo.Demo;
import inet.bibliotheque.domain.demo.DemoDescription;
import inet.bibliotheque.domain.demo.DemoId;
import inet.bibliotheque.domain.demo.DemoName;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DemoJpaMapperTest {

    private final DemoJpaMapper demoJpaMapper = new DemoJpaMapperImpl();

    @Test
    void fromDomainShouldMapDemoToDemoJpa() {
        LocalDateTime createdAt = LocalDateTime.parse("2026-03-26T10:00:00");
        LocalDateTime updatedAt = LocalDateTime.parse("2026-03-26T10:05:00");
        Demo demo = Demo.of(
                new DemoId(UUID.randomUUID()),
                new DemoName("Mapper demo"),
                new DemoDescription("Mapping vers JPA."),
                createdAt,
                updatedAt);

        DemoJpa demoJpa = demoJpaMapper.fromDomain(demo);

        assertThat(demoJpa.getId()).isEqualTo(demo.getId().value());
        assertThat(demoJpa.getName()).isEqualTo(demo.getName().value());
        assertThat(demoJpa.getDescription()).isEqualTo(demo.getDescription().value());
        assertThat(demoJpa.getCreatedAt()).isEqualTo(createdAt);
        assertThat(demoJpa.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void toDomainShouldMapDemoJpaToDemo() {
        LocalDateTime createdAt = LocalDateTime.parse("2026-03-26T10:00:00");
        LocalDateTime updatedAt = LocalDateTime.parse("2026-03-26T10:05:00");
        DemoJpa demoJpa = new DemoJpa();
        demoJpa.setId(UUID.randomUUID());
        demoJpa.setName("Mapper demo");
        demoJpa.setDescription("Mapping vers le domaine.");
        demoJpa.setCreatedAt(createdAt);
        demoJpa.setUpdatedAt(updatedAt);

        Demo demo = demoJpaMapper.toDomain(demoJpa);

        assertThat(demo.getId()).isEqualTo(new DemoId(demoJpa.getId()));
        assertThat(demo.getName()).isEqualTo(new DemoName(demoJpa.getName()));
        assertThat(demo.getDescription()).isEqualTo(new DemoDescription(demoJpa.getDescription()));
        assertThat(demo.getCreatedAt()).isEqualTo(createdAt);
        assertThat(demo.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void fromDomainShouldUpdateExistingDemoJpa() {
        LocalDateTime createdAt = LocalDateTime.parse("2026-03-26T10:00:00");
        LocalDateTime updatedAt = LocalDateTime.parse("2026-03-26T10:05:00");
        Demo demo = Demo.of(
                new DemoId(UUID.randomUUID()),
                new DemoName("Mapper demo updated"),
                new DemoDescription("Mapping update."),
                createdAt,
                updatedAt);
        DemoJpa demoJpa = new DemoJpa();
        demoJpa.setId(demo.getId().value());

        demoJpaMapper.fromDomain(demoJpa, demo);

        assertThat(demoJpa.getId()).isEqualTo(demo.getId().value());
        assertThat(demoJpa.getName()).isEqualTo("Mapper demo updated");
        assertThat(demoJpa.getDescription()).isEqualTo("Mapping update.");
        assertThat(demoJpa.getCreatedAt()).isEqualTo(createdAt);
        assertThat(demoJpa.getUpdatedAt()).isEqualTo(updatedAt);
    }
}
