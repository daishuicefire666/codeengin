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

 Date: 11/06/2025 09:20:26
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for cu_iot_device
-- ----------------------------
DROP TABLE IF EXISTS `cu_iot_device`;
CREATE TABLE `cu_iot_device`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '设备id',
  `space_id` int NULL DEFAULT NULL COMMENT '车间id',
  `space_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '空间名称',
  `device_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '设备名称',
  `device_number` int NULL DEFAULT NULL COMMENT '设备数量',
  `device_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '设备型号',
  `supplier_id` int NULL DEFAULT NULL COMMENT '供应商id',
  `supplier_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '供应商名称',
  `supplier_contacts` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '供应商联系人',
  `supplier_phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '供应商联系人电话',
  `data_collection` int NULL DEFAULT NULL COMMENT '是否采集数据:0采集,1不采集',
  `collection_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '数据采集方式',
  `communication_protocol` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '通讯协议',
  `collection_frequency` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '采集频率',
  `status` int NULL DEFAULT NULL COMMENT '是否分配:0已分配,1未分配',
  `is_delete` int NULL DEFAULT NULL COMMENT '逻辑删除:0未删除,1已删除',
  `bz` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '预留备注字段',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改时间',
  `creator` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `updater` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人',
  `tenant_id` int NULL DEFAULT NULL COMMENT '租户id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 79 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '设备表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of cu_iot_device
