package in.abhishek.gatekeeper.management.Service;

import in.abhishek.gatekeeper.management.Entity.ControlPlaneAuditRecord;
import in.abhishek.gatekeeper.management.Entity.Organization;
import in.abhishek.gatekeeper.management.Repository.ControlPlaneAuditRecordRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.kafka.common.errors.RecordDeserializationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Service
public class AuditService {

    private final ControlPlaneAuditRecordRepository auditRecordRepository;

    public AuditService(ControlPlaneAuditRecordRepository auditRecordRepository){
        this.auditRecordRepository = auditRecordRepository;
    }

    public void record(Organization organization, String action, String resourceType,
                       String resourceId, long startedAt, String details){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String actor = authentication == null ? "System" : authentication.getName();

        ControlPlaneAuditRecord record = new ControlPlaneAuditRecord();
        record.setOrganization(organization);
        record.setAction(action);
        record.setActor(actor);
        record.setResourceType(resourceType);
        record.setResourceId(resourceId);
        record.setCorrelationId(getCorrelationId());
        record.setDurationMs((System.nanoTime() - startedAt) / 1000000);
        record.setResult("SUCCESS");
        record.setDetails(details);
        record.setCreatedAt(LocalDateTime.now());
        auditRecordRepository.save(record);
    }

    private String getCorrelationId(){
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes)){
            return null;
        }

        HttpServletRequest request =
        ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

        return request.getHeader("X-Correlation-ID");
    }
}
