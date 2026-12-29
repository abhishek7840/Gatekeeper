package in.abhishek.gatekeeper.management.Repository;

import in.abhishek.gatekeeper.management.Entity.RouteConfigurationVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RouteConfiguartionVersionRepository extends JpaRepository<RouteConfigurationVersion,Long> {

    List<RouteConfigurationVersion> findAllByOrganizationIdAndRouteIdOrderByVersionNumberDesc(Long organizationId,
                                                                                              String RouteId);
}
