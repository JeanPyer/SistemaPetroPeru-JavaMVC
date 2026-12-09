CREATE DATABASE  IF NOT EXISTS `petroperu_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `petroperu_db`;
-- MySQL dump 10.13  Distrib 8.0.43, for Win64 (x86_64)
--
-- Host: localhost    Database: petroperu_db
-- ------------------------------------------------------
-- Server version	9.7.4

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
SET @MYSQLDUMP_TEMP_LOG_BIN = @@SESSION.SQL_LOG_BIN;
SET @@SESSION.SQL_LOG_BIN= 0;

--
-- GTID state at the beginning of the backup 
--

SET @@GLOBAL.GTID_PURGED=/*!80000 '+'*/ '4d14123b-f1e6-11f1-a95b-ace2d3669ef2:1-115';

--
-- Table structure for table `cliente_mayorista`
--

DROP TABLE IF EXISTS `cliente_mayorista`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cliente_mayorista` (
  `id_cliente` int NOT NULL AUTO_INCREMENT,
  `ruc` varchar(11) NOT NULL,
  `razon_social` varchar(150) NOT NULL,
  `direccion_fiscal` varchar(200) NOT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  `email_contacto` varchar(100) NOT NULL,
  `estado` varchar(20) NOT NULL DEFAULT 'ACTIVO',
  PRIMARY KEY (`id_cliente`),
  UNIQUE KEY `ruc` (`ruc`),
  CONSTRAINT `cliente_mayorista_chk_1` CHECK ((`estado` in (_utf8mb4'ACTIVO',_utf8mb4'INACTIVO',_utf8mb4'BLOQUEADO')))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cliente_mayorista`
--

LOCK TABLES `cliente_mayorista` WRITE;
/*!40000 ALTER TABLE `cliente_mayorista` DISABLE KEYS */;
INSERT INTO `cliente_mayorista` VALUES (1,'20100128056','ESTACION DE SERVICIOS EL SOL S.A.C.','Av. Universitaria 1450, Lima','01-4521890','compras@elsol.pe','ACTIVO'),(2,'20512345678','TRANSPORTES Y COMBUSTIBLES DEL NORTE S.A.','Panamericana Norte Km 25, Lima','01-5512340','logistica@tcnorte.pe','ACTIVO'),(3,'20609876543','GRIFOS UNIDOS DEL PERU E.I.R.L.','Av. Argentina 2300, Callao','01-4298811','gerencia@grifosunidos.pe','ACTIVO'),(4,'20554433221','SERVICENTRO NORTE S.A.C.','Calle Las Aguilas 350 - Los Olivos','01-7435550','servicentro@gmail.com','ACTIVO');
/*!40000 ALTER TABLE `cliente_mayorista` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ficha_stock`
--

DROP TABLE IF EXISTS `ficha_stock`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ficha_stock` (
  `id_ficha` int NOT NULL AUTO_INCREMENT,
  `id_tanque` int NOT NULL,
  `id_usuario` int NOT NULL,
  `fecha_actualizacion` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `volumen_fisico` decimal(12,2) NOT NULL DEFAULT '0.00',
  `temperatura_f` decimal(5,2) NOT NULL,
  `densidad_api` decimal(5,2) NOT NULL,
  `volumen_corregido` decimal(12,2) NOT NULL DEFAULT '0.00',
  PRIMARY KEY (`id_ficha`),
  KEY `id_tanque` (`id_tanque`),
  KEY `id_usuario` (`id_usuario`),
  CONSTRAINT `ficha_stock_ibfk_1` FOREIGN KEY (`id_tanque`) REFERENCES `tanque` (`id_tanque`),
  CONSTRAINT `ficha_stock_ibfk_2` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ficha_stock`
--

LOCK TABLES `ficha_stock` WRITE;
/*!40000 ALTER TABLE `ficha_stock` DISABLE KEYS */;
INSERT INTO `ficha_stock` VALUES (1,2,3,'2026-12-09 03:29:40',0.00,78.50,36.20,0.00),(2,1,3,'2026-12-09 03:32:11',0.00,78.50,36.20,0.00),(3,1,3,'2026-12-09 03:32:37',0.00,78.50,36.20,0.00),(4,1,3,'2026-12-09 03:32:42',0.00,78.50,36.20,0.00),(5,1,3,'2026-12-09 03:32:53',0.00,78.50,36.20,0.00),(6,1,3,'2026-12-09 03:32:55',0.00,78.50,36.20,0.00),(7,1,3,'2026-12-09 03:33:12',0.00,78.50,36.20,0.00),(8,1,3,'2026-12-09 03:33:16',0.00,78.50,36.20,0.00);
/*!40000 ALTER TABLE `ficha_stock` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `guia_remision`
--

DROP TABLE IF EXISTS `guia_remision`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `guia_remision` (
  `id_guia` int NOT NULL AUTO_INCREMENT,
  `id_orden` int NOT NULL,
  `numero_guia_e` varchar(20) NOT NULL,
  `fecha_emision` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `volumen_despachado` decimal(12,2) NOT NULL,
  `hash_sunat` varchar(100) NOT NULL,
  `estado_emision` varchar(20) NOT NULL DEFAULT 'EMITIDA',
  PRIMARY KEY (`id_guia`),
  UNIQUE KEY `id_orden` (`id_orden`),
  UNIQUE KEY `numero_guia_e` (`numero_guia_e`),
  CONSTRAINT `guia_remision_ibfk_1` FOREIGN KEY (`id_orden`) REFERENCES `orden_despacho` (`id_orden`),
  CONSTRAINT `guia_remision_chk_1` CHECK ((`estado_emision` in (_utf8mb4'EMITIDA',_utf8mb4'ANULADA')))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `guia_remision`
--

LOCK TABLES `guia_remision` WRITE;
/*!40000 ALTER TABLE `guia_remision` DISABLE KEYS */;
INSERT INTO `guia_remision` VALUES (1,1,'T001-00001','2026-12-08 22:13:38',1000.00,'a8b4ad01-cd27-44d2-8c09-97c4e7f9413c','EMITIDA'),(2,2,'T001-00002','2026-12-09 04:10:12',2000.00,'c03b3df6-2f19-4c6f-b8f5-c0f12dcee095','EMITIDA');
/*!40000 ALTER TABLE `guia_remision` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `linea_credito`
--

DROP TABLE IF EXISTS `linea_credito`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `linea_credito` (
  `id_linea` int NOT NULL AUTO_INCREMENT,
  `id_cliente` int NOT NULL,
  `monto_aprobado` decimal(14,2) NOT NULL,
  `monto_utilizado` decimal(14,2) NOT NULL DEFAULT '0.00',
  `saldo_disponible` decimal(14,2) NOT NULL,
  `estado_linea` varchar(20) NOT NULL DEFAULT 'VIGENTE',
  PRIMARY KEY (`id_linea`),
  UNIQUE KEY `id_cliente` (`id_cliente`),
  CONSTRAINT `linea_credito_ibfk_1` FOREIGN KEY (`id_cliente`) REFERENCES `cliente_mayorista` (`id_cliente`) ON DELETE CASCADE,
  CONSTRAINT `linea_credito_chk_1` CHECK ((`monto_aprobado` >= 0)),
  CONSTRAINT `linea_credito_chk_2` CHECK ((`monto_utilizado` >= 0)),
  CONSTRAINT `linea_credito_chk_3` CHECK ((`saldo_disponible` >= 0)),
  CONSTRAINT `linea_credito_chk_4` CHECK ((`estado_linea` in (_utf8mb4'VIGENTE',_utf8mb4'SUSPENDIDA',_utf8mb4'AGOTADA')))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `linea_credito`
--

LOCK TABLES `linea_credito` WRITE;
/*!40000 ALTER TABLE `linea_credito` DISABLE KEYS */;
INSERT INTO `linea_credito` VALUES (1,1,500000.00,143500.00,356500.00,'VIGENTE'),(2,2,250000.00,200000.00,50000.00,'VIGENTE'),(3,3,150000.00,100000.00,50000.00,'VIGENTE'),(4,4,20000.00,0.00,20000.00,'VIGENTE');
/*!40000 ALTER TABLE `linea_credito` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `movimiento_inventario`
--

DROP TABLE IF EXISTS `movimiento_inventario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `movimiento_inventario` (
  `id_movimiento` int NOT NULL AUTO_INCREMENT,
  `id_tanque` int NOT NULL,
  `id_orden` int DEFAULT NULL,
  `tipo_movimiento` varchar(20) NOT NULL,
  `volumen_movido` decimal(12,2) NOT NULL,
  `stock_anterior` decimal(12,2) NOT NULL,
  `stock_nuevo` decimal(12,2) NOT NULL,
  `fecha_hora` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_movimiento`),
  KEY `id_tanque` (`id_tanque`),
  KEY `id_orden` (`id_orden`),
  CONSTRAINT `movimiento_inventario_ibfk_1` FOREIGN KEY (`id_tanque`) REFERENCES `tanque` (`id_tanque`),
  CONSTRAINT `movimiento_inventario_ibfk_2` FOREIGN KEY (`id_orden`) REFERENCES `orden_despacho` (`id_orden`),
  CONSTRAINT `movimiento_inventario_chk_1` CHECK ((`tipo_movimiento` in (_utf8mb4'RESERVA',_utf8mb4'DESPACHO',_utf8mb4'INGRESO',_utf8mb4'AJUSTE')))
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `movimiento_inventario`
--

LOCK TABLES `movimiento_inventario` WRITE;
/*!40000 ALTER TABLE `movimiento_inventario` DISABLE KEYS */;
INSERT INTO `movimiento_inventario` VALUES (1,1,NULL,'RESERVA',1000.00,65000.00,64000.00,'2026-12-08 22:04:44'),(2,1,1,'DESPACHO',1000.00,1000.00,0.00,'2026-12-08 22:13:38'),(3,2,NULL,'INGRESO',5000.00,12000.00,17000.00,'2026-12-09 03:29:41'),(4,1,NULL,'AJUSTE',6000.00,64000.00,58000.00,'2026-12-09 03:32:12'),(5,1,NULL,'AJUSTE',5000.00,58000.00,63000.00,'2026-12-09 03:32:37'),(6,1,NULL,'AJUSTE',5000.00,63000.00,68000.00,'2026-12-09 03:32:42'),(7,1,NULL,'AJUSTE',5000.00,68000.00,63000.00,'2026-12-09 03:32:53'),(8,1,NULL,'AJUSTE',5000.00,63000.00,58000.00,'2026-12-09 03:32:55'),(9,1,NULL,'AJUSTE',50000.00,58000.00,8000.00,'2026-12-09 03:33:13'),(10,1,NULL,'AJUSTE',50000.00,8000.00,58000.00,'2026-12-09 03:33:16'),(11,4,NULL,'RESERVA',2000.00,25000.00,23000.00,'2026-12-09 03:48:01'),(12,4,2,'DESPACHO',2000.00,2000.00,0.00,'2026-12-09 04:10:12');
/*!40000 ALTER TABLE `movimiento_inventario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orden_despacho`
--

DROP TABLE IF EXISTS `orden_despacho`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orden_despacho` (
  `id_orden` int NOT NULL AUTO_INCREMENT,
  `codigo_orden` varchar(20) NOT NULL,
  `id_solicitud` int NOT NULL,
  `id_tanque` int NOT NULL,
  `placa_cisterna` varchar(10) NOT NULL,
  `conductor_dni` varchar(8) NOT NULL,
  `conductor_nombre` varchar(150) NOT NULL,
  `volumen_autorizado` decimal(12,2) NOT NULL,
  `fecha_programacion` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `estado_orden` varchar(20) NOT NULL DEFAULT 'PROGRAMADA',
  PRIMARY KEY (`id_orden`),
  UNIQUE KEY `codigo_orden` (`codigo_orden`),
  KEY `id_solicitud` (`id_solicitud`),
  KEY `id_tanque` (`id_tanque`),
  CONSTRAINT `orden_despacho_ibfk_1` FOREIGN KEY (`id_solicitud`) REFERENCES `solicitud_pedido` (`id_solicitud`),
  CONSTRAINT `orden_despacho_ibfk_2` FOREIGN KEY (`id_tanque`) REFERENCES `tanque` (`id_tanque`),
  CONSTRAINT `orden_despacho_chk_1` CHECK ((`volumen_autorizado` > 0)),
  CONSTRAINT `orden_despacho_chk_2` CHECK ((`estado_orden` in (_utf8mb4'PROGRAMADA',_utf8mb4'EN_PROCESO',_utf8mb4'LLENADO_CONCLUIDO',_utf8mb4'DESPACHADA')))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orden_despacho`
--

LOCK TABLES `orden_despacho` WRITE;
/*!40000 ALTER TABLE `orden_despacho` DISABLE KEYS */;
INSERT INTO `orden_despacho` VALUES (1,'ORD-00001',1,1,'JDK-001','06270566','Carlos Moran',1000.00,'2026-12-08 22:07:30','DESPACHADA'),(2,'ORD-00002',3,4,'B4K-982','45678912','Luis Paredes',2000.00,'2026-12-09 03:59:26','DESPACHADA');
/*!40000 ALTER TABLE `orden_despacho` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pesaje`
--

DROP TABLE IF EXISTS `pesaje`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pesaje` (
  `id_pesaje` int NOT NULL AUTO_INCREMENT,
  `id_orden` int NOT NULL,
  `id_usuario` int NOT NULL,
  `peso_inicial_kg` decimal(10,2) NOT NULL,
  `peso_final_kg` decimal(10,2) DEFAULT NULL,
  `peso_neto_kg` decimal(10,2) DEFAULT NULL,
  `volumen_calculado_gal` decimal(12,2) DEFAULT NULL,
  `fecha_hora_ingreso` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `fecha_hora_salida` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id_pesaje`),
  UNIQUE KEY `id_orden` (`id_orden`),
  KEY `id_usuario` (`id_usuario`),
  CONSTRAINT `pesaje_ibfk_1` FOREIGN KEY (`id_orden`) REFERENCES `orden_despacho` (`id_orden`),
  CONSTRAINT `pesaje_ibfk_2` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`),
  CONSTRAINT `pesaje_chk_1` CHECK ((`peso_inicial_kg` > 0)),
  CONSTRAINT `pesaje_chk_2` CHECK ((`peso_neto_kg` >= 0)),
  CONSTRAINT `pesaje_chk_3` CHECK ((`volumen_calculado_gal` >= 0)),
  CONSTRAINT `pesaje_chk_4` CHECK ((`peso_final_kg` >= `peso_inicial_kg`))
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pesaje`
--

LOCK TABLES `pesaje` WRITE;
/*!40000 ALTER TABLE `pesaje` DISABLE KEYS */;
INSERT INTO `pesaje` VALUES (4,1,1,12000.00,15200.00,3200.00,1000.00,'2026-12-08 22:07:30','2026-12-08 22:13:38'),(5,2,4,12000.00,18400.00,6400.00,2000.00,'2026-12-09 03:59:26','2026-12-09 04:03:01');
/*!40000 ALTER TABLE `pesaje` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `solicitud_pedido`
--

DROP TABLE IF EXISTS `solicitud_pedido`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `solicitud_pedido` (
  `id_solicitud` int NOT NULL AUTO_INCREMENT,
  `codigo_pedido` varchar(20) NOT NULL,
  `id_cliente` int NOT NULL,
  `id_usuario` int NOT NULL,
  `fecha_solicitud` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `producto` varchar(50) NOT NULL,
  `volumen_solicitado` decimal(12,2) NOT NULL,
  `monto_estimado` decimal(14,2) NOT NULL,
  `estado_pedido` varchar(20) NOT NULL DEFAULT 'PENDIENTE',
  PRIMARY KEY (`id_solicitud`),
  UNIQUE KEY `codigo_pedido` (`codigo_pedido`),
  KEY `id_cliente` (`id_cliente`),
  KEY `id_usuario` (`id_usuario`),
  CONSTRAINT `solicitud_pedido_ibfk_1` FOREIGN KEY (`id_cliente`) REFERENCES `cliente_mayorista` (`id_cliente`),
  CONSTRAINT `solicitud_pedido_ibfk_2` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`),
  CONSTRAINT `solicitud_pedido_chk_1` CHECK ((`volumen_solicitado` > 0)),
  CONSTRAINT `solicitud_pedido_chk_2` CHECK ((`monto_estimado` > 0)),
  CONSTRAINT `solicitud_pedido_chk_3` CHECK ((`estado_pedido` in (_utf8mb4'PENDIENTE',_utf8mb4'APROBADO',_utf8mb4'RECHAZADO',_utf8mb4'FACTURADO',_utf8mb4'DESPACHADO')))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `solicitud_pedido`
--

LOCK TABLES `solicitud_pedido` WRITE;
/*!40000 ALTER TABLE `solicitud_pedido` DISABLE KEYS */;
INSERT INTO `solicitud_pedido` VALUES (1,'PED-00001',1,1,'2026-12-08 22:04:44','DIESEL B5 S-50',1000.00,14500.00,'DESPACHADO'),(2,'PED-00002',3,1,'2026-12-08 22:05:07','DIESEL B5 S-50',1000.00,14500.00,'RECHAZADO'),(3,'PED-00003',1,2,'2026-12-09 03:48:01','DIESEL B5 S-50',2000.00,29000.00,'FACTURADO'),(4,'PED-00004',3,2,'2026-12-09 03:48:54','DIESEL B5 S-50',1000.00,14500.00,'RECHAZADO');
/*!40000 ALTER TABLE `solicitud_pedido` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tanque`
--

DROP TABLE IF EXISTS `tanque`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tanque` (
  `id_tanque` int NOT NULL AUTO_INCREMENT,
  `codigo_tanque` varchar(20) NOT NULL,
  `producto` varchar(50) NOT NULL,
  `capacidad_total` decimal(12,2) NOT NULL,
  `stock_disponible` decimal(12,2) NOT NULL,
  `stock_reservado` decimal(12,2) NOT NULL DEFAULT '0.00',
  `stock_minimo` decimal(12,2) NOT NULL,
  `estado_tanque` varchar(20) NOT NULL DEFAULT 'OPERATIVO',
  PRIMARY KEY (`id_tanque`),
  UNIQUE KEY `codigo_tanque` (`codigo_tanque`),
  CONSTRAINT `tanque_chk_1` CHECK ((`capacidad_total` > 0)),
  CONSTRAINT `tanque_chk_2` CHECK ((`stock_disponible` >= 0)),
  CONSTRAINT `tanque_chk_3` CHECK ((`stock_reservado` >= 0)),
  CONSTRAINT `tanque_chk_4` CHECK ((`stock_minimo` >= 0)),
  CONSTRAINT `tanque_chk_5` CHECK ((`estado_tanque` in (_utf8mb4'OPERATIVO',_utf8mb4'EN_MANTENIMIENTO',_utf8mb4'FUERA_SERVICIO')))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tanque`
--

LOCK TABLES `tanque` WRITE;
/*!40000 ALTER TABLE `tanque` DISABLE KEYS */;
INSERT INTO `tanque` VALUES (1,'TK-D2-01','DIESEL B5 S-50',100000.00,58000.00,0.00,15000.00,'OPERATIVO'),(2,'TK-G90-02','GASOHOL REGULAR',80000.00,17000.00,0.00,15000.00,'OPERATIVO'),(3,'TK-G95-03','GASOHOL PREMIUM',80000.00,52000.00,0.00,12000.00,'OPERATIVO'),(4,'TK-D2-04','DIESEL B5 S-50',60000.00,23000.00,0.00,10000.00,'OPERATIVO');
/*!40000 ALTER TABLE `tanque` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `id_usuario` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `nombres` varchar(100) NOT NULL,
  `apellidos` varchar(100) NOT NULL,
  `rol` varchar(30) NOT NULL,
  `estado` varchar(20) NOT NULL DEFAULT 'ACTIVO',
  PRIMARY KEY (`id_usuario`),
  UNIQUE KEY `username` (`username`),
  CONSTRAINT `usuario_chk_1` CHECK ((`rol` in (_utf8mb4'ADMINISTRADOR',_utf8mb4'EJECUTIVO_VENTAS',_utf8mb4'OPERADOR_PLANTA',_utf8mb4'DESPACHADOR',_utf8mb4'FACTURADOR'))),
  CONSTRAINT `usuario_chk_2` CHECK ((`estado` in (_utf8mb4'ACTIVO',_utf8mb4'INACTIVO')))
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` VALUES (1,'admin','admin123','Carlos','Mendoza','ADMINISTRADOR','ACTIVO'),(2,'ventas','ventas123','Lucia','Fernandez','EJECUTIVO_VENTAS','ACTIVO'),(3,'planta','planta123','Jorge','Quispe','OPERADOR_PLANTA','ACTIVO'),(4,'despacho','despacho123','Miguel','Torres','DESPACHADOR','ACTIVO'),(5,'facturador','fact123','Elena','Rojas','FACTURADOR','ACTIVO'),(8,'prueba1','66db84d7882ef2321e453772d227c4e4e9a53c96131aac8e6549342dd97b3203','Ana','Loza','OPERADOR_PLANTA','ACTIVO');
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;
SET @@SESSION.SQL_LOG_BIN = @MYSQLDUMP_TEMP_LOG_BIN;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-08 23:51:39
