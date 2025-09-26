package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.design.pojo.entity.ERDiagram;
import com.sunsheen.mom.design.repository.ERDiagramRepository;
import com.sunsheen.mom.design.service.ERDiagramService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 实体分析-接口类
 */
@RestController
@RequestMapping("/er-diagram")
public class ERDiagramController {

    @Autowired
    private ERDiagramService erDiagramService;

    @Autowired
    private ERDiagramRepository erDiagramRepository;

    /**
     * 实体分析 - 保存数据
     *
     * @param factory_id     工厂id
     * @param factory_name   工厂name
     * @param json_data      表结构的JSON 数据
     * @param picture_base64 ER图片base64编码
     * @return true或false
     */
    @PostMapping("/save")
    public ResponseEntity<Map<String, Object>> saveERDiagram(
            @RequestParam(name = "factory_id") Long factory_id,
            @RequestParam(name = "factory_name") String factory_name,
            @RequestParam(name = "json_data") String json_data,
            @RequestParam(name = "picture_base64") String picture_base64) {
        Map<String, Object> response = new LinkedHashMap<>();
        try {
            ERDiagram erDiagram = new ERDiagram();
            erDiagram.setId(factory_id);
            erDiagram.setName(factory_name);
            erDiagram.setContent(json_data);
            erDiagram.setPicture_base64(picture_base64);

            ERDiagram saved = erDiagramService.saveOrUpdateById(erDiagram);
            if (saved != null) {
                response.put("success", true);
                response.put("message", "保存成功");
            } else {
                response.put("success", false);
                response.put("message", "保存失败");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "保存失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 实体分析 - 查询表数据
     *
     * @param factory_id 工厂id
     * @return 数据SQL或关系SQL
     */
    @GetMapping("/sql")
    public ResponseEntity<Map<String, Object>> getSQL(@RequestParam(value = "factory_id", required = false) Long factory_id) {
        Map<String, Object> response = new LinkedHashMap<>();
        Map<String, Object> retDataMap = new LinkedHashMap<>();
        try {
            String type = "sql";
            String data = "";

            if (factory_id != null) {
                // 去查询数据库有没有这个工程的JSON
                Optional<ERDiagram> erDiagramOptional = erDiagramRepository.findById(factory_id);
                if (erDiagramOptional.isPresent()) {
                    type = "json";
                    data = erDiagramOptional.get().getContent();
                }
            } else {
                data = getDefaultSQL();
            }
            // 组装数据
            retDataMap.put("type", type);
            retDataMap.put("data", data);

            // 返回数据
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", retDataMap);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 实体分析 - ER图片查询
     *
     * @param factory_id 工厂id
     * @return 图片Base64编码
     */
    @GetMapping("/erPictureQuery")
    public ResponseEntity<Map<String, Object>> erPictureQuery(@RequestParam(value = "factory_id") Long factory_id) {
        Map<String, Object> response = new LinkedHashMap<>();
        try {

            String picture_base64 = "";
            // 去查询数据库有没有这个工程的JSON
            Optional<ERDiagram> erDiagramOptional = erDiagramRepository.findById(factory_id);
            if (erDiagramOptional.isPresent()) {
                picture_base64 = erDiagramOptional.get().getPicture_base64();
            }

            // 返回数据
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", picture_base64);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 获取默认的SQL
    public static String getDefaultSQL() {
        // 模拟数据，实际应从数据库查询
        return """
                -- 创建数据库
                CREATE DATABASE IF NOT EXISTS low_code_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
                USE low_code_platform;
                                
                -- 1. 系统基础模块
                -- 1.1 用户表
                CREATE TABLE `sys_user` (
                  `id` bigint NOT NULL COMMENT '用户ID（雪花算法）',
                  `username` varchar(50) NOT NULL COMMENT '登录账号',
                  `password` varchar(100) NOT NULL COMMENT '加密密码（BCrypt）',
                  `nickname` varchar(50) NOT NULL COMMENT '用户昵称',
                  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
                  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（0-禁用，1-正常）',
                  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                  PRIMARY KEY (`id`),
                  UNIQUE KEY `uk_username` (`username`),
                  KEY `idx_status` (`status`)
                ) ENGINE=InnoDB COMMENT='系统用户表';
                                
                -- 1.2 角色表
                CREATE TABLE `sys_role` (
                  `id` bigint NOT NULL COMMENT '角色ID',
                  `role_name` varchar(50) NOT NULL COMMENT '角色名称（如：admin、designer）',
                  `role_code` varchar(50) NOT NULL COMMENT '角色编码',
                  `description` varchar(200) DEFAULT NULL COMMENT '角色描述',
                  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                  PRIMARY KEY (`id`),
                  UNIQUE KEY `uk_role_code` (`role_code`)
                ) ENGINE=InnoDB COMMENT='角色表';
                                
                -- 1.3 用户角色关联表（多对多）
                CREATE TABLE `sys_user_role` (
                  `id` bigint NOT NULL COMMENT 'ID',
                  `user_id` bigint NOT NULL COMMENT '用户ID',
                  `role_id` bigint NOT NULL COMMENT '角色ID',
                  PRIMARY KEY (`id`),
                  UNIQUE KEY `uk_user_role` (`user_id`,`role_id`),
                  KEY `idx_role_id` (`role_id`)
                ) ENGINE=InnoDB COMMENT='用户角色关联表';
                                
                -- 1.4 权限表
                CREATE TABLE `sys_permission` (
                  `id` bigint NOT NULL COMMENT '权限ID',
                  `perm_code` varchar(100) NOT NULL COMMENT '权限编码（如：case:create）',
                  `perm_name` varchar(100) NOT NULL COMMENT '权限名称',
                  `module` varchar(50) NOT NULL COMMENT '所属模块（如：cases、flows）',
                  PRIMARY KEY (`id`),
                  UNIQUE KEY `uk_perm_code` (`perm_code`)
                ) ENGINE=InnoDB COMMENT='权限表';
                                
                -- 1.5 角色权限关联表（多对多）
                CREATE TABLE `sys_role_permission` (
                  `id` bigint NOT NULL COMMENT 'ID',
                  `role_id` bigint NOT NULL COMMENT '角色ID',
                  `perm_id` bigint NOT NULL COMMENT '权限ID',
                  PRIMARY KEY (`id`),
                  UNIQUE KEY `uk_role_perm` (`role_id`,`perm_id`),
                  KEY `idx_perm_id` (`perm_id`)
                ) ENGINE=InnoDB COMMENT='角色权限关联表';
                               
                                
                -- 2. 在线协同设计模块
                -- 2.1 项目表（协同设计的载体）
                CREATE TABLE `collab_project` (
                  `id` bigint NOT NULL COMMENT '项目ID',
                  `project_name` varchar(100) NOT NULL COMMENT '项目名称',
                  `description` varchar(500) DEFAULT NULL COMMENT '项目描述',
                  `creator_id` bigint NOT NULL COMMENT '创建人ID',
                  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（0-归档，1-活跃）',
                  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                  PRIMARY KEY (`id`),
                  KEY `idx_creator_id` (`creator_id`),
                  KEY `idx_status` (`status`)
                ) ENGINE=InnoDB COMMENT='协同项目表';
                                
                -- 2.2 项目成员表（控制项目权限）
                CREATE TABLE `collab_project_member` (
                  `id` bigint NOT NULL COMMENT 'ID',
                  `project_id` bigint NOT NULL COMMENT '项目ID',
                  `user_id` bigint NOT NULL COMMENT '用户ID',
                  `role` tinyint NOT NULL COMMENT '项目内角色（0-只读，1-编辑，2-管理员）',
                  `join_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
                  PRIMARY KEY (`id`),
                  UNIQUE KEY `uk_project_user` (`project_id`,`user_id`),
                  KEY `idx_user_id` (`user_id`)
                ) ENGINE=InnoDB COMMENT='项目成员表';
                                
                -- 2.3 操作日志表（用于协同同步和版本回溯）
                CREATE TABLE `collab_operation_log` (
                  `id` bigint NOT NULL COMMENT '日志ID',
                  `project_id` bigint NOT NULL COMMENT '项目ID',
                  `resource_type` varchar(50) NOT NULL COMMENT '资源类型（case/flow/entity）',
                  `resource_id` bigint NOT NULL COMMENT '资源ID',
                  `user_id` bigint NOT NULL COMMENT '操作人ID',
                  `operation` varchar(20) NOT NULL COMMENT '操作类型（create/update/delete）',
                  `content` text COMMENT '操作内容（JSON格式）',
                  `timestamp` bigint NOT NULL COMMENT '操作时间戳（毫秒）',
                  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  PRIMARY KEY (`id`),
                  KEY `idx_project_resource` (`project_id`,`resource_type`,`resource_id`),
                  KEY `idx_timestamp` (`timestamp`)
                ) ENGINE=InnoDB COMMENT='协同操作日志表';
                                
                -- 2.4 版本快照表
                CREATE TABLE `collab_version` (
                  `id` bigint NOT NULL COMMENT '版本ID',
                  `project_id` bigint NOT NULL COMMENT '项目ID',
                  `resource_type` varchar(50) NOT NULL COMMENT '资源类型',
                  `resource_id` bigint NOT NULL COMMENT '资源ID',
                  `version_num` int NOT NULL COMMENT '版本号（自增）',
                  `snapshot` text NOT NULL COMMENT '资源快照（JSON/XML）',
                  `description` varchar(500) DEFAULT NULL COMMENT '版本描述',
                  `creator_id` bigint NOT NULL COMMENT '创建人',
                  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  PRIMARY KEY (`id`),
                  UNIQUE KEY `uk_resource_version` (`resource_type`,`resource_id`,`version_num`),
                  KEY `idx_project_id` (`project_id`)
                ) ENGINE=InnoDB COMMENT='资源版本快照表';
                                
                                
                -- 3. 场景与用例设计模块
                -- 3.1 场景表
                CREATE TABLE `case_scenario` (
                  `id` bigint NOT NULL COMMENT '场景ID',
                  `project_id` bigint NOT NULL COMMENT '项目ID',
                  `scenario_name` varchar(100) NOT NULL COMMENT '场景名称',
                  `description` varchar(500) DEFAULT NULL COMMENT '场景描述',
                  `sort` int NOT NULL DEFAULT 0 COMMENT '排序号',
                  `creator_id` bigint NOT NULL COMMENT '创建人',
                  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                  PRIMARY KEY (`id`),
                  KEY `idx_project_id` (`project_id`),
                  KEY `idx_creator_id` (`creator_id`)
                ) ENGINE=InnoDB COMMENT='业务场景表';
                                
                -- 3.2 用例表
                CREATE TABLE `case_use_case` (
                  `id` bigint NOT NULL COMMENT '用例ID',
                  `project_id` bigint NOT NULL COMMENT '项目ID',
                  `scenario_id` bigint NOT NULL COMMENT '所属场景ID',
                  `case_name` varchar(100) NOT NULL COMMENT '用例名称',
                  `case_type` tinyint NOT NULL COMMENT '用例类型（0-业务用例，1-系统用例）',
                  `actor` varchar(100) DEFAULT NULL COMMENT '执行者',
                  `pre_condition` text COMMENT '前置条件',
                  `post_condition` text COMMENT '后置条件',
                  `steps` text COMMENT '执行步骤（JSON数组）',
                  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（0-草稿，1-已确认）',
                  `creator_id` bigint NOT NULL,
                  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                  PRIMARY KEY (`id`),
                  KEY `idx_scenario_id` (`scenario_id`),
                  KEY `idx_project_id` (`project_id`)
                ) ENGINE=InnoDB COMMENT='用例表';
                                
                -- 3.3 用例图数据（Draw.io XML）
                CREATE TABLE `case_diagram` (
                  `id` bigint NOT NULL COMMENT '图ID',
                  `project_id` bigint NOT NULL COMMENT '项目ID',
                  `scenario_id` bigint NOT NULL COMMENT '场景ID',
                  `xml_content` text NOT NULL COMMENT 'Draw.io图形XML',
                  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                  PRIMARY KEY (`id`),
                  UNIQUE KEY `uk_scenario` (`scenario_id`)
                ) ENGINE=InnoDB COMMENT='用例图数据表';
                                
                                
                -- 4. 流程设计模块
                -- 4.1 流程表
                CREATE TABLE `flow_definition` (
                  `id` bigint NOT NULL COMMENT '流程ID',
                  `project_id` bigint NOT NULL COMMENT '项目ID',
                  `flow_name` varchar(100) NOT NULL COMMENT '流程名称',
                  `description` varchar(500) DEFAULT NULL COMMENT '流程描述',
                  `version` int NOT NULL DEFAULT 1 COMMENT '流程版本',
                  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（0-未启用，1-启用）',
                  `creator_id` bigint NOT NULL,
                  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                  PRIMARY KEY (`id`),
                  KEY `idx_project_id` (`project_id`)
                ) ENGINE=InnoDB COMMENT='流程定义表';
                               
                -- 4.2 流程节点表
                CREATE TABLE `flow_node` (
                  `id` bigint NOT NULL COMMENT '节点ID',
                  `flow_id` bigint NOT NULL COMMENT '流程ID',
                  `node_name` varchar(100) NOT NULL COMMENT '节点名称',
                  `node_type` varchar(20) NOT NULL COMMENT '节点类型（start/end/task/decision）',
                  `position_x` int NOT NULL COMMENT '画布X坐标',
                  `position_y` int NOT NULL COMMENT '画布Y坐标',
                  `properties` text COMMENT '节点属性（JSON）',
                  `sort` int NOT NULL DEFAULT 0 COMMENT '排序号',
                  PRIMARY KEY (`id`),
                  KEY `idx_flow_id` (`flow_id`)
                ) ENGINE=InnoDB COMMENT='流程节点表';
                                
                -- 4.3 流程连线表
                CREATE TABLE `flow_edge` (
                  `id` bigint NOT NULL COMMENT '连线ID',
                  `flow_id` bigint NOT NULL COMMENT '流程ID',
                  `source_node_id` bigint NOT NULL COMMENT '源节点ID',
                  `target_node_id` bigint NOT NULL COMMENT '目标节点ID',
                  `condition` varchar(500) DEFAULT NULL COMMENT '连线条件（如：status=1）',
                  `label` varchar(100) DEFAULT NULL COMMENT '连线标签',
                  PRIMARY KEY (`id`),
                  KEY `idx_flow_id` (`flow_id`),
                  KEY `idx_source_target` (`source_node_id`,`target_node_id`)
                ) ENGINE=InnoDB COMMENT='流程连线表';
                                
                -- 4.4 流程与用例关联表
                CREATE TABLE `flow_node_case` (
                  `id` bigint NOT NULL COMMENT 'ID',
                  `flow_id` bigint NOT NULL COMMENT '流程ID',
                  `node_id` bigint NOT NULL COMMENT '节点ID',
                  `case_id` bigint NOT NULL COMMENT '用例ID',
                  PRIMARY KEY (`id`),
                  UNIQUE KEY `uk_node_case` (`node_id`,`case_id`),
                  KEY `idx_flow_id` (`flow_id`)
                ) ENGINE=InnoDB COMMENT='流程节点与用例关联表';
                                
                -- 4.5 流程图数据（Draw.io XML）
                CREATE TABLE `flow_diagram` (
                  `id` bigint NOT NULL COMMENT '图ID',
                  `flow_id` bigint NOT NULL COMMENT '流程ID',
                  `xml_content` text NOT NULL COMMENT 'Draw.io图形XML',
                  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                  PRIMARY KEY (`id`),
                  UNIQUE KEY `uk_flow` (`flow_id`)
                ) ENGINE=InnoDB COMMENT='流程图数据表';
                                
                                
                -- 5. 数据设计模块
                -- 5.1 实体表（ER图实体）
                CREATE TABLE `data_entity` (
                  `id` bigint NOT NULL COMMENT '实体ID',
                  `project_id` bigint NOT NULL COMMENT '项目ID',
                  `entity_name` varchar(100) NOT NULL COMMENT '实体名称',
                  `entity_code` varchar(100) NOT NULL COMMENT '实体编码（英文）',
                  `description` varchar(500) DEFAULT NULL COMMENT '实体描述',
                  `creator_id` bigint NOT NULL,
                  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                  PRIMARY KEY (`id`),
                  UNIQUE KEY `uk_project_code` (`project_id`,`entity_code`),
                  KEY `idx_project_id` (`project_id`)
                ) ENGINE=InnoDB COMMENT='数据实体表';
                                
                -- 5.2 实体属性表
                CREATE TABLE `data_entity_property` (
                  `id` bigint NOT NULL COMMENT '属性ID',
                  `entity_id` bigint NOT NULL COMMENT '实体ID',
                  `prop_name` varchar(100) NOT NULL COMMENT '属性名称',
                  `prop_code` varchar(100) NOT NULL COMMENT '属性编码',
                  `data_type` varchar(50) NOT NULL COMMENT '数据类型（varchar/int/date等）',
                  `length` int DEFAULT NULL COMMENT '长度',
                  `is_required` tinyint NOT NULL DEFAULT 0 COMMENT '是否必填（0-否，1-是）',
                  `default_value` varchar(200) DEFAULT NULL COMMENT '默认值',
                  `sort` int NOT NULL DEFAULT 0 COMMENT '排序号',
                  PRIMARY KEY (`id`),
                  UNIQUE KEY `uk_entity_code` (`entity_id`,`prop_code`),
                  KEY `idx_entity_id` (`entity_id`)
                ) ENGINE=InnoDB COMMENT='实体属性表';
                                
                -- 5.3 实体关系表（ER图关系）
                CREATE TABLE `data_entity_relation` (
                  `id` bigint NOT NULL COMMENT '关系ID',
                  `project_id` bigint NOT NULL COMMENT '项目ID',
                  `source_entity_id` bigint NOT NULL COMMENT '源实体ID',
                  `target_entity_id` bigint NOT NULL COMMENT '目标实体ID',
                  `relation_type` varchar(20) NOT NULL COMMENT '关系类型（one2one/one2many/many2many）',
                  `relation_name` varchar(100) DEFAULT NULL COMMENT '关系名称',
                  `source_cardinality` varchar(20) NOT NULL COMMENT '源端基数（1/n）',
                  `target_cardinality` varchar(20) NOT NULL COMMENT '目标端基数（1/n）',
                  PRIMARY KEY (`id`),
                  KEY `idx_project_id` (`project_id`),
                  KEY `idx_source_target` (`source_entity_id`,`target_entity_id`)
                ) ENGINE=InnoDB COMMENT='实体关系表';
                                
                -- 5.4 ER图数据（Draw.io XML）
                CREATE TABLE `data_er_diagram` (
                  `id` bigint NOT NULL COMMENT '图ID',
                  `project_id` bigint NOT NULL COMMENT '项目ID',
                  `xml_content` text NOT NULL COMMENT 'Draw.io图形XML',
                  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                  PRIMARY KEY (`id`),
                  UNIQUE KEY `uk_project` (`project_id`)
                ) ENGINE=InnoDB COMMENT='ER图数据表';
                """;
    }
}