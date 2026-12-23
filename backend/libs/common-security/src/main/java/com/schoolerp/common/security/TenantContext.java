package com.schoolerp.common.security;

import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class TenantContext {

    private static final ThreadLocal<UUID> TENANT_ID = new ThreadLocal<>();
    private static final ThreadLocal<Set<UUID>> SCHOOL_IDS = new ThreadLocal<>();
    private static final ThreadLocal<String> USER_ID = new ThreadLocal<>();

    private TenantContext() {}

    public static void set(UUID tenantId) {
        TENANT_ID.set(tenantId);
    }

    public static void set(UUID tenantId, Set<UUID> schoolIds, String userId) {
        TENANT_ID.set(tenantId);
        SCHOOL_IDS.set(schoolIds == null ? Collections.emptySet() : Collections.unmodifiableSet(schoolIds));
        USER_ID.set(userId);
    }

    public static Optional<UUID> get() {
        return Optional.ofNullable(TENANT_ID.get());
    }

    public static UUID require() {
        UUID id = TENANT_ID.get();
        if (id == null) {
            throw new IllegalStateException("TenantContext is not set for the current execution");
        }
        return id;
    }

    public static Set<UUID> schoolIds() {
        Set<UUID> ids = SCHOOL_IDS.get();
        return ids == null ? Collections.emptySet() : ids;
    }

    public static Optional<String> userId() {
        return Optional.ofNullable(USER_ID.get());
    }

    public static void clear() {
        TENANT_ID.remove();
        SCHOOL_IDS.remove();
        USER_ID.remove();
    }
}
