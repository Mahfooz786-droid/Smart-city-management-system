package com.smartcity.web.util;

import com.smartcity.service.AdminBootstrap;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

/**
 * Provisions the first administrator when the web application starts.
 *
 * <p>Delegates to {@link AdminBootstrap}: on a database with no administrator
 * it creates one from {@code ADMIN_USERNAME} / {@code ADMIN_INITIAL_PASSWORD};
 * on a database that already has one it does nothing.
 *
 * <p>If the account is needed but the environment variables are missing or the
 * password is too weak, the exception is rethrown: Tomcat then logs the clear
 * message and marks the context as failed instead of starting a portal nobody
 * can administer. The message never contains the password.
 */
public class AdminBootstrapListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        try {
            AdminBootstrap.fromEnvironment(WebContext.services().adminRepository()).run();
        } catch (RuntimeException ex) {
            // Keep the operator-facing reason in the container log, then fail
            // the deployment so the misconfiguration cannot be missed.
            event.getServletContext().log("Smart City startup aborted: " + ex.getMessage());
            throw new IllegalStateException(
                    "Smart City startup aborted: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        // No resources held here; the executor shutdown lives with the app.
    }
}
