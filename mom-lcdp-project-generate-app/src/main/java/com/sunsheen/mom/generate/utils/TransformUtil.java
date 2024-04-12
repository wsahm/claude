package com.sunsheen.mom.generate.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.FlowDataDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.data.DataDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.role.RoleDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.service.ServiceDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.JsMethodMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageCompMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageComponentsTreeMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageFlowCompMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.DataMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.FlowDataMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.RoleMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.ServiceMetadata;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class TransformUtil {

    /**
     * 数据转换,将FlowDataDto转成FlowDataMetadata
     *
     * @return
     */
    public static Map<String, FlowDataMetadata> flowDataTransformDtoToMetadata(Map<String, FlowDataDto> map) {
        Map<String, FlowDataMetadata> saveMap = new HashMap<>();
        for (String key : map.keySet()) {
            FlowDataDto flowDataDto = map.get(key);
            saveMap.put(key, flowDataTransformDtoToMetadata(flowDataDto));
        }
        return saveMap;
    }

    /**
     * 数据转换,将FlowDataDto转成FlowDataMetadata
     *
     * @return
     */
    public static FlowDataMetadata flowDataTransformDtoToMetadata(FlowDataDto flowDataDto) {
        List<FlowDataMetadata.Service> code1 = flowDataDto.getService().stream().map(serviceDto -> {
            return BeanUtil.copyProperties(serviceDto, FlowDataMetadata.Service.class);
        }).collect(Collectors.toList());
        List<String> code2 = flowDataDto.getData().stream().map(DataDto::getCode).collect(Collectors.toList());
        List<String> code3 = flowDataDto.getRole().stream().map(RoleDto::getCode).collect(Collectors.toList());
        FlowDataMetadata save = new FlowDataMetadata();
        save.setService(code1);
        save.setData(code2);
        save.setRole(code3);
        return save;
    }

    /**
     * 数据转换,将FlowDataMetadata转成FlowDataDto
     *
     * @return
     */
    public static Map<String, FlowDataDto> flowDataTransformMetadataToDto(String rootPath, String projectName, Map<String, FlowDataMetadata> maps) {
        Map<String, FlowDataDto> results = new HashMap<>();
        for (String key : maps.keySet()) {
            FlowDataMetadata flowDataMetadata = maps.get(key);
            results.put(key, flowDataTransformMetadataToDto(rootPath, projectName, flowDataMetadata));
        }
        return results;
    }

    /**
     * 数据转换,将FlowDataMetadata转成FlowDataDto
     *
     * @return
     */
    public static FlowDataDto flowDataTransformMetadataToDto(String rootPath, String projectName, FlowDataMetadata flowDataMetadata) {
        FlowDataDto flowDataDto = new FlowDataDto();
        flowDataDto.setData(flowDataMetadata.getData().stream().map(s -> {
            File f = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIR, s + ProjectConstants.SUFFIX_DATA_INFO).toFile();
            return FileUtil.readString(f, CharsetUtil.CHARSET_UTF_8);
        }).map(s -> {
            DataMetadata dataMetadata = com.alibaba.fastjson2.JSON.parseObject(s, DataMetadata.class);
            DataDto dataDto = BeanUtil.copyProperties(dataMetadata.getMeta(), DataDto.class);
            List<DataDto.Attribute> attributes = BeanUtil.copyToList(dataMetadata.getSource().getAttribute(), DataDto.Attribute.class);
            dataDto.setAttributes(attributes);
            return dataDto;
        }).collect(Collectors.toList()));

        flowDataDto.setRole(flowDataMetadata.getRole().stream().map(s -> {
            File f = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIR, s + ProjectConstants.SUFFIX_ROLE_INFO).toFile();
            return FileUtil.readString(f, CharsetUtil.CHARSET_UTF_8);
        }).map(s -> {
            RoleMetadata roleMetadata = com.alibaba.fastjson2.JSON.parseObject(s, RoleMetadata.class);
            RoleDto dataDto = BeanUtil.copyProperties(roleMetadata.getMeta(), RoleDto.class);
            return dataDto;
        }).collect(Collectors.toList()));

        flowDataDto.setService(flowDataMetadata.getService().stream().map(service -> {
            String c = service.getCode();
            File f = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIR, c + ProjectConstants.SUFFIX_SERVICE_INFO).toFile();
            String text = FileUtil.readString(f, CharsetUtil.CHARSET_UTF_8);
            ServiceMetadata serviceMetadata = JSON.parseObject(text, ServiceMetadata.class);
            ServiceDto serviceDto = BeanUtil.copyProperties(serviceMetadata.getMeta(), ServiceDto.class);
            List<ServiceDto.Attribute> attributes = BeanUtil.copyToList(serviceMetadata.getSource().getAttribute(), ServiceDto.Attribute.class);
            serviceDto.setType(service.getType());
            serviceDto.setBind(serviceMetadata.getSource().getBind());
            serviceDto.setAppCode(serviceMetadata.getSource().getAppCode());
            serviceDto.setAttributes(attributes);
            return serviceDto;
        }).collect(Collectors.toList()));
        return flowDataDto;
    }


    public static void pageFlowJsMethodTransform(String parentPath, List<PageComponentsTreeMetadata> sourceTree, List<PageCompMetadata> pageCompMetadata) {

        for (PageCompMetadata comp : pageCompMetadata) {
            PageCompMetadata.Reference pcr = comp.getReference();
            List<String> flow = Optional.ofNullable(pcr.getPageFlow()).orElse(new ArrayList<>());
            pageFlowTransform(parentPath, sourceTree, flow);
        }
    }


    /**
     * 复制页面逻辑流
     * 迭代复制页面逻辑流所引用的页面逻辑流
     *
     * @param pageFlowCodeStrategy 获取页面逻辑流流物质编码的策略类
     * @param rootPath             根目录
     * @param projectName          项目名字
     * @param sourceParentPath     被复制的页面逻辑流所在的文件夹(场景单元)
     * @param targetParentPath     复制到的页面逻辑流所在的文件夹(场景单元)
     * @param flow                 被复制的页面逻辑流的物质编码集合
     * @return 复制后的页面逻辑流, 物质编码会更改;返回更改后的最新的物质编码
     */
    public static List<String> copyPageFlow(MaterialCodeStrategy pageFlowCodeStrategy, String rootPath, String projectName, String sourceParentPath, String targetParentPath, List<String> flow) {
        if (CollUtil.isEmpty(flow)) {
            return new ArrayList<>();
        }
        List<String> newFlowCode = new ArrayList<>();
        for (String s : flow) {
            Path sourcePageFlow = Paths.get(sourceParentPath, s + ProjectConstants.SUFFIX_PFLO_INFO);
            String newPageFlowCode = pageFlowCodeStrategy.getCode();
            Path targetPageFlow = Paths.get(targetParentPath, newPageFlowCode + ProjectConstants.SUFFIX_PFLO_INFO);
            try {
                targetPageFlow.toFile().createNewFile();
                com.sunsheen.mom.generate.utils.FileUtil.copy(sourcePageFlow, targetPageFlow);
            } catch (IOException e) {
                e.printStackTrace();
            }
            PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(targetPageFlow, PageFlowMetadata.class);
            pageFlowMetadata.getMeta().setCode(newPageFlowCode);
            pageFlowMetadata.getMeta().setName(pageFlowMetadata.getMeta().getName() + "_副本");
            List<String> pageFlows = pageFlowMetadata.getSource().getPageFlows();
            pageFlowMetadata.getSource().setPageFlows(copyPageFlow(pageFlowCodeStrategy, rootPath, projectName, sourceParentPath, targetParentPath, pageFlows));
            //更新数据,并写入文件
            FileUtil.writeString(pageFlowMetadata, targetPageFlow);
            //写入关系到oml;
            List<PageFlowCompMetadata> pageFlowCompMetadataList = pageFlowMetadata.getComponent();
            Set<String> service = new HashSet<>();
            for (PageFlowCompMetadata plcm : pageFlowCompMetadataList) {
                service.addAll(plcm.getReference().getService());
            }
            //将逻辑流加入oml内
            OmlUtil.add(rootPath, projectName, newPageFlowCode, pageFlowMetadata.getMeta().getName(), targetPageFlow.getParent().toFile().getName(), OriginalEnums.create.name(), pageFlowMetadata.getSource().getPageFlows(), new ArrayList<>(service));
            newFlowCode.add(newPageFlowCode);
        }
        return newFlowCode;
    }


    private static void pageFlowTransform(String parentPath, List<PageComponentsTreeMetadata> sourceTree, List<String> flow) {
        for (String s : flow) {
            String key = s.replace(".", "_");
            File flowFile = Paths.get(parentPath, s + ProjectConstants.SUFFIX_PFLO_INFO).toFile();
            for (PageComponentsTreeMetadata componentsTreeMetadata : sourceTree) {
                Map<String, JsMethodMetadata> jsMethodMetadataMaps = componentsTreeMetadata.getMethods();
                if (!flowFile.exists()) {
                    jsMethodMetadataMaps.remove(key);
                    continue;
                }
                String flowText = FileUtil.readString(flowFile, CharsetUtil.CHARSET_UTF_8);
                PageFlowMetadata pageFlowMetadata = JSON.parseObject(flowText, PageFlowMetadata.class);
                JsMethodMetadata jsMethodMetadata = pageFlowMetadata.getSource().getJsMethod();
                jsMethodMetadataMaps.put(key, jsMethodMetadata);
                List<String> pageFlows = pageFlowMetadata.getSource().getPageFlows();
                if (CollUtil.isNotEmpty(pageFlows)) {
                    pageFlowTransform(parentPath, sourceTree, pageFlows);
                }
            }
        }
    }

}
