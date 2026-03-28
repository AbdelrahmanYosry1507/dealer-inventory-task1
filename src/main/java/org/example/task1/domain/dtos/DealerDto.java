package org.example.task1.domain.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.task1.domain.enums.SubscriptionType;

import java.time.Instant;
import java.util.UUID;

public class DealerDto {

    @Data
    public static class CreateRequest {
        @NotBlank(message = "Name is required")
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        private String email;

        @NotNull(message = "Subscription type is required")
        private SubscriptionType subscriptionType;
    }

    @Data
    public static class UpdateRequest {
        private String name;

        @Email(message = "Email must be valid")
        private String email;

        private SubscriptionType subscriptionType;
    }

    @Data
    public static class Response {
        private UUID id;
        private String tenantId;
        private String name;
        private String email;
        private SubscriptionType subscriptionType;
        private Instant createdAt;
        private Instant updatedAt;
    }
}
