package com.smartcity.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link DatabaseConfig}: environment defaults, PostgreSQL /
 * Supabase URL normalisation, TLS enforcement and credential handling.
 */
class DatabaseConfigTest {

    @Test
    @DisplayName("a libpq postgres:// URI is converted to a JDBC URL")
    void normalisesPostgresUri() {
        String jdbc = DatabaseConfig.normaliseUrl(
                "postgresql://postgres.ref:secret@aws-0-ap-south-1.pooler.supabase.com:6543/postgres");

        assertThat(jdbc).startsWith("jdbc:postgresql://aws-0-ap-south-1.pooler.supabase.com:6543/postgres");
    }

    @Test
    @DisplayName("an already-JDBC URL is passed through untouched")
    void leavesJdbcUrlUnchanged() {
        String url = "jdbc:postgresql://localhost:5432/smart_city";

        assertThat(DatabaseConfig.normaliseUrl(url)).isEqualTo(url);
    }

    @Test
    @DisplayName("user and password are extracted from a pasted Supabase URI")
    void extractsCredentialsFromUri() {
        String[] credentials = DatabaseConfig.credentialsFromUri(
                "postgresql://postgres.nvqfezxhlvesomgaqlbn:p%40ssw0rd@db.nvqfezxhlvesomgaqlbn.supabase.co:5432/postgres");

        assertThat(credentials[0]).isEqualTo("postgres.nvqfezxhlvesomgaqlbn");
        assertThat(credentials[1]).isEqualTo("p@ssw0rd"); // percent-decoded
    }

    @Test
    @DisplayName("TLS is forced for a remote PostgreSQL host")
    void forcesTlsForRemoteHost() {
        String secured = DatabaseConfig.enforceTlsForRemoteHost(
                "jdbc:postgresql://db.example.com:5432/postgres");

        assertThat(secured).endsWith("sslmode=require");
    }

    @Test
    @DisplayName("TLS is appended with & when the URL already has parameters")
    void forcesTlsWithExistingQueryString() {
        String secured = DatabaseConfig.enforceTlsForRemoteHost(
                "jdbc:postgresql://db.example.com:5432/postgres?applicationName=smartcity");

        assertThat(secured).contains("?applicationName=smartcity").endsWith("&sslmode=require");
    }

    @Test
    @DisplayName("an explicit sslmode is never overwritten")
    void keepsExplicitSslMode() {
        String url = "jdbc:postgresql://db.example.com:5432/postgres?sslmode=disable";

        assertThat(DatabaseConfig.enforceTlsForRemoteHost(url)).isEqualTo(url);
    }

    @Test
    @DisplayName("a localhost URL keeps its development sslmode=prefer")
    void localhostIsNotForcedToTls() {
        String url = "jdbc:postgresql://localhost:5432/smart_city";

        assertThat(DatabaseConfig.enforceTlsForRemoteHost(url)).isEqualTo(url);
    }

    @Test
    @DisplayName("the default constructor yields a PostgreSQL configuration")
    void defaultConstructorIsPostgres() {
        DatabaseConfig config = new DatabaseConfig();

        assertThat(config.getUrl()).startsWith("jdbc:postgresql://");
        assertThat(config.getUser()).isNotBlank();
    }

    @Test
    @DisplayName("describeTarget never leaks the password")
    void describeTargetHidesCredentials() {
        DatabaseConfig config = new DatabaseConfig(
                "jdbc:postgresql://db.nvqfezxhlvesomgaqlbn.supabase.co:5432/postgres?sslmode=require",
                "postgres", "super-secret");

        assertThat(config.describeTarget())
                .isEqualTo("db.nvqfezxhlvesomgaqlbn.supabase.co:5432/postgres")
                .doesNotContain("super-secret");
    }

    @Test
    @DisplayName("Supabase hosts are recognised")
    void detectsSupabaseHost() {
        DatabaseConfig supabase = new DatabaseConfig(
                "jdbc:postgresql://aws-0-ap-south-1.pooler.supabase.com:6543/postgres", "u", "p");
        DatabaseConfig local = new DatabaseConfig(
                "jdbc:postgresql://localhost:5432/smart_city", "u", "p");

        assertThat(supabase.isSupabase()).isTrue();
        assertThat(local.isSupabase()).isFalse();
    }
}
