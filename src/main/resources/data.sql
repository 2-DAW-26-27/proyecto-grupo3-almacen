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
(13, 13, 12);


INSERT IGNORE INTO estanterias (id, material, lleno, pasillo_id) VALUES
(1, 'Acero galvanizado', false, 1),
(2, 'Acero galvanizado', true, 1),
(3, 'Madera reforzada', false, 2),
(4, 'Aluminio', true, 3),
(5, 'Acero inoxidable', false, 4),
(6, 'Madera laminada', true, 5),
(7, 'Aluminio reforzado', false, 6),
(8, 'Acero galvanizado', true, 7),
(9, 'Polietileno industrial', false, 8),
(10, 'Acero inoxidable', true, 9),
(11, 'Madera reforzada', false, 10),
(12, 'Aluminio', false, 11),
(13, 'Acero galvanizado', true, 12),
(14, 'Madera laminada', false, 13);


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
(13, 16.0, 'Equipos de protección', 14);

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
(11, '8412345679001', 13);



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
