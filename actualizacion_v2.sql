-- =====================================================================
-- OASIS AZUL - Actualización v2
-- Agrega: RF07 (Mantener Empleado) y RF08 (Transacción / Reservación)
--
-- Úsalo si YA habías importado database/oasis_azul.sql antes y no quieres
-- perder tus datos actuales. Impórtalo igual que el primero desde
-- phpMyAdmin (pestaña Importar) o con:
--   mysql -u root -p oasis_azul_db < database/actualizacion_v2.sql
-- =====================================================================

USE oasis_azul_db;

-- ---------------------------------------------------------------------
-- EMPLEADOS (RF07 - Mantener Empleado)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS empleados (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    puesto VARCHAR(100) NOT NULL,
    hotel_id INT NOT NULL,
    telefono VARCHAR(30) NOT NULL,
    email VARCHAR(150) DEFAULT '',
    fecha_contratacion DATE DEFAULT NULL,
    FOREIGN KEY (hotel_id) REFERENCES hoteles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- RESERVACIONES (RF08 - Transacción)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS reservaciones (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id INT NOT NULL,
    habitacion_id INT NOT NULL,
    fecha_entrada DATE NOT NULL,
    fecha_salida DATE NOT NULL,
    huespedes INT NOT NULL DEFAULT 1,
    noches INT NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'pendiente',
    fecha_creacion DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE CASCADE,
    FOREIGN KEY (habitacion_id) REFERENCES habitaciones(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- DATOS DE EJEMPLO
-- ---------------------------------------------------------------------
INSERT INTO empleados (nombre, puesto, hotel_id, telefono, email, fecha_contratacion) VALUES
('Lucía Fernández Reyes', 'Recepcionista', 1, '869-100-1011', 'lucia.fernandez@oasisazul.mx', '2023-03-01'),
('Marco Torres Salinas', 'Guía de pozas', 1, '869-100-1012', 'marco.torres@oasisazul.mx', '2022-11-15'),
('Diana Ibarra Cano', 'Recepcionista', 2, '656-200-2021', 'diana.ibarra@oasisazul.mx', '2024-01-10'),
('Héctor Ramos Villa', 'Guía de dunas', 2, '656-200-2022', 'hector.ramos@oasisazul.mx', '2023-06-20'),
('Sofía Nájera Guel', 'Ama de llaves', 3, '878-300-3031', 'sofia.najera@oasisazul.mx', '2023-09-05');

-- Una reservación de ejemplo para el cliente de prueba (huesped@correo.com, id=1)
INSERT INTO reservaciones (cliente_id, habitacion_id, fecha_entrada, fecha_salida, huespedes, noches, total, estado) VALUES
(1, 1, '2026-08-10', '2026-08-13', 2, 3, 7350.00, 'confirmada');
