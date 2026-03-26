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

        demoRepository.save(
                Demo.of(
                        new DemoName("Catalogue initial"),
                        new DemoDescription("Exemple d'ossature REST/JPA en architecture par couches.")));
        demoRepository.save(
                Demo.of(
                        new DemoName("Workflow demo"),
                        new DemoDescription("Montre le decoupage entre adapter, application et domain.")));
        demoRepository.save(
                Demo.of(
                        new DemoName("Persistence demo"),
                        new DemoDescription("Utilise H2 et un adapter JPA autonome, sans dependances cm.lao.")));
    }
}
