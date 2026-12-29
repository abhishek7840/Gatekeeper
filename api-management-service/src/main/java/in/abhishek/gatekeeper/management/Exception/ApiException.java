package in.abhishek.gatekeeper.management.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import java.util.concurrent.ThreadPoolExecutor;

public class ApiException extends RuntimeException{

    private final HttpStatus status;

    public ApiException(HttpStatus status,String message){
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus(){
        return status;

    }
}
