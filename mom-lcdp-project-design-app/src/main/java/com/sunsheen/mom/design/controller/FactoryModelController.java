package com.sunsheen.mom.design.controller;

import cn.hutool.core.lang.TypeReference;
import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.parse.*;
import com.sunsheen.mom.design.pojo.entity.Factory;
import com.sunsheen.mom.design.pojo.entity.FactoryPhysicsModel;
import com.sunsheen.mom.design.repository.FactoryPhysicsModelRepository;
import com.sunsheen.mom.design.repository.FactoryRepository;
import com.sunsheen.mom.design.repository.PageDesignPictureRepository;
import com.sunsheen.mom.design.service.PageDesignPictureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 工厂模型
 */
@RestController
@Tag(name = "工厂模型管理")
@RequestMapping("/FactoryModelController")
public class FactoryModelController {

    @Autowired
    private PageDesignPictureService pageDesignPictureService;

    @Autowired
    private PageDesignPictureRepository pageDesignPictureRepository;
    @Autowired
    private FactoryRepository factoryRepository;
    @Autowired
    private FactoryPhysicsModelRepository factoryPhysicsModelRepository;
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 工厂模型-查询数据
     *
     * @return 数据JSON 和 base64图片
     */
    @GetMapping("/query")
    public ResponseEntity<Map<String, Object>> query() {
        Map<String, Object> response = new LinkedHashMap<>();
        try {

            // 读取json文件数据
            String json_data = readFileAsString("工厂模型/工厂物理模型.json");

            // 读取图片为base64
            String picture_data = readImageAsBase64("工厂模型/工厂物理模型.png");

            Map<String, Object> retMap = new LinkedHashMap<>();
            retMap.put("json_data",json_data);
            retMap.put("picture_data",picture_data);

            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", retMap);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "查询失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 从 resources 目录读取文件为字符串
     * 适用于运行和打包后的 jar 环境
     *
     * @param relativePath 相对路径，比如 "工厂物理模型/工厂物理模型.json"
     * @return 文件内容字符串
     */
    public static String readFileAsString(String relativePath) {
        try {
            // 使用 ClassPathResource 兼容 jar 和 IDE
            ClassPathResource resource = new ClassPathResource(relativePath);
            try (InputStream inputStream = resource.getInputStream();
                 BufferedReader reader = new BufferedReader(
                         new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (IOException e) {
            throw new RuntimeException("读取资源文件失败: " + relativePath, e);
        }
    }

    /**
     * 从 resources 目录读取图片并转成 Base64 字符串
     *
     * @param relativePath 相对路径，比如 "工厂模型/工厂物理模型.png"
     * @return Base64 字符串（带 data:image/png;base64, 前缀）
     */
    public static String readImageAsBase64(String relativePath) {
        try {
            ClassPathResource resource = new ClassPathResource(relativePath);
            try (InputStream inputStream = resource.getInputStream()) {
                byte[] bytes = inputStream.readAllBytes();
                return "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
            }
        } catch (IOException e) {
            throw new RuntimeException("读取图片失败: " + relativePath, e);
        }
    }

    @Operation(summary = "获取工厂信息")
    @GetMapping("/factory/info/{factoryId}")
    public Restful getFactoryInfo(@PathVariable("factoryId")String factoryId){
        Factory factory = factoryRepository.findById(factoryId).orElseThrow();
        return Restful.builder().data(factory).build();
    }

    @Operation(summary = "获取工厂区域、产线、设备、仓储、角色统合信息")
    @GetMapping("/factory/region/{factoryId}")
    public Restful getFactoryRegion(@PathVariable("factoryId")String factoryId){
        FactoryPhysicsModel factoryPhysicsModel = factoryPhysicsModelRepository.findByFactoryId(factoryId);
        if (factoryPhysicsModel!=null){
            // 区域
            String region = factoryPhysicsModel.getRegion();
            List<RegionDto> regionDtos = JSONUtil.toBean(region, new TypeReference<>() {}, false);

            // 产线
            String productLine = factoryPhysicsModel.getProductLine();
            List<ProductLineDto> productLineDtos = JSONUtil.toBean(productLine, new TypeReference<>() {}, false);

            // 角色
            String role = factoryPhysicsModel.getRole();
            List<RoleRefDto> roleDtos = JSONUtil.toBean(role, new TypeReference<>() {}, false);

            // 设备
            String device = factoryPhysicsModel.getDevice();
            List<DeviceDto> deviceDtos = JSONUtil.toBean(device, new TypeReference<>() {}, false);

            // 仓储
            String storage = factoryPhysicsModel.getStorage();
            List<StorageDto> storageDtos = JSONUtil.toBean(storage, new TypeReference<>() {}, false);

            Map<String, Object> data = new HashMap<>();
            data.put("regions",regionDtos);
            data.put("productLines",productLineDtos);
            data.put("roles",roleDtos);
            data.put("devices",deviceDtos);
            data.put("storage",storageDtos);
            return Restful.builder().data(data).build();
        }
        return Restful.error("无工厂详细数据");
    }

}