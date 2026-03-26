package inet.bibliotheque.adapter.outbound.persistence.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "t_demo")
public class DemoJpa extends BibliothequeEntityBase<UUID> {

    public DemoJpa() {}

    @Id
    @Column(name = "c_id", nullable = false)
    private UUID id;

    @Column(name = "c_name", nullable = false, length = 120)
    private String name;

    @Column(name = "c_description", nullable = false, length = 500)
    private String description;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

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
