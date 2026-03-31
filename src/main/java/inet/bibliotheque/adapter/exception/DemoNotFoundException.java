package inet.bibliotheque.adapter.exception;

import inet.bibliotheque.common.exception.ResourceNotFoundException;
import java.util.UUID;

public class DemoNotFoundException extends ResourceNotFoundException {

    public DemoNotFoundException(UUID demoId) {
        super("DEMO_NOT_FOUND", "Demo", demoId);
    }
}
