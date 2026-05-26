-- =============================================================
-- EmeralEnergy - Script de inicialización de base de datos
-- Base de datos: PostgreSQL
-- =============================================================

-- Crear la base de datos (ejecutar como superusuario si no existe)
-- CREATE DATABASE emeralenergy_db;

-- =============================================================
-- TABLAS
-- =============================================================

-- Roles
CREATE TABLE IF NOT EXISTS roles (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(50) UNIQUE NOT NULL
);

-- Usuarios
CREATE TABLE IF NOT EXISTS usuarios (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    telefono VARCHAR(20),
    direccion TEXT,
    activo BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT NOW(),
    role_id INT REFERENCES roles(id)
);

-- Categorías de productos
CREATE TABLE IF NOT EXISTS categorias (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) UNIQUE NOT NULL,
    descripcion TEXT
);

-- Productos (paneles solares e inversores)
CREATE TABLE IF NOT EXISTS productos (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(200) NOT NULL,
    descripcion TEXT,
    precio DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    potencia_watts INT,
    eficiencia DECIMAL(5,2),
    garantia_anios INT,
    marca VARCHAR(100),
    imagen_url TEXT,
    activo BOOLEAN DEFAULT TRUE,
    categoria_id INT REFERENCES categorias(id),
    created_at TIMESTAMP DEFAULT NOW()
);

-- Cotizaciones
CREATE TABLE IF NOT EXISTS cotizaciones (
    id SERIAL PRIMARY KEY,
    usuario_id INT REFERENCES usuarios(id),
    consumo_kwh DECIMAL(8,2),
    paneles_recomendados INT,
    costo_estimado DECIMAL(10,2),
    estado VARCHAR(30) DEFAULT 'PENDIENTE',
    notas TEXT,
    created_at TIMESTAMP DEFAULT NOW()
);

-- Pedidos
CREATE TABLE IF NOT EXISTS pedidos (
    id SERIAL PRIMARY KEY,
    usuario_id INT REFERENCES usuarios(id),
    total DECIMAL(10,2) NOT NULL,
    estado VARCHAR(30) DEFAULT 'PENDIENTE',
    direccion_envio TEXT,
    metodo_pago VARCHAR(50),
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- Detalle de cada pedido
CREATE TABLE IF NOT EXISTS detalle_pedido (
    id SERIAL PRIMARY KEY,
    pedido_id INT REFERENCES pedidos(id) ON DELETE CASCADE,
    producto_id INT REFERENCES productos(id),
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) GENERATED ALWAYS AS (cantidad * precio_unitario) STORED
);

-- Historial de stock (auditoría)
CREATE TABLE IF NOT EXISTS historial_stock (
    id SERIAL PRIMARY KEY,
    producto_id INT REFERENCES productos(id),
    cantidad_anterior INT,
    cantidad_nueva INT,
    motivo VARCHAR(100),
    changed_at TIMESTAMP DEFAULT NOW()
);

-- =============================================================
-- TRIGGER: Reducir stock y registrar auditoría al hacer un pedido
-- =============================================================

CREATE OR REPLACE FUNCTION fn_reducir_stock()
RETURNS TRIGGER AS $$
DECLARE
    stock_actual INT;
BEGIN
    -- Obtener stock actual
    SELECT stock INTO stock_actual FROM productos WHERE id = NEW.producto_id;

    -- Verificar stock suficiente
    IF stock_actual < NEW.cantidad THEN
        RAISE EXCEPTION 'Stock insuficiente para el producto ID %. Stock disponible: %, solicitado: %',
            NEW.producto_id, stock_actual, NEW.cantidad;
    END IF;

    -- Registrar en historial de stock
    INSERT INTO historial_stock (producto_id, cantidad_anterior, cantidad_nueva, motivo)
    VALUES (NEW.producto_id, stock_actual, stock_actual - NEW.cantidad, 'VENTA');

    -- Reducir el stock
    UPDATE productos
    SET stock = stock - NEW.cantidad
    WHERE id = NEW.producto_id;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_reducir_stock ON detalle_pedido;
CREATE TRIGGER trg_reducir_stock
AFTER INSERT ON detalle_pedido
FOR EACH ROW EXECUTE FUNCTION fn_reducir_stock();

