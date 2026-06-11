package com.ringivo.util;

import com.ringivo.entity.Role;

import java.util.UUID;

public final class TenantContext {
    private static final ThreadLocal<UUID> CLINIC_ID = new ThreadLocal<>();
    private static final ThreadLocal<Role> ROLE = new ThreadLocal<>();
    private static final ThreadLocal<String> USER_EMAIL = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void set(UUID clinicId, Role role, String userEmail) {
        CLINIC_ID.set(clinicId);
        ROLE.set(role);
        USER_EMAIL.set(userEmail);
    }

    public static UUID clinicId() {
        return CLINIC_ID.get();
    }

    public static Role role() {
        return ROLE.get();
    }

    public static String userEmail() {
        return USER_EMAIL.get();
    }

    public static void clear() {
        CLINIC_ID.remove();
        ROLE.remove();
        USER_EMAIL.remove();
    }
}
