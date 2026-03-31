package inet.bibliotheque.adapter.outbound.persistence.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "t_demo")
public class DemoJpa implements Serializable {
    @Id
    @Column(name = "c_id", nullable = false)
    private UUID id;

    @Column(name = "c_name", nullable = false, length = 120)
    private String name;

    @Column(name = "c_description", nullable = false, length = 500)
    private String description;

    @Column(name = "c_created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "c_updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof DemoJpa demoJpa)) {
            return false;
        }
        return Objects.equals(id, demoJpa.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
