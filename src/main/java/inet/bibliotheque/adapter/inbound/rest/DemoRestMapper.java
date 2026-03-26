package inet.bibliotheque.adapter.inbound.rest;

import inet.bibliotheque.application.inbound.usecase.CreateDemoUseCase.CreateDemoCommand;
import inet.bibliotheque.application.inbound.usecase.UpdateDemoUseCase.UpdateDemoCommand;
import inet.bibliotheque.domain.demo.Demo;
import inet.bibliotheque.domain.demo.view.DemoView;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.CreateDemoDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.CreationResponseDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.DemoDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.UpdateDemoDTO;
import java.util.UUID;
import org.mapstruct.BeanMapping;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        uses = {IdMappers.class},
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DemoRestMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name")
    @Mapping(target = "description")
    CreateDemoCommand toCreateDemo(CreateDemoDTO request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "demoId", source = "demoId")
    @Mapping(target = "name", source = "request.name")
    @Mapping(target = "description", source = "request.description")
    UpdateDemoCommand toUpdateDemo(UUID demoId, UpdateDemoDTO request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "newId", source = "value")
    CreationResponseDTO fromDomain(UUID value);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name.value")
    @Mapping(target = "description", source = "description.value")
    @Mapping(target = "createdAt")
    @Mapping(target = "updatedAt")
    DemoDTO fromDomain(Demo demo);

    default DemoDTO fromDomain(DemoView demoView) {
        return switch (demoView) {
            case DemoView.DemoView_1 demoView1 -> new DemoDTO()
                    .id(demoView1.demoId())
                    .name(demoView1.demoName())
                    .description(demoView1.demoDescription())
                    .createdAt(demoView1.createdAt())
                    .updatedAt(demoView1.updatedAt());
        };
    }
}
