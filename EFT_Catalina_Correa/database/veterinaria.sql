CREATE DATABASE IF NOT EXISTS veterinaria;
USE veterinaria;

CREATE TABLE IF NOT EXISTS propietarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS mascotas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    edad INT NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    propietario_id INT NOT NULL,
    CONSTRAINT fk_mascota_propietario FOREIGN KEY (propietario_id)
        REFERENCES propietarios(id)
);

INSERT INTO propietarios (nombre, telefono)
SELECT 'Propietario de prueba', '912345678'
WHERE NOT EXISTS (SELECT 1 FROM propietarios WHERE nombre = 'Propietario de prueba');
