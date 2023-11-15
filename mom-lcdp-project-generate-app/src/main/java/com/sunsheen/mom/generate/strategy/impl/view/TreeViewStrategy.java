package com.sunsheen.mom.generate.strategy.impl.view;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
import cn.hutool.core.text.CharSequenceUtil;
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
    public TreeViewDto view(String projectName, String nodeCode, String nodeType) {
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
        List<TreeViewDto> children = new ArrayList<>();
        result.setChildren(children);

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
                assembleChildrenNodeWithDomain(treeViewDto, belong, domainMap, children);
            }
        }
        buildTreeViewDto(result);
        // 组装域
        return result;
    }

    private void buildTreeViewDto(TreeViewDto treeViewDto) {
        // 处理parent
        for (TreeViewDto item : treeViewDto.getChildren()) {
            item.setParent(null);
            buildTreeViewDto(item);
        }
    }

    /**
     * 组装oml中节点
     * TODO 这个之后也可以换为与域数据读取类似
     *
     * @param code
     * @param ref
     * @return
     */
    private List<TreeViewDto> assembleChildrenNode(String code, Map<String, OmlMetadata.Reference> ref) {
        List<TreeViewDto> children = new ArrayList<>();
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

    private void assembleChildrenNodeWithDomain(TreeViewDto treeViewDto, String belong,
                                                Map<String, DomainMetadata> domainMap, List<TreeViewDto> children) {
        if (CharSequenceUtil.isEmpty(belong)) {
            children.add(treeViewDto);
            return;
        }

        Object value = domainMap.get(belong);
        if (value == null) {
            children.add(treeViewDto);
        }
        JSONObject jsonObject = JSONUtil.parseObj(value);
        jsonObject.remove("source");
        String json = JSONUtil.toJsonStr(jsonObject);
        DomainMetadata domainMetadata = JSONUtil.toBean(json, DomainMetadata.class);
        TreeViewDto parent = new TreeViewDto();
        parent.setCode(domainMetadata.getMeta().getCode());
        parent.setName(domainMetadata.getMeta().getName());
        treeViewDto.setParent(parent);

        assembleChildrenNodeWithDomain(parent, domainMetadata.getReference().getBelong(), domainMap, children);
    }
}
