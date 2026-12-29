package in.abhishek.gatekeeper.management.Controller;

import in.abhishek.gatekeeper.management.Entity.Organization;
import in.abhishek.gatekeeper.management.Service.OrganizationService;
import in.abhishek.gatekeeper.management.dto.requestDTO.TenantOrganizationRequest;
import in.abhishek.gatekeeper.management.dto.responseDTO.OrganizationResponse;
import jakarta.validation.Valid;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tenant/organization")
public class TenantOrganizationController {

    private final OrganizationService organizationService;

    public TenantOrganizationController(OrganizationService organizationService){
        this.organizationService =  organizationService;
    }

    @GetMapping
    public ResponseEntity<OrganizationResponse> getOwnOrganization(){
        return ResponseEntity.ok(organizationService.getOwnOrganization());
    }

    @PutMapping
    public ResponseEntity<OrganizationResponse> updateOwnOrganization(
            @Valid @RequestBody TenantOrganizationRequest request){

        return ResponseEntity.ok(organizationService.updateOwnOrganization(request));
    }
}
