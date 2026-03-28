package org.example.task1.shared.tenant;

public final class TenantContext {

    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();

    private TenantContext() {}

    /** Sets the current tenant for the request */
    public static void setTenantId(String tenantId) {
        CURRENT_TENANT.set(tenantId);
    }

    /** Returns the current tenant ID or null if not set */
    public static String getTenantId() {
        return CURRENT_TENANT.get();
    }

    /** Returns the current tenant ID, throws if missing */
    public static String requireTenantId() {
        String tenantId = getTenantId();
        if (tenantId == null || tenantId.isBlank()) {
            throw new IllegalStateException("Tenant ID not set in TenantContext");
        }
        return tenantId;
    }

    /** Clears the current tenant, call at end of request to prevent leaks */
    public static void clear() {
        CURRENT_TENANT.remove();
    }
}