package org.example.task1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.task1.domain.dtos.VehicleDto;
import org.example.task1.domain.enums.SubscriptionType;
import org.example.task1.domain.enums.VehicleStatus;
import org.example.task1.service.Impl.VehicleService;
import org.example.task1.shared.response.ApiResponse;
import org.example.task1.shared.response.PagedResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/vehicles")
@RequiredArgsConstructor
@Tag(name = "Vehicles", description = "Vehicle inventory — tenant-scoped with filtering")
public class VehicleController {

    private final VehicleService vehicleService;

    @PostMapping
    @Operation(summary = "Create a vehicle")
    public ResponseEntity<ApiResponse<VehicleDto.Response>> create(
            @Valid @RequestBody VehicleDto.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Vehicle created", vehicleService.create(request)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get vehicle by ID")
    public ResponseEntity<ApiResponse<VehicleDto.Response>> getById(
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(vehicleService.getById(id)));
    }

    @GetMapping
    @Operation(summary = "List vehicles with filters, pagination, and sorting")
    public ResponseEntity<ApiResponse<PagedResponse<VehicleDto.Response>>> getAll(
            @Parameter(description = "Filter by model (partial match)")
            @RequestParam(required = false) String model,

            @Parameter(description = "Filter by status: AVAILABLE or SOLD")
            @RequestParam(required = false) VehicleStatus status,

            @Parameter(description = "Minimum price (inclusive)")
            @RequestParam(required = false) BigDecimal priceMin,

            @Parameter(description = "Maximum price (inclusive)")
            @RequestParam(required = false) BigDecimal priceMax,

            @Parameter(description = "Filter by dealer subscription type: BASIC or PREMIUM")
            @RequestParam(required = false) SubscriptionType subscription,

            @RequestParam(defaultValue = "0")       int page,
            @RequestParam(defaultValue = "20")      int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc")    String direction) {

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        PagedResponse<VehicleDto.Response> paged = new PagedResponse<>(
                vehicleService.getAll(model, status, priceMin, priceMax, subscription,
                        PageRequest.of(page, size, sort)));

        return ResponseEntity.ok(ApiResponse.ok(paged));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Partially update a vehicle")
    public ResponseEntity<ApiResponse<VehicleDto.Response>> update(
            @PathVariable UUID id,
            @Valid @RequestBody VehicleDto.UpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Vehicle updated", vehicleService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a vehicle")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        vehicleService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Vehicle deleted", null));
    }
}
