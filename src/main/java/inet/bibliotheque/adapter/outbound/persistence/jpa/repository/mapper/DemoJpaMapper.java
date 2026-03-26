package inet.bibliotheque.adapter.outbound.persistence.jpa.repository.mapper;

import inet.bibliotheque.adapter.outbound.persistence.jpa.entity.DemoJpa;
import inet.bibliotheque.domain.demo.Demo;
import inet.bibliotheque.domain.demo.DemoDescription;
import inet.bibliotheque.domain.demo.DemoId;
import inet.bibliotheque.domain.demo.DemoName;
import org.mapstruct.BeanMapping;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DemoJpaMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id.value")
    @Mapping(target = "name", source = "name.value")
    @Mapping(target = "description", source = "description.value")
    @Mapping(target = "createdAt")
    @Mapping(target = "updatedAt")
    DemoJpa fromDomain(Demo demo);

    default Demo toDomain(DemoJpa value) {
        return Demo.of(
                new DemoId(value.getId()),
                new DemoName(value.getName()),
                new DemoDescription(value.getDescription()),
                value.getCreatedAt(),
                value.getUpdatedAt());
    }
}
