-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Aug 19, 2025 at 04:42 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `store`
--

-- --------------------------------------------------------

--
-- Table structure for table `administradores`
--

CREATE TABLE `administradores` (
  `id` int(11) NOT NULL,
  `nombre` varchar(50) NOT NULL,
  `apellidos` varchar(100) NOT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `usuario` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `administradores`
--

INSERT INTO `administradores` (`id`, `nombre`, `apellidos`, `telefono`, `email`, `password`, `usuario`) VALUES
(1, 'Jaime', 'Quebrado', '+1736116535', 'Lalo.jared16@gmail.com', '$2y$10$VuhrlcS.XiLiFg6qv.YYHOEpxC3A06skRBqeF2mcWou4gbVKopI4W', 'empleado'),
(2, 'Uriel', 'Quebrado', '736112036', 'uri10@gmail.com', '$2y$10$k3V5rHbBe.S0UPgFPlBxcedvDRHftbR2ISTT/ihg.l2OHXqz1qS2a', 'Gerente'),
(3, 'Gio', 'Patiño', '7364455398', 'delgado.jaime575@gmail.com', '$2y$10$zzB2Gk3sAm1QXWk0QpRAWeuKjFFYHi6aBdEhbSSKoGeIsl5cUPuUG', 'Administrador'),
(5, 'Eduardo', 'Aclsta', '7361182540', 'Lalo.jared@gmail.com', '$2y$10$IFMB5HK3JnEeWJTVchpQ7.QuJBhZ6xdM3ItPxc4S39OrYNMjj7U6m', 'Admin'),
(6, 'Amy', 'Delgado', '7361185243', 'ami10@gmail.com', '$2y$10$CGumTQrza3mmWVa1wsRHFu5nBSG9JWYQTK23kPXKvuIX9D1Bvon.2', 'Administrativa'),
(7, 'jasmany', 'delgado', '7361076545', 'jasmany10@gmqil.com', '$2y$10$7oLuhjmY1Ai4zZM97aqgPO6WWQPQYeSEVp4pMJREKMPt6YJceWXAO', 'jas'),
(8, 'David', 'Mendoza', '7361059279', 'david10@gmail.com', '$2y$10$zGYwAd9tUH1SYRx2URwFXOHjlz1r/rcKKpAps6EDA5cMgF5se0aP6', 'Administración');

-- --------------------------------------------------------

--
-- Table structure for table `carrito`
--

CREATE TABLE `carrito` (
  `id` int(11) NOT NULL,
  `id_producto` int(11) NOT NULL,
  `cantidad` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `carrito_usuario`
--

CREATE TABLE `carrito_usuario` (
  `id` int(11) NOT NULL,
  `id_usuario` int(11) NOT NULL,
  `id_producto` int(11) NOT NULL,
  `cantidad` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `categorias`
--

CREATE TABLE `categorias` (
  `id_categoria` int(11) NOT NULL,
  `nombre_categoría` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `categorias`
--

INSERT INTO `categorias` (`id_categoria`, `nombre_categoría`) VALUES
(1, 'Lacteos'),
(2, 'Enlatados'),
(3, 'Granos y Semillas'),
(4, 'Detergentes'),
(5, 'Desechable');

-- --------------------------------------------------------

--
-- Table structure for table `detalle_venta`
--

CREATE TABLE `detalle_venta` (
  `id` int(11) NOT NULL,
  `id_venta` int(11) NOT NULL,
  `id_producto` int(11) NOT NULL,
  `cantidad` int(11) NOT NULL,
  `precio_unitario` decimal(10,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `productos`
--

CREATE TABLE `productos` (
  `id` int(11) NOT NULL,
  `nombre` varchar(255) NOT NULL,
  `descripcion` text NOT NULL,
  `stock` int(11) NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  `codigo` int(255) DEFAULT NULL,
  `id_categoria` int(11) NOT NULL,
  `imagen` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `productos`
--

INSERT INTO `productos` (`id`, `nombre`, `descripcion`, `stock`, `precio`, `codigo`, `id_categoria`, `imagen`) VALUES
(1, 'Mole Verde ', 'Embajador / 1kg / Almendrado ', 54, 160.00, 22, 2, '68a3becd945c9.jpg'),
(2, 'Leche Entera', 'Lala/ 1lt / Entera', 30, 35.00, 1, 2, '689a8203b4c03.jpg'),
(3, 'Aceite 123', '123 / Vegetal/ 1 lt', 22, 4.00, 4, 4, '689a7e35b5db1.jpg'),
(4, 'Aceite Vegetal', 'Capullo / 1lt / Vegetal 100%', 45, 45.00, 526272, 3, '68a3ad6492d29.jpg'),
(9, 'Leche Condensada', 'Nestle/ Lechera ', 60, 32.00, 56667, 5, '68a32f43c5f6e.jpg'),
(11, 'Salsa Picante', 'Valentina / 500 G', 40, 19.00, 1627, 1, 'img_68a3aaebaa9ca.jpg'),
(12, 'Spagueti ', 'La Moderna/ Pasta ', 60, 10.00, 14263, 1, '68a3bf80ec291.jpg');

-- --------------------------------------------------------

--
-- Table structure for table `usuarios`
--

CREATE TABLE `usuarios` (
  `id` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `apellidos` varchar(100) NOT NULL,
  `domicilio` varchar(255) DEFAULT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  `correo` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `usuarios`
--

INSERT INTO `usuarios` (`id`, `nombre`, `apellidos`, `domicilio`, `telefono`, `correo`, `password`) VALUES
(1, 'amy', 'quebrado', 'teloloapan', '+1736116535', 'Lalo.jared16@gmail.com', '$2y$10$SaHwGPf9tLwsSQz.Ihrb6e2Zk4q/cBiLuCcMoC7N3m8ZfgbLLSDWe'),
(2, 'Jared', 'Acosta', 'Teloloapan', '7364858394', 'jared10@gmail.com', '$2y$10$76/OVIpy7RhVlo9vVBv1rez8dG/k6qC4nOd7KARM.qN755xMiGP1q'),
(3, 'Mary', 'Quebrado', 'iguala', '7341411420', 'mari10@gmail.com', '$2y$10$yLIwXJF3ueYWHf66uGpvr.3SMgK8RsO49dncfm3/VD1N0koT1XYkG'),
(4, 'Fidel', 'Antunez', 'Morelos', '7361129617', 'fidel10@gmail.com', '$2y$10$mEmn0oZW5EWf8udxwqSdNeI9za6RQ6pTlQA7r3j5/gnrDSd6AdIdi'),
(5, 'David', 'Quebrado', 'Iguala Gro', '7361085333', 'david10@gmail.com', '$2y$10$Jkwoc8uJVtbor.uU5GHpLOuicoPEtlOZuM2sNVVRtQkPEqRn/HEZW');

-- --------------------------------------------------------

--
-- Table structure for table `ventas`
--

CREATE TABLE `ventas` (
  `id` int(11) NOT NULL,
  `id_usuario` int(11) NOT NULL,
  `total` decimal(10,2) NOT NULL,
  `fecha_venta` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `administradores`
--
ALTER TABLE `administradores`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`),
  ADD UNIQUE KEY `usuario` (`usuario`);

--
-- Indexes for table `carrito`
--
ALTER TABLE `carrito`
  ADD PRIMARY KEY (`id`),
  ADD KEY `id_producto` (`id_producto`);

--
-- Indexes for table `carrito_usuario`
--
ALTER TABLE `carrito_usuario`
  ADD PRIMARY KEY (`id`),
  ADD KEY `id_usuario` (`id_usuario`),
  ADD KEY `id_producto` (`id_producto`);

--
-- Indexes for table `categorias`
--
ALTER TABLE `categorias`
  ADD PRIMARY KEY (`id_categoria`);

--
-- Indexes for table `detalle_venta`
--
ALTER TABLE `detalle_venta`
  ADD PRIMARY KEY (`id`),
  ADD KEY `id_venta` (`id_venta`),
  ADD KEY `id_producto` (`id_producto`);

--
-- Indexes for table `productos`
--
ALTER TABLE `productos`
  ADD PRIMARY KEY (`id`),
  ADD KEY `id_categoria` (`id_categoria`);

--
-- Indexes for table `usuarios`
--
ALTER TABLE `usuarios`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `correo` (`correo`);

--
-- Indexes for table `ventas`
--
ALTER TABLE `ventas`
  ADD PRIMARY KEY (`id`),
  ADD KEY `id_usuario` (`id_usuario`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `administradores`
--
ALTER TABLE `administradores`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `carrito`
--
ALTER TABLE `carrito`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT for table `carrito_usuario`
--
ALTER TABLE `carrito_usuario`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=52;

--
-- AUTO_INCREMENT for table `categorias`
--
ALTER TABLE `categorias`
  MODIFY `id_categoria` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `detalle_venta`
--
ALTER TABLE `detalle_venta`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `productos`
--
ALTER TABLE `productos`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `usuarios`
--
ALTER TABLE `usuarios`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `ventas`
--
ALTER TABLE `ventas`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=31;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `carrito`
--
ALTER TABLE `carrito`
  ADD CONSTRAINT `carrito_ibfk_1` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id`);

--
-- Constraints for table `carrito_usuario`
--
ALTER TABLE `carrito_usuario`
  ADD CONSTRAINT `carrito_usuario_ibfk_1` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id`),
  ADD CONSTRAINT `carrito_usuario_ibfk_2` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id`);

--
-- Constraints for table `detalle_venta`
--
ALTER TABLE `detalle_venta`
  ADD CONSTRAINT `detalle_venta_ibfk_1` FOREIGN KEY (`id_venta`) REFERENCES `ventas` (`id`),
  ADD CONSTRAINT `detalle_venta_ibfk_2` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id`);

--
-- Constraints for table `productos`
--
ALTER TABLE `productos`
  ADD CONSTRAINT `productos_ibfk_1` FOREIGN KEY (`id_categoria`) REFERENCES `categorias` (`id_categoria`) ON UPDATE CASCADE;

--
-- Constraints for table `ventas`
--
ALTER TABLE `ventas`
  ADD CONSTRAINT `ventas_ibfk_1` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
