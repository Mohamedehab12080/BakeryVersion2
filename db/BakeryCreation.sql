CREATE DATABASE  IF NOT EXISTS `bakery` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `bakery`;
-- MySQL dump 10.13  Distrib 8.0.28, for Win64 (x86_64)
--
-- Host: localhost    Database: bakery
-- ------------------------------------------------------
-- Server version	8.0.28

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
-- Table structure for table `bakery_invoice`
--

DROP TABLE IF EXISTS `bakery_invoice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bakery_invoice` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `customer_id` int DEFAULT NULL,
  `day_model_id` bigint DEFAULT NULL,
  `total` double DEFAULT NULL,
  `carNumber` varchar(100) DEFAULT NULL,
  `destination` varchar(255) DEFAULT NULL,
  `created_by` varchar(100) DEFAULT NULL,
  `created_date` datetime DEFAULT NULL,
  `updated_by` varchar(100) DEFAULT NULL,
  `updated_date` datetime DEFAULT NULL,
  `state` tinyint(1) DEFAULT '1',
  `written_total` varchar(100) DEFAULT NULL,
  `invoice_day_count` varchar(100) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT '0',
  `driver_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `customer_id` (`customer_id`),
  KEY `day_model_id` (`day_model_id`),
  KEY `fk_driver_user` (`driver_id`),
  CONSTRAINT `bakery_invoice_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `customer` (`id`),
  CONSTRAINT `bakery_invoice_ibfk_2` FOREIGN KEY (`day_model_id`) REFERENCES `day_model` (`id`),
  CONSTRAINT `fk_driver_user` FOREIGN KEY (`driver_id`) REFERENCES `customer` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bakery_invoice`
--

LOCK TABLES `bakery_invoice` WRITE;
/*!40000 ALTER TABLE `bakery_invoice` DISABLE KEYS */;
INSERT INTO `bakery_invoice` VALUES (1,28,1,91.2,'','الجيزة',NULL,'2025-08-06 14:24:01',NULL,'2025-08-06 14:53:57',0,NULL,'1',0,12),(2,29,1,54.66,'','الجيزة',NULL,'2025-08-06 14:24:01',NULL,'2025-08-08 13:49:29',0,NULL,'2',0,12),(3,28,1,91.2,'','الجيزة',NULL,'2025-08-06 14:34:30',NULL,'2025-08-08 13:56:23',0,NULL,'1',0,12),(4,29,1,54.66,'','الجيزة',NULL,'2025-08-06 14:34:30',NULL,'2025-08-08 13:56:22',0,NULL,'2',0,12),(5,28,1,91.2,'9492 ط ن','الجيزة',NULL,'2025-08-06 14:52:42',NULL,'2025-08-08 13:56:22',0,NULL,'1',0,13),(6,29,1,54.66,'9492 ط ن','الجيزة',NULL,'2025-08-06 14:52:42',NULL,'2025-08-08 13:56:23',0,NULL,'2',0,13),(7,28,1,91.2,'9492 ط ن','الجيزة',NULL,'2025-08-08 13:41:06',NULL,'2025-08-08 13:56:24',0,NULL,'1',0,13),(8,29,1,54.66,'9492 ط ن','الجيزة',NULL,'2025-08-08 13:41:06',NULL,'2025-08-08 13:56:24',0,NULL,'2',0,13),(9,28,1,91.2,'9531 ه ف','الجيزة',NULL,'2025-08-08 13:54:09',NULL,'2025-08-08 13:56:25',0,NULL,'1',0,1),(10,29,1,54.66,'9531 ه ف','الجيزة',NULL,'2025-08-08 13:54:09',NULL,'2025-08-08 13:56:25',0,NULL,'2',0,1),(11,28,1,91.2,'9569 ط ن','الجيزة','','2025-08-08 13:58:41',NULL,'2025-08-08 13:58:41',1,'واحد وتسعون جنيهاً وعشرون قرشاً فقط','1',0,13),(12,29,1,54,'9531 ه ف','الجيزة','','2025-08-08 14:30:54',NULL,'2025-08-08 14:30:54',1,'أربعة وخمسون جنيهاً فقط','2',0,13),(13,28,1,91.2,'9569 ط ن','الجيزة',NULL,'2025-08-08 16:35:33',NULL,'2025-08-08 16:35:33',1,NULL,'3',0,13);
/*!40000 ALTER TABLE `bakery_invoice` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `car`
--

DROP TABLE IF EXISTS `car`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `car` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `car`
--

LOCK TABLES `car` WRITE;
/*!40000 ALTER TABLE `car` DISABLE KEYS */;
/*!40000 ALTER TABLE `car` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `changes_log`
--

DROP TABLE IF EXISTS `changes_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `changes_log` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) DEFAULT NULL,
  `prevValue` double DEFAULT NULL,
  `updatedValue` double DEFAULT NULL,
  `created_by` varchar(100) DEFAULT NULL,
  `created_date` datetime DEFAULT NULL,
  `updated_by` varchar(100) DEFAULT NULL,
  `updated_date` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `changes_log`
