

CREATE DATABASE IF NOT EXISTS `triple_bakery` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `triple_bakery`;


CREATE TABLE `cliente` (
  `rut` varchar(10) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `telefono` varchar(9) NOT NULL,
  PRIMARY KEY (`rut`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `cliente` (`rut`, `nombre`, `telefono`) VALUES
('12345678-5', 'Valentina Rojas', '912345678'),
('9876543-K', 'Matías Soto', '987654321'),
('15222333-1', 'Camila Fuentes', '956781234');


CREATE TABLE `pedido` (
  `codigo` varchar(8) NOT NULL,
  `tipo` varchar(10) NOT NULL,
  `sabor` varchar(20) NOT NULL,
  `fecha_entrega` date NOT NULL,
  `estado` varchar(20) NOT NULL,
  `porciones` int(11) DEFAULT NULL,
  `relleno` varchar(30) DEFAULT NULL,
  `unidades` int(11) DEFAULT NULL,
  `cobertura` varchar(20) DEFAULT NULL,
  `rut_cliente` varchar(10) NOT NULL,
  PRIMARY KEY (`codigo`),
  KEY `fk_pedido_cliente` (`rut_cliente`),
  CONSTRAINT `fk_pedido_cliente` FOREIGN KEY (`rut_cliente`) REFERENCES `cliente` (`rut`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `pedido` (`codigo`, `tipo`, `sabor`, `fecha_entrega`, `estado`, `porciones`, `relleno`, `unidades`, `cobertura`, `rut_cliente`) VALUES
('PED-0001', 'Torta', 'Chocolate', '2026-12-20', 'Recibido', 20, 'Frambuesa-Crema', NULL, NULL, '12345678-5'),
('PED-0002', 'Cupcake', 'Vainilla', '2026-12-18', 'En preparación', NULL, NULL, 12, 'Fondant', '9876543-K'),
('PED-0003', 'Torta', 'Red Velvet', '2026-12-05', 'Entregado', 30, 'Manjar-Nuez', NULL, NULL, '12345678-5'),
('PED-0004', 'Cupcake', 'Zanahoria', '2026-12-22', 'Listo para retiro', NULL, NULL, 24, 'Sin Cobertura', '15222333-1');
