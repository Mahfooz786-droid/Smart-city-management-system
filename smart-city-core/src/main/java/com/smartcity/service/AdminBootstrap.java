package com.smartcity.service;

import com.smartcity.exception.AdminSetupException;
import com.smartcity.interfaces.AdminRepository;
import com.smartcity.model.Administrator;
import com.smartcity.security.PasswordHasher;

import java.util.Objects;

/**
 * First-run administrator provisioning.
 *
 * <p>The application ships with <b>no</b> administrator account and no
 * published credentials. On startup the bootstrap checks the {@code admins}
 * table:
 *
 * <ul>
 *   <li><b>an administrator already exists</b> → nothing happens; the
 *       environment variables are not needed on later starts;</li>
 *   <li><b>the table is empty</b> → {@code ADMIN_USERNAME} and
 *       {@code ADMIN_INITIAL_PASSWORD} are read from the environment, the
 *       password is checked against the strength policy
 *       ({@value #MIN_PASSWORD_LENGTH}+ characters, upper case, lower case,
 *       digit and symbol), BCrypt-hashed at cost 12 and inserted. If either
 *       variable is missing or the password is weak, startup fails with an
 *       {@link AdminSetupException} that says exactly what to fix.</li>
 * </ul>
 *
 * <p><b>The password is never logged, returned or stored in plaintext.</b> The
 * only place it survives is the operator's environment.
 *
 * <p>Called from the GUI entry point ({@code GuiContext.init}) and from the
 * web module's {@code AdminBootstrapListener}, so both front-ends behave the
 * same way.
 */
public final class AdminBootstrap {

    /** Environment variable holding the first administrator's login name. */
    public static final String ENV_USERNAME = "ADMIN_USERNAME";

    /** Environment variable holding the first administrator's initial password. */
    public static final String ENV_PASSWORD = "ADMIN_INITIAL_PASSWORD";

    /** Minimum acceptable password length. */
    public static final int MIN_PASSWORD_LENGTH = 12;

    /** Policy text reused by the error messages, the tests and the README. */
    public static final String PASSWORD_POLICY =
            "at least " + MIN_PASSWORD_LENGTH + " characters with an uppercase letter, " +
            "a lowercase letter, a digit and a symbol";

    private static final int MIN_USERNAME_LENGTH = 3;
    private static final int MAX_USERNAME_LENGTH = 50;

    private final AdminRepository adminRepository;
    private final String username;
    private final String initialPassword;

    /**
     * Explicit constructor — used by tests and by {@link #fromEnvironment}.
     * The password is kept in memory only for the duration of {@link #run()}.
     */
    public AdminBootstrap(AdminRepository adminRepository, String username, String initialPassword) {
        this.adminRepository = Objects.requireNonNull(adminRepository, "adminRepository");
        this.username = username;
        this.initialPassword = initialPassword;
    }

    /**
     * Builds a bootstrap whose credentials come from the process environment.
     * Reading happens at construction time so a missing variable fails fast,
     * before any database work.
     */
    public static AdminBootstrap fromEnvironment(AdminRepository adminRepository) {
        return new AdminBootstrap(adminRepository,
                System.getenv(ENV_USERNAME),
                System.getenv(ENV_PASSWORD));
    }

    /**
     * Creates the first administrator when the table is empty.
     *
     * @throws AdminSetupException when the account is needed but the supplied
     *                             username or password is missing or invalid
     * @throws com.smartcity.exception.DatabaseException when the insert fails
     */
    public void run() {
        if (adminRepository.existsAny()) {
            // Steady state: an administrator exists, so nothing to provision.
            return;
        }

        String user = validateUsername(username);
        validatePasswordPolicy(initialPassword);

        // Only the BCrypt hash leaves this method.
        String passwordHash = PasswordHasher.hash(initialPassword);

        Administrator admin = new Administrator(
                0,
                user,
                "Administrator",
                user + "@smartcity.local",
                passwordHash);
        adminRepository.save(admin);
    }

    /** @return the trimmed, validated username */
    private static String validateUsername(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new AdminSetupException(
                    "No administrator account exists yet, so " + ENV_USERNAME + " and "
                    + ENV_PASSWORD + " must be set before the application starts. "
                    + "Set " + ENV_USERNAME + " to the login name for the first administrator.");
        }
        String user = raw.trim();
        if (user.length() < MIN_USERNAME_LENGTH || user.length() > MAX_USERNAME_LENGTH) {
            throw new AdminSetupException(ENV_USERNAME + " must be between "
                    + MIN_USERNAME_LENGTH + " and " + MAX_USERNAME_LENGTH + " characters.");
        }
        if (!user.matches("[A-Za-z0-9._-]+")) {
            throw new AdminSetupException(ENV_USERNAME
                    + " may only contain letters, digits, dot, underscore and hyphen.");
        }
        return user;
    }

    /**
     * Enforces the password policy. The thrown message names the rule, never the
     * value, so it is safe in logs and on a terminal.
     */
    static void validatePasswordPolicy(String password) {
        if (password == null || password.isEmpty()) {
            throw new AdminSetupException(
                    "No administrator account exists yet, so " + ENV_PASSWORD
                    + " must be set before the application starts. The initial password must be "
                    + PASSWORD_POLICY + ".");
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new AdminSetupException(ENV_PASSWORD + " is too weak: it must be " + PASSWORD_POLICY + ".");
        }
        boolean upper = false, lower = false, digit = false, symbol = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) upper = true;
            else if (Character.isLowerCase(c)) lower = true;
            else if (Character.isDigit(c)) digit = true;
            else symbol = true;
        }
        if (!(upper && lower && digit && symbol)) {
            throw new AdminSetupException(ENV_PASSWORD + " is too weak: it must be " + PASSWORD_POLICY + ".");
        }
    }
}
