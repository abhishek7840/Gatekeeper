package in.abhishek.gatekeeper.management.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import in.abhishek.gatekeeper.management.dto.responseDTO.ErrorResponseDTO;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponseDTO> handleApiException(ApiException exception){
        return response(exception.getStatus(), exception.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidation(MethodArgumentNotValidException exception){
        Map<String,String> errors = new HashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(),error.getDefaultMessage()));

        return response(HttpStatus.BAD_REQUEST,"Request Validation Failed", errors);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleUnexpected(Exception exception){
        return response(HttpStatus.INTERNAL_SERVER_ERROR,"Unexpected Server Error",null);
    }

    private ResponseEntity<in.abhishek.gatekeeper.management.dto.responseDTO.ErrorResponseDTO> response(HttpStatus status, String message,
                                                                                                     Map<String,String> errors){
        ErrorResponseDTO body = new ErrorResponseDTO(status.value(), message, errors, LocalDateTime.now());
        return ResponseEntity.status(status).body(body);
    }
}
