package com.smartcity.config;

import com.smartcity.exception.DatabaseException;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;

/**
 * Loads database configuration from environment variables (with safe
 * development defaults) and produces JDBC connections.
 *
 * <p><b>Production database: Supabase (managed PostgreSQL).</b> The class also
 * works against any PostgreSQL 14+ server (local Docker, Neon, Railway, ...).
 *
 * <p><b>No credentials are hardcoded in this class.</b> The following
 * environment variables are consulted, in priority order:
 *
 * <ul>
 *   <li>{@code DB_URL} / {@code SUPABASE_DB_URL} – JDBC URL or a copy-pasted
 *       {@code postgresql://...} connection string</li>
 *   <li>{@code DB_USER} / {@code SUPABASE_DB_USER} – database user</li>
 *   <li>{@code DB_PASSWORD} / {@code SUPABASE_DB_PASSWORD} – database password</li>
 * </ul>
 *
 * Supabase hands out a URI of the form
 * {@code postgresql://postgres.<ref>:<password>@aws-0-<region>.pooler.supabase.com:6543/postgres}.
 * That URI can be pasted straight into {@code SUPABASE_DB_URL}: it is converted
 * to a JDBC URL, the user and password are extracted, and TLS is forced
 * (Supabase rejects unencrypted connections).
 *
 * <p>For local development, defaults of
 * {@code jdbc:postgresql://localhost:5432/smart_city} and the {@code postgres}
 * user are used ONLY if no env vars are set. Production deployments MUST set
 * the env vars.
 *
 * <p>An alternative constructor {@link #DatabaseConfig(String, String, String)}
 * is provided for unit tests and for the in-memory H2 test mode.
 */
public class DatabaseConfig {

