package inet.bibliotheque.domain.demo;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public final class Demo {

    private final DemoId id;
    private DemoName name;
    private DemoDescription description;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Demo(
            DemoId id,
            DemoName name,
            DemoDescription description,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.description = Objects.requireNonNull(description, "description must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static Demo of(DemoName name, DemoDescription description) {
        LocalDateTime now = LocalDateTime.now();
        return new Demo(new DemoId(), name, description, now, now);
    }

    public static Demo of(DemoId id, DemoName name, DemoDescription description) {
        LocalDateTime now = LocalDateTime.now();
        return new Demo(id, name, description, now, now);
    }

    public static Demo of(
            DemoId id,
            DemoName name,
            DemoDescription description,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        return new Demo(id, name, description, createdAt, updatedAt);
    }

    public void updateDetails(DemoName newName, DemoDescription newDescription) {
        this.name = Objects.requireNonNull(newName, "newName must not be null");
        this.description = Objects.requireNonNull(newDescription, "newDescription must not be null");
        this.updatedAt = LocalDateTime.now();
    }

    public DemoId getId() {
        return id;
    }

    public DemoName getName() {
        return name;
    }

    public DemoDescription getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public UUID id() {
        return id.value();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Demo demo)) {
            return false;
        }
        return id.equals(demo.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
