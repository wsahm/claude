package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import cn.hutool.core.bean.BeanUtil;
import com.sunsheen.mom.generate.pojo.enums.code.DomainEnums;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.DomainMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.DomainCreateDto;
import com.sunsheen.mom.generate.pojo.dto.view.ViewDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DomainService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;

@Service
public class DomainServiceImpl implements DomainService {

    private final GlobalProperties globalProperties;

    private final String rootPath;

    private final MaterialCodeStrategy materialCodeStrategy;

    public DomainServiceImpl(GlobalProperties globalProperties,@Qualifier("domain-code") MaterialCodeStrategy materialCodeStrategy) {
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
        this.materialCodeStrategy = materialCodeStrategy;
    }

    @Override
    public Restful create(DomainCreateDto dto) {
        return Restful.builder().msg("域[" + dto.getName() + "]创建成功").build();
    }

    @Override
    public Restful<List<ViewDto>> get(String projectName) {
    	String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

    	List<OmlMetadata.Reference> references = OmlUtil.findReferencesStartsWith(frontWork, frontName, Constants.DOMAIN_CODE_PREFIX_YW);
    	List<ViewDto> data=  references.stream().map(item-> {
    		return new ViewDto(item.getCode(), item.getName());
    	}).toList();
        if (data.isEmpty()) {
            return Restful.<List<ViewDto>>builder().msg("查询成功").data(initDomain(projectName)).build();
        }
        return Restful.<List<ViewDto>>builder().msg("查询成功").data(data).build();
    }

    /**
     * 初始化域包括：生产域、计划域、资源域、质量域和物流域
     * @return
     */
    private List<ViewDto> initDomain(String projectName) {
        List<ViewDto> list = new ArrayList<>();
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
        for (DomainEnums value : DomainEnums.values()) {
            if (StrUtil.isBlank(value.getLabel())) {
                continue;
            }
            String code = materialCodeStrategy.getCode(DomainEnums.standard.name(), value.name());
            OmlMetadata.Reference production = OmlMetadata.Reference.builder()
                    .code(code)
                    .name(value.getLabel())
                    .build();
            omlMetadata.getReference().put(code, production);
            list.add(new ViewDto(code, value.getLabel()));
        }
        OmlUtil.writeOml(omlMetadata, workPath, frontName);
        return list;
    }

