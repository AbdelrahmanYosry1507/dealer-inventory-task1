package org.example.task1.service.Impl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.task1.domain.dtos.VehicleDto;
import org.example.task1.domain.entities.Dealer;
import org.example.task1.domain.entities.Vehicle;
import org.example.task1.domain.enums.SubscriptionType;
import org.example.task1.domain.enums.VehicleStatus;
import org.example.task1.domain.mapper.VehicleMapper;
import org.example.task1.repositories.VehicleRepository;
import org.example.task1.repositories.VehicleSpecification;
import org.example.task1.shared.exception.ResourceNotFoundException;
import org.example.task1.shared.exception.TenantAccessException;
import org.example.task1.shared.tenant.TenantContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleMapper vehicleMapper;
    private final DealerService dealerService;

    @Transactional
    public VehicleDto.Response create(VehicleDto.CreateRequest request) {
        String tenantId = TenantContext.requireTenantId();

        // Ensure the dealer exists AND belongs to the same tenant
        Dealer dealer = dealerService.findOwnedDealer(request.getDealerId(), tenantId);

        Vehicle vehicle = Vehicle.builder()
                .tenantId(tenantId)
                .dealer(dealer)
                .model(request.getModel())
                .price(request.getPrice())
                .status(request.getStatus())
                .build();

        Vehicle saved = vehicleRepository.save(vehicle);
        log.info("Created vehicle id={} dealer={} tenant={}", saved.getId(), dealer.getId(), tenantId);
        return vehicleMapper.toResponse(saved);
    }

    public VehicleDto.Response getById(UUID id) {
        String tenantId = TenantContext.requireTenantId();
        return vehicleMapper.toResponse(findOwnedVehicle(id, tenantId));
    }

    public Page<VehicleDto.Response> getAll(
            String model,
            VehicleStatus status,
            BigDecimal priceMin,
            BigDecimal priceMax,
            SubscriptionType subscription,
            Pageable pageable) {

        String tenantId = TenantContext.requireTenantId();

        Specification<Vehicle> spec = VehicleSpecification.filter(
                tenantId, model, status, priceMin, priceMax, subscription);

        return vehicleRepository.findAll(spec, pageable)
                .map(vehicleMapper::toResponse);
    }

    @Transactional
    public VehicleDto.Response update(UUID id, VehicleDto.UpdateRequest request) {
        String tenantId = TenantContext.requireTenantId();
        Vehicle vehicle = findOwnedVehicle(id, tenantId);
        vehicleMapper.updateEntity(request, vehicle);
        Vehicle saved = vehicleRepository.save(vehicle);
        log.info("Updated vehicle id={} tenant={}", id, tenantId);
        return vehicleMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        String tenantId = TenantContext.requireTenantId();
        Vehicle vehicle = findOwnedVehicle(id, tenantId);
        vehicleRepository.delete(vehicle);
        log.info("Deleted vehicle id={} tenant={}", id, tenantId);
    }

    private Vehicle findOwnedVehicle(UUID id, String tenantId) {
        return vehicleRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> {
                    if (vehicleRepository.existsById(id)) {
                        return new TenantAccessException(
                                "Vehicle " + id + " belongs to a different tenant");
                    }
                    return new ResourceNotFoundException("Vehicle not found: " + id);
                });
    }
}
