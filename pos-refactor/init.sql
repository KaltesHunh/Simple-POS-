CREATE DATABASE IF NOT EXISTS tienda_videojuegos;
USE tienda_videojuegos;

CREATE TABLE usuario (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    usuario VARCHAR(50) NOT NULL UNIQUE,
    contrasenia VARCHAR(50) NOT NULL,
    administrador BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE producto (
    id_producto INT AUTO_INCREMENT PRIMARY KEY,
    producto VARCHAR(50) NOT NULL,
    plataforma VARCHAR(50) NOT NULL,
    desarrollador VARCHAR(50) NOT NULL,
    stock INT NOT NULL DEFAULT 0 CHECK (stock >= 0),
    precio DOUBLE NOT NULL CHECK (precio > 0),
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE factura (
    id_factura INT AUTO_INCREMENT PRIMARY KEY,
    fecha DATE NOT NULL,
    id_usuario INT NOT NULL,
    monto_total DOUBLE NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
);

CREATE TABLE detalles_factura (
    id_detalles_factura INT AUTO_INCREMENT PRIMARY KEY,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    precio_unitario DOUBLE NOT NULL,
    id_factura INT NOT NULL,
    FOREIGN KEY (id_producto) REFERENCES producto(id_producto),
    FOREIGN KEY (id_factura) REFERENCES factura(id_factura)
);

DELIMITER //
CREATE TRIGGER descontar_stock_venta
    AFTER INSERT ON detalles_factura
    FOR EACH ROW
BEGIN
    UPDATE producto
    SET stock = stock - NEW.cantidad
    WHERE id_producto = NEW.id_producto;
END//
DELIMITER ;

INSERT INTO usuario (usuario, contrasenia, administrador)
VALUES
('admin', 'admin123', TRUE),
('cajero', 'cajero123', FALSE);

INSERT INTO producto (producto, plataforma, desarrollador, stock, precio)
VALUES
    ('Elden Ring', 'PC', 'FromSoftware', 15, 1199.00),
    ('The Legend of Zelda: Tears of the Kingdom', 'Nintendo Switch', 'Nintendo', 10, 1399.00),
    ('God of War Ragnarok', 'PS5', 'Santa Monica Studio', 8, 1299.00),
    ('Halo Infinite', 'Xbox Series X', '343 Industries', 12, 899.00);
