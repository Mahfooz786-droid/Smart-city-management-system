package com.smartcity.security;

/**
 * The project's single password-strength policy.
 *
 * <p>Used by {@link com.smartcity.service.Validator} for citizen registration and
 * password changes, and by {@link com.smartcity.service.AdminBootstrap} for the
 * first administrator. Keeping it in one place means the rules cannot drift
 * between the two front-ends.
 *
 * <p>Rules:
 * <ul>
 *   <li>at least {@value #MIN_LENGTH_CITIZEN} characters for citizens and
 *       {@value #MIN_LENGTH_ADMIN} for administrators;</li>
 *   <li>contains an uppercase letter, a lowercase letter, a digit and a symbol;</li>
 *   <li>is not built from a well-known word — the check is fragment based, so
 *       the obvious defaults and their numbered variants are all rejected.</li>
 * </ul>
 *
 * <p>The check returns a human-readable reason instead of throwing, so callers
 * can wrap it in the exception their layer already uses (a
 * {@code ValidationException} for citizens, an {@code AdminSetupException} for
 * bootstrap). Messages never echo the password.
 */
public final class PasswordPolicy {

    /** Minimum length for a citizen account. */
    public static final int MIN_LENGTH_CITIZEN = 10;

    /** Minimum length for an administrator account. */
    public static final int MIN_LENGTH_ADMIN = 12;

    /**
     * Fragments that make a password guessable regardless of length. Matching is
     * case-insensitive and substring-based, so a padded-out variant such as
     * "MyCorpAdmin2024!" is caught as well as the bare word.
     */
    private static final String[] FORBIDDEN_FRAGMENTS = {
            "password", "passw0rd", "admin", "administrator", "qwerty", "letmein",
            "welcome", "iloveyou", "monkey", "dragon", "changeme", "football",
            "baseball", "superman", "trustno1", "sunshine", "principal"
    };

    /** Exact values (after trimming/lower-casing) that are always rejected. */
    private static final String[] FORBIDDEN_EXACT = {
            "12345678", "123456789", "1234567890", "11111111", "00000000",
            "abcdefgh", "aaaaaaaa", "abc12345", "iloveyou1", "letmein1",
            "qwerty123", "welcome1", "sunshine1", "monkey123", "dragon123",
            "football1", "baseball1", "superman1", "trustno1", "changeme1"
    };

    private PasswordPolicy() {}

    /**
     * @return {@code null} when the password satisfies the policy, otherwise a
     *         short reason suitable for a user-facing message (never the password)
     */
    public static String weakness(String password, int minLength) {
        if (password == null || password.isEmpty()) {
            return "is required.";
        }
        if (password.length() < minLength) {
            return "must be at least " + minLength + " characters long.";
        }
        boolean upper = false, lower = false, digit = false, symbol = false;
        for (char c : password.toCharArray()) {
            if (Character.isWhitespace(c)) {
                return "must not contain spaces.";
            }
            if (Character.isUpperCase(c)) upper = true;
            else if (Character.isLowerCase(c)) lower = true;
            else if (Character.isDigit(c)) digit = true;
            else symbol = true;
        }
        if (!upper) return "must include an uppercase letter.";
        if (!lower) return "must include a lowercase letter.";
        if (!digit) return "must include a digit.";
        if (!symbol) return "must include a symbol.";
        if (isCommon(password)) {
            return "is too common — choose a password that is not a well-known word or sequence.";
        }
        return null;
    }

    /** Convenience for callers that only need a yes/no answer. */
    public static boolean isStrong(String password, int minLength) {
        return weakness(password, minLength) == null;
    }

    /**
     * @return {@code true} when the password contains a well-known fragment or
     *         equals a well-known default
     */
    public static boolean isCommon(String password) {
        if (password == null) {
            return false;
        }
        String lower = password.trim().toLowerCase();
        for (String exact : FORBIDDEN_EXACT) {
            if (lower.equals(exact)) {
                return true;
            }
        }
        for (String fragment : FORBIDDEN_FRAGMENTS) {
            if (lower.contains(fragment)) {
                return true;
            }
        }
        return false;
    }

    /** Policy text for READMEs, tooltips and error messages. */
    public static String describe(int minLength) {
        return "at least " + minLength + " characters with an uppercase letter, a lowercase letter, " +
               "a digit, a symbol, and not a commonly used password";
    }
}
