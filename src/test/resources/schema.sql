CREATE TABLE docentes (
    id           SERIAL PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL,
    especialidad VARCHAR(100) NOT NULL
);

CREATE TABLE estudiantes (
    id       SERIAL PRIMARY KEY,
    nombre   VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    email    VARCHAR(150) NOT NULL UNIQUE CHECK (email LIKE '%@%')
);

CREATE TABLE materias (
    id       SERIAL PRIMARY KEY,
    nombre   VARCHAR(100) NOT NULL,
    creditos INTEGER NOT NULL CHECK (creditos > 0)
);

CREATE TABLE grupos (
    id         SERIAL PRIMARY KEY,
    id_materia INTEGER NOT NULL REFERENCES materias(id),
    id_docente INTEGER NOT NULL REFERENCES docentes(id),
    aula       VARCHAR(50) NOT NULL,
    horario    VARCHAR(100) NOT NULL
);

CREATE TABLE inscripciones (
    id            SERIAL PRIMARY KEY,
    id_estudiante INTEGER NOT NULL REFERENCES estudiantes(id),
    id_grupo      INTEGER NOT NULL REFERENCES grupos(id),
    nota_final    REAL NOT NULL CHECK (nota_final >= 0.0 AND nota_final <= 5.0),
    estado        VARCHAR(50) NOT NULL
);