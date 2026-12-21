package com.ecoloop.backend.schema;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class SchemaMigrationIntegrationTest {

    private static final List<String> MIGRATED_TABLES = List.of(
            "USERS",
            "COLLECTOR_PROFILES",
            "WASTE_REPORTS",
            "REPORT_IMAGES",
            "REPORT_STATUS_HISTORY",
            "TASKS",
            "TASK_PROOFS",
            "ECOPOINTS_LEDGER",
            "WALLET_TRANSACTIONS",
            "PAYMENTS",
            "NOTIFICATIONS",
            "COMPLAINTS",
            "REFRESH_TOKENS",
            "PASSWORD_RESET_TOKENS"
    );

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private Flyway flyway;

    @Test
    void flywayAppliesAllMigrationsToAFreshDatabase() {
        assertThat(flyway.info().applied())
                .extracting(migration -> migration.getVersion().getVersion())
                .containsExactly("1", "2", "3", "4");
        MIGRATED_TABLES.forEach(this::assertTableExists);
        assertColumnExists("USERS", "ADDRESS");
        assertColumnExists("USERS", "CITY");
        assertColumnExists("USERS", "AVATAR_URL");
    }

    @Test
    void migrationCreatesRequiredLookupIndexes() {
        assertIndexExists("idx_waste_reports_location");
        assertIndexExists("idx_waste_reports_status_created");
        assertIndexExists("idx_waste_reports_reporter_created");
        assertIndexExists("idx_tasks_collector_status");
    }

    private void assertTableExists(String tableName) {
        Integer tableCount = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM INFORMATION_SCHEMA.TABLES
                        WHERE UPPER(TABLE_SCHEMA) = 'PUBLIC' AND UPPER(TABLE_NAME) = ?
                        """,
                Integer.class,
                tableName
        );
        assertThat(tableCount)
                .as("expected V1 table %s to be created", tableName)
                .isEqualTo(1);
    }

    private void assertIndexExists(String indexName) {
        Integer indexCount = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM INFORMATION_SCHEMA.INDEXES
                        WHERE UPPER(INDEX_SCHEMA) = 'PUBLIC' AND UPPER(INDEX_NAME) = ?
                        """,
                Integer.class,
                indexName.toUpperCase()
        );
        assertThat(indexCount)
                .as("expected V1 index %s to be created", indexName)
                .isEqualTo(1);
    }

    private void assertColumnExists(String tableName, String columnName) {
        Integer columnCount = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM INFORMATION_SCHEMA.COLUMNS
                        WHERE UPPER(TABLE_SCHEMA) = 'PUBLIC'
                          AND UPPER(TABLE_NAME) = ?
                          AND UPPER(COLUMN_NAME) = ?
                        """,
                Integer.class,
                tableName,
                columnName
        );
        assertThat(columnCount)
                .as("expected column %s.%s to exist", tableName, columnName)
                .isEqualTo(1);
    }
}