    /**
     * Registers the PostgreSQL JDBC driver up front.
     *
     * <p>Inside Tomcat, {@code DriverManager} resolves drivers with the system
     * class loader, which cannot see {@code WEB-INF/lib}; relying on the JDBC 4
     * {@code ServiceLoader} auto-registration therefore fails at runtime with
     * "No suitable driver found". Loading the class explicitly pins it to this
     * application's class loader. The name is a string so the core module still
     * compiles and its H2 tests still run without the driver present.
     */
    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException ignored) {
            // Driver absent (e.g. an H2-only test run) - DriverManager will
            // still resolve whatever driver the classpath does provide.
        }
    }

    /** Local PostgreSQL fallback; only used when no environment variable is set. */
    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/smart_city?sslmode=prefer";
    private static final String DEFAULT_USER = "postgres";
    private static final String DEFAULT_PASSWORD = "";

    private final String url;
    private final String user;
    private final String password;

    /**
     * Production constructor. Reads from environment variables with safe
     * development defaults. The defaults are intentionally restrictive
     * (empty password) so missing env vars produce an obvious auth failure
     * rather than a silent success.
     */
    public DatabaseConfig() {
        this(
            firstNonBlank(System.getenv("DB_URL"), System.getenv("SUPABASE_DB_URL"), DEFAULT_URL),
            firstNonBlank(System.getenv("DB_USER"), System.getenv("SUPABASE_DB_USER"), DEFAULT_USER),
            firstNonBlank(System.getenv("DB_PASSWORD"), System.getenv("SUPABASE_DB_PASSWORD"), DEFAULT_PASSWORD)
        );
    }

    /**
     * Test / explicit constructor. Used by the DAO test base to inject an H2
     * in-memory URL, or by callers that already have a known connection profile.
     */
    public DatabaseConfig(String url, String user, String password) {
        Objects.requireNonNull(url, "DB url must not be null");
        // A raw postgres:// URI may be supplied here too (e.g. from a test harness).
        String normalisedUrl = normaliseUrl(url);
        String resolvedUser = user;
        String resolvedPassword = password == null ? "" : password;
        if (!normalisedUrl.equals(url) && isBlank(user)) {
            // Extracted from the URI when the caller only passed the URI.
            String[] credentials = credentialsFromUri(url);
            resolvedUser = credentials[0];
            resolvedPassword = credentials[1];
        }
        this.url = enforceTlsForRemoteHost(normalisedUrl);
        this.user = Objects.requireNonNull(resolvedUser, "DB user must not be null");
        this.password = resolvedPassword;
    }

    public String getUrl() { return url; }
    public String getUser() { return user; }
    public String getPassword() { return password; }

    /**
     * Human-readable connection target for UI status labels and health checks.
     * Never contains the password.
     */
    public String describeTarget() {
        try {
            String stripped = url.replaceFirst("^jdbc:", "");
            URI uri = URI.create(stripped);
            String host = uri.getHost() == null ? "localhost" : uri.getHost();
            String port = uri.getPort() > 0 ? ":" + uri.getPort() : "";
            String path = uri.getPath() == null ? "" : uri.getPath().replaceFirst("^/", "");
            return host + port + (path.isEmpty() ? "" : "/" + path);
        } catch (IllegalArgumentException e) {
            return "database";
        }
    }

    /** True when the configured URL points at a Supabase host. */
    public boolean isSupabase() {
        return url.contains("supabase.co") || url.contains("supabase.com");
    }

    /**
     * Opens a fresh JDBC connection. The caller is responsible for closing it
     * (almost always via try-with-resources).
     *
     * @throws DatabaseException if the underlying driver cannot establish a
     *                           connection. The original {@link SQLException} is
     *                           preserved as the cause so callers can log details.
     */
    public Connection openConnection() throws DatabaseException {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            // Never log the password or URL containing credentials.
            throw new DatabaseException("Unable to establish database connection.", e);
        }
    }

    /**
     * Lightweight connectivity probe used by health checks and UI status
     * indicators. Never exposes credentials or throws on unreachable DB.
     *
     * @return {@code true} if a connection can be opened and validated within 5 seconds
     */
    public boolean testConnection() {
        try (Connection con = DriverManager.getConnection(url, user, password)) {
            return con != null && con.isValid(5);
        } catch (SQLException e) {
            return false;
        }
    }

    // ------------------------------------------------------------------
    // URL helpers
    // ------------------------------------------------------------------

    /**
     * Converts a libpq-style {@code postgres://} / {@code postgresql://} URI into
     * a JDBC URL, <b>removing the embedded credentials</b> so the password never
     * travels inside the URL (it is passed to the driver separately). Anything
     * else (already-JDBC, H2) is returned unchanged.
     */
    static String normaliseUrl(String raw) {
        String trimmed = raw.trim();
        if (trimmed.startsWith("jdbc:") || trimmed.isEmpty()) {
            return trimmed;
        }
        if (!trimmed.startsWith("postgres://") && !trimmed.startsWith("postgresql://")) {
            return trimmed;
        }
        try {
            URI uri = URI.create(trimmed);
            StringBuilder out = new StringBuilder("jdbc:postgresql://").append(uri.getHost());
            if (uri.getPort() > 0) {
                out.append(':').append(uri.getPort());
            }
            String path = uri.getPath() == null ? "" : uri.getPath();
            out.append(path.isEmpty() ? "/postgres" : path);
            if (uri.getQuery() != null && !uri.getQuery().isEmpty()) {
                out.append('?').append(uri.getQuery());
            }
            return out.toString();
        } catch (IllegalArgumentException e) {
            // Fallback for unusual characters: drop the user:password@ segment only.
            return "jdbc:" + trimmed.replaceFirst("://[^/@]*@", "://");
        }
    }

    /** Extracts {@code [user, password]} from a libpq-style URI; blanks if absent. */
    static String[] credentialsFromUri(String raw) {
        try {
            String stripped = raw.trim().replaceFirst("^jdbc:", "");
            URI uri = URI.create(stripped);
            String userInfo = uri.getUserInfo();
            if (userInfo == null || userInfo.isEmpty()) {
                return new String[]{"", ""};
            }
            int colon = userInfo.indexOf(':');
            if (colon < 0) {
                return new String[]{decode(userInfo), ""};
            }
            return new String[]{decode(userInfo.substring(0, colon)), decode(userInfo.substring(colon + 1))};
        } catch (IllegalArgumentException e) {
            return new String[]{"", ""};
        }
    }

    /**
     * Supabase (and every hosted PostgreSQL) requires TLS. If a remote
     * PostgreSQL URL carries no {@code sslmode}, append {@code sslmode=require}
     * so a pasted URL cannot silently fall back to plaintext.
     */
    static String enforceTlsForRemoteHost(String url) {
        if (!url.startsWith("jdbc:postgresql:")) {
            return url;
        }
        if (url.contains("sslmode=")) {
            return url;
        }
        String lower = url.toLowerCase();
        if (lower.contains("://localhost") || lower.contains("://127.0.0.1") || lower.contains("://[::1]")) {
            return url;
        }
        return url + (url.contains("?") ? "&" : "?") + "sslmode=require";
    }

    private static String decode(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return value;
        }
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (!isBlank(value)) {
                return value;
            }
        }
        return "";
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
