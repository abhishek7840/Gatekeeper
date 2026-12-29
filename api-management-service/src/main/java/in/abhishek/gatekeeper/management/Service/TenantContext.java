package in.abhishek.gatekeeper.management.Service;

import in.abhishek.gatekeeper.management.Entity.Organization;
import in.abhishek.gatekeeper.management.Entity.OrganizationStatus;
import in.abhishek.gatekeeper.management.Exception.ApiException;
import in.abhishek.gatekeeper.management.Repository.OrganizationRepository;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class TenantContext {

    private final OrganizationRepository organizationRepository;

    public TenantContext(OrganizationRepository organizationRepository){
        this.organizationRepository = organizationRepository;
    }

    public Organization getOrganization(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken)){
            throw new ApiException(HttpStatus.FORBIDDEN, "Tenant Identity is missing");
        }

        Long organizationId = ((JwtAuthenticationToken) authentication).getToken().getClaim("organizationId");

        if(organizationId == null){
            throw new ApiException(HttpStatus.FORBIDDEN, "Tenant Identity is missing");
        }

        Organization organization =  organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Organization does not exist"));

        if(organization.getStatus() != OrganizationStatus.ACTIVE){
            throw new ApiException(HttpStatus.FORBIDDEN, "The Organization is not Active");
        }

        return organization;
    }
}
