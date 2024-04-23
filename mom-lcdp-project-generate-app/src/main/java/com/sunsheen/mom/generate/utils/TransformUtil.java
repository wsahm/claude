package com.sunsheen.mom.generate.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.FlowDataDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneUnitDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.DataDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.RoleDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.ServiceDto;
import com.sunsheen.mom.generate.pojo.metadata.JsMethodMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.generate.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageCompMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageComponentsTreeMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.DataMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.FlowDataMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.RoleMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.ServiceMetadata;

import java.io.File;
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
        List<FlowDataMetadata.Service> code1 = flowDataDto.getService().stream().map(serviceContent -> {
            return BeanUtil.copyProperties(serviceContent, FlowDataMetadata.Service.class);
        }).collect(Collectors.toList());
        List<String> code2 = flowDataDto.getData().stream().map(DataDto.DataContent::getCode).collect(Collectors.toList());
        List<String> code3 = flowDataDto.getRole().stream().map(RoleDto.RoleContent::getCode).collect(Collectors.toList());
        FlowDataMetadata save = new FlowDataMetadata();
        save.setService(code1);
        save.setData(code2);
        save.setRole(code3);
        return save;
    }


    /**
     * Flow的元数据转换为dto数据
     *
     * @param metadataFlow
     * @return
     */
    public static SceneUnitDto.Flow transformMetadataFlowToDtoFlow(SceneUnitMetadata.Flow metadataFlow) {
        SceneUnitDto.Flow dtoFlow = BeanUtil.copyProperties(metadataFlow, SceneUnitDto.Flow.class);
        return dtoFlow;
    }

    /**
     * Flow的dto数据转换为元数据
     *
     * @param dtoFlow
     * @return
     */
    public static SceneUnitMetadata.Flow transformDtoFlowToMetadataFlow(SceneUnitDto.Flow dtoFlow) {
        SceneUnitMetadata.Flow metadataFlow = BeanUtil.copyProperties(dtoFlow, SceneUnitMetadata.Flow.class);
        return metadataFlow;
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
            DataDto.DataContent dataDto = BeanUtil.copyProperties(dataMetadata.getMeta(), DataDto.DataContent.class);
            List<DataDto.Attribute> attributes = BeanUtil.copyToList(dataMetadata.getSource().getAttribute(), DataDto.Attribute.class);
            dataDto.setAttributes(attributes);
            return dataDto;
        }).collect(Collectors.toList()));

        flowDataDto.setRole(flowDataMetadata.getRole().stream().map(s -> {
            File f = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIR, s + ProjectConstants.SUFFIX_ROLE_INFO).toFile();
            return FileUtil.readString(f, CharsetUtil.CHARSET_UTF_8);
        }).map(s -> {
            RoleMetadata roleMetadata = com.alibaba.fastjson2.JSON.parseObject(s, RoleMetadata.class);
            RoleDto.RoleContent dataDto = BeanUtil.copyProperties(roleMetadata.getMeta(), RoleDto.RoleContent.class);
            return dataDto;
        }).collect(Collectors.toList()));

        flowDataDto.setService(flowDataMetadata.getService().stream().map(service -> {
            String c = service.getCode();
            File f = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIR, c + ProjectConstants.SUFFIX_SERVICE_INFO).toFile();
            String text = FileUtil.readString(f, CharsetUtil.CHARSET_UTF_8);
            ServiceMetadata serviceMetadata = JSON.parseObject(text, ServiceMetadata.class);
            ServiceDto.ServiceContent serviceContent = BeanUtil.copyProperties(serviceMetadata.getMeta(), ServiceDto.ServiceContent.class);
            List<ServiceDto.Attribute> attributes = BeanUtil.copyToList(serviceMetadata.getSource().getAttribute(), ServiceDto.Attribute.class);
            serviceContent.setType(service.getType());
            serviceContent.setBind(serviceMetadata.getSource().getBind());
            serviceContent.setAppCode(serviceMetadata.getSource().getAppCode());
            serviceContent.setAttributes(attributes);
            return serviceContent;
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
                JsMethodMetadata jsMethodMetadata = Optional.ofNullable(pageFlowMetadata.getSource().getJsMethod()).orElse(new JsMethodMetadata());
                jsMethodMetadataMaps.put(key, jsMethodMetadata);
                List<String> pageFlows = pageFlowMetadata.getSource().getPageFlows();
                if (CollUtil.isNotEmpty(pageFlows)) {
                    pageFlowTransform(parentPath, sourceTree, pageFlows);
                }
            }
        }
    }

}
