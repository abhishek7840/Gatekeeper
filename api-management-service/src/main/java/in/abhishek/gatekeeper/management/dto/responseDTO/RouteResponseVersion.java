package in.abhishek.gatekeeper.management.dto.responseDTO;

import in.abhishek.gatekeeper.management.Entity.RouteConfigurationVersion;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class RouteResponseVersion {

    private Long id;
    private String routeId;
    private Long versionNumber;
    private String changeType;
    private String configurationSnapshot;
    private LocalDateTime createdAt;

    public static RouteResponseVersion from(RouteConfigurationVersion version){
        return new RouteResponseVersion(version.getId(), version.getRouteId(),
                version.getVersionNumber(), version.getChangeType(), version.getConfigurationSnapshot(),version.getCreatedAt());
    }
}
