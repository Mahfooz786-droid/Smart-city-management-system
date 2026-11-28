package com.smartcity.ui;

import com.smartcity.config.DatabaseConfig;
import com.smartcity.exception.AdminSetupException;
import com.smartcity.service.AdminAuthService;
import com.smartcity.service.AdminBootstrap;
import com.smartcity.service.ServiceFactory;

/**
 * Tiny shared holder that lets the GUI screens reach the wired-up service
 * layer without each one re-creating a {@link ServiceFactory}.
 *
 * <p>The holder is set once from {@link Main#main} and is read-only after
 * that. UI screens pull services from here rather than taking them as
 * constructor arguments, so the action-listener boilerplate stays simple.
 */
public final class GuiContext {

    private static ServiceFactory services;
    private static AdminAuthService adminAuthService;
    private static DatabaseConfig databaseConfig;

    private GuiContext() {}

    /**
     * Wires the service layer and provisions the first administrator on a fresh
     * database (see {@link AdminBootstrap}).
     *
     * @throws AdminSetupException when the database has no administrator and
     *                             {@code ADMIN_USERNAME} / {@code ADMIN_INITIAL_PASSWORD}
     *                             are missing or weak — the caller must not start
     */
    public static void init(DatabaseConfig db) {
        databaseConfig = db;
        services = new ServiceFactory(db);
        adminAuthService = services.adminAuthService();

        // First-run setup: creates the initial administrator from the
        // ADMIN_USERNAME / ADMIN_INITIAL_PASSWORD environment variables, or
        // fails with a clear message. A no-op once an administrator exists.
        AdminBootstrap.fromEnvironment(services.adminRepository()).run();
    }

    public static ServiceFactory services() { return services; }
    public static AdminAuthService adminAuth() { return adminAuthService; }
    public static DatabaseConfig databaseConfig() { return databaseConfig; }
}
