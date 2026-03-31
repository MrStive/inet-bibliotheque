package inet.bibliotheque.application.inbound.usecase;

import inet.bibliotheque.domain.demo.Demo;
import inet.bibliotheque.domain.demo.DemoDescription;
import inet.bibliotheque.domain.demo.DemoName;
import inet.bibliotheque.domain.demo.DemoRepository;
import java.util.UUID;

public class CreateDemoUseCase {

    private final DemoRepository demoRepository;

    public CreateDemoUseCase(DemoRepository demoRepository) {
        this.demoRepository = demoRepository;
    }

    public UUID execute(CreateDemoCommand input) {
        Demo demo = Demo.of(new DemoName(input.name()), new DemoDescription(input.description()));
        demoRepository.insert(demo);
        return demo.id();
    }

    public record CreateDemoCommand(String name, String description) {}
}
