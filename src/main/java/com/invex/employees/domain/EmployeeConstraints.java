package com.invex.employees.domain;

/** Shared employee limits used by persistence, validation, and API documentation. */
public final class EmployeeConstraints {
    /** Maximum employees accepted by one POST request. */
    public static final int MAX_BATCH_SIZE = 100;
    public static final String DEFAULT_PAGE = "0";
    public static final String DEFAULT_PAGE_SIZE = "20";
    public static final int MAX_PAGE_SIZE = 100;
    /** Maximum length of each given name and surname. */
    public static final int MAX_NAME_LENGTH = 100;
    /** Maximum length of the sex field. */
    public static final int MAX_SEX_LENGTH = 20;
    /** Maximum length of the position field. */
    public static final int MAX_POSITION_LENGTH = 120;
    /** Minimum accepted employee age, in years. */
    public static final int MIN_AGE = 0;
    /** Maximum accepted employee age, in years. */
    public static final int MAX_AGE = 120;
    /** External JSON format for birth dates. */
    public static final String BIRTH_DATE_PATTERN = "dd-MM-yyyy";
    /** Rejects values containing only whitespace during partial updates. */
    public static final String NON_BLANK_PATTERN = ".*\\S.*";
    /** Canonical 36-character UUID accepted in employee resource paths. */
    public static final String UUID_PATTERN = "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}";

    private EmployeeConstraints() { }
}
