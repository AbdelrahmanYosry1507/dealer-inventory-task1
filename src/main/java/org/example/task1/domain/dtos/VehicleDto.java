package org.example.task1.domain.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.task1.domain.enums.VehicleStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class VehicleDto {

    @Data
    public static class CreateRequest {
        @NotNull(message = "Dealer ID is required")
        private UUID dealerId;

        @NotBlank(message = "Model is required")
        private String model;

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Price must be positive")
        private BigDecimal price;

        @NotNull(message = "Status is required")
        private VehicleStatus status;
    }

    @Data
    public static class UpdateRequest {
        private String model;

        @DecimalMin(value = "0.0", inclusive = false, message = "Price must be positive")
        private BigDecimal price;

        private VehicleStatus status;
    }

    @Data
    public static class Response {
        private UUID id;
        private String tenantId;
        private UUID dealerId;
        private String dealerName;
        private String model;
        private BigDecimal price;
        private VehicleStatus status;
        private Instant createdAt;
        private Instant updatedAt;
    }
}

