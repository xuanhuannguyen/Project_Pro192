-- MySQL dump 10.13  Distrib 8.0.42, for Win64 (x86_64)
--
-- Host: localhost    Database: library
-- ------------------------------------------------------
-- Server version	8.0.42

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
-- Table structure for table `book_details`
--

DROP TABLE IF EXISTS `book_details`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `book_details` (
  `book_id` int NOT NULL AUTO_INCREMENT,
  `book_name` varchar(250) DEFAULT NULL,
  `author` varchar(250) DEFAULT NULL,
  `quantity` int DEFAULT NULL,
  PRIMARY KEY (`book_id`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `book_details`
--

LOCK TABLES `book_details` WRITE;
/*!40000 ALTER TABLE `book_details` DISABLE KEYS */;
INSERT INTO `book_details` VALUES (1,'Java','Author1',1),(2,'Pythong','Author 2',0),(3,'C++','Author 3',2),(4,'C#','Author 4',3),(5,'Pascal','Author 5',8),(6,'JavaScript','Author 6',2),(7,'Ruby','Author 7',1),(8,'Go','Author 8',7),(9,'SQL','Author 9',10),(10,'HTML & CSS','Author 10',8),(11,'Kotlin','Author 11',4),(12,'Swift','Author 12',3),(13,'PHP','Author 13',6),(14,'Rust','Author 14',1),(15,'Data Structures & Algorithms','Author 15',5);
/*!40000 ALTER TABLE `book_details` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `issue_book_details`
--

DROP TABLE IF EXISTS `issue_book_details`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `issue_book_details` (
  `id` int NOT NULL AUTO_INCREMENT,
  `book_id` int DEFAULT NULL,
  `book_name` varchar(50) DEFAULT NULL,
  `student_id` varchar(50) DEFAULT NULL,
  `student_name` varchar(50) DEFAULT NULL,
  `issue_date` date DEFAULT NULL,
  `due_date` date DEFAULT NULL,
  `status` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `book_id` (`book_id`),
  KEY `student_id` (`student_id`),
  CONSTRAINT `issue_book_details_ibfk_1` FOREIGN KEY (`book_id`) REFERENCES `book_details` (`book_id`),
  CONSTRAINT `issue_book_details_ibfk_2` FOREIGN KEY (`student_id`) REFERENCES `student_details` (`student_id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `issue_book_details`
--

LOCK TABLES `issue_book_details` WRITE;
/*!40000 ALTER TABLE `issue_book_details` DISABLE KEYS */;
INSERT INTO `issue_book_details` VALUES (1,1,'Java','DE190316','Xuân Huấn','2025-06-01','2025-06-17','pending'),(2,3,'C++','DE201902','Xuân Thắng','2025-06-21','2025-06-23','pending'),(3,5,'Pascal','DE201902','Xuân Thắng','2025-06-22','2025-06-30','Returned'),(4,5,'Pascal','DE210105','Quang Linh','2025-06-17','2025-06-25','pending'),(5,14,'Rust','DE231001','Đỗ Bảo Nam','2025-06-22','2025-06-30','Returned'),(6,15,'Data Structures & Algorithms','DE231001','Đỗ Bảo Nam','2025-06-22','2025-07-31','pending'),(7,10,'HTML & CSS','DE230456','Vũ Đức Mạnh','2025-06-09','2025-07-30','Returned'),(8,11,'Kotlin','DE201902','Xuân Thắng','2025-06-17','2025-06-26','returned'),(9,5,'Pascal','DE230456','Vũ Đức Mạnh','2025-06-17','2025-06-28','returned'),(10,3,'C++','DE190316','Xuân Huấn','2025-07-04','2025-07-07','pending'),(11,4,'C#','DE190316','Xuân Huấn','2025-07-04','2025-07-15','pending');
/*!40000 ALTER TABLE `issue_book_details` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `student_details`
--

DROP TABLE IF EXISTS `student_details`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `student_details` (
  `student_id` varchar(250) NOT NULL,
  `student_name` varchar(250) DEFAULT NULL,
  `email` varchar(250) DEFAULT NULL,
  `class` varchar(250) DEFAULT NULL,
  PRIMARY KEY (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `student_details`
--

LOCK TABLES `student_details` WRITE;
/*!40000 ALTER TABLE `student_details` DISABLE KEYS */;
INSERT INTO `student_details` VALUES ('DE190316','Xuân Huấn','xuanhuanlqd@gmail.com','SE20A04'),('DE199999','Nguyễn Xuân Huấn','nguyenxuanhuan21102005@gmail.com','SE20A04'),('DE201902','Xuân Thắng','xuanthang@gmail.com','SE20A01'),('DE2021312','Hoàng Minh','minhnh0806@gmail.com','SE20A04'),('DE210105','Nguyễn Thị Lan','nguyenthilan@gmail.com','SE20A05'),('DE210234','Trần Văn Bình','tranvanbinh@gmail.com','SE20A04'),('DE210789','Đặng Mỹ Linh','dangmylinh@gmail.com','SE20A05'),('DE211234','Hồ Thanh Trúc','hothanhtruc@gmail.com','SE20A01'),('DE220012','Phạm Anh Tuấn','phamanhtuan@gmail.com','SE20A04'),('DE220567','Lê Minh Khôi','leminhkhoi@gmail.com','SE20A02'),('DE230333','Hoàng Thị Thu','hoangthithu@gmail.com','SE20A05'),('DE230456','Vũ Đức Mạnh','vuducmanh@gmail.com','SE20A02'),('DE231001','Đỗ Bảo Nam','dobaonam@gmail.com','SE20A07');
/*!40000 ALTER TABLE `student_details` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `name` varchar(50) NOT NULL,
  `password` varchar(50) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `contact` varchar(13) DEFAULT NULL,
  `otp` varchar(45) DEFAULT NULL,
  `timeexpired` datetime DEFAULT NULL,
  PRIMARY KEY (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES ('admin','2110','nguyenxuanhuan.dev@gmail.com','0833283840',NULL,NULL),('hoangminh','123456','hoangminhd@gmail.com','0823912321',NULL,NULL),('test','21102005','xuanhuanlqd@gmail.com','0833283840',NULL,NULL),('xuanhuan','21102005','xuanhuanlqd@gmail.com','0833283840',NULL,NULL),('xuanhuan2110','21102005','xuanhuanlqd@gmail.com','0833283840',NULL,NULL);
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

-- Dump completed on 2025-07-18 12:57:38
