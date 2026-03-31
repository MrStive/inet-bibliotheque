package inet.bibliotheque.common.data;

import inet.bibliotheque.config.DemoApplicationProperties;
import inet.bibliotheque.domain.demo.Demo;
import inet.bibliotheque.domain.demo.DemoDescription;
import inet.bibliotheque.domain.demo.DemoName;
import inet.bibliotheque.domain.demo.DemoRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DemoData implements ApplicationRunner {

    private final DemoRepository demoRepository;
    private final DemoApplicationProperties properties;

    public DemoData(DemoRepository demoRepository, DemoApplicationProperties properties) {
        this.demoRepository = demoRepository;
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.isSeedEnabled() || !demoRepository.loadAllView_1().isEmpty()) {
            return;
        }

        demoRepository.insert(
                Demo.of(
                        new DemoName("Initial catalog"),
                        new DemoDescription("Example of a REST/JPA layered architecture skeleton.")));
        demoRepository.insert(
                Demo.of(
                        new DemoName("Workflow demo"),
                        new DemoDescription("Shows the split between adapter, application, and domain.")));
        demoRepository.insert(
                Demo.of(
                        new DemoName("Persistence demo"),
                        new DemoDescription("Uses H2 and a standalone JPA adapter without cm.lao dependencies.")));
    }
}
