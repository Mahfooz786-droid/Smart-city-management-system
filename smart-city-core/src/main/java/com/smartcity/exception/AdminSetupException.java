package com.smartcity.exception;

/**
 * Thrown when the first administrator account cannot be created — the
 * {@code ADMIN_USERNAME} / {@code ADMIN_INITIAL_PASSWORD} environment
 * variables are missing, or the password does not meet the strength policy.
 *
 * <p>Messages are safe to show to an operator and to write to a log: they
 * describe the rule that failed and never contain the password itself.
 */
public class AdminSetupException extends SmartCityException {

    public AdminSetupException(String message) {
        super(message);
    }

    public AdminSetupException(String message, Throwable cause) {
        super(message, cause);
    }
}
