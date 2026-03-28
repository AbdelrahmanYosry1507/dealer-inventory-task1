package org.example.task1.repositories;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.example.task1.domain.entities.Dealer;
import org.example.task1.domain.entities.Vehicle;
import org.example.task1.domain.enums.SubscriptionType;
import org.example.task1.domain.enums.VehicleStatus;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.Predicate;
public final class VehicleSpecification {

    private VehicleSpecification() {}

    public static Specification<Vehicle> filter(
            String tenantId,
            String model,
            VehicleStatus status,
            BigDecimal priceMin,
            BigDecimal priceMax,
            SubscriptionType subscription) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Always scope to the caller's tenant
            predicates.add(cb.equal(root.get("tenantId"), tenantId));

            if (model != null && !model.isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("model")),
                        "%" + model.toLowerCase() + "%"));
            }

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            if (priceMin != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), priceMin));
            }

            if (priceMax != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), priceMax));
            }

            if (subscription != null) {
                // Join to dealer and filter by subscriptionType
                // Still restricted to the caller's tenant (already filtered above)
                Join<Vehicle, Dealer> dealerJoin = root.join("dealer", JoinType.INNER);
                predicates.add(cb.equal(dealerJoin.get("subscriptionType"), subscription));
                // Ensure dealer is in the same tenant (defence-in-depth)
                predicates.add(cb.equal(dealerJoin.get("tenantId"), tenantId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

