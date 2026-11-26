INSERT INTO employees (id, first_name, middle_name, paternal_surname, maternal_surname,
                       age, sex, birth_date, position, created_at, active)
VALUES ('11111111-1111-4111-8111-111111111111', 'Ana', 'Maria', 'Garcia', 'Lopez',
        30, 'FEMALE', '1996-05-10', 'Engineer', CURRENT_TIMESTAMP, TRUE);

INSERT INTO employees (id, first_name, middle_name, paternal_surname, maternal_surname,
                       age, sex, birth_date, position, created_at, active)
VALUES ('22222222-2222-4222-8222-222222222222', 'Luis', NULL, 'Lopez', 'Martinez',
        40, 'MALE', '1986-03-20', 'Manager', CURRENT_TIMESTAMP, TRUE);

INSERT INTO employees (id, first_name, middle_name, paternal_surname, maternal_surname,
                       age, sex, birth_date, position, created_at, active)
VALUES ('33333333-3333-4333-8333-333333333333', 'Sofia', 'Elena', 'Ramirez', NULL,
        27, 'FEMALE', '1999-07-12', 'Analyst', CURRENT_TIMESTAMP, FALSE);
