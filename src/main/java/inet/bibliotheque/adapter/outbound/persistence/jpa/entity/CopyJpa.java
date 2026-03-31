package inet.bibliotheque.adapter.outbound.persistence.jpa.entity;

import inet.bibliotheque.domain.book.CopyStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "t_copy")
@Getter
@Setter
public class CopyJpa implements Serializable {
    @Id
    @Column(name = "c_id", nullable = false)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "c_status", nullable = false, length = 20)
    private CopyStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "c_book_id", nullable = false)
    private BookJpa book;

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CopyJpa copyJpa)) {
            return false;
        }
        return Objects.equals(id, copyJpa.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
