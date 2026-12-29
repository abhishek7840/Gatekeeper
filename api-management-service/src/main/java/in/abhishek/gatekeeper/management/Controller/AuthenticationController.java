package in.abhishek.gatekeeper.management.Controller;

import in.abhishek.gatekeeper.management.Service.AuthenticationService;
import in.abhishek.gatekeeper.management.dto.requestDTO.LoginRequest;
import in.abhishek.gatekeeper.management.dto.responseDTO.LoginResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationService authenticationService){
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request){
        System.out.println("LOGIN CONTROLLER HIT");
        return ResponseEntity.ok(authenticationService.login(request));
    }
}
