package tech.hariprasath.apigateway.customException;

public class TokenNotPresentException extends RuntimeException {
    public TokenNotPresentException(String msg) {
        super(msg);
    }
}
