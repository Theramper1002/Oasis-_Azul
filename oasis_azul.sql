-- =====================================================================
-- OASIS AZUL - Base de datos (XAMPP / MySQL)
-- Importar este archivo desde phpMyAdmin o con:
--   mysql -u root -p < oasis_azul.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS oasis_azul_db
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE oasis_azul_db;

-- ---------------------------------------------------------------------
-- CLIENTES (login de huéspedes)
-- ---------------------------------------------------------------------
CREATE TABLE clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    pais VARCHAR(100) NOT NULL,
    telefono VARCHAR(30) NOT NULL,
    fecha_alta DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- ADMINISTRADORES (login del panel de administración)
-- ---------------------------------------------------------------------
CREATE TABLE administradores (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nombre VARCHAR(150) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- DESTINOS (secciones "Experiencias")
-- ---------------------------------------------------------------------
CREATE TABLE destinos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    region VARCHAR(150) NOT NULL,
    descripcion TEXT NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    temporada VARCHAR(50) NOT NULL,
    imagen VARCHAR(255) DEFAULT ''
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- HOTELES
-- ---------------------------------------------------------------------
CREATE TABLE hoteles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    ciudad VARCHAR(100) NOT NULL,
    region VARCHAR(100) NOT NULL,
    direccion VARCHAR(255) DEFAULT '',
    telefono VARCHAR(30) NOT NULL,
    descripcion TEXT,
    imagen VARCHAR(255) DEFAULT ''
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- HABITACIONES (pertenecen a un hotel)
-- ---------------------------------------------------------------------
CREATE TABLE habitaciones (
    id INT AUTO_INCREMENT PRIMARY KEY,
    hotel_id INT NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    capacidad INT NOT NULL,
    camas INT NOT NULL,
    precio DECIMAL(10,2) NOT NULL DEFAULT 0,
    descripcion VARCHAR(255) DEFAULT '',
    imagen VARCHAR(255) DEFAULT '',
    FOREIGN KEY (hotel_id) REFERENCES hoteles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- SERVICIOS (pertenecen a un hotel)
-- ---------------------------------------------------------------------
CREATE TABLE servicios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    hotel_id INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255) DEFAULT '',
    icono VARCHAR(50) DEFAULT '',
    FOREIGN KEY (hotel_id) REFERENCES hoteles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- EMPLEADOS (RF07 - Mantener Empleado)
-- ---------------------------------------------------------------------
CREATE TABLE empleados (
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
CREATE TABLE reservaciones (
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

-- =====================================================================
-- DATOS DE EJEMPLO
-- =====================================================================

-- Administrador por defecto -> usuario: admin | password: admin123
-- (cambia esta contraseña antes de usar el sistema en un entorno real)
INSERT INTO administradores (usuario, password, nombre) VALUES
('admin', 'admin123', 'Administrador Oasis Azul');

-- Cliente de prueba -> email: huesped@correo.com | password: cliente123
INSERT INTO clientes (nombre, email, password, pais, telefono) VALUES
('Huésped de Prueba', 'huesped@correo.com', 'cliente123', 'México', '844-100-2000');

-- Destinos: oasis y paisajes del norte de México
INSERT INTO destinos (nombre, region, descripcion, categoria, temporada, imagen) VALUES
('Poza Turquesa de Cuatro Ciénegas', 'Coahuila', 'Manantiales de agua color turquesa en pleno desierto, rodeados de dunas de yeso blanco.', 'Oasis natural', 'Todo el año', 'poza-turquesa'),
('Dunas de Samalayuca', 'Chihuahua', 'Un mar de dunas doradas que cambia de color con la luz del atardecer.', 'Desierto', 'Octubre - Marzo', 'dunas-samalayuca'),
('Sierra del Carmen', 'Coahuila', 'Cañones y bosques de encino que se asoman sobre el desierto chihuahuense.', 'Montaña', 'Marzo - Mayo', 'sierra-carmen'),
('Palmar de La Poza Azul', 'Nuevo León', 'Un palmar escondido entre montañas áridas, alimentado por un manantial subterráneo.', 'Oasis natural', 'Todo el año', 'palmar-poza-azul');

-- Hoteles
INSERT INTO hoteles (nombre, ciudad, region, direccion, telefono, descripcion, imagen) VALUES
('Hotel Oasis Azul Cuatro Ciénegas', 'Cuatro Ciénegas', 'Coahuila', 'Camino a las Pozas s/n', '869-100-1010', 'Alojamiento boutique frente a las pozas turquesa, con arquitectura de adobe y palma.', 'hotel-cuatro-cienegas'),
('Refugio Dunas Doradas', 'Samalayuca', 'Chihuahua', 'Carretera Panamericana Km 42', '656-200-2020', 'Cabañas de piedra con vista directa a las dunas, ideales para observar las estrellas.', 'hotel-dunas'),
('Posada Sierra del Carmen', 'Ocampo', 'Coahuila', 'Ejido La Fragua', '878-300-3030', 'Posada de montaña rodeada de cañones, punto de partida para senderismo desértico.', 'hotel-sierra-carmen');

-- Habitaciones
INSERT INTO habitaciones (hotel_id, tipo, capacidad, camas, precio, descripcion, imagen) VALUES
(1, 'Suite Manantial', 2, 1, 2450.00, 'Suite con terraza privada frente a las pozas turquesa.', 'suite-manantial'),
(1, 'Habitación Adobe Doble', 4, 2, 1650.00, 'Habitación tradicional de adobe con dos camas matrimoniales.', 'habitacion-adobe'),
(2, 'Cabaña Duna', 2, 1, 1980.00, 'Cabaña de piedra con ventanal panorámico hacia las dunas.', 'cabana-duna'),
(2, 'Cabaña Familiar', 5, 2, 2800.00, 'Cabaña amplia con sala de estar y chimenea de leña.', 'cabana-familiar'),
(3, 'Habitación Cañón', 3, 2, 1450.00, 'Habitación con vista a los cañones de la sierra.', 'habitacion-canon');

-- Servicios
INSERT INTO servicios (hotel_id, nombre, descripcion, icono) VALUES
(1, 'Tour a las pozas', 'Recorrido guiado por los manantiales protegidos de la reserva.', 'agua'),
(1, 'Alberca de manantial', 'Alberca alimentada por agua natural, templada todo el año.', 'alberca'),
(2, 'Observación de estrellas', 'Telescopios y guía nocturna para ver el cielo del desierto.', 'estrella'),
(2, 'Paseo en arenero', 'Recorrido en vehículo todo terreno por las dunas.', 'duna'),
(3, 'Senderismo guiado', 'Rutas de montaña con guías locales certificados.', 'sendero');

-- Empleados
INSERT INTO empleados (nombre, puesto, hotel_id, telefono, email, fecha_contratacion) VALUES
('Lucía Fernández Reyes', 'Recepcionista', 1, '869-100-1011', 'lucia.fernandez@oasisazul.mx', '2023-03-01'),
('Marco Torres Salinas', 'Guía de pozas', 1, '869-100-1012', 'marco.torres@oasisazul.mx', '2022-11-15'),
('Diana Ibarra Cano', 'Recepcionista', 2, '656-200-2021', 'diana.ibarra@oasisazul.mx', '2024-01-10'),
('Héctor Ramos Villa', 'Guía de dunas', 2, '656-200-2022', 'hector.ramos@oasisazul.mx', '2023-06-20'),
('Sofía Nájera Guel', 'Ama de llaves', 3, '878-300-3031', 'sofia.najera@oasisazul.mx', '2023-09-05');

-- Reservación de ejemplo para el cliente de prueba
INSERT INTO reservaciones (cliente_id, habitacion_id, fecha_entrada, fecha_salida, huespedes, noches, total, estado) VALUES
(1, 1, '2026-08-10', '2026-08-13', 2, 3, 7350.00, 'confirmada');
