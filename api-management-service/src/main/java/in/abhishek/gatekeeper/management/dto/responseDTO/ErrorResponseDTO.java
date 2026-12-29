package in.abhishek.gatekeeper.management.dto.responseDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@AllArgsConstructor
public class ErrorResponseDTO {
    private int status;
    private String message;
    private Map<String, String> errors;
    private LocalDateTime timestamp;
}
