package com.sunsheen.mom.generate.strategy.impl.project.list;

import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.dto.view.TreeViewDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import com.sunsheen.mom.generate.strategy.ProjectListStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service("structure")
public class StructureProjectListStrategy implements ProjectListStrategy<ProjectListVo> {

    private final ProjectListStrategy<ProjectListVo> projectListStrategy;

    private final String rootPath;

    public StructureProjectListStrategy(@Qualifier("description") ProjectListStrategy<ProjectListVo> projectListStrategy,
                                        @Qualifier(ProjectConstants.ROOT_PATH) String rootPath) {
        this.projectListStrategy = projectListStrategy;
        this.rootPath = rootPath;
    }

    @Override
    public Restful<List<ProjectListVo>> list(PageProjectDto pageProjectDto) {
        Restful<List<ProjectListVo>> restful = projectListStrategy.list(pageProjectDto);
        List<ProjectListVo> projectListVos = restful.getData();
        for (ProjectListVo projectListVo : projectListVos) {
            TreeViewDto treeViewDto = buildTree(projectListVo.getProjectName(), projectListVo.getProjectAsName());
            projectListVo.setStructure(treeViewDto.getChildren());
        }
        return Restful.<List<ProjectListVo>>builder().count(restful.getCount()).data(projectListVos).msg("查询工程").build();
    }

    private TreeViewDto buildTree(String projectName, String projectAsName) {
        OmlMetadata oml = OmlUtil.readOml(rootPath, projectName);
        Map<String, OmlMetadata.Reference> ref = oml.getReference();
        TreeViewDto result = new TreeViewDto();
        result.setCode(projectName);
        result.setName(projectAsName);
        Set<TreeViewDto> children = new HashSet<>();
        result.setChildren(children);
        for (String key : ref.keySet()) {
            if (key.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
                OmlMetadata.Reference value = ref.get(key);
                TreeViewDto treeViewDto = new TreeViewDto();
                treeViewDto.setCode(value.getCode());
                treeViewDto.setName(value.getName());
                treeViewDto.setChildren(buildPageAndFlow(key, ref));
                children.add(treeViewDto);
            }
        }
        result.setChildren(children);
        return result;

    }

    private Set<TreeViewDto> buildPageAndFlow(String code, Map<String, OmlMetadata.Reference> ref) {
        Set<TreeViewDto> children = new HashSet<>();

        TreeViewDto page = new TreeViewDto();
        page.setCode("Page");
        page.setName("页面");

        TreeViewDto pageFlow = new TreeViewDto();
        pageFlow.setCode("PageFlow");
        pageFlow.setName("页面逻辑流");
        Set<TreeViewDto> pageChildren = new HashSet<>();
        Set<TreeViewDto> pageFlowChildren = new HashSet<>();

        for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
            String key = entry.getKey();
            OmlMetadata.Reference value = entry.getValue();
            String belong = value.getBelong();
            if (code.equals(belong)) {
                TreeViewDto treeViewDto = new TreeViewDto();
                treeViewDto.setCode(key);
                treeViewDto.setName(value.getName());
                treeViewDto.setChildren(new HashSet<>());
                if (key.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
                    pageChildren.add(treeViewDto);
                } else if (key.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)) {
                    pageFlowChildren.add(treeViewDto);
                }

            }
        }
        page.setChildren(pageChildren);
        pageFlow.setChildren(pageFlowChildren);
        children.add(page);
        children.add(pageFlow);
        return children;
    }
}
