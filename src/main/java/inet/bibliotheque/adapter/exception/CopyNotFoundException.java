package inet.bibliotheque.adapter.exception;

import inet.bibliotheque.common.exception.ResourceNotFoundException;

public class CopyNotFoundException extends ResourceNotFoundException {

    public CopyNotFoundException(Object copyId) {
        super("COPY_NOT_FOUND", "Copy", copyId);
    }
}
