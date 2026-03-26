package inet.bibliotheque.application.inbound.usecase;

import inet.bibliotheque.domain.demo.Demo;
import inet.bibliotheque.domain.demo.DemoDescription;
import inet.bibliotheque.domain.demo.DemoId;
import inet.bibliotheque.domain.demo.DemoName;
import inet.bibliotheque.domain.demo.DemoNotFoundException;
import inet.bibliotheque.domain.demo.DemoRepository;
import java.util.UUID;

public class UpdateDemoUseCase {

    private final DemoRepository demoRepository;

    public UpdateDemoUseCase(DemoRepository demoRepository) {
        this.demoRepository = demoRepository;
    }

    public Demo execute(UpdateDemoCommand input) {
        DemoId demoId = new DemoId(input.demoId());
        Demo demo =
                demoRepository.findById(demoId).orElseThrow(() -> new DemoNotFoundException(input.demoId()));
        demo.updateDetails(new DemoName(input.name()), new DemoDescription(input.description()));
        demoRepository.save(demo);
        return demo;
    }

    public record UpdateDemoCommand(UUID demoId, String name, String description) {}
}
