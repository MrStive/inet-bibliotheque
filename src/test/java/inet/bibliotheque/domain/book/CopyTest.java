package inet.bibliotheque.domain.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class CopyTest {

    @Test
    void shouldCreateAvailableCopy() {
        Copy copy = Copy.createAvailable();

        assertThat(copy.getId()).isNotNull();
        assertThat(copy.isAvailable()).isTrue();
        assertThat(copy.getStatus()).isEqualTo(CopyStatus.RETURN);
    }

    @Test
    void shouldBorrowAvailableCopy() {
        Copy copy = Copy.createAvailable();

        copy.borrow();

        assertThat(copy.isAvailable()).isFalse();
        assertThat(copy.getStatus()).isEqualTo(CopyStatus.BORROW);
    }

    @Test
    void shouldRejectBorrowWhenCopyAlreadyBorrowed() {
        Copy copy = Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.BORROW);

        assertThatThrownBy(copy::borrow)
                .isInstanceOf(CopyNotAvailableException.class)
                .hasMessageContaining("copy is not available");
    }

    @Test
    void shouldReturnBorrowedCopy() {
        Copy copy = Copy.reconstitute(new CopyId(UUID.randomUUID()), CopyStatus.BORROW);

        copy.returnCopy();

        assertThat(copy.isAvailable()).isTrue();
        assertThat(copy.getStatus()).isEqualTo(CopyStatus.RETURN);
    }

    @Test
    void shouldRejectReturnWhenCopyAlreadyAvailable() {
        Copy copy = Copy.createAvailable();

        assertThatThrownBy(copy::returnCopy)
                .isInstanceOf(CopyAlreadyReturnedException.class)
                .hasMessageContaining("copy is already available");
    }
}
