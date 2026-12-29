package in.abhishek.gatekeeper.management.Repository;

import in.abhishek.gatekeeper.management.Entity.Organization;
import in.abhishek.gatekeeper.management.Entity.OrganizationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    boolean existsByNameIgnoreCase(String name);

    boolean existsBySlugIgnoreCase(String slug);

    List<Organization> findAllByStatusNot(OrganizationStatus status);

    Optional<Organization> findByIdAndStatusNot(Long id, OrganizationStatus status);

    boolean existsByNameIgnoreCaseAndStatusNot(String name,OrganizationStatus status);

    boolean existsBySlugIgnoreCaseAndStatusNot(String slug,OrganizationStatus status);
}
