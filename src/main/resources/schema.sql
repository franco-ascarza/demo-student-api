CREATE TABLE IF NOT EXISTS students (
  id        VARCHAR(4) PRIMARY KEY,
  name      VARCHAR(100) NOT NULL,
  surname   VARCHAR(100) NOT NULL,
  status    VARCHAR(16)  NOT NULL,
  age       INT          NOT NULL
);