package inet.bibliotheque.domain.demo;

import java.util.UUID;

public class DemoNotFoundException extends RuntimeException {

    public DemoNotFoundException(UUID demoId) {
        super("demo not found for id " + demoId);
    }
}
