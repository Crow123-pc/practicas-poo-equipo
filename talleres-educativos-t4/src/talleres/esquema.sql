-- Gestión de talleres educativos EF. H2 2.3.232 / SQL JDBC.
CREATE TABLE IF NOT EXISTS persona (
 tipo CHAR(1) NOT NULL CHECK(tipo IN ('P','D','E')), codigo VARCHAR(20) NOT NULL,
 nombre VARCHAR(100) NOT NULL, apellido VARCHAR(100) NOT NULL, dni CHAR(8) NOT NULL UNIQUE,
 edad INT, grado VARCHAR(60), area VARCHAR(100), especialidad VARCHAR(100),
 PRIMARY KEY(tipo,codigo), CHECK(edad IS NULL OR edad BETWEEN 1 AND 120)
);
-- Añade el dato a bases anteriores sin borrar participantes ni sus relaciones.
ALTER TABLE persona ADD COLUMN IF NOT EXISTS telefono VARCHAR(9) DEFAULT '' NOT NULL;
ALTER TABLE persona ADD CONSTRAINT IF NOT EXISTS ck_telefono
 CHECK(telefono = '' OR REGEXP_LIKE(telefono, '^[0-9]{9}$'));
CREATE TABLE IF NOT EXISTS tema(codigo VARCHAR(20) PRIMARY KEY,nombre VARCHAR(150) NOT NULL UNIQUE,descripcion VARCHAR(1000) NOT NULL);
CREATE TABLE IF NOT EXISTS taller(
 codigo VARCHAR(20) PRIMARY KEY,titulo VARCHAR(150) NOT NULL,descripcion VARCHAR(1000) NOT NULL,
 inicio TIMESTAMP NOT NULL,fin TIMESTAMP NOT NULL,cupo INT NOT NULL CHECK(cupo BETWEEN 1 AND 10000),
 tema_codigo VARCHAR(20) NOT NULL REFERENCES tema(codigo),docente_tipo CHAR(1) DEFAULT 'D' NOT NULL CHECK(docente_tipo='D'),docente_codigo VARCHAR(20) NOT NULL,
 expositor_tipo CHAR(1) DEFAULT 'E' NOT NULL CHECK(expositor_tipo='E'),expositor_codigo VARCHAR(20) NOT NULL,
 FOREIGN KEY(docente_tipo,docente_codigo) REFERENCES persona(tipo,codigo),FOREIGN KEY(expositor_tipo,expositor_codigo) REFERENCES persona(tipo,codigo),CHECK(inicio<fin)
);
CREATE TABLE IF NOT EXISTS inscripcion(
 taller_codigo VARCHAR(20) NOT NULL REFERENCES taller(codigo),participante_tipo CHAR(1) DEFAULT 'P' NOT NULL CHECK(participante_tipo='P'),participante_codigo VARCHAR(20) NOT NULL,
 asistencia VARCHAR(10) NOT NULL CHECK(asistencia IN ('PENDIENTE','PRESENTE','AUSENTE')),nota INT,
 PRIMARY KEY(taller_codigo,participante_codigo),FOREIGN KEY(participante_tipo,participante_codigo) REFERENCES persona(tipo,codigo),CHECK(nota IS NULL OR (nota BETWEEN 0 AND 20 AND asistencia='PRESENTE'))
);
CREATE TABLE IF NOT EXISTS agenda(taller_codigo VARCHAR(20) NOT NULL REFERENCES taller(codigo),orden INT NOT NULL CHECK(orden BETWEEN 1 AND 100),actividad VARCHAR(500) NOT NULL,PRIMARY KEY(taller_codigo,orden));
CREATE TABLE IF NOT EXISTS material(codigo VARCHAR(20) PRIMARY KEY,taller_codigo VARCHAR(20) NOT NULL REFERENCES taller(codigo),nombre VARCHAR(150) NOT NULL,recurso VARCHAR(500) NOT NULL);
CREATE TABLE IF NOT EXISTS pregunta(codigo VARCHAR(20) PRIMARY KEY,enunciado VARCHAR(500) NOT NULL,opcion_a VARCHAR(200) NOT NULL,opcion_b VARCHAR(200) NOT NULL,opcion_c VARCHAR(200) NOT NULL,correcta INT NOT NULL CHECK(correcta BETWEEN 1 AND 3));
CREATE TABLE IF NOT EXISTS pregunta_taller(taller_codigo VARCHAR(20) NOT NULL REFERENCES taller(codigo),pregunta_codigo VARCHAR(20) NOT NULL REFERENCES pregunta(codigo),PRIMARY KEY(taller_codigo,pregunta_codigo));
CREATE TABLE IF NOT EXISTS respuesta(taller_codigo VARCHAR(20) NOT NULL,participante_codigo VARCHAR(20) NOT NULL,pregunta_codigo VARCHAR(20) NOT NULL,alternativa INT NOT NULL CHECK(alternativa BETWEEN 1 AND 3),PRIMARY KEY(taller_codigo,participante_codigo,pregunta_codigo),FOREIGN KEY(taller_codigo,participante_codigo) REFERENCES inscripcion(taller_codigo,participante_codigo),FOREIGN KEY(taller_codigo,pregunta_codigo) REFERENCES pregunta_taller(taller_codigo,pregunta_codigo));
CREATE TABLE IF NOT EXISTS satisfaccion(taller_codigo VARCHAR(20) NOT NULL,participante_codigo VARCHAR(20) NOT NULL,puntuacion INT NOT NULL CHECK(puntuacion BETWEEN 1 AND 5),comentario VARCHAR(500) NOT NULL,PRIMARY KEY(taller_codigo,participante_codigo),FOREIGN KEY(taller_codigo,participante_codigo) REFERENCES inscripcion(taller_codigo,participante_codigo));
CREATE INDEX IF NOT EXISTS idx_grado ON persona(grado);
CREATE INDEX IF NOT EXISTS idx_taller_fecha ON taller(inicio);
