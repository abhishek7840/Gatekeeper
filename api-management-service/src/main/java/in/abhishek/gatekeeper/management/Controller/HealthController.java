package in.abhishek.gatekeeper.management.Controller;

import in.abhishek.gatekeeper.management.Service.HealthService;
import in.abhishek.gatekeeper.management.dto.responseDTO.HealthResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/health")
public class HealthController {

    private final HealthService healthService;

    public HealthController(HealthService healthService){
        this.healthService = healthService;
    }

    @GetMapping
    public ResponseEntity<HealthResponse> health(){
        String dbStatus =  healthService.getHealth();
        return ResponseEntity.ok(new HealthResponse("UP",dbStatus, LocalDateTime.now()));
    }
}

