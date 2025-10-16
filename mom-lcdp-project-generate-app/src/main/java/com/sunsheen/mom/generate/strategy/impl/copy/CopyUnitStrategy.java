package com.sunsheen.mom.generate.strategy.impl.copy;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.api.PmApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.CopyResourceDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.strategy.CopyResourceStrategy;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import jakarta.annotation.Resource;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * 复制页面
 * @author ws
 */
@Component
public class CopyUnitStrategy implements CopyResourceStrategy {
    @Resource(name = ProjectConstants.ROOT_PATH)
    private String rootPath;
    @Resource
    private ApplicationContext applicationContext;
    @Resource
    private PmApi pmApi;
    @Override
    public Restful<?> copy(CopyResourceDto copyResourceDto) {
        // 校验待复制的code是否为场景单元
        if (StrUtil.isBlank(copyResourceDto.getCopyCode()) ||
                !copyResourceDto.getCopyCode().startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
            // 不是场景单元则报错
            return Restful.error("待复制的资源不是场景单元");
        }
        // 校验待复制场景单元是否存在
        String infoPath = PathFactory.getProjectSceneUnitInfoPath(rootPath, copyResourceDto.getProjectName(), copyResourceDto.getCopyCode());
        if (!FileUtil.exist(infoPath)) {
            return Restful.error("待复制场景单元不存在");
        }
        SceneUnitMetadata metadata = FileUtil.readJsonToBean(new File(infoPath), SceneUnitMetadata.class);
        // 先把源场景单元复制到临时目录下
        File temp = FileUtil.mkdir(Paths.get(rootPath, ProjectConstants.TMP_DIR, StrUtil.getPrimaryKey()).toFile());
        ProjectUtil.copyUnitToTarget(rootPath, copyResourceDto.getProjectName(), copyResourceDto.getCopyCode(), temp, pmApi, "", new HashSet<>());
        // 从这个临时目录下复制到目标项目下
        String projectName = copyResourceDto.getTargetProjectName();
        if (StrUtil.isBlank(projectName)) {
            projectName = copyResourceDto.getProjectName();
        }
        String parentCode = copyResourceDto.getParentCode();
        String code = copyResourceDto.getCode();
        // 保存到oml
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        metadata.getMeta().setCode(code);
        metadata.getMeta().setName(copyResourceDto.getName());
        metadata.getMeta().setDescribe(copyResourceDto.getDescribe());
        metadata.getMeta().setCreator(copyResourceDto.getCreator());
        OmlUtil.add(workPath, frontName, code, copyResourceDto.getName(), parentCode);
        // 保存info
        String unitInfoPath = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, code);
        FileUtil.writeString(JSON.toJSONString(metadata), unitInfoPath);
        Map<String, String> oldNewCodeMap = new HashMap<>();
        // 处理解压场景单元中的服务装配
        ProjectUtil.copyTmpToSceneUnitAssemble(projectName, code, rootPath,
                Paths.get(temp.getAbsolutePath(), "sa").toString(), oldNewCodeMap);
        // 处理解压场景单元中的数据模型
        ProjectUtil.copyTmpToSceneUnitDataModel(projectName, code, rootPath, metadata,
                Paths.get(temp.getAbsolutePath(), "model").toString(), oldNewCodeMap);
        // 处理解压场景单元中的作业流
        ProjectUtil.copyTmpToSceneUnitTask(pmApi, projectName, code, rootPath, metadata, Paths.get(temp.getAbsolutePath(), "pm").toString());

        // 处理解压场景单元中的页面
        ProjectUtil.copyTmpToSceneUnitPage(projectName, code, rootPath, metadata,
                Paths.get(temp.getAbsolutePath(), "page").toString(), oldNewCodeMap);
        // 扫描本次下载的资源替换其中旧的code
        ProjectUtil.replaceResourceCode(rootPath, projectName, oldNewCodeMap);
        // 页面中修改了场景单元的结构图需要重新读取
        metadata = FileUtil.readJsonToBean(new File(unitInfoPath), SceneUnitMetadata.class);
        // 重新写入
        FileUtil.writeString(JSON.toJSONString(metadata), unitInfoPath);
        return Restful.ok("复制成功");
    }
}
