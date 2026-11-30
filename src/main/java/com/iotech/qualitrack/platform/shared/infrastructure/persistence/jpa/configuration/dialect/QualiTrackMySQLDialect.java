package com.iotech.qualitrack.platform.shared.infrastructure.persistence.jpa.configuration.dialect;

import org.hibernate.dialect.MySQLDialect;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolutionInfo;
import org.hibernate.type.descriptor.jdbc.JdbcType;

import java.util.Collection;

/**
 * QualiTrack MySQL Dialect
 * @summary
 * MySQL dialect that renders no CHECK constraint for the values of an enum column.
 *
 * <p>Configured with {@code spring.jpa.properties.hibernate.dialect}; it keeps the server version that
 * Hibernate detects from the connection. See {@link EnumCheckConditions}.</p>
 *
 * @since 2.2.1
 */
public class QualiTrackMySQLDialect extends MySQLDialect {

    public QualiTrackMySQLDialect() {
        super();
    }

    public QualiTrackMySQLDialect(DialectResolutionInfo info) {
        super(info);
    }

    @Override
    public String getCheckCondition(String columnName, Class<? extends Enum<?>> enumType) {
        return EnumCheckConditions.NONE;
    }

    @Override
    public String getCheckCondition(String columnName, String[] values) {
        return EnumCheckConditions.NONE;
    }

    @Override
    public String getCheckCondition(String columnName, long min, long max) {
        return EnumCheckConditions.NONE;
    }

    @Override
    public String getCheckCondition(String columnName, long[] values) {
        return EnumCheckConditions.NONE;
    }

    @Override
    public String getCheckCondition(String columnName, Long[] values) {
        return EnumCheckConditions.NONE;
    }

    @Override
    public String getCheckCondition(String columnName, Collection<?> values, JdbcType jdbcType) {
        return EnumCheckConditions.NONE;
    }
}
