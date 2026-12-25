-- Works on both H2 and MySQL. The app runs this file every time it starts.

CREATE TABLE IF NOT EXISTS accounts (
    id       VARCHAR(20) PRIMARY KEY,
    role     VARCHAR(10) NOT NULL,
    name     VARCHAR(60) NOT NULL,
    email    VARCHAR(100) NOT NULL,
    phone    VARCHAR(20) NOT NULL,
    password VARCHAR(200) NOT NULL,
    photo    MEDIUMBLOB
);

CREATE TABLE IF NOT EXISTS students (
    id                VARCHAR(20) PRIMARY KEY,
    department        VARCHAR(40) NOT NULL,
    trimester         INT NOT NULL,
    completed_credits INT NOT NULL,
    cgpa              DECIMAL(3, 2) NOT NULL,
    wants_ta          BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (id) REFERENCES accounts (id)
);

CREATE TABLE IF NOT EXISTS faculty (
    id         VARCHAR(20) PRIMARY KEY,
    department VARCHAR(40) NOT NULL,
    post       VARCHAR(40) NOT NULL,
    FOREIGN KEY (id) REFERENCES accounts (id)
);

-- A student can be the TA of one section only, so ta_id is unique.
CREATE TABLE IF NOT EXISTS sections (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    course        VARCHAR(20) NOT NULL,
    title         VARCHAR(80) NOT NULL,
    name          VARCHAR(10) NOT NULL,
    class_time    VARCHAR(60) NOT NULL,
    student_count INT NOT NULL,
    ta_id         VARCHAR(20) UNIQUE,
    UNIQUE (course, name),
    FOREIGN KEY (ta_id) REFERENCES students (id)
);

-- Always one row: is TA selection open, and which faculty member picks the TAs.
CREATE TABLE IF NOT EXISTS ta_selection (
    id        INT PRIMARY KEY,
    is_open   BOOLEAN NOT NULL,
    picker_id VARCHAR(20),
    FOREIGN KEY (picker_id) REFERENCES faculty (id)
);
