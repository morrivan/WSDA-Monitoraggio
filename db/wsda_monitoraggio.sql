-- MySQL dump 10.13  Distrib 9.5.0, for Linux (aarch64)
--
-- Host: localhost    Database: wsda_monitoraggio
-- ------------------------------------------------------
-- Server version	9.5.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `wsda_monitoraggio`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `wsda_monitoraggio` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `wsda_monitoraggio`;

--
-- Table structure for table `monitoraggio_distributori`
--

DROP TABLE IF EXISTS `monitoraggio_distributori`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `monitoraggio_distributori` (
  `id` varchar(10) NOT NULL,
  `location` varchar(255) NOT NULL,
  `latitude` double DEFAULT NULL,
  `longitude` double DEFAULT NULL,
  `status` enum('ACTIVE','INACTIVE','SUSPENDED','FAULT') DEFAULT 'ACTIVE',
  `last_heartbeat` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `monitoraggio_distributori`
--

LOCK TABLES `monitoraggio_distributori` WRITE;
/*!40000 ALTER TABLE `monitoraggio_distributori` DISABLE KEYS */;
INSERT INTO `monitoraggio_distributori` VALUES ('D001','Edificio 6 - Terzo Piano',4.3234,49.33,'ACTIVE','2026-01-16 22:36:56'),('D002','Edificio 8 - Primo Piano Scala F',12.574,23.834,'ACTIVE','2026-01-16 18:58:10'),('D003','Edificio 9 - Piano Terra',11.231,21.432,'ACTIVE','2026-01-13 14:44:30'),('D004','Edificio 19 - Piano Terra',11.918,22.391,'ACTIVE','2026-01-13 14:44:26'),('D005','Edificio 7 - Piano Terra',12.689,34.291,'ACTIVE','2026-01-16 18:58:16');
/*!40000 ALTER TABLE `monitoraggio_distributori` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-01-17 18:09:44