--

LOCK TABLES `changes_log` WRITE;
/*!40000 ALTER TABLE `changes_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `changes_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `constants`
--

DROP TABLE IF EXISTS `constants`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `constants` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) DEFAULT NULL,
  `value` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `constants`
--

LOCK TABLES `constants` WRITE;
/*!40000 ALTER TABLE `constants` DISABLE KEYS */;
INSERT INTO `constants` VALUES (1,'رقم المطحن','38172205');
/*!40000 ALTER TABLE `constants` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contractor_customer_relations`
--

DROP TABLE IF EXISTS `contractor_customer_relations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contractor_customer_relations` (
  `id` int NOT NULL AUTO_INCREMENT,
  `contractor_id` int DEFAULT NULL,
  `customer_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `contractor_id` (`contractor_id`,`customer_id`),
  KEY `customer_id` (`customer_id`),
  CONSTRAINT `contractor_customer_relations_ibfk_1` FOREIGN KEY (`contractor_id`) REFERENCES `customer` (`id`),
  CONSTRAINT `contractor_customer_relations_ibfk_2` FOREIGN KEY (`customer_id`) REFERENCES `customer` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contractor_customer_relations`
--

LOCK TABLES `contractor_customer_relations` WRITE;
/*!40000 ALTER TABLE `contractor_customer_relations` DISABLE KEYS */;
INSERT INTO `contractor_customer_relations` VALUES (1,1,12),(2,1,13),(23,1,28),(24,1,29),(3,2,14),(4,2,15),(5,3,16),(7,3,18),(8,3,19),(9,4,20),(10,6,21),(11,6,22),(12,7,23),(13,8,24),(14,8,25),(15,9,26),(22,9,27);
/*!40000 ALTER TABLE `contractor_customer_relations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contractorcar`
--

DROP TABLE IF EXISTS `contractorcar`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contractorcar` (
  `id` int NOT NULL AUTO_INCREMENT,
  `contractor_id` int DEFAULT NULL,
  `carNumber` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `carNumber` (`carNumber`)
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contractorcar`
--

LOCK TABLES `contractorcar` WRITE;
/*!40000 ALTER TABLE `contractorcar` DISABLE KEYS */;
INSERT INTO `contractorcar` VALUES (1,1,'9492 ط ن'),(2,1,'9531 ه ف'),(3,1,'9569 ط ن'),(4,2,'167 ق ج د'),(5,2,'391 ط ه ف'),(6,3,'8987 ك ب'),(7,3,'5394 ر ج'),(8,3,'1742 طس'),(9,4,'5285 ف م'),(10,5,'9496 م ي'),(11,6,'9452 ي ب'),(12,6,'9143 ق س'),(13,7,'7625 ر ج'),(14,8,'7518 ه ف'),(15,8,'4719 ي ف'),(16,9,'7981 ط س'),(17,9,'4643 ك ج'),(18,9,'2125 ن ه'),(19,9,'5517 ف ج'),(20,10,'3249 ص  ج'),(21,11,'3321 د  ن'),(22,16,NULL),(23,19,NULL),(24,22,NULL);
/*!40000 ALTER TABLE `contractorcar` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `customer`
--

DROP TABLE IF EXISTS `customer`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customer` (
  `id` int NOT NULL,
  `remained` double DEFAULT NULL,
  `customerType` enum('BAKERY','CONTRACTOR','CONTRACTOR_DRIVER','DRIVER') NOT NULL,
  `contractor_id` int DEFAULT NULL,
  `carNumber` varchar(55) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `carNumber_UNIQUE` (`carNumber`),
  KEY `contractor_id` (`contractor_id`),
  CONSTRAINT `customer_ibfk_2` FOREIGN KEY (`contractor_id`) REFERENCES `customer` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `customer`
--

LOCK TABLES `customer` WRITE;
/*!40000 ALTER TABLE `customer` DISABLE KEYS */;
INSERT INTO `customer` VALUES (1,0,'CONTRACTOR_DRIVER',NULL,NULL,0),(2,0,'CONTRACTOR_DRIVER',NULL,NULL,0),(3,0,'CONTRACTOR_DRIVER',NULL,NULL,0),(4,0,'CONTRACTOR_DRIVER',NULL,NULL,0),(5,0,'CONTRACTOR_DRIVER',NULL,NULL,0),(6,0,'CONTRACTOR_DRIVER',NULL,NULL,0),(7,0,'CONTRACTOR_DRIVER',NULL,NULL,0),(8,0,'CONTRACTOR_DRIVER',NULL,NULL,0),(9,0,'CONTRACTOR_DRIVER',NULL,NULL,0),(10,0,'CONTRACTOR_DRIVER',NULL,NULL,0),(11,0,'CONTRACTOR_DRIVER',NULL,NULL,0),(12,0,'DRIVER',NULL,NULL,0),(13,0,'DRIVER',NULL,NULL,0),(14,0,'DRIVER',NULL,NULL,0),(15,0,'DRIVER',NULL,NULL,0),(16,0,'DRIVER',NULL,NULL,0),(18,0,'DRIVER',NULL,NULL,0),(19,0,'DRIVER',NULL,NULL,0),(20,0,'DRIVER',NULL,NULL,0),(21,0,'DRIVER',NULL,NULL,0),(22,0,'DRIVER',NULL,NULL,0),(23,0,'DRIVER',NULL,NULL,0),(24,0,'DRIVER',NULL,NULL,0),(25,0,'DRIVER',NULL,NULL,0),(26,0,'DRIVER',NULL,NULL,0),(27,0,'DRIVER',NULL,NULL,0),(28,20,'BAKERY',NULL,NULL,0),(29,11,'BAKERY',NULL,NULL,0);
/*!40000 ALTER TABLE `customer` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `day_model`
--

DROP TABLE IF EXISTS `day_model`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `day_model` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `date` date DEFAULT NULL,
  `billCount` bigint DEFAULT NULL,
  `day_flag` tinyint(1) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `day_model`
--

LOCK TABLES `day_model` WRITE;
/*!40000 ALTER TABLE `day_model` DISABLE KEYS */;
INSERT INTO `day_model` VALUES (1,'2025-08-05',2,1);
/*!40000 ALTER TABLE `day_model` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `employee`
--

DROP TABLE IF EXISTS `employee`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `employee` (
  `id` int NOT NULL,
  `password` varchar(255) DEFAULT NULL,
  `salary` double DEFAULT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `employee_ibfk_1` FOREIGN KEY (`id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `employee`
--

LOCK TABLES `employee` WRITE;
/*!40000 ALTER TABLE `employee` DISABLE KEYS */;
/*!40000 ALTER TABLE `employee` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inv_statement`
--

DROP TABLE IF EXISTS `inv_statement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inv_statement` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `price` double DEFAULT NULL,
  `created_by` varchar(100) DEFAULT NULL,
  `created_date` datetime DEFAULT NULL,
  `updated_by` varchar(100) DEFAULT NULL,
  `updated_date` datetime DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inv_statement`
--

LOCK TABLES `inv_statement` WRITE;
/*!40000 ALTER TABLE `inv_statement` DISABLE KEYS */;
INSERT INTO `inv_statement` VALUES (1,'دقيق بلدي استخراج ٨٧٫٥',0,'admin','2025-07-25 14:30:00',NULL,NULL,0),(2,'نخالة ناعمة',2,'admin','2025-07-26 10:00:00',NULL,NULL,0),(5,'تأمين فوارغ نخالة',10,'admin','2025-07-25 15:30:00',NULL,NULL,0),(7,'نقابة عمال',0.01,'admin','2025-07-25 15:30:00',NULL,NULL,0),(9,'صندوق الخدمات',0.05,'admin','2025-07-25 15:30:00',NULL,NULL,0);
/*!40000 ALTER TABLE `inv_statement` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inventory`
--

DROP TABLE IF EXISTS `inventory`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory` (
  `id` int NOT NULL AUTO_INCREMENT,
  `statement_id` int DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `productQuantity` double DEFAULT NULL,
  `created_by` varchar(100) DEFAULT NULL,
  `created_date` datetime DEFAULT NULL,
  `updated_by` varchar(100) DEFAULT NULL,
  `updated_date` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `statement_id` (`statement_id`),
  CONSTRAINT `inventory_ibfk_1` FOREIGN KEY (`statement_id`) REFERENCES `inv_statement` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inventory`
--

LOCK TABLES `inventory` WRITE;
/*!40000 ALTER TABLE `inventory` DISABLE KEYS */;
/*!40000 ALTER TABLE `inventory` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `invoice_item`
--

DROP TABLE IF EXISTS `invoice_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `invoice_item` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `statement_id` int DEFAULT NULL,
  `bakery_invoice_id` bigint DEFAULT NULL,
  `count` double DEFAULT NULL,
  `weight` double DEFAULT NULL,
  `rowTotal` double DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `bakery_invoice_id` (`bakery_invoice_id`),
  KEY `statement_id` (`statement_id`),
  CONSTRAINT `invoice_item_ibfk_1` FOREIGN KEY (`bakery_invoice_id`) REFERENCES `bakery_invoice` (`id`),
  CONSTRAINT `invoice_item_ibfk_2` FOREIGN KEY (`statement_id`) REFERENCES `inv_statement` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=54 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `invoice_item`
--

LOCK TABLES `invoice_item` WRITE;
/*!40000 ALTER TABLE `invoice_item` DISABLE KEYS */;
INSERT INTO `invoice_item` VALUES (1,1,3,20,0,0),(2,2,3,0,30,80),(3,5,3,0,0,10),(4,7,3,0,0,0.2),(5,9,3,0,0,1),(6,1,4,11,0,0),(7,2,4,0,16.5,44),(8,5,4,0,0,10),(9,7,4,0,0,0.11),(10,9,4,0,0,0.55),(11,1,5,20,0,0),(12,2,5,0,30,80),(13,5,5,0,0,10),(14,7,5,0,0,0.2),(15,9,5,0,0,1),(16,1,6,11,0,0),(17,2,6,0,16.5,44),(18,5,6,0,0,10),(19,7,6,0,0,0.11),(20,9,6,0,0,0.55),(21,1,7,20,0,0),(22,2,7,0,30,80),(23,5,7,0,0,10),(24,7,7,0,0,0.2),(25,9,7,0,0,1),(26,1,8,11,0,0),(27,2,8,0,16.5,44),(28,5,8,0,0,10),(29,7,8,0,0,0.11),(30,9,8,0,0,0.55),(31,1,9,20,0,0),(32,2,9,0,30,80),(33,5,9,0,0,10),(34,7,9,0,0,0.2),(35,9,9,0,0,1),(36,1,10,11,0,0),(37,2,10,0,16.5,44),(38,5,10,0,0,10),(39,7,10,0,0,0.11),(40,9,10,0,0,0.55),(41,1,11,20,0,0),(42,2,11,0,30,80),(43,5,11,0,0,10),(44,7,11,0,0,0.2),(45,9,11,0,0,1),(46,1,12,11,0,0),(47,2,12,0,16.5,44),(48,5,12,0,0,10),(49,1,13,20,0,0),(50,2,13,0,30,80),(51,5,13,0,0,10),(52,7,13,0,0,0.2),(53,9,13,0,0,1);
/*!40000 ALTER TABLE `invoice_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=30 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'محمد مجدي كمال',NULL,'طموه',NULL,0),(2,'ناصر إبراهيم امام',NULL,'طموه',NULL,0),(3,'محمد حسن عبد الرزاق',NULL,'طموه',NULL,0),(4,'هاله احمد علي',NULL,'طموه',NULL,0),(5,'محمد احمد علي',NULL,'طموه',NULL,0),(6,'حماده عيد عبد الرازق',NULL,'طموه',NULL,0),(7,'اشرف احمد محمد',NULL,'طموه',NULL,0),(8,'محمد مسعد عنتر',NULL,'طموه',NULL,0),(9,'عمر أنور حسين',NULL,'طموه',NULL,0),(10,'وليد عاشور سيد',NULL,'طموه',NULL,0),(11,'دياب عمر احمد',NULL,'طموه',NULL,0),(12,'عبد المجيد سعيد كمال',NULL,'طموه',NULL,0),(13,'احمد محمد كمال',NULL,'طموه',NULL,0),(14,'محمود ناصر امام',NULL,'طموه',NULL,0),(15,'احمد مصطفي ربيع',NULL,'طموه',NULL,0),(16,'حسن رسمي محروس',NULL,'طموه',NULL,0),(18,'اسلام رسمي محروس',NULL,'طموه',NULL,0),(19,'احمد رمضان احمد',NULL,'طموه',NULL,0),(20,'اسلام احمد علي',NULL,'طموه',NULL,0),(21,'عبدالعليم طه',NULL,'طموه',NULL,0),(22,'حسن مصطفي',NULL,'طموه',NULL,0),(23,'محمد احمد محمد',NULL,'طموه',NULL,0),(24,'مسعد عنتر حسن',NULL,'طموه',NULL,0),(25,'حماده رمضان محمد',NULL,'طموه',NULL,0),(26,'سليمان ابراهيم علي',NULL,'طموه',NULL,0),(27,'احمد جمعه عبد الدايم',NULL,'طموه',NULL,0),(28,'احمد محمد حسانين',NULL,'الجيزة',NULL,0),(29,'محمد احمد عبدالعليم',NULL,'الجيزة',NULL,0);
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-08-08 18:58:02
