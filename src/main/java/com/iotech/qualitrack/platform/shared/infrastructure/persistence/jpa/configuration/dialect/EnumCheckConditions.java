package com.iotech.qualitrack.platform.shared.infrastructure.persistence.jpa.configuration.dialect;

/**
 * Enum Check Conditions
 * @summary
 * Why the QualiTrack dialects render no CHECK constraint for the values of an enum column.
 *
 * <p>Hibernate asks the dialect for {@code CHECK (column IN (...))} on the names of an enum, mapped
 * with {@code @Enumerated(EnumType.STRING)} or with an {@code AttributeConverter}, and for
 * {@code CHECK (column BETWEEN 0 AND n)} on its ordinal. {@code ddl-auto=update} never changes a
 * constraint it created, so a value added to the enum later is refused by every database created
 * before: platform 2.2.0 added DEVIATION_ALERT_RECURRED and ALERT_RECURRED and the alerts that recur
 * could not be saved. The enums already validate their values in the domain, so the columns go
 * without these constraints; the ones databases already have are dropped by a migration.</p>
 *
 * @since 2.2.1
 */
final class EnumCheckConditions {

    /** What the dialects return instead of a condition: Hibernate then adds no constraint. */
    static final String NONE = null;

    private EnumCheckConditions() {
    }
}
