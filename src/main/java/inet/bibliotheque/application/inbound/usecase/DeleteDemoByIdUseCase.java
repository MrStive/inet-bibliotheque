package inet.bibliotheque.application.inbound.usecase;

import inet.bibliotheque.domain.demo.DemoId;
import inet.bibliotheque.domain.demo.DemoNotFoundException;
import inet.bibliotheque.domain.demo.DemoRepository;
import java.util.UUID;

public class DeleteDemoByIdUseCase {

    private final DemoRepository demoRepository;

    public DeleteDemoByIdUseCase(DemoRepository demoRepository) {
        this.demoRepository = demoRepository;
    }

    public void execute(UUID demoId) {
        DemoId id = new DemoId(demoId);
        if (demoRepository.findById(id).isEmpty()) {
            throw new DemoNotFoundException(demoId);
        }
        demoRepository.deleteById(id);
    }
}
