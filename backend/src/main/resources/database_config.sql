/*
 Navicat Premium Data Transfer

 Source Server         : mysql-dev8
 Source Server Type    : MySQL
 Source Server Version : 80036 (8.0.36)
 Source Host           : 10.0.41.135:32613
 Source Schema         : cu_iot_beta

 Target Server Type    : MySQL
 Target Server Version : 80036 (8.0.36)
 File Encoding         : 65001

 Date: 11/06/2025 09:39:51
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for database_config
-- ----------------------------
DROP TABLE IF EXISTS `database_config`;
CREATE TABLE `database_config`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `create_time` datetime(6) NULL DEFAULT NULL,
  `db_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `host` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `port` smallint UNSIGNED NOT NULL,
  `update_time` datetime(6) NULL DEFAULT NULL,
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_host`(`host` ASC) USING BTREE,
  INDEX `idx_db_name`(`db_name` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of database_config
-- ----------------------------
INSERT INTO `database_config` VALUES (1, '2025-06-10 15:19:49.262802', 'cu_iot_beta', 'mysql8-headless.db', 'dev', '1qweasd456', 3306, '2025-06-10 15:40:33.902094', 'dev');
INSERT INTO `database_config` VALUES (2, '2025-06-10 15:46:43.208914', 'cu_iot_beta', 'mysql8-headless.db', 'dev - 副本', '1qweasd456', 3306, '2025-06-10 15:46:43.208914', 'dev');

SET FOREIGN_KEY_CHECKS = 1;
