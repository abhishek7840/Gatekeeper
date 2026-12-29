package in.abhishek.gatekeeper.analytics.repository;

import in.abhishek.gatekeeper.analytics.entity.AnalyticsEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AnalyticsEventRepository extends MongoRepository<AnalyticsEvent, String> {
}