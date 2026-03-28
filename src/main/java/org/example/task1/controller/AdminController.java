package org.example.task1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.task1.service.Impl.AdminService;
import org.example.task1.shared.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('GLOBAL_ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Admin operations — GLOBAL_ADMIN only, cross-tenant")
public class AdminController {

    private final AdminService adminService;

    /**
     * GET /admin/dealers/countBySubscription
     *
     * <p>Returns a count of dealers per subscription type across ALL tenants.
     * This count is GLOBAL (not per-tenant). Example response:
     * <pre>{ "BASIC": 14, "PREMIUM": 7 }</pre>
     */
    @GetMapping("/dealers/countBySubscription")
    @Operation(
            summary = "Count dealers by subscription type (GLOBAL — all tenants)",
            description = """
            Returns the total number of dealers for each subscription type
            across the entire platform, regardless of tenant.
            This endpoint is intentionally cross-tenant and requires GLOBAL_ADMIN role.
            Both BASIC and PREMIUM keys are always present (value = 0 if none exist).
            """
    )
    public ResponseEntity<ApiResponse<Map<String, Long>>> countBySubscription() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.countBySubscription()));
    }
}
