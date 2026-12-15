-- =====================================================================
--  Bruma Austral - Datos de prueba (ficticios)
--  Ejecutar DESPUÉS de bruma_austral.sql
--  La clienta Valentina Rojas queda con 5 pedidos (el máximo, regla R2):
--  al intentar registrarle un sexto pedido, la aplicación lo rechaza.
-- =====================================================================
USE bruma_austral;

INSERT INTO cliente (rut, nombre_completo, telefono, correo) VALUES
    ('12345678-5', 'Valentina Rojas Pérez',    '912345678', 'valentina.rojas@correo.cl'),
    ('15678234-3', 'Matías Fuentes Soto',       '987654321', 'matias.fuentes@correo.cl'),
    ('17654321-3', 'Camila Henríquez Lagos',    '956781234', 'camila.henriquez@correo.cl'),
    ('19283746-4', 'Diego Contreras Muñoz',     '934567812', 'diego.contreras@correo.cl'),
    ('20456789-1', 'Francisca Araya Vidal',     '978123456', 'francisca.araya@correo.cl');

-- Pedidos (datos comunes)
INSERT INTO pedido (codigo, tipo, variedad, id_origen, intensidad, id_estado, id_cliente) VALUES
    ('CAF-1001', 'GRANO',    'Huila Supremo',          1, 7, 1, 1),
    ('CAF-1002', 'MOLIDO',   'Santos Bourbon',         2, 6, 2, 1),
    ('CAF-1003', 'CAPSULAS', 'Yirgacheffe Floral',     3, 5, 3, 1),
    ('CAF-1004', 'GRANO',    'Cajamarca Orgánico',     4, 8, 4, 1),
    ('CAF-1005', 'MOLIDO',   'Antigua Volcánico',      5, 9, 1, 1),
    ('CAF-1006', 'CAPSULAS', 'Cerrado Mineiro',        2, 10, 2, 2),
    ('CAF-1007', 'GRANO',    'Sidamo Natural',         3, 4, 3, 2),
    ('CAF-1008', 'MOLIDO',   'Nariño Dulce',           1, 6, 1, 3),
    ('CAF-1009', 'CAPSULAS', 'Huehuetenango Reserva',  5, 7, 4, 4),
    ('CAF-1010', 'GRANO',    'Chanchamayo Clásico',    4, 5, 2, 5);

-- Datos propios de cada tipo
INSERT INTO pedido_grano (codigo, peso_gramos, nivel_tueste) VALUES
    ('CAF-1001', 500,  'OSCURO'),
    ('CAF-1004', 1000, 'MEDIO'),
    ('CAF-1007', 250,  'CLARO'),
    ('CAF-1010', 2000, 'MEDIO');

INSERT INTO pedido_molido (codigo, cantidad_bolsas, tipo_molienda) VALUES
    ('CAF-1002', 2, 'ESPRESSO'),
    ('CAF-1005', 4, 'MOKA'),
    ('CAF-1008', 1, 'PRENSA_FRANCESA');

INSERT INTO pedido_capsulas (codigo, cantidad_cajas, compatibilidad) VALUES
    ('CAF-1003', 3, 'NESPRESSO'),
    ('CAF-1006', 5, 'COMPOSTABLE_PRO'),
    ('CAF-1009', 2, 'DOLCE_GUSTO');
