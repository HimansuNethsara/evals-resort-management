-- --------------------------------------------------------
-- Host:                         127.0.0.1
-- Server version:               8.0.33 - MySQL Community Server - GPL
-- Server OS:                    Win64
-- HeidiSQL Version:             12.4.0.6659
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;


-- Dumping database structure for sadfinalproject
CREATE DATABASE IF NOT EXISTS `sadfinalproject` /*!40100 DEFAULT CHARACTER SET utf8mb3 */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `sadfinalproject`;

-- Dumping structure for table sadfinalproject.attendance_records
CREATE TABLE IF NOT EXISTS `attendance_records` (
  `id` int NOT NULL AUTO_INCREMENT,
  `start_at` datetime NOT NULL,
  `end_at` datetime NOT NULL,
  `worker_worker_id` varchar(11) NOT NULL,
  `shift_id` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_attendance_records_worker1_idx` (`worker_worker_id`),
  KEY `fk_attendance_records_shift1_idx` (`shift_id`),
  CONSTRAINT `fk_attendance_records_shift1` FOREIGN KEY (`shift_id`) REFERENCES `shift` (`id`),
  CONSTRAINT `fk_attendance_records_worker1` FOREIGN KEY (`worker_worker_id`) REFERENCES `worker` (`worker_id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.bar_invoice
CREATE TABLE IF NOT EXISTS `bar_invoice` (
  `id` int NOT NULL AUTO_INCREMENT,
  `special_requests` varchar(100) DEFAULT 'none',
  `price` double NOT NULL,
  `payment_method` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_restaurant_bar_reservation_payment_method1_idx` (`payment_method`),
  CONSTRAINT `fk_restaurant_bar_reservation_payment_method1` FOREIGN KEY (`payment_method`) REFERENCES `payment_method` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.bar_invoice_has_bar_item
CREATE TABLE IF NOT EXISTS `bar_invoice_has_bar_item` (
  `bar_invoice_id` int NOT NULL,
  `bar_item_id` int NOT NULL,
  `quantity` int NOT NULL DEFAULT '1',
  PRIMARY KEY (`bar_invoice_id`,`bar_item_id`),
  KEY `fk_bar_invoice_has_bar_item_bar_item1_idx` (`bar_item_id`),
  KEY `fk_bar_invoice_has_bar_item_bar_invoice1_idx` (`bar_invoice_id`),
  CONSTRAINT `fk_bar_invoice_has_bar_item_bar_invoice1` FOREIGN KEY (`bar_invoice_id`) REFERENCES `bar_invoice` (`id`),
  CONSTRAINT `fk_bar_invoice_has_bar_item_bar_item1` FOREIGN KEY (`bar_item_id`) REFERENCES `bar_item` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.bar_item
CREATE TABLE IF NOT EXISTS `bar_item` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(30) NOT NULL,
  `price` int NOT NULL,
  `description` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.checkout
CREATE TABLE IF NOT EXISTS `checkout` (
  `checkout_id` int NOT NULL AUTO_INCREMENT,
  `guest_guest_id` int NOT NULL,
  `room_rent` double NOT NULL,
  `food` double DEFAULT NULL,
  `minibar` double DEFAULT NULL,
  `price` double NOT NULL,
  `discount` double DEFAULT NULL,
  `total` double NOT NULL,
  `payment_method` int NOT NULL,
  PRIMARY KEY (`checkout_id`),
  KEY `fk_guest_checkout_payment_method1_idx` (`payment_method`),
  KEY `fk_checkout_guest1_idx` (`guest_guest_id`),
  CONSTRAINT `fk_checkout_guest1` FOREIGN KEY (`guest_guest_id`) REFERENCES `guest` (`guest_id`),
  CONSTRAINT `fk_guest_checkout_payment_method1` FOREIGN KEY (`payment_method`) REFERENCES `payment_method` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.complaint_cases
CREATE TABLE IF NOT EXISTS `complaint_cases` (
  `id` int NOT NULL AUTO_INCREMENT,
  `department_id` int NOT NULL,
  `compliant` text NOT NULL,
  `result` varchar(10) DEFAULT NULL,
  `worker_worker_id` varchar(11) NOT NULL,
  `nic` varchar(12) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_compliance_cases_department1_idx` (`department_id`),
  KEY `fk_complaint_cases_worker1_idx` (`worker_worker_id`),
  CONSTRAINT `fk_complaint_cases_worker1` FOREIGN KEY (`worker_worker_id`) REFERENCES `worker` (`worker_id`),
  CONSTRAINT `fk_compliance_cases_department1` FOREIGN KEY (`department_id`) REFERENCES `department` (`department_id`)
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.department
CREATE TABLE IF NOT EXISTS `department` (
  `department_id` int NOT NULL AUTO_INCREMENT,
  `department_name` varchar(45) NOT NULL,
  PRIMARY KEY (`department_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.event_schedule
CREATE TABLE IF NOT EXISTS `event_schedule` (
  `event_id` int NOT NULL AUTO_INCREMENT,
  `event_name` varchar(45) NOT NULL,
  `start_date_time` datetime NOT NULL,
  `end_date_time` datetime NOT NULL,
  `place` varchar(45) NOT NULL,
  PRIMARY KEY (`event_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.food_list
CREATE TABLE IF NOT EXISTS `food_list` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `food_type_id` int NOT NULL,
  `price` double DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_food_list_food_type1_idx` (`food_type_id`),
  CONSTRAINT `fk_food_list_food_type1` FOREIGN KEY (`food_type_id`) REFERENCES `food_type` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.food_type
CREATE TABLE IF NOT EXISTS `food_type` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.gender
CREATE TABLE IF NOT EXISTS `gender` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(45) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.guest
CREATE TABLE IF NOT EXISTS `guest` (
  `guest_id` int NOT NULL AUTO_INCREMENT,
  `guest_name` varchar(45) NOT NULL,
  `mobile` varchar(15) NOT NULL,
  `arrival_date_time` datetime NOT NULL,
  `departure_date_time` datetime NOT NULL,
  `nights` int NOT NULL,
  `packs` int NOT NULL,
  `special_requests` varchar(100) NOT NULL DEFAULT 'none',
  `package_id` int NOT NULL,
  `price` double NOT NULL,
  PRIMARY KEY (`guest_id`),
  KEY `fk_guest_stays_package1_idx` (`package_id`),
  CONSTRAINT `fk_guest_stays_package1` FOREIGN KEY (`package_id`) REFERENCES `package` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=60 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.guest_food_request
CREATE TABLE IF NOT EXISTS `guest_food_request` (
  `id` int NOT NULL AUTO_INCREMENT,
  `requested_time` datetime NOT NULL,
  `price` double NOT NULL,
  `guest_guest_id` int NOT NULL,
  `status` varchar(15) NOT NULL,
  `payment_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_room_food_request_guest1_idx` (`guest_guest_id`),
  CONSTRAINT `fk_room_food_request_guest1` FOREIGN KEY (`guest_guest_id`) REFERENCES `guest` (`guest_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1021 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.guest_has_food
CREATE TABLE IF NOT EXISTS `guest_has_food` (
  `food_list_id` int NOT NULL,
  `quantity` int NOT NULL DEFAULT '1',
  `guest_food_request_id` int NOT NULL,
  KEY `fk_food_allocation_has_food_list_food_list1_idx` (`food_list_id`),
  KEY `fk_guest_has_food_guest_food_request1_idx` (`guest_food_request_id`),
  CONSTRAINT `fk_food_allocation_has_food_list_food_list1` FOREIGN KEY (`food_list_id`) REFERENCES `food_list` (`id`),
  CONSTRAINT `fk_guest_has_food_guest_food_request1` FOREIGN KEY (`guest_food_request_id`) REFERENCES `guest_food_request` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.laundary_items
CREATE TABLE IF NOT EXISTS `laundary_items` (
  `id` int NOT NULL AUTO_INCREMENT,
  `item_name` varchar(45) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.laundry
CREATE TABLE IF NOT EXISTS `laundry` (
  `id` int NOT NULL AUTO_INCREMENT,
  `out_date_time` datetime NOT NULL,
  `in_date_time` datetime NOT NULL,
  `notes` text NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.laundry_has_laundary_items
CREATE TABLE IF NOT EXISTS `laundry_has_laundary_items` (
  `laundry_id` int NOT NULL,
  `laundary_items_id` int NOT NULL,
  PRIMARY KEY (`laundry_id`,`laundary_items_id`),
  KEY `fk_laundry_has_laundary_items_laundary_items1_idx` (`laundary_items_id`),
  KEY `fk_laundry_has_laundary_items_laundry1_idx` (`laundry_id`),
  CONSTRAINT `fk_laundry_has_laundary_items_laundary_items1` FOREIGN KEY (`laundary_items_id`) REFERENCES `laundary_items` (`id`),
  CONSTRAINT `fk_laundry_has_laundary_items_laundry1` FOREIGN KEY (`laundry_id`) REFERENCES `laundry` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.maintenance_request
CREATE TABLE IF NOT EXISTS `maintenance_request` (
  `id` int NOT NULL AUTO_INCREMENT,
  `job_description` text NOT NULL,
  `status` varchar(15) NOT NULL,
  `guest_guest_id` int NOT NULL,
  `request_date` date NOT NULL,
  `compleated_date` date DEFAULT NULL,
  `worker_worker_id` varchar(11) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_maintenance_request_guest1_idx` (`guest_guest_id`),
  KEY `fk_maintenance_request_worker1_idx` (`worker_worker_id`),
  CONSTRAINT `fk_maintenance_request_guest1` FOREIGN KEY (`guest_guest_id`) REFERENCES `guest` (`guest_id`),
  CONSTRAINT `fk_maintenance_request_worker1` FOREIGN KEY (`worker_worker_id`) REFERENCES `worker` (`worker_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.meetings
CREATE TABLE IF NOT EXISTS `meetings` (
  `meeting_id` int NOT NULL AUTO_INCREMENT,
  `meeting_name` varchar(45) NOT NULL,
  `meeting_date` date NOT NULL,
  `meeting_time` time NOT NULL,
  PRIMARY KEY (`meeting_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.meetings_position
CREATE TABLE IF NOT EXISTS `meetings_position` (
  `id` int NOT NULL,
  `position_position_id` int NOT NULL,
  `meetings_meeting_id` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_meetings_position_position1_idx` (`position_position_id`),
  KEY `fk_meetings_position_meetings1_idx` (`meetings_meeting_id`),
  CONSTRAINT `fk_meetings_position_meetings1` FOREIGN KEY (`meetings_meeting_id`) REFERENCES `meetings` (`meeting_id`),
  CONSTRAINT `fk_meetings_position_position1` FOREIGN KEY (`position_position_id`) REFERENCES `position` (`position_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.package
CREATE TABLE IF NOT EXISTS `package` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  `description` text NOT NULL,
  `price` double NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.payment_method
CREATE TABLE IF NOT EXISTS `payment_method` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(45) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.payroll_records
CREATE TABLE IF NOT EXISTS `payroll_records` (
  `id` int NOT NULL AUTO_INCREMENT,
  `early_morning` int NOT NULL DEFAULT '0',
  `day_shift` int NOT NULL DEFAULT '0',
  `evening` int NOT NULL DEFAULT '0',
  `night` int NOT NULL DEFAULT '0',
  `leave_days` int NOT NULL DEFAULT '0',
  `absent_days` int NOT NULL DEFAULT '0',
  `basic_pay` double DEFAULT NULL,
  `allowances` double DEFAULT NULL,
  `deduction` double DEFAULT NULL,
  `net_pay` double DEFAULT NULL,
  `worker_worker_id` varchar(11) NOT NULL,
  `date` varchar(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_payroll_records_worker1_idx` (`worker_worker_id`),
  CONSTRAINT `fk_payroll_records_worker1` FOREIGN KEY (`worker_worker_id`) REFERENCES `worker` (`worker_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.position
CREATE TABLE IF NOT EXISTS `position` (
  `position_id` int NOT NULL AUTO_INCREMENT,
  `position_name` varchar(45) NOT NULL,
  `department_id` int NOT NULL,
  `basic_pay` double NOT NULL,
  PRIMARY KEY (`position_id`),
  KEY `fk_position_department1_idx` (`department_id`),
  CONSTRAINT `fk_position_department1` FOREIGN KEY (`department_id`) REFERENCES `department` (`department_id`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.product_requests
CREATE TABLE IF NOT EXISTS `product_requests` (
  `request_id` int NOT NULL AUTO_INCREMENT,
  `department_id` int NOT NULL,
  `status` varchar(45) NOT NULL,
  `request_date` date NOT NULL,
  PRIMARY KEY (`request_id`),
  KEY `fk_product_requests_department1_idx` (`department_id`),
  CONSTRAINT `fk_product_requests_department1` FOREIGN KEY (`department_id`) REFERENCES `department` (`department_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.product_request_items
CREATE TABLE IF NOT EXISTS `product_request_items` (
  `items_id` int NOT NULL AUTO_INCREMENT,
  `request_id` int NOT NULL,
  `product_name` varchar(45) NOT NULL,
  `amount` int NOT NULL,
  PRIMARY KEY (`items_id`),
  KEY `fk_product_request_items_product_requests1_idx` (`request_id`),
  CONSTRAINT `fk_product_request_items_product_requests1` FOREIGN KEY (`request_id`) REFERENCES `product_requests` (`request_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.reservations_has_table
CREATE TABLE IF NOT EXISTS `reservations_has_table` (
  `id` int NOT NULL AUTO_INCREMENT,
  `restaurant_reservations_id` int NOT NULL,
  `restaurant_table_id` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_restaurant_reservations_has_restaurant_table_restaurant__idx1` (`restaurant_reservations_id`),
  KEY `fk_restaurant_reservations_has_restaurant_table_restaurant__idx` (`restaurant_table_id`),
  CONSTRAINT `fk_restaurant_reservations_has_restaurant_table_restaurant_re1` FOREIGN KEY (`restaurant_reservations_id`) REFERENCES `restaurant_reservations` (`reservations_id`),
  CONSTRAINT `fk_restaurant_reservations_has_restaurant_table_restaurant_ta1` FOREIGN KEY (`restaurant_table_id`) REFERENCES `restaurant_table` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.restaurant_event_schedule
CREATE TABLE IF NOT EXISTS `restaurant_event_schedule` (
  `id` int NOT NULL AUTO_INCREMENT,
  `program_name` varchar(65) NOT NULL,
  `start_date_time` datetime NOT NULL,
  `end_date_time` datetime NOT NULL,
  `description` text NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.restaurant_reservations
CREATE TABLE IF NOT EXISTS `restaurant_reservations` (
  `reservations_id` int NOT NULL AUTO_INCREMENT,
  `total` double NOT NULL,
  `payment_method` int NOT NULL,
  `dine_date` datetime NOT NULL,
  PRIMARY KEY (`reservations_id`),
  KEY `fk_restaurant_reservations_payment_method1_idx` (`payment_method`),
  CONSTRAINT `fk_restaurant_reservations_payment_method1` FOREIGN KEY (`payment_method`) REFERENCES `payment_method` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.restaurant_table
CREATE TABLE IF NOT EXISTS `restaurant_table` (
  `id` int NOT NULL AUTO_INCREMENT,
  `table_no` int NOT NULL,
  `capacity` int NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.rooms
CREATE TABLE IF NOT EXISTS `rooms` (
  `room_id` int NOT NULL AUTO_INCREMENT,
  `room_no` varchar(10) NOT NULL,
  `room_status` varchar(45) NOT NULL,
  `section_id` int NOT NULL,
  PRIMARY KEY (`room_id`),
  KEY `fk_rooms_section1_idx` (`section_id`),
  CONSTRAINT `fk_rooms_section1` FOREIGN KEY (`section_id`) REFERENCES `section` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.rooms_has_guest
CREATE TABLE IF NOT EXISTS `rooms_has_guest` (
  `guest_guest_id` int NOT NULL,
  `rooms_room_id` int NOT NULL,
  PRIMARY KEY (`guest_guest_id`,`rooms_room_id`),
  KEY `fk_rooms_has_guest_guest1_idx` (`guest_guest_id`),
  KEY `fk_rooms_has_guest_rooms1_idx` (`rooms_room_id`),
  CONSTRAINT `fk_rooms_has_guest_guest1` FOREIGN KEY (`guest_guest_id`) REFERENCES `guest` (`guest_id`),
  CONSTRAINT `fk_rooms_has_guest_rooms1` FOREIGN KEY (`rooms_room_id`) REFERENCES `rooms` (`room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.section
CREATE TABLE IF NOT EXISTS `section` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.section_worker
CREATE TABLE IF NOT EXISTS `section_worker` (
  `id` int NOT NULL AUTO_INCREMENT,
  `worker_worker_id` varchar(11) NOT NULL,
  `section_id` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_section_worker_worker1_idx` (`worker_worker_id`),
  KEY `fk_section_worker_section1_idx` (`section_id`),
  CONSTRAINT `fk_section_worker_section1` FOREIGN KEY (`section_id`) REFERENCES `section` (`id`),
  CONSTRAINT `fk_section_worker_worker1` FOREIGN KEY (`worker_worker_id`) REFERENCES `worker` (`worker_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.shift
CREATE TABLE IF NOT EXISTS `shift` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(45) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.table_food_list
CREATE TABLE IF NOT EXISTS `table_food_list` (
  `food_list_id` int NOT NULL,
  `reservations_has_table_id` int NOT NULL,
  KEY `fk_restaurant_reservations_has_food_list_food_list1_idx` (`food_list_id`),
  KEY `fk_restaurant_reservations_has_food_list_reservations_has_t_idx` (`reservations_has_table_id`),
  CONSTRAINT `fk_restaurant_reservations_has_food_list_food_list1` FOREIGN KEY (`food_list_id`) REFERENCES `food_list` (`id`),
  CONSTRAINT `fk_restaurant_reservations_has_food_list_reservations_has_tab1` FOREIGN KEY (`reservations_has_table_id`) REFERENCES `reservations_has_table` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.training_program
CREATE TABLE IF NOT EXISTS `training_program` (
  `training_id` int NOT NULL AUTO_INCREMENT,
  `program_name` varchar(45) NOT NULL,
  `start_date_time` datetime NOT NULL,
  `end_date_time` datetime NOT NULL,
  `instructor_id` varchar(11) NOT NULL,
  PRIMARY KEY (`training_id`),
  KEY `fk_training_program_worker1_idx` (`instructor_id`),
  CONSTRAINT `fk_training_program_worker1` FOREIGN KEY (`instructor_id`) REFERENCES `worker` (`worker_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.training_program_has_trainee
CREATE TABLE IF NOT EXISTS `training_program_has_trainee` (
  `worker_worker_id` varchar(11) NOT NULL,
  `training_program_training_id` int NOT NULL,
  KEY `fk_training_program_has_trainee_worker1_idx` (`worker_worker_id`),
  KEY `fk_training_program_has_trainee_training_program1_idx` (`training_program_training_id`),
  CONSTRAINT `fk_training_program_has_trainee_training_program1` FOREIGN KEY (`training_program_training_id`) REFERENCES `training_program` (`training_id`),
  CONSTRAINT `fk_training_program_has_trainee_worker1` FOREIGN KEY (`worker_worker_id`) REFERENCES `worker` (`worker_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.user
CREATE TABLE IF NOT EXISTS `user` (
  `user_id` int NOT NULL AUTO_INCREMENT,
  `nic` varchar(12) NOT NULL,
  `password` varchar(20) NOT NULL,
  `department_id` int NOT NULL,
  PRIMARY KEY (`user_id`),
  KEY `fk_user_department1_idx` (`department_id`),
  CONSTRAINT `fk_user_department1` FOREIGN KEY (`department_id`) REFERENCES `department` (`department_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

-- Dumping structure for table sadfinalproject.worker
CREATE TABLE IF NOT EXISTS `worker` (
  `worker_id` varchar(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `nic` varchar(20) NOT NULL,
  `mobile` varchar(20) NOT NULL,
  `address_line1` varchar(100) NOT NULL,
  `address_line2` varchar(100) NOT NULL,
  `gender_id` int NOT NULL,
  `registered_date` datetime NOT NULL,
  `status` varchar(45) NOT NULL,
  `position_id` int NOT NULL,
  PRIMARY KEY (`worker_id`),
  KEY `fk_worker_gender1_idx` (`gender_id`),
  KEY `fk_worker_position1_idx` (`position_id`),
  CONSTRAINT `fk_worker_gender1` FOREIGN KEY (`gender_id`) REFERENCES `gender` (`id`),
  CONSTRAINT `fk_worker_position1` FOREIGN KEY (`position_id`) REFERENCES `position` (`position_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;

-- Data exporting was unselected.

/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
