package tech.hariprasath.apigateway.customException;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class RoleMismatchException extends RuntimeException {
    private final HttpStatus status = HttpStatus.FORBIDDEN;
    public RoleMismatchException(String message) {
        super(message);
    }
}
