package inet.bibliotheque.application.inbound.usecase;

import inet.bibliotheque.domain.demo.DemoNotFoundException;
import inet.bibliotheque.domain.demo.DemoRepository;
import inet.bibliotheque.domain.demo.view.DemoView.DemoView_1;
import java.util.UUID;

public class GetDemoByIdUseCase {

    private final DemoRepository demoRepository;

    public GetDemoByIdUseCase(DemoRepository demoRepository) {
        this.demoRepository = demoRepository;
    }

    public DemoView_1 execute(DemoQuery input) {
        return demoRepository
                .loadDemoByIdView_1(input.demoId())
                .orElseThrow(() -> new DemoNotFoundException(input.demoId()));
    }

    public record DemoQuery(UUID demoId) {}
}
