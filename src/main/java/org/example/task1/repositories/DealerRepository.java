package org.example.task1.repositories;

import org.example.task1.domain.entities.Dealer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DealerRepository extends JpaRepository<Dealer, UUID> {

    // Tenant-scoped single lookup
    Optional<Dealer> findByIdAndTenantId(UUID id, String tenantId);

    // Tenant-scoped paged list
    Page<Dealer> findAllByTenantId(String tenantId, Pageable pageable);

    // Existence check for email uniqueness within a tenant
    boolean existsByEmailAndTenantId(String email, String tenantId);

    // Verify ownership before update/delete
    boolean existsByIdAndTenantId(UUID id, String tenantId);

    // GLOBAL_ADMIN: count across ALL tenants grouped by subscriptionType
    @Query("SELECT d.subscriptionType, COUNT(d) FROM Dealer d GROUP BY d.subscriptionType")
    java.util.List<Object[]> countBySubscriptionTypeGlobal();

    // Count within a specific tenant
    @Query("SELECT d.subscriptionType, COUNT(d) FROM Dealer d WHERE d.tenantId = :tenantId GROUP BY d.subscriptionType")
    java.util.List<Object[]> countBySubscriptionTypeForTenant(String tenantId);
}
