CREATE TABLE IF NOT EXISTS almacenes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ciudad VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS licencias_almacen (
    id INT AUTO_INCREMENT PRIMARY KEY,
    dia_matriculacion DATE NOT NULL,
    imagen VARCHAR(255) NOT NULL,
    almacen_id INT NOT NULL UNIQUE,
    FOREIGN KEY (almacen_id) REFERENCES almacenes(id)
);

CREATE TABLE IF NOT EXISTS pasillos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    numero INT NOT NULL UNIQUE,
    almacen_id INT NOT NULL,
    FOREIGN KEY (almacen_id) REFERENCES almacenes(id)
);

CREATE TABLE IF NOT EXISTS estanterias (
    id INT AUTO_INCREMENT PRIMARY KEY,
    material VARCHAR(100) NOT NULL,
    lleno BOOLEAN NOT NULL DEFAULT FALSE,
    pasillo_id INT NOT NULL,
    FOREIGN KEY (pasillo_id) REFERENCES pasillos(id)
);


CREATE TABLE IF NOT EXISTS cajas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    peso DOUBLE NOT NULL,
    contenido VARCHAR(255) NOT NULL,
    estanteria_id INT NOT NULL,
    FOREIGN KEY (estanteria_id) REFERENCES estanterias(id)
);

CREATE TABLE IF NOT EXISTS etiquetas_producto (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo_barras VARCHAR(14) NOT NULL UNIQUE,
    caja_id INT NOT NULL UNIQUE,
    FOREIGN KEY (caja_id) REFERENCES cajas(id)
);

-- Crear la tabla 'users'
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NULL,
    email VARCHAR(150) UNIQUE NULL,
    enabled BOOLEAN NOT NULL,
    first_name VARCHAR(50) NULL,
    last_name VARCHAR(50) NULL,
    image VARCHAR(255),
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_modified_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE
    CURRENT_TIMESTAMP,
    last_password_change_date TIMESTAMP
);

-- Crear la tabla 'roles'
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) UNIQUE NOT NULL
);

-- Crear la tabla 'user_roles'
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- Crear la tabla 'user_identities'
CREATE TABLE IF NOT EXISTS user_identities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    provider VARCHAR(30) NOT NULL,
    provider_user_id VARCHAR(100) NOT NULL,
    provider_username VARCHAR(100),
    email VARCHAR(150),
    avatar_url VARCHAR(500),
    linked_at DATETIME NOT NULL,
    last_login_at DATETIME,
    user_id BIGINT NOT NULL,
    CONSTRAINT uk_provider_user UNIQUE (provider, provider_user_id),
    CONSTRAINT fk_identity_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);