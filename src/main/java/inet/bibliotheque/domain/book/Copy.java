package inet.bibliotheque.domain.book;

import java.util.Objects;

public final class Copy {

    private final CopyId id;
    private CopyStatus status;

    private Copy(CopyId id, CopyStatus status) {
        this.id = id;
        this.status = status;
    }

    public static Copy createAvailable() {
        return new Copy(new CopyId(), CopyStatus.RETURN);
    }

    public static Copy reconstitute(CopyId id, CopyStatus status) {
        return new Copy(
                Objects.requireNonNull(id, "id must not be null"),
                Objects.requireNonNull(status, "status must not be null"));
    }

    public void borrow() {
        if (!isAvailable()) {
            throw new CopyNotAvailableException(id);
        }
        status = CopyStatus.BORROW;
    }

    public void returnCopy() {
        if (isAvailable()) {
            throw new CopyAlreadyReturnedException(id);
        }
        status = CopyStatus.RETURN;
    }

    public boolean isAvailable() {
        return status == CopyStatus.RETURN;
    }

    public CopyId getId() {
        return id;
    }

    public CopyStatus getStatus() {
        return status;
    }
}
