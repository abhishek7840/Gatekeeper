package in.abhishek.gatekeeper.analytics.service;

import in.abhishek.gatekeeper.analytics.entity.AnalyticsEvent;
import in.abhishek.gatekeeper.analytics.repository.AnalyticsEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnalyticsEventService {

    private final AnalyticsEventRepository analyticsEventRepository;

    public AnalyticsEvent saveEvent(AnalyticsEvent event) {
        return analyticsEventRepository.save(event);
    }
}
