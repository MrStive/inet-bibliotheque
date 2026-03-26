package inet.bibliotheque.application.inbound.usecase;

import inet.bibliotheque.domain.demo.DemoRepository;
import inet.bibliotheque.domain.demo.view.DemoView.DemoView_1;
import java.util.List;

public class GetAllDemoUseCase {

    private final DemoRepository demoRepository;

    public GetAllDemoUseCase(DemoRepository demoRepository) {
        this.demoRepository = demoRepository;
    }

    public List<DemoView_1> execute() {
        return demoRepository.loadAllView_1();
    }
}
