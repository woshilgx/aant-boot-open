-- ----------------------------
-- 存储更新菜单语句，以及相关语句
-- ----------------------------


ALTER TABLE `oss_album`
ADD COLUMN `role_code` varchar(255) NULL COMMENT '所属角色' AFTER `id`;


ALTER TABLE `oss_album`
ADD COLUMN `parent_id` varchar(32) NULL COMMENT '父级id' AFTER `id`,
ADD COLUMN `parent_ids` varchar(2000) NULL COMMENT '祖父级ids' AFTER `parent_id`,
ADD COLUMN `deep` int(4) NULL COMMENT '节点深度' AFTER `parent_ids`;


ALTER TABLE `oss_object`
MODIFY COLUMN `file_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件名称' AFTER `physics_path`;


# 菜单
INSERT INTO `sys_menu`(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `menu_type`, `visible`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`, `del_flag`) VALUES ('b91c68a6-f4a7-11ea-b055-5254000b19e8', 'oss设置', '1', 1, 'setting', 'oss/setting/index', 1, 'C', '0', 'oss:setting:list', 'component', 'admin', '2020-09-11 00:00:00', 'admin', '2020-09-11 21:26:55', 'oss设置菜单', '0');
INSERT INTO `sys_menu`(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `menu_type`, `visible`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`, `del_flag`) VALUES ('b921740a-f4a7-11ea-b055-5254000b19e8', 'oss设置查询', 'b91c68a6-f4a7-11ea-b055-5254000b19e8', 1, '#', '', 1, 'F', '0', 'oss:setting:query', '#', 'admin', '2020-09-11 00:00:00', 'admin', '2020-09-11 00:00:00', '', '0');
INSERT INTO `sys_menu`(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `menu_type`, `visible`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`, `del_flag`) VALUES ('b923727e-f4a7-11ea-b055-5254000b19e8', 'oss设置新增', 'b91c68a6-f4a7-11ea-b055-5254000b19e8', 2, '#', '', 1, 'F', '0', 'oss:setting:add', '#', 'admin', '2020-09-11 00:00:00', 'admin', '2020-09-11 00:00:00', '', '0');
INSERT INTO `sys_menu`(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `menu_type`, `visible`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`, `del_flag`) VALUES ('b928809a-f4a7-11ea-b055-5254000b19e8', 'oss设置修改', 'b91c68a6-f4a7-11ea-b055-5254000b19e8', 3, '#', '', 1, 'F', '0', 'oss:setting:edit', '#', 'admin', '2020-09-11 00:00:00', 'admin', '2020-09-11 00:00:00', '', '0');
INSERT INTO `sys_menu`(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `menu_type`, `visible`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`, `del_flag`) VALUES ('b92adeb9-f4a7-11ea-b055-5254000b19e8', 'oss设置删除', 'b91c68a6-f4a7-11ea-b055-5254000b19e8', 4, '#', '', 1, 'F', '0', 'oss:setting:remove', '#', 'admin', '2020-09-11 00:00:00', 'admin', '2020-09-11 00:00:00', '', '0');
INSERT INTO `sys_menu`(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `menu_type`, `visible`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`, `del_flag`) VALUES ('b92d420d-f4a7-11ea-b055-5254000b19e8', 'oss设置导出', 'b91c68a6-f4a7-11ea-b055-5254000b19e8', 5, '#', '', 1, 'F', '0', 'oss:setting:export', '#', 'admin', '2020-09-11 00:00:00', 'admin', '2020-09-11 00:00:00', '', '0');
