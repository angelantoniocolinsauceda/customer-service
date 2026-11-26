CREATE TABLE IF NOT EXISTS employees (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    middle_name VARCHAR(100),
    paternal_surname VARCHAR(100) NOT NULL,
    maternal_surname VARCHAR(100),
    age INT NOT NULL,
    sex VARCHAR(20) NOT NULL,
    birth_date DATE NOT NULL,
    position VARCHAR(120) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    active BOOLEAN NOT NULL
);
