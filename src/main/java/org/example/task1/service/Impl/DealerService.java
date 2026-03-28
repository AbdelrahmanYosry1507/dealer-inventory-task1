package org.example.task1.service.Impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.task1.domain.dtos.DealerDto;
import org.example.task1.domain.entities.Dealer;
import org.example.task1.domain.mapper.DealerMapper;
import org.example.task1.repositories.DealerRepository;
import org.example.task1.shared.exception.ResourceNotFoundException;
import org.example.task1.shared.exception.TenantAccessException;
import org.example.task1.shared.tenant.TenantContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DealerService {

    private final DealerRepository dealerRepository;
    private final DealerMapper dealerMapper;

    @Transactional
    public DealerDto.Response create(DealerDto.CreateRequest request) {
        String tenantId = TenantContext.requireTenantId();

        if (dealerRepository.existsByEmailAndTenantId(request.getEmail(), tenantId)) {
            throw new IllegalArgumentException(
                    "A dealer with email '" + request.getEmail() + "' already exists in this tenant");
        }

        Dealer dealer = dealerMapper.toEntity(request);
        dealer.setTenantId(tenantId);

        Dealer saved = dealerRepository.save(dealer);
        log.info("Created dealer id={} tenant={}", saved.getId(), tenantId);
        return dealerMapper.toResponse(saved);
    }

    public DealerDto.Response getById(UUID id) {
        String tenantId = TenantContext.requireTenantId();
        Dealer dealer = findOwnedDealer(id, tenantId);
        return dealerMapper.toResponse(dealer);
    }

    public Page<DealerDto.Response> getAll(Pageable pageable) {
        String tenantId = TenantContext.requireTenantId();
        return dealerRepository.findAllByTenantId(tenantId, pageable)
                .map(dealerMapper::toResponse);
    }

    @Transactional
    public DealerDto.Response update(UUID id, DealerDto.UpdateRequest request) {
        String tenantId = TenantContext.requireTenantId();
        Dealer dealer = findOwnedDealer(id, tenantId);

        // Check email uniqueness if it's being changed
        if (request.getEmail() != null
                && !request.getEmail().equals(dealer.getEmail())
                && dealerRepository.existsByEmailAndTenantId(request.getEmail(), tenantId)) {
            throw new IllegalArgumentException(
                    "Email '" + request.getEmail() + "' is already taken in this tenant");
        }

        dealerMapper.updateEntity(request, dealer);
        Dealer saved = dealerRepository.save(dealer);
        log.info("Updated dealer id={} tenant={}", id, tenantId);
        return dealerMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        String tenantId = TenantContext.requireTenantId();
        Dealer dealer = findOwnedDealer(id, tenantId);
        dealerRepository.delete(dealer);
        log.info("Deleted dealer id={} tenant={}", id, tenantId);
    }

    /** Shared helper: loads the dealer and enforces tenant ownership. */
    public Dealer findOwnedDealer(UUID id, String tenantId) {
        return dealerRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> {
                    // Differentiate: exists but wrong tenant vs not found at all
                    if (dealerRepository.existsById(id)) {
                        return new TenantAccessException(
                                "Dealer " + id + " belongs to a different tenant");
                    }
                    return new ResourceNotFoundException("Dealer not found: " + id);
                });
    }
}

