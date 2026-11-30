package com.iotech.qualitrack.platform.shared.infrastructure.persistence.jpa.configuration.dialect;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks that the schema Hibernate generates keeps no CHECK constraint on the enum columns, so a value
 * added to an enum later is not refused by a database created before (as DEVIATION_ALERT_RECURRED was).
 */
@SpringBootTest
class EnumColumnsSchemaTests {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void enumColumnsHaveNoCheckConstraint() {
        List<String> clauses = jdbcTemplate.queryForList(
                "SELECT CHECK_CLAUSE FROM INFORMATION_SCHEMA.CHECK_CONSTRAINTS "
                        + "WHERE CONSTRAINT_SCHEMA = SCHEMA()", String.class);

        assertThat(clauses)
                .as("CHECK constraints of the generated schema")
                .noneMatch(clause -> clause.contains("DEVIATION_ALERT_CREATED"))
                .noneMatch(clause -> clause.contains("ALERT_OPENED"))
                .noneMatch(clause -> clause.contains("OPERATIONAL"))
                .noneMatch(clause -> clause.contains("MONTHLY"))
                .noneMatch(clause -> clause.toUpperCase().contains("BETWEEN 0 AND"));
    }

    @Test
    void theEnumColumnsStillStoreTheirNames() {
        List<String> types = jdbcTemplate.queryForList(
                "SELECT DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS "
                        + "WHERE TABLE_SCHEMA = SCHEMA() AND LOWER(TABLE_NAME) = 'compliance_events' "
                        + "AND LOWER(COLUMN_NAME) = 'event_type'", String.class);

        assertThat(types).singleElement().satisfies(type -> assertThat(type).containsIgnoringCase("CHAR"));
    }
}
