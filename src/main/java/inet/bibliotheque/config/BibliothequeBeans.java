package inet.bibliotheque.config;

import inet.bibliotheque.adapter.outbound.persistence.jpa.repository.DemoSpringRepository;
import inet.bibliotheque.adapter.outbound.persistence.jpa.repository.JpaDemoRepository;
import inet.bibliotheque.adapter.outbound.persistence.jpa.repository.mapper.DemoJpaMapper;
import inet.bibliotheque.application.inbound.usecase.CreateDemoUseCase;
import inet.bibliotheque.application.inbound.usecase.DeleteDemoByIdUseCase;
import inet.bibliotheque.application.inbound.usecase.GetAllDemoUseCase;
import inet.bibliotheque.application.inbound.usecase.GetDemoByIdUseCase;
import inet.bibliotheque.application.inbound.usecase.UpdateDemoUseCase;
import inet.bibliotheque.domain.demo.DemoRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BibliothequeBeans {

    @Bean
    public DemoRepository demoRepository(
            DemoSpringRepository demoSpringRepository, DemoJpaMapper demoJpaMapper) {
        return new JpaDemoRepository(demoSpringRepository, demoJpaMapper);
    }

    @Bean
    public CreateDemoUseCase createDemoUseCase(DemoRepository demoRepository) {
        return new CreateDemoUseCase(demoRepository);
    }

    @Bean
    public GetAllDemoUseCase getAllDemoUseCase(DemoRepository demoRepository) {
        return new GetAllDemoUseCase(demoRepository);
    }

    @Bean
    public GetDemoByIdUseCase getDemoByIdUseCase(DemoRepository demoRepository) {
        return new GetDemoByIdUseCase(demoRepository);
    }

    @Bean
    public UpdateDemoUseCase updateDemoUseCase(DemoRepository demoRepository) {
        return new UpdateDemoUseCase(demoRepository);
    }

    @Bean
    public DeleteDemoByIdUseCase deleteDemoByIdUseCase(DemoRepository demoRepository) {
        return new DeleteDemoByIdUseCase(demoRepository);
    }
}
