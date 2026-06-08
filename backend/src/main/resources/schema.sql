CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    rut BIGINT NOT NULL,
    dv VARCHAR(1) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    correo_electronico VARCHAR(150) NOT NULL,
    contrasena VARCHAR(255) NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP,
    CONSTRAINT uk_users_rut UNIQUE (rut),
    CONSTRAINT uk_users_correo UNIQUE (correo_electronico)
);
