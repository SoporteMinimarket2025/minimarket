-- MySQL dump 10.13  Distrib 8.0.43, for Win64 (x86_64)
--
-- Host: localhost    Database: minimarket
-- ------------------------------------------------------
-- Server version	8.0.43

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `categorias`
--

DROP TABLE IF EXISTS `categorias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categorias` (
  `id` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categorias`
--

LOCK TABLES `categorias` WRITE;
/*!40000 ALTER TABLE `categorias` DISABLE KEYS */;
INSERT INTO `categorias` VALUES (1,'Bebidas'),(2,'Alimentos'),(3,'Limpieza'),(4,'Abarrotes'),(5,'Snacks'),(6,'Lacteos'),(7,'Bebidas alcoholicas'),(8,'Medicamentos'),(9,'Alimento Perro'),(10,'Alimento Gato'),(11,'Enlatados'),(12,'Aceites'),(13,'Dulceria'),(14,' Aseo personal'),(15,'Artículos de hogar'),(16,'Cuidado personal'),(17,'Embutidos'),(18,'Salsas'),(19,'Panaderia'),(20,'Papeleria');
/*!40000 ALTER TABLE `categorias` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `clientes`
--

DROP TABLE IF EXISTS `clientes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `clientes` (
  `id` int NOT NULL AUTO_INCREMENT,
  `tipo_identificacion` enum('CC','TI','CE','CF') NOT NULL,
  `identificacion` varchar(30) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `apellido` varchar(50) DEFAULT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `fecha_registro` date NOT NULL,
  `activo` tinyint(1) DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `identificacion` (`identificacion`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `clientes`
--

LOCK TABLES `clientes` WRITE;
/*!40000 ALTER TABLE `clientes` DISABLE KEYS */;
INSERT INTO `clientes` VALUES (5,'CC','1107080402','Maryuri','Velasco','3172718204','maryuri1934@gmail.com','2025-10-31',1),(6,'CC','38700303','Magdalena','Ramirez','3215592326','ramirezhenao.malena.magdalena@gmail.com','2025-10-31',1),(7,'CC','1012345678','Laura Quintero','Gómez','3215592326','laura.quintero@example.com','2025-11-01',1),(8,'CC','123456789','Angela ','Velasco','3156072940','angelavelasco@gmail.com','2025-11-06',1),(9,'CF','9999999999','Consumidor','Final',NULL,NULL,'2025-11-18',1),(10,'CC','1113691732','Adrian ','Londoño','3163763488','adrianfelipelondono@gmail.com','2025-11-19',1),(11,'CC','66924383','omaira','velasco','3116439704','omaira1994@gmail.com','2026-01-13',1);
/*!40000 ALTER TABLE `clientes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `compra`
--

DROP TABLE IF EXISTS `compra`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `compra` (
  `id_compra` int NOT NULL AUTO_INCREMENT,
  `proveedor_id` int NOT NULL,
  `usuario_id` int NOT NULL,
  `fecha` datetime DEFAULT CURRENT_TIMESTAMP,
  `total` decimal(10,2) NOT NULL,
  `forma_pago` enum('EFECTIVO','CREDITO','TRANSFERENCIA') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'EFECTIVO',
  PRIMARY KEY (`id_compra`),
  KEY `proveedor_id` (`proveedor_id`),
  KEY `usuario_id` (`usuario_id`),
  CONSTRAINT `compra_ibfk_1` FOREIGN KEY (`proveedor_id`) REFERENCES `proveedores` (`id`),
  CONSTRAINT `compra_ibfk_2` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `compra`
--

LOCK TABLES `compra` WRITE;
/*!40000 ALTER TABLE `compra` DISABLE KEYS */;
/*!40000 ALTER TABLE `compra` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cuenta`
--

DROP TABLE IF EXISTS `cuenta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cuenta` (
  `id_cuenta` int NOT NULL AUTO_INCREMENT,
  `cliente_id` int NOT NULL,
  `saldo` decimal(10,2) DEFAULT '0.00',
  `permitido_credito` tinyint(1) DEFAULT '1',
  `fecha_actualizacion` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_cuenta`),
  KEY `cliente_id` (`cliente_id`),
  CONSTRAINT `cuenta_ibfk_1` FOREIGN KEY (`cliente_id`) REFERENCES `clientes` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cuenta`
--

LOCK TABLES `cuenta` WRITE;
/*!40000 ALTER TABLE `cuenta` DISABLE KEYS */;
INSERT INTO `cuenta` VALUES (4,5,110200.00,1,'2025-11-19 18:07:14'),(5,10,40400.00,1,'2025-11-19 18:54:24');
/*!40000 ALTER TABLE `cuenta` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `detalle_compra`
--

DROP TABLE IF EXISTS `detalle_compra`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `detalle_compra` (
  `id_detalle_compra` int NOT NULL AUTO_INCREMENT,
  `id_compra` int NOT NULL,
  `producto_id` int NOT NULL,
  `cantidad` int NOT NULL,
  `precio_compra` decimal(10,2) NOT NULL,
  `subtotal` decimal(10,2) GENERATED ALWAYS AS ((`cantidad` * `precio_compra`)) STORED,
  PRIMARY KEY (`id_detalle_compra`),
  KEY `id_compra` (`id_compra`),
  KEY `producto_id` (`producto_id`),
  CONSTRAINT `detalle_compra_ibfk_1` FOREIGN KEY (`id_compra`) REFERENCES `compra` (`id_compra`),
  CONSTRAINT `detalle_compra_ibfk_2` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detalle_compra`
--

LOCK TABLES `detalle_compra` WRITE;
/*!40000 ALTER TABLE `detalle_compra` DISABLE KEYS */;
/*!40000 ALTER TABLE `detalle_compra` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `detalle_venta`
--

DROP TABLE IF EXISTS `detalle_venta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `detalle_venta` (
  `id` int NOT NULL AUTO_INCREMENT,
  `venta_id` int DEFAULT NULL,
  `producto_id` int DEFAULT NULL,
  `cantidad` int NOT NULL,
  `precio_unitario` decimal(10,2) NOT NULL,
  `subtotal` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `producto_id` (`producto_id`),
  KEY `detalle_venta_ibfk_1` (`venta_id`),
  CONSTRAINT `detalle_venta_ibfk_1` FOREIGN KEY (`venta_id`) REFERENCES `venta` (`idVenta`),
  CONSTRAINT `detalle_venta_ibfk_2` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=92 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detalle_venta`
--

LOCK TABLES `detalle_venta` WRITE;
/*!40000 ALTER TABLE `detalle_venta` DISABLE KEYS */;
INSERT INTO `detalle_venta` VALUES (34,24,14,2,2700.00,5400.00),(35,25,14,2,2700.00,5400.00),(36,26,15,2,15000.00,30000.00),(37,27,14,2,2700.00,5400.00),(38,27,15,3,15000.00,45000.00),(39,28,8,3,2700.00,8100.00),(40,29,9,2,9000.00,18000.00),(41,29,8,3,2700.00,8100.00),(42,30,9,2,9000.00,18000.00),(43,31,8,2,2700.00,5400.00),(44,31,9,2,9000.00,18000.00),(45,32,8,3,2700.00,8100.00),(46,33,8,2,2700.00,5400.00),(47,34,8,2,2700.00,5400.00),(48,34,9,2,9000.00,18000.00),(49,35,8,2,2700.00,5400.00),(50,35,9,3,9000.00,27000.00),(51,36,8,2,2700.00,5400.00),(52,37,9,2,9000.00,18000.00),(53,38,8,2,2700.00,5400.00),(54,38,9,2,9000.00,18000.00),(63,46,9,2,9000.00,18000.00),(64,46,8,2,2700.00,5400.00),(65,47,9,2,9000.00,18000.00),(66,48,9,2,9000.00,18000.00),(67,49,9,2,9000.00,18000.00),(68,49,8,2,2700.00,5400.00),(69,50,9,2,9000.00,18000.00),(70,51,9,2,9000.00,18000.00),(71,52,9,2,9000.00,18000.00),(72,52,8,2,2700.00,5400.00),(73,53,9,3,9000.00,27000.00),(74,53,8,2,2700.00,5400.00),(75,54,9,2,9000.00,18000.00),(76,55,9,3,9000.00,27000.00),(77,55,8,3,2700.00,8100.00),(78,56,9,2,9000.00,18000.00),(79,56,8,2,2700.00,5400.00),(80,57,9,2,9000.00,18000.00),(81,57,8,2,2700.00,5400.00),(82,58,9,2,9000.00,18000.00),(83,58,8,2,2700.00,5400.00),(84,59,9,2,9000.00,18000.00),(85,59,8,1,2700.00,2700.00),(86,60,9,2,9000.00,18000.00),(87,60,8,3,2700.00,8100.00),(88,61,9,3,9000.00,27000.00),(89,61,8,2,2700.00,5400.00),(90,62,9,2,9000.00,18000.00),(91,62,8,3,2700.00,8100.00);
/*!40000 ALTER TABLE `detalle_venta` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `devoluciones`
--

DROP TABLE IF EXISTS `devoluciones`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `devoluciones` (
  `id_devolucion` int NOT NULL AUTO_INCREMENT,
  `id_venta` int DEFAULT NULL,
  `id_detalle` int DEFAULT NULL,
  `id_producto` int NOT NULL,
  `cantidad` int NOT NULL,
  `motivo` enum('defectuoso','vencido','cliente insatisfecho','error en venta','otros') DEFAULT 'otros',
  `fecha_devolucion` date NOT NULL,
  `id_cliente` int DEFAULT NULL,
  `id_usuario` int NOT NULL,
  `observaciones` text,
  `id_factura` int DEFAULT NULL,
  `monto` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id_devolucion`),
  KEY `id_producto` (`id_producto`),
  KEY `id_cliente` (`id_cliente`),
  KEY `fk_devoluciones_facturas` (`id_factura`),
  KEY `fk_devoluciones_usuario` (`id_usuario`),
  KEY `fk_devoluciones_venta` (`id_venta`),
  KEY `fk_devoluciones_detalle` (`id_detalle`),
  CONSTRAINT `devoluciones_ibfk_1` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id`),
  CONSTRAINT `devoluciones_ibfk_2` FOREIGN KEY (`id_cliente`) REFERENCES `clientes` (`id`),
  CONSTRAINT `fk_devoluciones_detalle` FOREIGN KEY (`id_detalle`) REFERENCES `detalle_venta` (`id`),
  CONSTRAINT `fk_devoluciones_facturas` FOREIGN KEY (`id_factura`) REFERENCES `factura` (`id_factura`),
  CONSTRAINT `fk_devoluciones_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `fk_devoluciones_venta` FOREIGN KEY (`id_venta`) REFERENCES `venta` (`idVenta`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `devoluciones`
--

LOCK TABLES `devoluciones` WRITE;
/*!40000 ALTER TABLE `devoluciones` DISABLE KEYS */;
INSERT INTO `devoluciones` VALUES (8,61,89,8,1,'error en venta','2025-12-16',5,9,'compra de mas ',NULL,0.00),(9,60,87,8,1,'defectuoso','2025-12-16',10,9,'abierto sobre',NULL,0.00),(10,60,87,8,1,'defectuoso','2025-12-16',10,9,'no aplica',NULL,0.00);
/*!40000 ALTER TABLE `devoluciones` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `factura`
--

DROP TABLE IF EXISTS `factura`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `factura` (
  `id_factura` int NOT NULL AUTO_INCREMENT,
  `id_cliente` int DEFAULT NULL,
  `id_usuario` int NOT NULL,
  `fecha` date NOT NULL,
  `total` decimal(10,2) NOT NULL,
  `tipo` enum('VENTA','DEVOLUCION','CREDITO') DEFAULT 'VENTA',
  `codigo` int DEFAULT NULL,
  PRIMARY KEY (`id_factura`),
  KEY `id` (`id_cliente`),
  KEY `fk_factura_usuario` (`id_usuario`),
  CONSTRAINT `factura_ibfk_1` FOREIGN KEY (`id_cliente`) REFERENCES `clientes` (`id`),
  CONSTRAINT `fk_factura_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `factura`
--

LOCK TABLES `factura` WRITE;
/*!40000 ALTER TABLE `factura` DISABLE KEYS */;
/*!40000 ALTER TABLE `factura` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `factura_detalle`
--

DROP TABLE IF EXISTS `factura_detalle`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `factura_detalle` (
  `id_detalle` int NOT NULL AUTO_INCREMENT,
  `id_factura` int NOT NULL,
  `id_producto` int NOT NULL,
  `cantidad` int NOT NULL,
  `precio_unitario` decimal(10,2) NOT NULL,
  `subtotal` decimal(10,2) GENERATED ALWAYS AS ((`cantidad` * `precio_unitario`)) STORED,
  PRIMARY KEY (`id_detalle`),
  KEY `id_factura` (`id_factura`),
  KEY `id_producto` (`id_producto`),
  CONSTRAINT `factura_detalle_ibfk_1` FOREIGN KEY (`id_factura`) REFERENCES `factura` (`id_factura`) ON DELETE CASCADE,
  CONSTRAINT `factura_detalle_ibfk_2` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `factura_detalle`
--

LOCK TABLES `factura_detalle` WRITE;
/*!40000 ALTER TABLE `factura_detalle` DISABLE KEYS */;
/*!40000 ALTER TABLE `factura_detalle` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `factura_electronica`
--

DROP TABLE IF EXISTS `factura_electronica`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `factura_electronica` (
  `id_factura_electronica` int NOT NULL AUTO_INCREMENT,
  `id_factura` int NOT NULL,
  `codigo_autorizacion` varchar(50) NOT NULL,
  PRIMARY KEY (`id_factura_electronica`),
  KEY `id_factura` (`id_factura`),
  CONSTRAINT `factura_electronica_ibfk_1` FOREIGN KEY (`id_factura`) REFERENCES `factura` (`id_factura`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `factura_electronica`
--

LOCK TABLES `factura_electronica` WRITE;
/*!40000 ALTER TABLE `factura_electronica` DISABLE KEYS */;
/*!40000 ALTER TABLE `factura_electronica` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inventario`
--

DROP TABLE IF EXISTS `inventario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventario` (
  `id` int NOT NULL AUTO_INCREMENT,
  `producto_id` int NOT NULL,
  `cantidad` int NOT NULL DEFAULT '0',
  `fecha_vencimiento` date DEFAULT NULL,
  `fecha_entrada` date NOT NULL DEFAULT (curdate()),
  PRIMARY KEY (`id`),
  KEY `producto_id` (`producto_id`),
  CONSTRAINT `inventario_ibfk_1` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inventario`
--

LOCK TABLES `inventario` WRITE;
/*!40000 ALTER TABLE `inventario` DISABLE KEYS */;
INSERT INTO `inventario` VALUES (2,8,61,'2025-12-31','2025-10-28'),(3,9,48,'2025-12-25','2025-10-28');
/*!40000 ALTER TABLE `inventario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `movimiento_cuenta`
--

DROP TABLE IF EXISTS `movimiento_cuenta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `movimiento_cuenta` (
  `id_movimiento` int NOT NULL AUTO_INCREMENT,
  `cuenta_id` int NOT NULL,
  `tipo` varchar(10) DEFAULT NULL,
  `origen` enum('VENTA','COMPRA_PROVEEDOR','AJUSTE') DEFAULT 'VENTA',
  `monto` decimal(10,2) NOT NULL,
  `fecha` datetime DEFAULT CURRENT_TIMESTAMP,
  `observacion` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id_movimiento`),
  KEY `cuenta_id` (`cuenta_id`),
  CONSTRAINT `movimiento_cuenta_ibfk_1` FOREIGN KEY (`cuenta_id`) REFERENCES `cuenta` (`id_cuenta`),
  CONSTRAINT `movimiento_cuenta_chk_1` CHECK ((`tipo` in (_utf8mb4'CREDITO',_utf8mb4'ABONO',_utf8mb4'COMPRA',_utf8mb4'DEVOLUCION')))
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `movimiento_cuenta`
--

LOCK TABLES `movimiento_cuenta` WRITE;
/*!40000 ALTER TABLE `movimiento_cuenta` DISABLE KEYS */;
INSERT INTO `movimiento_cuenta` VALUES (12,4,'COMPRA','VENTA',32400.00,'2025-11-12 21:14:06','Venta ID 35'),(13,4,'COMPRA','VENTA',5400.00,'2025-11-12 21:15:10','Venta ID 36'),(14,4,'COMPRA','VENTA',18000.00,'2025-11-12 22:12:30','Venta ID 37'),(15,4,'COMPRA','VENTA',18000.00,'2025-11-18 17:17:25','Venta ID 47'),(16,4,'COMPRA','VENTA',18000.00,'2025-11-18 23:10:40','Venta ID 50'),(17,4,'ABONO',NULL,5000.00,'2025-11-19 18:05:51','Abono registrado por el cliente.'),(18,4,'COMPRA','VENTA',23400.00,'2025-11-19 18:07:14','Venta ID 52'),(19,5,'CREDITO','VENTA',32400.00,'2025-11-19 18:40:25','Crédito generado por venta ID 53'),(20,5,'CREDITO','VENTA',18000.00,'2025-11-19 18:52:26','Crédito generado por venta ID 54'),(21,5,'ABONO',NULL,10000.00,'2025-11-19 18:54:24','Abono registrado por el cliente.');
/*!40000 ALTER TABLE `movimiento_cuenta` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `movimientos_inventario`
--

DROP TABLE IF EXISTS `movimientos_inventario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `movimientos_inventario` (
  `id` int NOT NULL AUTO_INCREMENT,
  `inventario_id` int NOT NULL,
  `tipo_movimiento` enum('entrada','salida','ajuste') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `cantidad` int NOT NULL,
  `fecha_movimiento` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `inventario_id` (`inventario_id`),
  CONSTRAINT `movimientos_inventario_ibfk_1` FOREIGN KEY (`inventario_id`) REFERENCES `inventario` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `movimientos_inventario`
--

LOCK TABLES `movimientos_inventario` WRITE;
/*!40000 ALTER TABLE `movimientos_inventario` DISABLE KEYS */;
INSERT INTO `movimientos_inventario` VALUES (2,2,'entrada',50,'2025-11-07 10:02:28'),(3,3,'entrada',30,'2025-11-07 10:02:28');
/*!40000 ALTER TABLE `movimientos_inventario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `productos`
--

DROP TABLE IF EXISTS `productos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `productos` (
  `id` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `descripcion` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
  `precio` decimal(10,2) NOT NULL,
  `categoria_id` int DEFAULT NULL,
  `proveedor_id` int DEFAULT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  `codigo` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `codigo` (`codigo`),
  KEY `categoria_id` (`categoria_id`),
  KEY `proveedor_id` (`proveedor_id`),
  CONSTRAINT `productos_ibfk_1` FOREIGN KEY (`categoria_id`) REFERENCES `categorias` (`id`),
  CONSTRAINT `productos_ibfk_2` FOREIGN KEY (`proveedor_id`) REFERENCES `proveedores` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `productos`
--

LOCK TABLES `productos` WRITE;
/*!40000 ALTER TABLE `productos` DISABLE KEYS */;
INSERT INTO `productos` VALUES (8,'PAPA DE POLLO','SNACKS ALTO EN SODIO Y EMPAQUETADO',2700.00,5,3,1,'POO12'),(9,'COCA COLA','LIQUIDO DE GAS 2L',9000.00,1,4,1,'POO13');
/*!40000 ALTER TABLE `productos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `proveedores`
--

DROP TABLE IF EXISTS `proveedores`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `proveedores` (
  `id` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `telefono` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `correo` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `direccion` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `runt` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `fecha_registro` date DEFAULT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `proveedores`
--

LOCK TABLES `proveedores` WRITE;
/*!40000 ALTER TABLE `proveedores` DISABLE KEYS */;
INSERT INTO `proveedores` VALUES (1,'Proveedor A','123456789','contacto@proveedora.com',NULL,NULL,NULL,1),(2,'Proveedor B','987654321','ventas@proveedorb.com',NULL,NULL,NULL,1),(3,'FRITOLAY','3156072930','fritolay@gmail.com','calle 4# 3-03','4322345544','2025-11-11',1),(4,'COCA COLA','3345645','cocacola@gmail.com','calle 5 #45-36','5445666','2025-11-11',1);
/*!40000 ALTER TABLE `proveedores` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tokens_recuperacion`
--

DROP TABLE IF EXISTS `tokens_recuperacion`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tokens_recuperacion` (
  `id` int NOT NULL AUTO_INCREMENT,
  `usuario_id` int NOT NULL,
  `token` varchar(100) NOT NULL,
  `expiracion` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `token` (`token`),
  KEY `usuario_id` (`usuario_id`),
  CONSTRAINT `tokens_recuperacion_ibfk_1` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tokens_recuperacion`
--

LOCK TABLES `tokens_recuperacion` WRITE;
/*!40000 ALTER TABLE `tokens_recuperacion` DISABLE KEYS */;
INSERT INTO `tokens_recuperacion` VALUES (19,9,'7ddf9507-d748-4cc4-8e24-4a4e899a7e25','2025-11-20 20:53:24'),(21,9,'bc009a4f-be64-48c7-9cd8-9feef3aa5956','2026-01-13 20:27:37');
/*!40000 ALTER TABLE `tokens_recuperacion` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuarios`
--

DROP TABLE IF EXISTS `usuarios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuarios` (
  `id` int NOT NULL AUTO_INCREMENT,
  `tipo_identificacion` enum('CC','TI') NOT NULL,
  `identificacion` varchar(20) NOT NULL,
  `nombre` varchar(50) NOT NULL,
  `apellido` varchar(50) NOT NULL,
  `fecha_nacimiento` date NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(50) NOT NULL,
  `rol` enum('admin','empleado') NOT NULL,
  `correo` varchar(100) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `identificacion` (`identificacion`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `correo` (`correo`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuarios`
--

LOCK TABLES `usuarios` WRITE;
/*!40000 ALTER TABLE `usuarios` DISABLE KEYS */;
INSERT INTO `usuarios` VALUES (9,'CC','1107080402','maryuri','velasco','1993-11-27','maryu1993','0993','admin','maryuri1934@gmail.com'),(10,'CC','1113691732','Adrian','Londoño','1998-06-06','adrian1998','1998','empleado','adrianfelipelondono@gmail.com'),(12,'CC','38700303','Magdalena','Ramirez','1974-01-08','Magda1974','1974','admin','ramirezhenao.malena.magdalena@gmail.com'),(14,'CC','1144180555','Marcela','Briñez','1994-08-12','Marce1994','1994','empleado','marcelabrinez2014@gmail.com');
/*!40000 ALTER TABLE `usuarios` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `venta`
--

DROP TABLE IF EXISTS `venta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `venta` (
  `idVenta` int NOT NULL AUTO_INCREMENT,
  `clienteId` int DEFAULT NULL,
  `usuarioId` int DEFAULT NULL,
  `fecha` datetime DEFAULT NULL,
  `total` decimal(10,2) DEFAULT NULL,
  `pago_recibido` decimal(10,2) DEFAULT NULL,
  `pagada` tinyint(1) DEFAULT '1',
  `formaPago` enum('EFECTIVO','CREDITO','NEQUI') NOT NULL,
  `id_factura` int DEFAULT NULL,
  `ruta_ticket` varchar(255) DEFAULT NULL,
  `tipo` enum('VENTA','DEVOLUCION') DEFAULT 'VENTA',
  PRIMARY KEY (`idVenta`),
  KEY `clienteId` (`clienteId`),
  KEY `usuarioId` (`usuarioId`),
  KEY `fk_venta_factura` (`id_factura`),
  CONSTRAINT `fk_venta_factura` FOREIGN KEY (`id_factura`) REFERENCES `factura` (`id_factura`),
  CONSTRAINT `venta_ibfk_1` FOREIGN KEY (`clienteId`) REFERENCES `clientes` (`id`),
  CONSTRAINT `venta_ibfk_2` FOREIGN KEY (`usuarioId`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=63 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `venta`
--

LOCK TABLES `venta` WRITE;
/*!40000 ALTER TABLE `venta` DISABLE KEYS */;
INSERT INTO `venta` VALUES (24,5,12,'2025-10-31 16:38:33',5400.00,NULL,1,'EFECTIVO',NULL,NULL,'VENTA'),(25,5,12,'2025-11-02 00:58:14',5400.00,NULL,1,'EFECTIVO',NULL,NULL,'VENTA'),(26,8,9,'2025-11-06 15:08:23',30000.00,NULL,1,'EFECTIVO',NULL,NULL,'VENTA'),(27,5,12,'2025-11-06 17:09:34',50400.00,NULL,1,'EFECTIVO',NULL,NULL,'VENTA'),(28,5,12,'2025-11-11 21:32:28',8100.00,NULL,1,'CREDITO',NULL,NULL,'VENTA'),(29,5,12,'2025-11-11 22:50:46',26100.00,NULL,1,'CREDITO',NULL,NULL,'VENTA'),(30,5,12,'2025-11-11 22:56:00',18000.00,NULL,1,'CREDITO',NULL,NULL,'VENTA'),(31,5,12,'2025-11-12 17:17:09',23400.00,NULL,1,'CREDITO',NULL,NULL,'VENTA'),(32,5,12,'2025-11-12 18:50:51',8100.00,NULL,1,'CREDITO',NULL,NULL,'VENTA'),(33,5,12,'2025-11-12 19:39:05',5400.00,NULL,1,'EFECTIVO',NULL,NULL,'VENTA'),(34,8,9,'2025-11-12 21:08:33',23400.00,NULL,1,'EFECTIVO',NULL,NULL,'VENTA'),(35,5,12,'2025-11-12 21:14:06',32400.00,NULL,1,'CREDITO',NULL,NULL,'VENTA'),(36,5,12,'2025-11-12 21:15:10',5400.00,NULL,1,'CREDITO',NULL,NULL,'VENTA'),(37,5,12,'2025-11-12 22:12:30',18000.00,NULL,1,'CREDITO',NULL,NULL,'VENTA'),(38,5,12,'2025-11-12 22:13:26',23400.00,NULL,1,'EFECTIVO',NULL,NULL,'VENTA'),(46,5,12,'2025-11-18 17:16:09',23400.00,30000.00,1,'EFECTIVO',NULL,'C:/Minimarket/Facturas/factura_46.pdf','VENTA'),(47,5,12,'2025-11-18 17:17:25',18000.00,0.00,0,'CREDITO',NULL,'C:/Minimarket/Facturas/factura_47.pdf','VENTA'),(48,9,9,'2025-11-18 18:27:19',18000.00,20000.00,1,'EFECTIVO',NULL,'C:/Minimarket/Facturas/factura_48.pdf','VENTA'),(49,5,12,'2025-11-18 22:45:33',23400.00,50000.00,1,'EFECTIVO',NULL,'C:/Minimarket/Facturas/factura_49.pdf','VENTA'),(50,5,12,'2025-11-18 23:10:40',18000.00,0.00,0,'CREDITO',NULL,'C:/Minimarket/Facturas/factura_50.pdf','VENTA'),(51,5,12,'2025-11-18 23:27:48',18000.00,18000.00,1,'NEQUI',NULL,'C:/Minimarket/Facturas/factura_51.pdf','VENTA'),(52,5,12,'2025-11-19 18:07:14',23400.00,0.00,0,'CREDITO',NULL,'C:/Minimarket/Facturas/factura_52.pdf','VENTA'),(53,10,9,'2025-11-19 18:40:25',32400.00,0.00,0,'CREDITO',NULL,'C:/Minimarket/Facturas/factura_53.pdf','VENTA'),(54,10,9,'2025-11-19 18:52:26',18000.00,0.00,0,'CREDITO',NULL,'C:/Minimarket/Facturas/factura_54.pdf','VENTA'),(55,5,12,'2025-11-19 19:51:18',35100.00,50000.00,1,'EFECTIVO',NULL,'C:/Minimarket/Facturas/factura_55.pdf','VENTA'),(56,5,12,'2025-11-26 16:06:15',23400.00,50000.00,1,'EFECTIVO',NULL,'C:/Minimarket/Facturas/factura_56.pdf','VENTA'),(57,5,10,'2025-12-09 20:06:48',23400.00,50000.00,1,'EFECTIVO',NULL,'C:/Minimarket/Facturas/factura_57.pdf','VENTA'),(58,5,12,'2025-12-10 23:42:24',23400.00,50000.00,1,'EFECTIVO',NULL,'C:/Minimarket/Facturas/factura_58.pdf','VENTA'),(59,5,12,'2025-12-15 23:51:32',20700.00,50000.00,1,'EFECTIVO',NULL,'C:/Minimarket/Facturas/factura_59.pdf','VENTA'),(60,10,9,'2025-12-16 20:11:29',26100.00,50000.00,1,'EFECTIVO',NULL,'C:/Minimarket/Facturas/factura_60.pdf','VENTA'),(61,5,12,'2025-12-16 20:40:41',32400.00,40000.00,1,'EFECTIVO',NULL,'C:/Minimarket/Facturas/factura_61.pdf','VENTA'),(62,10,9,'2026-01-20 22:46:15',26100.00,50000.00,1,'EFECTIVO',NULL,'C:/Minimarket/Facturas/factura_62.pdf','VENTA');
/*!40000 ALTER TABLE `venta` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-01-21 14:16:57
