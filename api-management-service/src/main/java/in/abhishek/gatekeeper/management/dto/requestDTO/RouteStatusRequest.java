package in.abhishek.gatekeeper.management.dto.requestDTO;

import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

@Getter
@Setter

public class RouteStatusRequest {

    @NonNull
    private Boolean active;
}
