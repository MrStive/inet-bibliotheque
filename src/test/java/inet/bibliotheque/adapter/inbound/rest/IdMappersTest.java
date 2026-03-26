package inet.bibliotheque.adapter.inbound.rest;

import static org.assertj.core.api.Assertions.assertThat;

import inet.bibliotheque.domain.demo.DemoId;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class IdMappersTest {

    private final IdMappers idMappers = new IdMappersImpl();

    @Test
    void toUuidShouldMapDemoIdToUuid() {
        DemoId demoId = new DemoId(UUID.randomUUID());

        UUID uuid = idMappers.toUuid(demoId);

        assertThat(uuid).isEqualTo(demoId.value());
    }

    @Test
    void toUuidShouldReturnNullWhenDemoIdIsNull() {
        assertThat(idMappers.toUuid(null)).isNull();
    }

    @Test
    void uuidToDemoIdShouldMapUuidToDemoId() {
        UUID uuid = UUID.randomUUID();

        DemoId demoId = idMappers.uuidToDemoId(uuid);

        assertThat(demoId).isEqualTo(new DemoId(uuid));
    }

    @Test
    void uuidToDemoIdShouldReturnNullWhenUuidIsNull() {
        assertThat(idMappers.uuidToDemoId(null)).isNull();
    }
}
