package in.abhishek.gatekeeper.management.dto.requestDTO;

import in.abhishek.gatekeeper.management.Entity.OrganizationStatus;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

@Getter
@Setter
public class OrganizationStatusRequest {

    @NonNull
    private OrganizationStatus status;
}
