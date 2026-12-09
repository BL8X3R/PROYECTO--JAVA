-- =====================================================================
--  CrediYa S.A.S. - Script de base de datos (MySQL 8)
--  Cambios respecto al script base:
--   * NOT NULL, UNIQUE en documentos y CHECK en montos, cuotas y estados.
--   * prestamos: columnas monto_total, valor_cuota y saldo_pendiente
--     (calculadas por la aplicación al crear el préstamo / registrar pagos).
--   * interes = tasa MENSUAL en porcentaje (2.50 = 2.5 % mensual).
--   * Índices para las consultas de reportes.
-- =====================================================================

DROP DATABASE IF EXISTS crediya_db;
CREATE DATABASE crediya_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE crediya_db;

CREATE TABLE empleados (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(80)   NOT NULL,
    documento VARCHAR(30)   NOT NULL UNIQUE,
    rol       VARCHAR(30)   NOT NULL,
    correo    VARCHAR(80)   NOT NULL,
    salario   DECIMAL(12,2) NOT NULL,
    CONSTRAINT chk_empleado_rol CHECK (rol IN ('ASESOR', 'COBRADOR', 'ANALISTA', 'ADMINISTRADOR')),
    CONSTRAINT chk_empleado_salario CHECK (salario > 0)
);

CREATE TABLE clientes (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(80) NOT NULL,
    documento VARCHAR(30) NOT NULL UNIQUE,
    correo    VARCHAR(80) NOT NULL,
    telefono  VARCHAR(20) NOT NULL
);

CREATE TABLE prestamos (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id      INT           NOT NULL,
    empleado_id     INT           NOT NULL,
    monto           DECIMAL(12,2) NOT NULL,
    interes         DECIMAL(5,2)  NOT NULL,
    cuotas          INT           NOT NULL,
    fecha_inicio    DATE          NOT NULL,
    estado          VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    monto_total     DECIMAL(14,2) NOT NULL,
    valor_cuota     DECIMAL(12,2) NOT NULL,
    saldo_pendiente DECIMAL(14,2) NOT NULL,
    CONSTRAINT fk_prestamo_cliente  FOREIGN KEY (cliente_id)  REFERENCES clientes(id),
    CONSTRAINT fk_prestamo_empleado FOREIGN KEY (empleado_id) REFERENCES empleados(id),
    CONSTRAINT chk_prestamo_monto   CHECK (monto > 0),
    CONSTRAINT chk_prestamo_interes CHECK (interes >= 0),
    CONSTRAINT chk_prestamo_cuotas  CHECK (cuotas BETWEEN 1 AND 360),
    CONSTRAINT chk_prestamo_estado  CHECK (estado IN ('PENDIENTE', 'PAGADO')),
    CONSTRAINT chk_prestamo_saldo   CHECK (saldo_pendiente >= 0),
    INDEX idx_prestamo_estado (estado),
    INDEX idx_prestamo_cliente (cliente_id)
);

CREATE TABLE pagos (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    prestamo_id INT           NOT NULL,
    fecha_pago  DATE          NOT NULL,
    monto       DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_pago_prestamo FOREIGN KEY (prestamo_id) REFERENCES prestamos(id),
    CONSTRAINT chk_pago_monto CHECK (monto > 0),
    INDEX idx_pago_prestamo (prestamo_id),
    INDEX idx_pago_fecha (fecha_pago)
);

-- ---------------------------------------------------------------------
-- (Opcional) Usuario propio para la aplicación. Cambie la contraseña y
-- úsela en config.properties (db.usuario / db.clave).
-- ---------------------------------------------------------------------
-- CREATE USER IF NOT EXISTS 'crediya'@'localhost' IDENTIFIED BY 'Crediya2025*';
-- GRANT ALL PRIVILEGES ON crediya_db.* TO 'crediya'@'localhost';
-- FLUSH PRIVILEGES;

-- ---------------------------------------------------------------------
-- Consultas de ejemplo equivalentes a los reportes de la aplicación
-- ---------------------------------------------------------------------
-- Préstamos activos:
--   SELECT * FROM prestamos WHERE estado = 'PENDIENTE';
-- Préstamos vencidos (pasó la fecha de la última cuota y siguen pendientes):
--   SELECT * FROM prestamos
--   WHERE estado = 'PENDIENTE' AND DATE_ADD(fecha_inicio, INTERVAL cuotas MONTH) < CURDATE();
-- Histórico de pagos de un préstamo:
--   SELECT * FROM pagos WHERE prestamo_id = 1 ORDER BY fecha_pago;
-- Saldo de cartera por empleado:
--   SELECT e.nombre, SUM(p.saldo_pendiente) AS saldo
--   FROM prestamos p JOIN empleados e ON e.id = p.empleado_id
--   WHERE p.estado = 'PENDIENTE' GROUP BY e.nombre;
