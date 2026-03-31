package inet.bibliotheque.adapter.outbound.persistence.jpa.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "t_book")
@Setter
@Getter
public class BookJpa implements Serializable {

    @Id
    @Column(name = "c_id")
    private UUID id;

    @Column(name = "c_title", length = 200)
    private String title;

    @Column(name = "c_author", length = 160)
    private String author;

    @Column(name = "c_publication_date")
    private LocalDate publicationDate;

    @Column(name = "c_summary", length = 2000)
    private String summary;

    @Column(name = "c_min_threshold")
    private Integer minThreshold;

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL)
    private List<CopyJpa> copies = new ArrayList<>();

    public void setCopies(List<CopyJpa> copies) {
        this.copies = copies != null ? new ArrayList<>(copies) : new ArrayList<>();
        if (copies != null) {
            copies.forEach(copy -> copy.setBook(this));
        }
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof BookJpa bookJpa)) {
            return false;
        }
        return Objects.equals(id, bookJpa.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