-- =============================================================
-- TRIGGER: Actualizar updated_at en pedidos
-- =============================================================

CREATE OR REPLACE FUNCTION fn_update_pedido_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_update_pedido ON pedidos;
CREATE TRIGGER trg_update_pedido
BEFORE UPDATE ON pedidos
FOR EACH ROW EXECUTE FUNCTION fn_update_pedido_timestamp();

-- =============================================================
-- DATOS INICIALES (Seed Data)
-- =============================================================

-- Roles
INSERT INTO roles (nombre) VALUES ('ADMIN'), ('VENDEDOR'), ('CLIENTE')
ON CONFLICT (nombre) DO NOTHING;

-- Usuario administrador por defecto
-- Contraseña: admin123 (hasheada con BCrypt)
INSERT INTO usuarios (nombre, apellido, email, password_hash, activo, role_id)
VALUES (
    'Admin',
    'EmeralEnergy',
    'admin@emeralenergy.com',
    '$2a$12$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.',
    TRUE,
    (SELECT id FROM roles WHERE nombre = 'ADMIN')
) ON CONFLICT (email) DO NOTHING;

-- Categorías
INSERT INTO categorias (nombre, descripcion) VALUES
    ('Paneles Monocristalinos', 'Mayor eficiencia, ideales para espacios reducidos'),
    ('Paneles Policristalinos', 'Costo-beneficio equilibrado, buena opción residencial'),
    ('Inversores', 'Convierten la energía DC a AC para uso doméstico'),
    ('Baterías Solares', 'Almacenamiento de energía para uso nocturno'),
    ('Kits Solares', 'Paquetes completos listos para instalar')
ON CONFLICT (nombre) DO NOTHING;

-- Productos de ejemplo
INSERT INTO productos (nombre, descripcion, precio, stock, potencia_watts, eficiencia, garantia_anios, marca, activo, categoria_id) VALUES
(
    'Panel Solar Monocristalino 400W',
    'Panel de alta eficiencia para uso residencial y comercial. Células PERC de última generación.',
    320.00, 50, 400, 21.50, 25, 'LongiSolar',
    TRUE, (SELECT id FROM categorias WHERE nombre = 'Paneles Monocristalinos')
),
(
    'Panel Solar Monocristalino 550W',
    'Panel de gran potencia para instalaciones grandes. Ideal para comercios y empresas.',
    445.00, 30, 550, 22.00, 25, 'JA Solar',
    TRUE, (SELECT id FROM categorias WHERE nombre = 'Paneles Monocristalinos')
),
(
    'Panel Solar Policristalino 330W',
    'Excelente relación precio-calidad para instalaciones residenciales estándar.',
    240.00, 80, 330, 18.50, 20, 'Canadian Solar',
    TRUE, (SELECT id FROM categorias WHERE nombre = 'Paneles Policristalinos')
),
(
    'Inversor Solar 5kW Monofásico',
    'Inversor con monitoreo WiFi integrado. Compatible con red eléctrica y baterías.',
    650.00, 20, NULL, NULL, 10, 'Growatt',
    TRUE, (SELECT id FROM categorias WHERE nombre = 'Inversores')
),
(
    'Kit Solar Residencial 3kW',
    'Kit completo: 8 paneles de 400W + inversor + estructura de montaje + cableado.',
    2800.00, 10, 3200, NULL, 25, 'EmeralEnergy',
    TRUE, (SELECT id FROM categorias WHERE nombre = 'Kits Solares')
),
(
    'Batería LiFePO4 5kWh',
    'Batería de litio de larga vida útil (6000 ciclos). Ideal para almacenamiento solar.',
    1200.00, 15, NULL, NULL, 10, 'Pylontech',
    TRUE, (SELECT id FROM categorias WHERE nombre = 'Baterías Solares')
);

-- =============================================================
-- VERIFICACIÓN
-- =============================================================
SELECT 'Roles creados: ' || COUNT(*) FROM roles;
SELECT 'Usuarios creados: ' || COUNT(*) FROM usuarios;
SELECT 'Categorías creadas: ' || COUNT(*) FROM categorias;
SELECT 'Productos creados: ' || COUNT(*) FROM productos;
