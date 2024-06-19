package com.sunsheen.mom.generate.strategy.impl.project.list;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.dto.view.TreeViewDto;
import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import com.sunsheen.mom.generate.strategy.ProjectListStrategy;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service("structure")
public class StructureProjectListStrategy implements ProjectListStrategy<TreeViewDto> {

    private final ProjectListStrategy<ProjectListVo> projectListStrategy;

    private final String rootPath;

    private final ViewStrategy<TreeViewDto> viewStrategy;

    public StructureProjectListStrategy(@Qualifier("description") ProjectListStrategy<ProjectListVo> projectListStrategy,
                                        @Qualifier(ProjectConstants.TREE_VIEW) ViewStrategy<TreeViewDto> viewStrategy,
                                        @Qualifier("root-path") String rootPath) {
        this.projectListStrategy = projectListStrategy;
        this.viewStrategy = viewStrategy;
        this.rootPath = rootPath;
    }

    @Override
    public Restful<List<TreeViewDto>> list(PageProjectDto pageProjectDto) {
        Restful<List<ProjectListVo>> restful = projectListStrategy.list(pageProjectDto);
        List<ProjectListVo> projectListVos = restful.getData();
        List<TreeViewDto> treeViews = new ArrayList<>();
        for (ProjectListVo projectListVo : projectListVos) {
            TreeViewDto treeViewDto = viewStrategy.view(rootPath, projectListVo.getProjectName(), null);
            treeViewDto.setName(projectListVo.getProjectAsName());
            treeViews.add(treeViewDto);
        }
        return Restful.<List<TreeViewDto>>builder().count(restful.getCount()).data(treeViews).msg("查询工程").build();
    }
}
