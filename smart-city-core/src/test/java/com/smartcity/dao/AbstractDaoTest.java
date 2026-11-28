package com.smartcity.dao;

import com.smartcity.config.DatabaseConfig;
import org.junit.jupiter.api.BeforeEach;

/**
 * Base class for DAO and service integration tests backed by an in-memory H2
 * database running in PostgreSQL compatibility mode (overridable via {@code -Dtest.db.url=...}).
 */
public abstract class AbstractDaoTest {

    protected DatabaseConfig db;
    protected DatabaseInitializer initializer;

    @BeforeEach
    void initSchema() {
        String url = System.getProperty(
                "test.db.url",
                "jdbc:h2:mem:smart_city_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE"
        );
        String user = System.getProperty("test.db.user", "sa");
        String password = System.getProperty("test.db.password", "");
        db = new DatabaseConfig(url, user, password);
        initializer = new DatabaseInitializer(db);
        initializer.runScript("com/smartcity/schema.sql");
    }

    protected void loadSeedData() {
        initializer.runScript("com/smartcity/seed.sql");
    }
}