-- ----------------------------
INSERT INTO `cu_iot_device` VALUES (44, 32, '车间1', '设备1', 2, NULL, 10, '供应商1', '[{\"id\":83,\"contactPhone\":\"15365411456\",\"contactName\":\"供一联一\"}]', NULL, 1, '', '', '&ms', 1, 1, NULL, '2024-03-14 16:38:15', '2024-03-14 16:40:15', '176', '176', 176);
INSERT INTO `cu_iot_device` VALUES (45, 112, '第一车间', '231', 4, NULL, NULL, NULL, '', NULL, 1, '', '', '&ms', 0, 0, NULL, '2024-03-25 10:37:59', NULL, '170', NULL, 170);
INSERT INTO `cu_iot_device` VALUES (46, 112, '第一车间', '223', 1, NULL, NULL, NULL, '', NULL, 1, '', '', '&ms', 0, 0, NULL, '2024-03-25 10:38:10', NULL, '170', NULL, 170);
INSERT INTO `cu_iot_device` VALUES (47, 112, '第一车间', '123', 22, NULL, NULL, NULL, '', NULL, 1, '', '', '&ms', 0, 0, NULL, '2024-03-25 10:38:17', NULL, '170', NULL, 170);
INSERT INTO `cu_iot_device` VALUES (48, 32, '车间1', '审计02', 2, NULL, NULL, NULL, '', NULL, 0, '设备直连', 'S7', '55&ms', 0, 0, NULL, '2024-04-11 09:42:43', '2024-11-04 13:56:29', '176', '4036', 176);
INSERT INTO `cu_iot_device` VALUES (49, 33, '产线1', '321', 2, NULL, NULL, NULL, '', NULL, 1, '', '', '&ms', 1, 0, NULL, '2024-04-11 11:21:51', '2024-11-04 15:03:08', '176', '4036', 176);
INSERT INTO `cu_iot_device` VALUES (50, 38, '工位2', '4321', 2, NULL, NULL, NULL, '', NULL, 1, '', '', '&ms', 1, 0, NULL, '2024-04-11 11:22:28', '2024-11-04 15:03:10', '176', '4036', 176);
INSERT INTO `cu_iot_device` VALUES (51, 111, '产线2', '111', 2, NULL, NULL, NULL, '', NULL, 1, '', '', '&ms', 0, 0, NULL, '2024-04-11 13:43:59', '2024-11-14 16:46:14', '176', '176', 176);
INSERT INTO `cu_iot_device` VALUES (52, 104, '小陈车间1', '机器人', 1, NULL, NULL, NULL, '', NULL, 0, '设备直连', '1', '1&ms', 0, 0, NULL, '2024-06-05 10:05:33', '2024-11-28 14:38:22', '218', '218', 218);
INSERT INTO `cu_iot_device` VALUES (53, 146, '车间车间车间车间车间车间车间车间车间车间', '设备', 1, NULL, NULL, NULL, '', NULL, 1, '', '', '&ms', 1, 0, NULL, '2024-06-11 09:47:33', '2025-03-28 09:20:19', '218', '218', 218);
INSERT INTO `cu_iot_device` VALUES (54, 104, '小陈车间1', '机器人', 10, NULL, NULL, NULL, '', NULL, 0, '', '', '&ms', 0, 0, NULL, '2024-06-13 14:28:38', '2024-11-28 14:40:30', '218', '218', 218);
INSERT INTO `cu_iot_device` VALUES (55, 112, '第一车间', '哈哈哈', 1, NULL, NULL, NULL, '', NULL, 0, '设备直连', 'MODBUS', '12&ms', 0, 0, NULL, '2024-06-21 12:11:27', '2024-06-21 12:11:34', '170', '170', 170);
INSERT INTO `cu_iot_device` VALUES (56, 171, '审计空间', '审计设备', 2, NULL, NULL, NULL, '', NULL, 1, '', '', '&ms', 1, 0, NULL, '2024-07-29 09:37:16', '2025-03-28 09:20:14', '4035', '218', 218);
INSERT INTO `cu_iot_device` VALUES (57, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 0, 0, NULL, '2024-07-30 10:30:21', NULL, '176', NULL, 176);
INSERT INTO `cu_iot_device` VALUES (58, 112, '第一车间', 'asdasd', 2, 'asdasda', 41, '供应商', '[{\"id\":97,\"contactPhone\":\"13333333333\",\"contactName\":\"小陈\"}]', NULL, 1, '', '', '&ms', 0, 0, NULL, '2024-09-05 11:08:45', NULL, '170', NULL, 170);
INSERT INTO `cu_iot_device` VALUES (59, 202, '产线12', '空间管理里的设备', 2, NULL, 44, '供应商一', '[{\"id\":102,\"contactPhone\":\"14357345343\",\"contactName\":\"联系人二\"},{\"contactPhone\":\"19347385738\",\"contactName\":\"联系人一a\",\"id\":101}]', NULL, 0, '设备直连', 'S7', '1000&ms', 0, 0, NULL, '2024-10-25 14:28:14', '2024-10-28 09:20:54', '4064', '4064', 4064);
INSERT INTO `cu_iot_device` VALUES (60, 198, '涂装车间', 'wewewe', 1, NULL, NULL, NULL, '', NULL, 0, '软网关采集', 'S7', '1000&ms', 0, 0, NULL, '2024-10-25 14:41:47', NULL, '4064', NULL, 4064);
INSERT INTO `cu_iot_device` VALUES (61, 157, '标准车间', '设备1', 1, NULL, NULL, NULL, '', NULL, 0, '软网关采集', 'S7', '1&ms', 0, 0, NULL, '2024-10-25 15:27:00', '2025-03-18 15:18:18', '175', '175', 175);
INSERT INTO `cu_iot_device` VALUES (62, 157, '标准车间', '设备2', 1, NULL, NULL, NULL, '', NULL, 0, '设备直连', 'S7', '1&ms', 0, 0, NULL, '2024-10-25 15:32:54', NULL, '175', NULL, 175);
INSERT INTO `cu_iot_device` VALUES (63, 202, '产线12', '不采集修改', 1, NULL, NULL, NULL, '', NULL, 1, '', '', '&ms', 0, 0, NULL, '2024-10-28 09:21:22', '2024-10-28 09:21:56', '4064', '4064', 4064);
INSERT INTO `cu_iot_device` VALUES (64, 206, '车间1', '测试设备1', 1, NULL, NULL, NULL, '', NULL, 0, '设备直连', 'MODBUS', '1000&ms', 0, 0, NULL, '2024-11-01 14:17:35', '2024-11-01 17:02:31', '4066', '4066', 4066);
INSERT INTO `cu_iot_device` VALUES (65, 224, '产线等级5', '测试设备2', 1, NULL, NULL, NULL, '', NULL, 0, '软网关采集', 'MODBUS', '1000&ms', 0, 0, NULL, '2024-11-01 14:18:15', '2024-11-01 17:02:33', '4066', '4066', 4066);
INSERT INTO `cu_iot_device` VALUES (66, 227, '工位5-1', '测试设备3', 5, NULL, NULL, NULL, NULL, NULL, 1, '', '', '&ms', 0, 0, NULL, '2024-11-01 14:18:47', '2024-11-04 14:05:22', '4066', '4066', 4066);
INSERT INTO `cu_iot_device` VALUES (67, 218, 'pt2-车间2', '测试设备4', 200, 'TEST-1', 47, '测试供应商1', '[{\"id\":108,\"contactPhone\":\"17868555666\",\"contactName\":\"联系人A\"}]', NULL, 0, '其他', 'MODBUS', '2&h', 0, 0, '测试', '2024-11-01 16:15:27', '2024-11-01 17:00:54', '4066', '4066', 4066);
INSERT INTO `cu_iot_device` VALUES (68, 218, 'pt2-车间2', '2111', 200, NULL, NULL, NULL, '', NULL, 0, '其他', 'S7', '10&h', 0, 0, '中文Ab123456', '2024-11-01 16:18:39', '2024-11-01 17:02:43', '4066', '4066', 4066);
INSERT INTO `cu_iot_device` VALUES (69, 218, 'pt2-车间2', '测试设备pt2-1', 20, 'pt2-1', 47, '测试供应商1', '[{\"id\":108,\"contactPhone\":\"17868555666\",\"contactName\":\"联系人A\"}]', NULL, 0, '设备直连', 'MODBUS', '20&min', 0, 0, NULL, '2024-11-01 16:21:20', '2024-11-04 09:15:43', '4066', '4067', 4066);
INSERT INTO `cu_iot_device` VALUES (70, 218, 'pt2-车间2', '测试设备pt2-2', 50, 'pt2-2', NULL, NULL, '', NULL, 0, '软网关采集', 'S7', '350&s', 0, 0, NULL, '2024-11-01 16:23:13', '2024-11-01 17:02:46', '4066', '4066', 4066);
INSERT INTO `cu_iot_device` VALUES (71, 218, 'pt2-车间2', '测试设备pt2-3（改）', 199, '测试型号pt2-3123321222Ab', NULL, NULL, '', NULL, 1, '软网关采集', 'S7', '200&s', 0, 0, NULL, '2024-11-01 16:25:46', '2024-11-01 16:59:32', '4066', '4066', 4066);
INSERT INTO `cu_iot_device` VALUES (72, 218, 'pt2-车间2', '122钱全我前端问222222222222222222222', 122, '12', 47, '测试供应商1', '', NULL, 0, '设备直连', 'S7', '100&ms', 0, 0, NULL, '2024-11-01 16:30:34', '2024-11-01 16:59:52', '4066', '4066', 4066);
INSERT INTO `cu_iot_device` VALUES (73, 218, 'pt2-车间2', '测试设备pt2-4', 45, NULL, 47, '测试供应商1', '[{\"id\":108,\"contactPhone\":\"17868555666\",\"contactName\":\"联系人A\"}]', NULL, 1, '', '', '&ms', 0, 0, NULL, '2024-11-01 16:35:11', '2024-11-01 17:02:48', '4066', '4066', 4066);
INSERT INTO `cu_iot_device` VALUES (74, 218, 'pt2-车间2', '测试设备pt2-6', 20, NULL, NULL, NULL, '', NULL, 1, '', '', '&ms', 1, 1, NULL, '2024-11-01 17:03:11', '2024-11-01 17:26:26', '4066', '4066', 4066);
INSERT INTO `cu_iot_device` VALUES (75, 218, 'pt1-车间2', '221', 1, NULL, NULL, NULL, '', NULL, 1, '', '', '&ms', 0, 0, NULL, '2024-11-01 17:29:59', '2024-11-04 09:15:45', '4067', '4067', 4066);
INSERT INTO `cu_iot_device` VALUES (76, 205, '车间1', 'iotTest', 1, NULL, NULL, NULL, '', NULL, 1, '', '', '&ms', 0, 0, NULL, '2024-11-04 14:18:27', '2024-11-04 15:08:30', '4036', '4036', 176);
INSERT INTO `cu_iot_device` VALUES (77, 205, '车间1', '测试', 2, NULL, NULL, NULL, '', NULL, 1, '', '', '&ms', 0, 0, NULL, '2024-11-04 14:56:08', '2024-11-04 15:04:15', '4036', '4036', 176);
INSERT INTO `cu_iot_device` VALUES (78, 106, '小陈工位', '优先级2', 1, 'sad', NULL, NULL, '', NULL, 0, '设备直连', 'S7', '12&ms', 1, 0, NULL, '2024-11-26 10:04:29', '2025-03-28 09:20:41', '218', '218', 218);

SET FOREIGN_KEY_CHECKS = 1;
