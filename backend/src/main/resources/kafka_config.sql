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

 Date: 11/06/2025 09:39:41
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for kafka_config
-- ----------------------------
DROP TABLE IF EXISTS `kafka_config`;
CREATE TABLE `kafka_config`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `bootstrap_servers` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `create_time` datetime(6) NULL DEFAULT NULL,
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `sasl_jaas_config` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `sasl_mechanism` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `security_protocol` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `update_time` datetime(6) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of kafka_config
-- ----------------------------
INSERT INTO `kafka_config` VALUES (1, 'kafka-sasl-0.kafka-sasl-headless.middleware-test.svc.cluster.local:9092,kafka-sasl-1.kafka-sasl-headless.middleware-test.svc.cluster.local:9092,kafka-sasl-2.kafka-sasl-headless.middleware-test.svc.cluster.local:9092', '2025-06-10 17:14:29.147811', '测试环境', 'org.apache.kafka.common.security.scram.ScramLoginModule required username=\"link5g\" password=\"Unicom#135\";', 'SCRAM-SHA-256', 'SASL_PLAINTEXT', '2025-06-10 17:14:29.147811');

SET FOREIGN_KEY_CHECKS = 1;
