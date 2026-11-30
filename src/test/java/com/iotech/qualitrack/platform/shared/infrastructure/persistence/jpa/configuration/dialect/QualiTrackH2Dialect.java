package com.iotech.qualitrack.platform.shared.infrastructure.persistence.jpa.configuration.dialect;

import org.hibernate.dialect.H2Dialect;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolutionInfo;
import org.hibernate.type.descriptor.jdbc.JdbcType;

import java.util.Collection;

/**
 * H2 dialect of the tests that, like {@link QualiTrackMySQLDialect}, renders no CHECK constraint for
 * the values of an enum column, so the schema of the tests matches the one of MySQL.
 */
public class QualiTrackH2Dialect extends H2Dialect {

    public QualiTrackH2Dialect() {
        super();
    }

    public QualiTrackH2Dialect(DialectResolutionInfo info) {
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
