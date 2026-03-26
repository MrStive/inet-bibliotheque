package inet.bibliotheque.adapter.inbound.rest;

import static org.assertj.core.api.Assertions.assertThat;

import inet.bibliotheque.application.inbound.usecase.CreateDemoUseCase.CreateDemoCommand;
import inet.bibliotheque.domain.demo.Demo;
import inet.bibliotheque.domain.demo.DemoDescription;
import inet.bibliotheque.domain.demo.DemoId;
import inet.bibliotheque.domain.demo.DemoName;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.CreateDemoDTO;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DemoRestMapperTest {

    private final DemoRestMapper demoRestMapper = new DemoRestMapperImpl(new IdMappersImpl());

    @Test
    void shouldMapCreateDtoToCommand() {
        CreateDemoDTO dto = new CreateDemoDTO().name("Mapper").description("Mapping generated dto to command.");

        CreateDemoCommand command = demoRestMapper.toCreateDemo(dto);

        assertThat(command.name()).isEqualTo("Mapper");
        assertThat(command.description()).isEqualTo("Mapping generated dto to command.");
    }

    @Test
    void shouldMapDomainToGeneratedDto() {
        Demo demo = Demo.of(
                new DemoId(UUID.randomUUID()),
                new DemoName("Mapper demo"),
                new DemoDescription("Generated dto mapping."),
                LocalDateTime.parse("2026-03-26T09:00:00"),
                LocalDateTime.parse("2026-03-26T09:05:00"));

        var dto = demoRestMapper.fromDomain(demo);

        assertThat(dto.getId()).isEqualTo(demo.getId().value());
        assertThat(dto.getName()).isEqualTo("Mapper demo");
        assertThat(dto.getDescription()).isEqualTo("Generated dto mapping.");
        assertThat(dto.getCreatedAt()).isNotNull();
        assertThat(dto.getUpdatedAt()).isNotNull();
    }
}
