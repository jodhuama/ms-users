package ofju.usuarios.exception;

import ofju.usuarios.dto.UserDtos.ConflictBody;

public class ConflictException extends RuntimeException {

    private final transient ConflictBody body;

    public ConflictException(ConflictBody body) {
        super(body.message());
        this.body = body;
    }

    public ConflictBody body() {
        return body;
    }
}
