package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.util.ZipUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.recommend.DownloadResourceDto;
import com.sunsheen.mom.generate.pojo.dto.recommend.ProjectSimilarityDto;
import com.sunsheen.mom.generate.pojo.dto.view.TreeViewDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.pojo.vo.ReqHierachyVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ProjectService;
import com.sunsheen.mom.generate.service.RecommendProjectService;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.recommend.model.Graph;
import com.sunsheen.mom.recommend.parser.JsonGraphParser;
import com.sunsheen.mom.recommend.similarity.MBGSCSimilarity;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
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
    @Resource(name = ProjectConstants.UNIT_VIEW)
    private ViewStrategy<TreeViewDto> unitViewStrategy;

    @Override
    public List<TreeViewDto> recommend(MultipartFile file) {
        String rootPath = globalProperties.getProject().getRootPath();
        List<BaseProjectMetadata> projects = ProjectUtil.getWorkspaceProject(rootPath);
        if (projects.isEmpty()) {
            throw new DasException("没有工程");
        }
        // 把上传的文件写到临时目录去
        File tmpFile = Paths.get(rootPath, "tmp", StrUtil.getPrimaryKey(), file.getOriginalFilename()).toFile();
        try {
            FileUtil.writeFromStream(file.getInputStream(), tmpFile);
            // 匹配出相似度高的前5个项目
            List<ProjectSimilarityDto> recommendProjects = recommendProject(projects, tmpFile);
            // 给出工程的全部场景单元树
            return unitTree(recommendProjects);
        } catch (IOException e) {
            log.error("上传文件失败", e);
            throw new DasException("上传文件失败");
        } finally {
            FileUtil.del(tmpFile.getParent());
        }
    }

    @Override
    public File download(List<DownloadResourceDto> params) {
        String rootPath = globalProperties.getProject().getRootPath();
        File tmp = Paths.get(rootPath, "tmp", StrUtil.getPrimaryKey()).toFile();
        try {
            for (DownloadResourceDto dto : params) {
                String projectName = dto.getProjectName();
                String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
                String frontName = StringFactory.getProjectFrontName(projectName);
                // 读取项目的oml文件
                OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
                // 设置项目的缓存路径
                File projectTmp = Paths.get(tmp.getAbsolutePath(), projectName).toFile();
                projectTmp.mkdirs();
                // 遍历需要下载的资源
                for (String code : dto.getResourceCode()) {
                    // 包含没有的资源则报错
                    if (!OmlUtil.exist(omlMetadata, code)) {
                        throw new DasException("没有资源[" + code + "]");
                    }
                    String path = "";
                    OmlMetadata.Reference reference = omlMetadata.getReference().get(code);
                    // 将选择的资源复制到临时目录中
                    if (code.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
                        path = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, reference.getBelong(), code);
                    }
                    if (code.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)) {
                        String unitCode = omlMetadata.getReference().get(reference.getBelong()).getBelong();
                        path = PathFactory.getWebProjectPageFlowInfoPath(rootPath, projectName, reference.getBelong(), code, unitCode);
                    }
                    if (code.startsWith(Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA)) {
                        path = PathFactory.getProjectSceneUnitAssembleInfoPath(rootPath, projectName, reference.getBelong(), code);
                    }
                    if (code.startsWith(Constants.DATA_MODEL_PREFIX_DM)) {
                        path = PathFactory.getProjectDataModelInfoPath(rootPath, projectName, code);
                    }
                    if (code.startsWith(Constants.DATA_MODEL_JSON_PREFIX_DM)) {
                        path = PathFactory.getProjectDataModelJsonInfoPath(rootPath, projectName, code);
                    }
                    if (StrUtil.isNotBlank(path)) {
                        FileUtil.copy(new File(path), projectTmp, true);
                    }
                }
            }
            return ZipUtil.zip(tmp);
        }finally {
            FileUtil.del(tmp);
        }
    }

    /**
     * 获取工程的全部场景单元树
     * @param recommendProjects
     * @return
     */
    private List<TreeViewDto> unitTree(List<ProjectSimilarityDto> recommendProjects) {
        String rootPath = globalProperties.getProject().getRootPath();
        List<TreeViewDto> result = new ArrayList<>();
        for (ProjectSimilarityDto recommendProject : recommendProjects) {
            String workPath = PathFactory.getProjectWorkPath(rootPath, recommendProject.getName());
            String frontName = StringFactory.getProjectFrontName(recommendProject.getName());
            TreeViewDto dto = new TreeViewDto();
            dto.setName(recommendProject.getNameAs());
            dto.setCode(recommendProject.getName());
            dto.addAttachment("score", recommendProject.getScore());
            dto.setChildren(new ArrayList<>());
            OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
            // 找全部的场景单元
            List<OmlMetadata.Reference> references = OmlUtil.findReferencesStartsWith(omlMetadata.getReference(), Constants.SCENE_UNIT_CODE_PREFIX_DY);
            for (OmlMetadata.Reference reference : references) {
                List<TreeViewDto> list = unitViewStrategy.view(reference.getCode(), omlMetadata.getReference());
                dto.getChildren().addAll(list);
            }
            result.add(dto);
        }
        return result;
    }

    /**
     * 压缩传入的工程中的页面和页面逻辑流
     * @param recommendProjects
     * @return
     */
    private File zipProjectResource(List<ProjectSimilarityDto> recommendProjects) {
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
        try {
            for (BaseProjectMetadata project : projects) {
                File projectFile = Paths.get(tmpFile.getParent(), project.getProjectName() + ".json").toFile();
                ReqHierachyVo data = projectService.findReqHierarchy(project.getProjectName()).getData();
                FileUtil.writeString(data, projectFile);
                // 调用匹配算法
                JsonGraphParser parser = new JsonGraphParser();
                Graph graph1 = parser.parseJsonToGraph(projectFile.getAbsolutePath(), "开发工程图谱");
                Graph graph2 = parser.parseJsonToGraph(tmpFile.getAbsolutePath(), "需求图谱");
                double similarity = MBGSCSimilarity.calculateGraphSimilarity(graph1, graph2);
                ProjectSimilarityDto dto = new ProjectSimilarityDto(project.getProjectName(), project.getProjectAsName(), similarity);
                similarityDtos.add(dto);
            }
        }catch (Exception e) {
            log.error("匹配失败", e);
            throw new DasException(e.getMessage());
        }

        // 拿到分数最高的5个工程
        return similarityDtos.stream().sorted((a,b) -> {
            if (a.getScore().equals(b.getScore())) {
                return 0;
            }
            return  a.getScore() - b.getScore()> 0?-1:0;
        }).limit(5).filter(item -> item.getScore() > 0).toList();
    }
}
