package com.example.lab1.config;

import java.util.Optional;

public final class AuditIdentityContext {

    private static final ThreadLocal<String> IDENTITY = new ThreadLocal<>();

    private AuditIdentityContext() {
    }

    public static void set(String identity) {
        IDENTITY.set(identity);
    }

    public static Optional<String> get() {
        return Optional.ofNullable(IDENTITY.get());
    }

    public static void clear() {
        IDENTITY.remove();
    }
}