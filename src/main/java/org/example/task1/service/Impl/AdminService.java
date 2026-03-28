package org.example.task1.service.Impl;
import lombok.RequiredArgsConstructor;
import org.example.task1.domain.enums.SubscriptionType;
import org.example.task1.repositories.DealerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminService {

    private final DealerRepository dealerRepository;

    public Map<String, Long> countBySubscription() {
        List<Object[]> rows = dealerRepository.countBySubscriptionTypeGlobal();

        // Use HashMap — keys are Strings ("BASIC", "PREMIUM")
        Map<String, Long> result = new HashMap<>();

        // Initialise both keys with 0 so they always appear in the response
        for (SubscriptionType type : SubscriptionType.values()) {
            result.put(type.name(), 0L);
        }

        // Overwrite with actual counts from the database
        for (Object[] row : rows) {
            SubscriptionType type = (SubscriptionType) row[0];
            Long count = (Long) row[1];
            result.put(type.name(), count);
        }

        return result;
    }
}