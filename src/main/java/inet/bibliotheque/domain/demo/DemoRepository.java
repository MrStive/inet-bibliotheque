package inet.bibliotheque.domain.demo;

import inet.bibliotheque.domain.demo.view.DemoView.DemoView_1;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DemoRepository {

    void save(Demo value);

    List<DemoView_1> loadAllView_1();

    Optional<DemoView_1> loadDemoByIdView_1(UUID demoId);

    Optional<Demo> findById(DemoId demoId);

    void deleteById(DemoId demoId);
}
