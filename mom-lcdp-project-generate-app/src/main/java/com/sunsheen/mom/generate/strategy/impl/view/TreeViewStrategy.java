package com.sunsheen.mom.generate.strategy.impl.view;

import java.io.File;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.view.TreeViewDto;
import com.sunsheen.mom.generate.pojo.metadata.DomainMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;

import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

@Service(ProjectConstants.TREE_VIEW)
public class TreeViewStrategy implements ViewStrategy<TreeViewDto> {

    private final GlobalProperties globalProperties;

    private final String rootPath;

    public TreeViewStrategy(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public TreeViewDto view(String projectName, String nodeCode) {
        OmlMetadata oml = OmlUtil.readOml(rootPath, projectName);
        Map<String, OmlMetadata.Reference> ref = oml.getReference();
        File file = Paths.get(rootPath, projectName, ProjectConstants.DOMAIN_BIZ_PARENT_FOLDER_PATH).toFile();
        if (!file.exists()) {
            return null;
        }
        String domainData = FileUtil.readUtf8String(file);
        Map<String, DomainMetadata> domainMap = JSONUtil.toBean(domainData, Map.class);

        TreeViewDto result = new TreeViewDto();
        result.setCode(projectName);
        result.setName(projectName);
        Set<TreeViewDto> children = new HashSet<>();
        result.setChildren(children);
        // 遍历域文件
        Map<String, TreeViewDto> domainTreeViewMap = convertDomainMetadataMapToTreeViewDtoMap(domainMap);
        // oml中组装完成
        for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
            String key = entry.getKey();
            Reference value = entry.getValue();
            String belong = value.getBelong();
            // 先根据上级为子域找到这里的顶级节点
            if (belong.startsWith(ProjectConstants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
                TreeViewDto treeViewDto = new TreeViewDto();
                treeViewDto.setCode(value.getCode());
                treeViewDto.setName(value.getName());
                treeViewDto.setChildren(assembleChildrenNode(key, ref));
                // 组装域
                TreeViewDto subDoaminTreeViewDto = getDomainTreeViewDto(treeViewDto, belong,  domainTreeViewMap);
                DomainMetadata subDomainMetadata = convertDomainMetadataObjToDomainMetadata(domainMap.get(belong));
                String subDomainBelong = subDomainMetadata.getReference().getBelong();
                TreeViewDto domainTreeViewDto = getDomainTreeViewDto(subDoaminTreeViewDto, subDomainBelong, domainTreeViewMap);
                children.add(domainTreeViewDto);
            }
        }
       
        return result;
    }
    
    /**
     * 组装域节点
     * 
     * @param treeViewDto 其子节点
     * @param code  编码
     * @param domainTreeViewMap
     * @return
     */
    private TreeViewDto getDomainTreeViewDto(TreeViewDto treeViewDto, String code, Map<String, TreeViewDto> domainTreeViewMap) {
    	TreeViewDto doaminTreeViewDto = domainTreeViewMap.get(code);
        Set<TreeViewDto> domainChildren = Optional.ofNullable(doaminTreeViewDto.getChildren()).orElse(new HashSet<>());
        domainChildren.add(treeViewDto);
        doaminTreeViewDto.setChildren(domainChildren);
        return doaminTreeViewDto;
    }

    /**
     * 遍历域数据转为返回节点Map
     * 
     * @param domainMap
     * @return
     */
    private Map<String, TreeViewDto> convertDomainMetadataMapToTreeViewDtoMap(Map<String, DomainMetadata> domainMap) {
    	Map<String, TreeViewDto> result = new HashMap<>();
    	for (Map.Entry<String, DomainMetadata> entry: domainMap.entrySet()) {
    		// 这里必须转一下
    		DomainMetadata domainMetadata = convertDomainMetadataObjToDomainMetadata(entry.getValue());
    		TreeViewDto treeViewDto = convertDomainMetadataToTreeViewDto(domainMetadata);
    		result.put(entry.getKey(), treeViewDto);
    	}
    	return result;
    }
    
    /**
     * 组装oml中节点
     *
     * @param code
     * @param ref
     * @return
     */
    private Set<TreeViewDto> assembleChildrenNode(String code, Map<String, OmlMetadata.Reference> ref) {
    	Set<TreeViewDto> children = new HashSet<>();
        for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
            String key = entry.getKey();
            Reference value = entry.getValue();

            if (value.getBelong().equals(code)) {
                TreeViewDto treeViewDto = new TreeViewDto();
                treeViewDto.setCode(key);
                treeViewDto.setName(value.getName());
                treeViewDto.setChildren(assembleChildrenNode(key, ref));
                children.add(treeViewDto);
            }
        }
        return children;
    }
    
    private DomainMetadata convertDomainMetadataObjToDomainMetadata(Object value) {
    	JSONObject jsonObject = JSONUtil.parseObj(value);
        jsonObject.remove("source");
        String json = JSONUtil.toJsonStr(jsonObject);
        DomainMetadata domainMetadata = JSONUtil.toBean(json, DomainMetadata.class);
        return domainMetadata;
    }
    
    private TreeViewDto convertDomainMetadataToTreeViewDto(DomainMetadata metadata) {
    	TreeViewDto viewDto = new TreeViewDto();
		DomainMetadata.Meta meta = metadata.getMeta();
		viewDto.setCode(meta.getCode());
		viewDto.setName(meta.getName());
		return viewDto;
	}
}
