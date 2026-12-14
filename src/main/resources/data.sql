INSERT IGNORE INTO almacenes (id, ciudad) VALUES
(1, 'Sevilla'),
(2, 'Madrid');

INSERT IGNORE INTO licencias_almacen (id, dia_matriculacion, imagen, almacen_id) VALUES
(1, '2024-01-15', 'licencia_sevilla.png', 1);

INSERT IGNORE INTO pasillos (id, numero, almacen_id) VALUES
(1, 1, 1),
(2, 2, 1),
(3, 3, 2);


INSERT IGNORE INTO estanterias (id, material, lleno, pasillo_id) VALUES
(1, 'Acero galvanizado', false, 1),
(2, 'Acero galvanizado', true, 1),
(3, 'Madera reforzada', false, 2),
(4, 'Aluminio', true, 3);


INSERT IGNORE INTO cajas (id, peso, contenido, estanteria_id) VALUES
(1, 12.5, 'Tornillos M6', 1),
(2, 3.2, 'Guantes de trabajo', 1),
(3, 25.0, 'Bobinas de cable', 3);

INSERT IGNORE INTO etiquetas_producto (id, codigo_barras, caja_id) VALUES
(1, '8412345678905', 1);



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