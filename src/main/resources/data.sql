INSERT IGNORE INTO almacenes (id, ciudad) VALUES
(1, 'Sevilla'),
(2, 'Madrid'),
(3, 'Valencia'),
(4, 'Barcelona'),
(5, 'Zaragoza'),
(6, 'Málaga'),
(7, 'Murcia'),
(8, 'Bilbao'),
(9, 'Alicante'),
(10, 'Córdoba'),
(11, 'Valladolid'),
(12, 'Granada');

INSERT IGNORE INTO licencias_almacen (id, dia_matriculacion, imagen, almacen_id) VALUES
(1, '2024-01-15', 'licencia_sevilla.png', 1),
(2, '2024-02-10', 'licencia_valencia.png', 3),
(3, '2024-03-05', 'licencia_barcelona.png', 4),
(4, '2024-04-12', 'licencia_zaragoza.png', 5),
(5, '2024-05-20', 'licencia_malaga.png', 6),
(6, '2024-06-08', 'licencia_murcia.png', 7),
(7, '2024-07-14', 'licencia_bilbao.png', 8),
(8, '2024-08-03', 'licencia_alicante.png', 9),
(9, '2024-09-17', 'licencia_cordoba.png', 10),
(10, '2024-10-22', 'licencia_valladolid.png', 11),
(11, '2024-11-11', 'licencia_granada.png', 12);

INSERT IGNORE INTO pasillos (id, numero, almacen_id) VALUES
(1, 1, 1),
(2, 2, 1),
(3, 3, 2),
(4, 4, 3),
(5, 5, 4),
(6, 6, 5),
(7, 7, 6),
(8, 8, 7),
(9, 9, 8),
(10, 10, 9),
(11, 11, 10),
(12, 12, 11),
(13, 13, 12),
(14, 14, 1),
(15, 15, 2),
(16, 16, 3),
(17, 17, 4),
(18, 18, 5),
(19, 19, 6);

INSERT IGNORE INTO estanterias (id, material, lleno, pasillo_id) VALUES
(1, 'Acero galvanizado 1', false, 1),
(2, 'Acero galvanizado 2', true, 1),
(3, 'Madera reforzada 1', false, 2),
(4, 'Aluminio 1', true, 3),
(5, 'Acero inoxidable 1', false, 4),
(6, 'Madera laminada 1', true, 5),
(7, 'Aluminio reforzado 1', false, 6),
(8, 'Acero galvanizado 3', true, 7),
(9, 'Polietileno industrial 1', false, 8),
(10, 'Acero inoxidable 2', true, 9),
(11, 'Madera reforzada 2', false, 10),
(12, 'Aluminio 2', false, 11),
(13, 'Acero galvanizado 4', true, 12),
(14, 'Madera laminada 2', false, 13),
(15, 'Acero galvanizado 5', false, 14),
(16, 'Acero galvanizado 6', true, 14),
(17, 'Madera reforzada 3', false, 15),
(18, 'Aluminio 3', true, 15),
(19, 'Acero inoxidable 3', false, 16),
(20, 'Madera laminada 3', false, 16),
(21, 'Aluminio reforzado 2', true, 17),
(22, 'Polietileno industrial 2', false, 17),
(23, 'Acero galvanizado 7', false, 18),
(24, 'Madera reforzada 4', true, 18),
(25, 'Aluminio 4', false, 19),
(26, 'Acero inoxidable 4', true, 19),
(27, 'Madera laminada 4', false, 1),
(28, 'Aluminio reforzado 3', false, 2),
(29, 'Polietileno industrial 3', true, 3),
(30, 'Acero galvanizado 8', false, 4),
(31, 'Madera reforzada 5', true, 5),
(32, 'Aluminio 5', false, 6),
(33, 'Acero inoxidable 5', false, 7),
(34, 'Madera laminada 5', true, 8),
(35, 'Aluminio reforzado 4', false, 9),
(36, 'Polietileno industrial 4', true, 10);

