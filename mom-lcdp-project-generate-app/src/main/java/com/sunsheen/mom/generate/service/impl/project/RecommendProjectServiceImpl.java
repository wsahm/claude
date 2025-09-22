package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.util.ZipUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.recommend.ProjectSimilarityDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.pojo.vo.ReqHierachyVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ProjectService;
import com.sunsheen.mom.generate.service.RecommendProjectService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class RecommendProjectServiceImpl implements RecommendProjectService {
    @Resource
    private GlobalProperties globalProperties;
    @Resource
    private ProjectService projectService;

    @Override
    public File recommend(MultipartFile file) {
        String rootPath = globalProperties.getProject().getRootPath();
        List<BaseProjectMetadata> projects = ProjectUtil.getWorkspaceProject(rootPath);
        if (projects.isEmpty()) {
            throw new DasException("没有工程");
        }
        // 把上传的文件写到临时目录去
        File tmpFile = Paths.get(rootPath, "tmp", StrUtil.getPrimaryKey(), file.getOriginalFilename()).toFile();
        try {
            FileUtil.writeFromStream(file.getInputStream(), tmpFile);
        }catch (Exception e) {
            log.error("上传文件失败", e);
            throw new DasException(e.getMessage());
        }
        // 匹配出相似度高的前5个项目
//        List<ProjectSimilarityDto> recommendProjects = recommendProject(projects, tmpFile);
        // 打包推荐出的项目的页面和页面逻辑流
        return zipProjectResource(new ArrayList<>());
    }

    /**
     * 压缩传入的工程中的页面和页面逻辑流
     * @param recommendProjects
     * @return
     */
    @Override
    public File zipProjectResource(List<ProjectSimilarityDto> recommendProjects) {
        String rootPath = globalProperties.getProject().getRootPath();
        File tmp = Paths.get(rootPath, "tmp", StrUtil.getPrimaryKey()).toFile();
        try {
            for (ProjectSimilarityDto recommendProject : recommendProjects) {
                String workPath = PathFactory.getProjectWorkPath(rootPath, recommendProject.getName());
                String frontName = StringFactory.getProjectFrontName(recommendProject.getName());
                OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
                // 找全部的页面
                List<OmlMetadata.Reference> references = OmlUtil.findReferencesStartsWith(omlMetadata.getReference(), Constants.PAGE_CODE_PREFIX_PG);
                // 把页面的目录copy到临时目录
                File projectTmpPath = Paths.get(tmp.getAbsolutePath(), recommendProject.getName()).toFile();
                for (OmlMetadata.Reference reference : references) {
                    String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, recommendProject.getName(), reference.getBelong(), reference.getCode());
                    FileUtil.copy(projectTmpPath, new File(pageInfoPath).getParentFile(), true);
                }

            }
            return ZipUtil.zip(tmp);
        }finally {
            FileUtil.del(tmp);
        }
    }
    /**
     * 匹配出相似度最高的5个工程
     * @param projects
     * @param tmpFile
     * @return
     */
    private List<ProjectSimilarityDto> recommendProject(List<BaseProjectMetadata> projects, File tmpFile) {
        List<ProjectSimilarityDto> similarityDtos = new ArrayList<>();
        for (BaseProjectMetadata project : projects) {
            File projectFile = Paths.get(tmpFile.getParent(), project.getProjectName() + ".json").toFile();
            ReqHierachyVo data = projectService.findReqHierarchy(project.getProjectName()).getData();
            FileUtil.writeString(data, projectFile);
            // 调用匹配算法
            JsonGraphParser parser = new JsonGraphParser();
            Graph graph1 = parser.parseJsonToGraph(projectFile.getAbsolutePath(), "开发工程图谱");
            Graph graph2 = parser.parseJsonToGraph(tmpFile.getAbsolutePath(), "需求图谱");
            double similarity = MBGSCSimilarity.calculateGraphSimilarity(graph1, graph2);
            ProjectSimilarityDto dto = new ProjectSimilarityDto(project.getProjectName(), similarity);
            similarityDtos.add(dto);
        }
        // 拿到分数最高的5个工程
        return similarityDtos.stream().sorted((a,b) -> {
            if (a.getScore().equals(b.getScore())) {
                return 0;
            }
            return  a.getScore() - b.getScore()> 0?1:-1;
        }).limit(5).toList();
    }
}
