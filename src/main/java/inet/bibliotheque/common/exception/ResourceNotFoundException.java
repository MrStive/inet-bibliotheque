package inet.bibliotheque.common.exception;

import java.util.Locale;

public class ResourceNotFoundException extends RuntimeException {

    private final String code;

    public ResourceNotFoundException(String code, String resourceName, Object id) {
        super("%s not found for id %s".formatted(resourceName.toLowerCase(Locale.ROOT), id));
        this.code = code;
    }

    public ResourceNotFoundException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