INSERT IGNORE INTO cajas (id, peso, contenido, estanteria_id) VALUES
(1, 12.5, 'Tornillos M6', 1),
(2, 3.2, 'Guantes de trabajo', 1),
(3, 25.0, 'Bobinas de cable', 3),
(4, 8.4, 'Tuercas hexagonales', 5),
(5, 14.2, 'Cable eléctrico', 6),
(6, 6.7, 'Cinta aislante', 7),
(7, 19.5, 'Herramientas manuales', 8),
(8, 2.8, 'Tornillos M8', 9),
(9, 11.3, 'Conectores industriales', 10),
(10, 7.6, 'Material de embalaje', 11),
(11, 22.1, 'Componentes metálicos', 12),
(12, 4.9, 'Piezas de repuesto', 13),
(13, 16.0, 'Equipos de protección', 14),
(14, 9.4, 'Arandelas DIN 125', 15),
(15, 18.2, 'Mangueras neumáticas', 16),
(16, 5.1, 'Bridas de nylon', 17),
(17, 13.7, 'Interruptores magnetotérmicos', 18),
(18, 21.0, 'Perfiles de aluminio', 19),
(19, 4.3, 'Etiquetas térmicas', 20),
(20, 11.8, 'Sensores inductivos', 21),
(21, 7.2, 'Film estirable', 22),
(22, 16.5, 'Pernos de anclaje', 23),
(23, 6.0, 'Cajas de derivación', 24),
(24, 14.9, 'Relés industriales', 25),
(25, 3.8, 'Mascarillas FFP2', 26),
(26, 20.4, 'Tubos corrugados', 27),
(27, 8.9, 'Llaves dinamométricas', 28),
(28, 12.1, 'Bandejas portacables', 29),
(29, 5.6, 'Fusibles cerámicos', 30),
(30, 17.3, 'Cadenas de acero', 31),
(31, 9.0, 'Canaletas PVC', 32),
(32, 15.4, 'Rodamientos sellados', 33),
(33, 4.5, 'Gafas de seguridad', 34),
(34, 23.2, 'Transformadores compactos', 35),
(35, 6.8, 'Precintos de seguridad', 36);

INSERT IGNORE INTO etiquetas_producto (id, codigo_barras, caja_id) VALUES
(1, '8412345678905', 1),
(2, '8412345678912', 4),
(3, '8412345678929', 5),
(4, '8412345678936', 6),
(5, '8412345678943', 7),
(6, '8412345678950', 8),
(7, '8412345678967', 9),
(8, '8412345678974', 10),
(9, '8412345678981', 11),
(10, '8412345678998', 12),
(11, '8412345679001', 13),
(12, '8412345679018', 14),
(13, '8412345679025', 15),
(14, '8412345679032', 16),
(15, '8412345679049', 17),
(16, '8412345679056', 18),
(17, '8412345679063', 19),
(18, '8412345679070', 20),
(19, '8412345679087', 21),
(20, '8412345679094', 22),
(21, '8412345679100', 23),
(22, '8412345679117', 24),
(23, '8412345679124', 25),
(24, '8412345679131', 26),
(25, '8412345679148', 27),
(26, '8412345679155', 28),
(27, '8412345679162', 29),
(28, '8412345679179', 30),
(29, '8412345679186', 31),
(30, '8412345679193', 32),
(31, '8412345679209', 33),
(32, '8412345679216', 34),
(33, '8412345679223', 35);

-- Insertar datos de ejemplo para 'roles'
INSERT IGNORE INTO roles (id, name) VALUES
(1, 'ROLE_ADMIN'),
(2, 'ROLE_MANAGER'),
(3, 'ROLE_USER');

-- Insertar datos de ejemplo para 'users'. La contraseña de cada usuario es password
INSERT IGNORE INTO users (id, username, password, enabled, first_name,
last_name, image, created_date, last_modified_date, last_password_change_date) VALUES
(1, 'admin', '$2b$12$FVRijCavVZ7Qt15.CQssHe9m/6eLAdjAv0PiOKFIjMU161wApxzye',
true, 'Admin', 'User', '/images/admin.jpg', NOW(), NOW(), NOW()),
(2, 'manager', '$2b$12$FVRijCavVZ7Qt15.CQssHe9m/6eLAdjAv0PiOKFIjMU161wApxzye',
true, 'Manager', 'User', '/images/manager.jpg', NOW(), NOW(), NOW()),
(3, 'normal', '$2b$12$FVRijCavVZ7Qt15.CQssHe9m/6eLAdjAv0PiOKFIjMU161wApxzye',
true, 'Regular', 'User', '/images/user.jpg', NOW(), NOW(), NOW());

-- Asignar el rol de administrador al usuario con id 1
INSERT IGNORE INTO user_roles (user_id, role_id) VALUES
(1, 1);

-- Asignar el rol de gestor al usuario con id 2
INSERT IGNORE INTO user_roles (user_id, role_id) VALUES
(2, 2);

-- Asignar el rol de usuario normal al usuario con id 3
INSERT IGNORE INTO user_roles (user_id, role_id) VALUES
(3, 3);