    public Restful<String> findBelongDomain(String projectName, String code) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        File domain = Paths.get(frontWork, frontName, ProjectConstants.DOMAIN_BIZ_PARENT_FOLDER_PATH).toFile();
        String domainText = FileUtil.readString(domain, CharsetUtil.CHARSET_UTF_8);
        Map<String, Object> domainMap = JSON.parseObject(domainText, Map.class);
        OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
        Map<String, OmlMetadata.Reference> reference = omlMetadata.getReference();
        return Restful.<String>builder().data(findBelongDomain(domainMap, reference, code)).build();
    }

    public Restful<String> findBelongSubDomain(String projectName, String code) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
        return Restful.<String>builder().data(findBelongSubDomain(omlMetadata, code)).build();
    }

    @Override
    public Restful tree(String projectName) throws IOException {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        File resourceFile = Paths.get(frontWork, frontName, ProjectConstants.DOMAIN_BIZ_PARENT_FOLDER_PATH).toFile();
        Map map = FileUtil.readJsonToBean(resourceFile, Map.class);
        List<DomainMetadata> domainMetadatas = new ArrayList<>();
        for (Object item : map.values()) {
            DomainMetadata metadata = BeanUtil.toBean(item, DomainMetadata.class);
            domainMetadatas.add(metadata);
        }

        OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
        Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
        // 构建树形结构
        List<ViewDto> viewDtos = new ArrayList<>();
        for (DomainMetadata metadata : domainMetadatas) {
            // 当前域是否存在oml中，不存在则添加
            if (!referenceMap.containsKey(metadata.getMeta().getCode())) {
                OmlMetadata.Reference production = OmlMetadata.Reference.builder()
                        .code(metadata.getMeta().getCode())
                        .name(metadata.getMeta().getName())
                        .build();
                referenceMap.put(metadata.getMeta().getCode(), production);
            }
            // 域作为根节点
            if (!metadata.getMeta().getCode().startsWith(Constants.DOMAIN_CODE_PREFIX_YW)) {
                continue;
            }
            ViewDto dto = new ViewDto();
            dto.setCode(metadata.getMeta().getCode());
            dto.setName(metadata.getMeta().getName());
            dto.setChildren(handlerTree(metadata.getMeta().getCode(), domainMetadatas));
            viewDtos.add(dto);
        }
        // 更新oml
        OmlUtil.writeOml(omlMetadata, frontWork, frontName);
        return Restful.okWithData(viewDtos);
    }

    @Override
    public Restful<List<ViewDto>> list(String projectName) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        File resourceFile = Paths.get(frontWork, frontName, ProjectConstants.DOMAIN_BIZ_PARENT_FOLDER_PATH).toFile();
        Map map = FileUtil.readJsonToBean(resourceFile, Map.class);
        List<DomainMetadata> domainMetadatas = new ArrayList<>();
        for (Object item : map.values()) {
            DomainMetadata metadata = BeanUtil.toBean(item, DomainMetadata.class);
            domainMetadatas.add(metadata);
        }
        return Restful.okWithData(domainMetadatas.stream().map(item -> {
            ViewDto dto = new ViewDto();
            dto.setCode(item.getMeta().getCode());
            dto.setName(item.getMeta().getName());
            return dto;
        }).toList());
    }

    private List<ViewDto> handlerTree(String code, List<DomainMetadata> domainMetadatas) {
        if (domainMetadatas == null || domainMetadatas.isEmpty()) {
            return new ArrayList<>();
        }
        List<ViewDto> viewDtos = new ArrayList<>();
        for (DomainMetadata metadata : domainMetadatas) {
            if (!code.equals(metadata.getReference().getBelong())) {
                continue;
            }
            ViewDto dto = new ViewDto();
            dto.setCode(metadata.getMeta().getCode());
            dto.setName(metadata.getMeta().getName());
            dto.setChildren(handlerTree(metadata.getMeta().getCode(), domainMetadatas));
            viewDtos.add(dto);
        }
        return viewDtos;
    }

    private String findBelongSubDomain(OmlMetadata omlMetadata, String code) {
        if (code.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
            return code;
        }
        if (null != omlMetadata.getReference().get(code)) {
            String belong = omlMetadata.getReference().get(code).getBelong();
            if (StrUtil.isEmpty(belong)) {
                return belong;
            }
            return findBelongSubDomain(omlMetadata, belong);
        } else {
            return "";
        }

    }


    private String findBelongDomain(Map<String, Object> domainMap, Map<String, OmlMetadata.Reference> reference, String code) {
        if (code.startsWith(Constants.DOMAIN_CODE_PREFIX_YW)) {
            return code;
        }
        if (code.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
            DomainMetadata domainMetadata = JSON.parseObject(domainMap.get(code).toString(), DomainMetadata.class);
            return domainMetadata.getReference().getBelong();
        }
        String belong = reference.get(code).getBelong();
        if (StrUtil.isEmpty(belong)) {
            return belong;
        }
        return findBelongDomain(domainMap, reference, belong);
    }

    /**
     * 从引用关系中查找子域的父域
     *
     * @param referenceMap 引用关系映射
     * @param code         子域编码
     * @return 父域编码
     */
    private String findBelongDomainFromReferenceMap(Map<String, OmlMetadata.Reference> referenceMap, String code) {
        if (code.startsWith(Constants.DOMAIN_CODE_PREFIX_YW)) {
            return code;
        }
        if (code.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
            OmlMetadata.Reference ref = referenceMap.get(code);
            if (ref != null) {
                // 尝试从引用的belong中获取父域
                String belong = ref.getBelong();
                if (StrUtil.isNotBlank(belong) && belong.startsWith(Constants.DOMAIN_CODE_PREFIX_YW)) {
                    return belong;
                }
            }
            return "";
        }
        OmlMetadata.Reference ref = referenceMap.get(code);
        if (ref == null || StrUtil.isEmpty(ref.getBelong())) {
            return "";
        }
        return findBelongDomainFromReferenceMap(referenceMap, ref.getBelong());
    }

    @Override
    public List<String> getProjectSceneSubDomainParentDomain(String projectName) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        
        // 读取Oml文件获取所有引用关系
        OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
        Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
        
        // 找到所有场景（以CJ.开头）
        List<String> sceneCodes = referenceMap.keySet().stream()
                .filter(code -> code.startsWith(Constants.SCENE_CODE_PREFIX_CJ))
                .toList();
        
        // 用于存储所有涉及的子域及其父域
        Set<String> parentDomainSet = new LinkedHashSet<>();
        
        for (String sceneCode : sceneCodes) {
            // 检查场景本身是否关联了子域
            String sceneInfoPath = PathFactory.getProjectSceneInfoPath(rootPath, projectName, sceneCode);
            if (FileUtil.exist(sceneInfoPath)) {
                SceneMetadata sceneMetadata = FileUtil.readJsonToBean(new File(sceneInfoPath), SceneMetadata.class);
                if (sceneMetadata != null && StrUtil.isNotBlank(sceneMetadata.getReference().getBelongSubDomain())) {
                    String subDomainCode = sceneMetadata.getReference().getBelongSubDomain();
                    // 获取该子域的父域
                    String parentDomain = findBelongDomainFromReferenceMap(referenceMap, subDomainCode);
                    if (StrUtil.isNotBlank(parentDomain)) {
                        parentDomainSet.add(parentDomain);
                    }
                }
            }
            
            // 检查场景下的子场景是否关联了子域
            List<String> subSceneCodes = OmlUtil.findSubScene(referenceMap, sceneCode);
            for (String subSceneCode : subSceneCodes) {
                // 检查子场景是否关联了子域
                if (subSceneCode.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
                    String subSceneInfoPath = PathFactory.getProjectSceneInfoPath(rootPath, projectName, subSceneCode);
                    if (FileUtil.exist(subSceneInfoPath)) {
                        SceneMetadata subSceneMetadata = FileUtil.readJsonToBean(new File(subSceneInfoPath), SceneMetadata.class);
                        if (subSceneMetadata != null && StrUtil.isNotBlank(subSceneMetadata.getReference().getBelongSubDomain())) {
                            String subDomainCode = subSceneMetadata.getReference().getBelongSubDomain();
                            // 获取该子域的父域
                            String parentDomain = findBelongDomainFromReferenceMap(referenceMap, subDomainCode);
                            if (StrUtil.isNotBlank(parentDomain)) {
                                parentDomainSet.add(parentDomain);
                            }
                        }
                    }
                }
            }
        }
        
        // 按照DescriptionProjectListStrategy.java中的过滤规则处理域名称
        Set<String> result = parentDomainSet.stream()
                .map(domainCode -> {
                    OmlMetadata.Reference domainRef = referenceMap.get(domainCode);
                    if (domainRef != null) {
                        // 应用与DescriptionProjectListStrategy相同的过滤规则
                        String domainName = domainRef.getName();
                        if (domainName != null && !domainName.equals(Constants.DOMAIN_NAME_EXCLUDE)) {
                            return domainName.replace(Constants.DOMAIN_NAME_SUFFIX_1, "")
                                    .replace(Constants.DOMAIN_NAME_SUFFIX_2, "")
                                    .replace(Constants.DOMAIN_NAME_SUFFIX_3, "");
                        }
                    }
                    return "未知域";
                })
                .filter(name -> !name.equals("未知域"))
                .collect(Collectors.toSet());
        
        return new ArrayList<>(result);
    }
}
