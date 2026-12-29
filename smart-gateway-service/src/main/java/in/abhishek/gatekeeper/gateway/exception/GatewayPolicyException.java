package in.abhishek.gatekeeper.gateway.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public class GatewayPolicyException extends RuntimeException {

    private final HttpStatus status;
    private final String outcome;

    public GatewayPolicyException(HttpStatus status, String message, String outcome) {
        super(message);
        this.status = status;
        this.outcome = outcome;
    }
}
