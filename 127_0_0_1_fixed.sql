-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Mar 14, 2026 at 05:24 PM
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
-- Database: `vidhyarakshak`
--
CREATE DATABASE IF NOT EXISTS `vidhyarakshak` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `vidhyarakshak`;

-- --------------------------------------------------------

--
-- Table structure for table `admin_profiles`
--

CREATE TABLE `admin_profiles` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `email` varchar(120) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `role` varchar(50) DEFAULT NULL,
  `school` varchar(100) DEFAULT NULL,
  `state` varchar(100) DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `gender` varchar(10) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `admin_profiles`
--

INSERT INTO `admin_profiles` (`id`, `name`, `email`, `phone`, `role`, `school`, `state`, `created_at`, `gender`) VALUES
(1, 'Yaswitha', 'paruchuriyaswitha13@gmail.com', '9347840148', 'Administrator', 'government high school', 'Tamilnadu', '2026-03-13 08:58:35', 'Female');

-- --------------------------------------------------------

--
-- Table structure for table `alerts`
--

CREATE TABLE `alerts` (
  `id` int(11) NOT NULL,
  `student_id` int(11) DEFAULT NULL,
  `student_name` varchar(100) DEFAULT NULL,
  `roll_no` varchar(20) DEFAULT NULL,
  `message` varchar(200) DEFAULT NULL,
  `risk_level` varchar(20) DEFAULT NULL,
  `created_at` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `alerts`
--

INSERT INTO `alerts` (`id`, `student_id`, `student_name`, `roll_no`, `message`, `risk_level`, `created_at`) VALUES
(1, NULL, 'Bob Johnson', '102', 'Student Bob Johnson has moved to HIGH DROPOUT RISK category.', 'HIGH', '2026-03-13 05:51:43'),
(2, NULL, 'Bob Johnson', '1002', 'Student Bob Johnson has moved to HIGH DROPOUT RISK category.', 'HIGH', '2026-03-13 08:29:45');

-- --------------------------------------------------------

--
-- Table structure for table `attendance_logs`
--

CREATE TABLE `attendance_logs` (
  `id` int(11) NOT NULL,
  `student_roll_no` varchar(20) NOT NULL,
  `status` varchar(10) NOT NULL,
  `reason` varchar(200) DEFAULT NULL,
  `entry_date` varchar(20) DEFAULT NULL,
  `created_at` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `attendance_logs`
--

INSERT INTO `attendance_logs` (`id`, `student_roll_no`, `status`, `reason`, `entry_date`, `created_at`) VALUES
(1, '101', 'ABSENT', 'Select reason', 'Select Date', '2026-03-13 07:43:49'),
(2, '102', 'ABSENT', 'Select reason', 'Select Date', '2026-03-13 07:43:49'),
(3, '103', 'ABSENT', 'Select reason', 'Select Date', '2026-03-13 07:43:49'),
(4, '1001', 'PRESENT', '', 'Select Date', '2026-03-14 16:20:28'),
(5, '1002', 'ABSENT', 'Medical Issue', 'Select Date', '2026-03-14 16:20:28'),
(6, '1003', 'ABSENT', 'Other', 'Select Date', '2026-03-14 16:20:28'),
(7, '1001', 'ABSENT', 'Select reason', 'Select Date', '2026-03-14 16:20:44'),
(8, '1002', 'ABSENT', 'Select reason', 'Select Date', '2026-03-14 16:20:44'),
(9, '1003', 'ABSENT', 'Select reason', 'Select Date', '2026-03-14 16:20:44');

-- --------------------------------------------------------

--
-- Table structure for table `counseling_records`
--

CREATE TABLE `counseling_records` (
  `id` int(11) NOT NULL,
  `student_roll_no` varchar(20) NOT NULL,
  `student_name` varchar(100) DEFAULT NULL,
  `class_name` varchar(20) DEFAULT NULL,
  `counselor_name` varchar(100) DEFAULT NULL,
  `session_date` varchar(20) DEFAULT NULL,
  `counseling_type` varchar(100) DEFAULT NULL,
  `dropout_reason` varchar(100) DEFAULT NULL,
  `student_mood` varchar(100) DEFAULT NULL,
  `progress_status` varchar(100) DEFAULT NULL,
  `behavior_observation` varchar(100) DEFAULT NULL,
  `parent_involvement` varchar(100) DEFAULT NULL,
  `notes` text DEFAULT NULL,
  `action_plan` text DEFAULT NULL,
  `followup_date` varchar(20) DEFAULT NULL,
  `created_at` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `counseling_records`
--

INSERT INTO `counseling_records` (`id`, `student_roll_no`, `student_name`, `class_name`, `counselor_name`, `session_date`, `counseling_type`, `dropout_reason`, `student_mood`, `progress_status`, `behavior_observation`, `parent_involvement`, `notes`, `action_plan`, `followup_date`, `created_at`) VALUES
(1, '1001', 'Alice Smith', '10th', 'John Doe', '2026-3-26', 'Academic Support', 'Financial Constraints', 'Neutral/Observant', 'Declining', 'Select Behavior', 'Cooperative', 'bshsyN', 'hahahJa', '2026-3-10', '2026-03-13 08:37:53'),
(2, '1001', 'Alice Smith', '10th', 'John Doe', '2026-3-13', 'Behavioral Intervention', 'Distance from School', 'Neutral/Observant', 'Stable', 'Select Behavior', 'Responsive', 'nshsiakka', 'nHsyajk', '2026-3-19', '2026-03-13 08:43:09');

-- --------------------------------------------------------

--
-- Table structure for table `students`
--

CREATE TABLE `students` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `class_name` varchar(20) NOT NULL,
  `roll_no` varchar(20) NOT NULL,
  `gender` varchar(10) DEFAULT NULL,
  `dob` varchar(20) DEFAULT NULL,
  `total_classes` int(11) DEFAULT NULL,
  `present_days` int(11) DEFAULT NULL,
  `absent_days` int(11) DEFAULT NULL,
  `attendance_percentage` float DEFAULT NULL,
  `attendance` int(11) DEFAULT NULL,
  `risk_level` varchar(10) DEFAULT NULL,
  `family_income` varchar(100) DEFAULT NULL,
  `parents_edu` varchar(100) DEFAULT NULL,
  `parents_occ` varchar(100) DEFAULT NULL,
  `distance` varchar(50) DEFAULT NULL,
  `num_siblings` int(11) DEFAULT NULL,
  `home_env` varchar(100) DEFAULT NULL,
  `housing_cond` varchar(100) DEFAULT NULL,
  `migration_risk` varchar(100) DEFAULT NULL,
  `learning_res` varchar(100) DEFAULT NULL,
  `parent_involv` varchar(100) DEFAULT NULL,
  `parent_name` varchar(100) DEFAULT NULL,
  `mobile_number` varchar(20) DEFAULT NULL,
  `created_at` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `students`
--

INSERT INTO `students` (`id`, `name`, `class_name`, `roll_no`, `gender`, `dob`, `total_classes`, `present_days`, `absent_days`, `attendance_percentage`, `attendance`, `risk_level`, `family_income`, `parents_edu`, `parents_occ`, `distance`, `num_siblings`, `home_env`, `housing_cond`, `migration_risk`, `learning_res`, `parent_involv`, `parent_name`, `mobile_number`, `created_at`) VALUES
(4, 'Alice Smith', '10th', '1001', 'Female', '2008-05-15', 102, 96, 6, 94.1176, 94, 'LOW', 'High (Above 5L)', NULL, NULL, NULL, 0, NULL, NULL, NULL, NULL, NULL, 'Robert Smith', '9876543210', '2026-03-13 08:29:45'),
(5, 'Bob Johnson', '10th', '1002', 'Male', '2008-08-20', 102, 60, 42, 58.8235, 58, 'HIGH', 'Below 50,000', NULL, NULL, '> 5 km', 0, NULL, NULL, NULL, NULL, NULL, 'Mary Johnson', '9876543211', '2026-03-13 08:29:45'),
(6, 'Charlie Brown', '10th', '1003', 'Male', '2008-12-10', 102, 80, 22, 78.4314, 78, 'MEDIUM', '50,000 - 1.5L', NULL, NULL, NULL, 0, NULL, NULL, NULL, NULL, NULL, 'James Brown', '9876543212', '2026-03-13 08:29:45');

-- --------------------------------------------------------

--
-- Table structure for table `teachers`
--

CREATE TABLE `teachers` (
  `id` int(11) NOT NULL,
  `teacher_id` varchar(50) DEFAULT NULL,
  `name` varchar(100) NOT NULL,
  `email` varchar(120) NOT NULL,
  `password` varchar(200) NOT NULL,
  `subject` varchar(100) DEFAULT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `class_assigned` varchar(20) DEFAULT NULL,
  `status` varchar(20) DEFAULT NULL,
  `school_code` varchar(20) DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `gender` varchar(10) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `teachers`
--

INSERT INTO `teachers` (`id`, `teacher_id`, `name`, `email`, `password`, `subject`, `phone`, `class_assigned`, `status`, `school_code`, `created_at`, `gender`) VALUES
(1, NULL, 'John Doe', 'teacher@example.com', 'teacher', 'Mathematics', '9876543210', '10th', 'APPROVED', 'SCH123', '2026-03-13 05:51:43', 'Male'),
(2, NULL, 'sai', 'sai31@gmail.com', 'teacher123', 'science', '963852741', '5', 'APPROVED', 'SCH123', '2026-03-13 06:04:33', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `teacher_edit_profile`
--

CREATE TABLE `teacher_edit_profile` (
  `id` int(11) NOT NULL,
  `teacher_email` varchar(120) NOT NULL,
  `phone_number` varchar(20) DEFAULT NULL,
  `gender` varchar(10) DEFAULT NULL,
  `address` varchar(200) DEFAULT NULL,
  `bio` text DEFAULT NULL,
  `created_at` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `teacher_edit_profile`
--

INSERT INTO `teacher_edit_profile` (`id`, `teacher_email`, `phone_number`, `gender`, `address`, `bio`, `created_at`) VALUES
(1, 'teacher@example.com', '9876543210', 'Male', '', '', '2026-03-13 10:13:08');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `email` varchar(120) DEFAULT NULL,
  `password` varchar(200) NOT NULL,
  `role` varchar(20) NOT NULL,
  `school_code` varchar(20) DEFAULT NULL,
  `class_assigned` varchar(20) DEFAULT NULL,
  `roll_no` varchar(50) DEFAULT NULL,
  `created_at` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `full_name`, `email`, `password`, `role`, `school_code`, `class_assigned`, `roll_no`, `created_at`) VALUES
(1, 'System Admin', 'admin@example.com', 'admin', 'Admin', 'SCH123', NULL, NULL, '2026-03-13 05:51:43'),
(2, 'Yaswitha', 'paruchuriyaswitha13@gmail.com', '123456789', 'Admin', '102', NULL, NULL, '2026-03-13 06:03:26'),
(6, 'john doe', 'teacher@example.com', 'teacher', 'Teacher', '32', '10', NULL, '2026-03-13 07:42:49'),
(7, 'Parent of 1001', NULL, '123456789', 'Parent', '32', NULL, '1001', '2026-03-13 10:24:37');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `admin_profiles`
--
ALTER TABLE `admin_profiles`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indexes for table `alerts`
--
ALTER TABLE `alerts`
  ADD PRIMARY KEY (`id`),
  ADD KEY `student_id` (`student_id`);

--
-- Indexes for table `attendance_logs`
--
ALTER TABLE `attendance_logs`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `counseling_records`
--
ALTER TABLE `counseling_records`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `students`
--
ALTER TABLE `students`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `roll_no` (`roll_no`);

--
-- Indexes for table `teachers`
--
ALTER TABLE `teachers`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indexes for table `teacher_edit_profile`
--
ALTER TABLE `teacher_edit_profile`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `teacher_email` (`teacher_email`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `admin_profiles`
--
ALTER TABLE `admin_profiles`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `alerts`
--
ALTER TABLE `alerts`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `attendance_logs`
--
ALTER TABLE `attendance_logs`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT for table `counseling_records`
--
ALTER TABLE `counseling_records`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `students`
--
ALTER TABLE `students`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `teachers`
--
ALTER TABLE `teachers`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `teacher_edit_profile`
--
ALTER TABLE `teacher_edit_profile`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `alerts`
--
ALTER TABLE `alerts`
  ADD CONSTRAINT `alerts_ibfk_1` FOREIGN KEY (`student_id`) REFERENCES `students` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
