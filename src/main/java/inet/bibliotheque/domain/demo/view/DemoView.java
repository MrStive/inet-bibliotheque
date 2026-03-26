package inet.bibliotheque.domain.demo.view;

import java.time.LocalDateTime;
import java.util.UUID;

public sealed interface DemoView permits DemoView.DemoView_1 {

    record DemoView_1(
            UUID demoId,
            String demoName,
            String demoDescription,
            LocalDateTime createdAt,
            LocalDateTime updatedAt)
            implements DemoView {}
}
