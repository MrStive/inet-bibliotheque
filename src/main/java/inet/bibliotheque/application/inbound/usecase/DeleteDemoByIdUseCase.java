package inet.bibliotheque.application.inbound.usecase;

import inet.bibliotheque.domain.demo.DemoId;
import inet.bibliotheque.domain.demo.DemoRepository;
import java.util.UUID;

public class DeleteDemoByIdUseCase {

    private final DemoRepository demoRepository;

    public DeleteDemoByIdUseCase(DemoRepository demoRepository) {
        this.demoRepository = demoRepository;
    }

    public void execute(UUID demoId) {
        demoRepository.deleteById(new DemoId(demoId));
    }
}
