package com.invex.employees.domain;

public final class EmployeeConstraints {
    public static final int MAX_BATCH_SIZE = 100;
    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_SEX_LENGTH = 20;
    public static final int MAX_POSITION_LENGTH = 120;
    public static final int MIN_AGE = 0;
    public static final int MAX_AGE = 120;
    public static final String BIRTH_DATE_PATTERN = "dd-MM-yyyy";
    public static final String NON_BLANK_PATTERN = ".*\\S.*";

    private EmployeeConstraints() { }
}
