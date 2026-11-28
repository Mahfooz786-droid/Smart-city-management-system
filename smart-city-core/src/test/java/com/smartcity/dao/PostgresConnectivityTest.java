package com.smartcity.dao;

import com.smartcity.config.DatabaseConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Live database connectivity test against a real PostgreSQL / Supabase instance.
 *
 * <p>It is skipped unless a JDBC URL is supplied, so `mvn test` stays fast and
 * offline-safe for graders and CI. Run it against your Supabase project with:
 *
 * <pre>
 * mvn -pl smart-city-core test -Dtest=PostgresConnectivityTest \
 *     -Dtest.db.postgres.url="jdbc:postgresql://db.&lt;ref&gt;.supabase.co:5432/postgres" \
 *     -Dtest.db.postgres.user="postgres.&lt;ref&gt;" \
 *     -Dtest.db.postgres.password="&lt;password&gt;"
 * </pre>
 */
@EnabledIfSystemProperty(named = "test.db.postgres.url", matches = ".+")
class PostgresConnectivityTest {

    private DatabaseConfig db;

    @BeforeEach
    void connect() {
        db = new DatabaseConfig(
                System.getProperty("test.db.postgres.url"),
                System.getProperty("test.db.postgres.user", "postgres"),
                System.getProperty("test.db.postgres.password", ""));
        assertThat(db.testConnection()).as("database must be reachable").isTrue();
    }

    @Test
    @DisplayName("schema + seed apply cleanly on PostgreSQL and the cascade works")
    void schemaSeedAndCascadeOnRealPostgres() throws Exception {
        DatabaseInitializer initializer = new DatabaseInitializer(db);
        initializer.runScript("com/smartcity/schema.sql");
        initializer.runScript("com/smartcity/seed.sql");

        try (Connection con = db.openConnection(); Statement st = con.createStatement()) {
            assertThat(scalar(st, "SELECT COUNT(*) FROM citizens")).isEqualTo(5);
            assertThat(scalar(st, "SELECT COUNT(*) FROM services")).isEqualTo(6);
            assertThat(scalar(st, "SELECT COUNT(*) FROM complaints")).isEqualTo(5);
            assertThat(scalar(st, "SELECT COUNT(*) FROM feedback")).isEqualTo(4);

            // Identity column must keep incrementing after the explicit seed ids.
            st.executeUpdate("INSERT INTO citizens (name, email, phone, password_hash, address) "
                    + "VALUES ('Cascade Test', 'cascade@example.com', '9999999999', 'x', 'Test Street')");
            int newId = scalar(st, "SELECT citizen_id FROM citizens WHERE email = 'cascade@example.com'");
            assertThat(newId).isGreaterThan(5);

            // ON DELETE CASCADE: feedback + complaints of that citizen disappear.
            st.executeUpdate("INSERT INTO feedback (citizen_id, rating, comment) "
                    + "VALUES (" + newId + ", 5, 'temporary')");
            st.executeUpdate("DELETE FROM citizens WHERE citizen_id = " + newId);
            assertThat(scalar(st, "SELECT COUNT(*) FROM feedback WHERE citizen_id = " + newId)).isZero();

            // The reporting view used by the dashboard must exist.
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM v_complaint_summary")) {
                assertThat(rs.next()).isTrue();
            }

            st.executeUpdate("DELETE FROM citizens WHERE email = 'cascade@example.com'");
        }
    }

    private static int scalar(Statement st, String sql) throws Exception {
        try (ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
