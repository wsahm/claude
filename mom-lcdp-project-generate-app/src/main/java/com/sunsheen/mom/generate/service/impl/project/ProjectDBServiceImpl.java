package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.lang.Dict;
import cn.hutool.setting.yaml.YamlUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.generate.pojo.dto.ProjectDBDto;
import com.sunsheen.mom.generate.pojo.dto.project.DbConfig;
import com.sunsheen.mom.generate.pojo.enums.DBTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.ServiceVersionEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.service.ProjectDBService;
import com.sunsheen.mom.generate.utils.*;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
public class ProjectDBServiceImpl implements ProjectDBService {
    @Resource
    private String rootPath;

    @Override
    public Restful<List<ProjectDBDto>> list(String projectName) {
        // 获取项目后端配置文件路径
        String backendConfigPath = PathFactory.getProjectBackendConfigPath(rootPath, projectName);
        try {
            ServiceVersionEnums serviceVersion = ProjectUtil.getProjectServiceVersion(rootPath, projectName);
            // 读取yml内容
            Dict dict = YamlUtil.loadByPath(backendConfigPath);
            Map<String, Object> database = YmlUtil.getYmlConfigByParamsPath(dict, serviceVersion.getYmlConfigPath());
            // 组装返回值
            List<ProjectDBDto> list = new ArrayList<>();
            for (String key : database.keySet()) {
                // 获取数据库名
                Map<String, Object> dbConfigMap = (Map<String, Object>)database.get(key);
                String dialect = dbConfigMap.get("dialect").toString();
                String url = dbConfigMap.get("url").toString();
                DbConfig dbConfig = DBTypeEnums.extractFromJdbcUrl(dialect, url);
                // 组装返回值
                ProjectDBDto dto = new ProjectDBDto();
                dto.setName(dbConfig.getDbName());
                dto.setCode(key);
                // 如果是默认数据源不返回
                if (!"default".equals(dto.getCode())) {
                    list.add(dto);
                }
            }
            return Restful.okWithData(list);
        }catch (Exception e) {
            log.error("获取项目数据库列表失败", e);
            return Restful.error("获取项目数据库列表失败");
        }
    }

    @Override
    public Restful<ProjectDBDto> getProjectDB(String projectName) {
        BaseProjectMetadata project = ProjectUtil.readDotProject(rootPath, projectName);
        // 获取项目后端配置文件路径
        String backendConfigPath = PathFactory.getProjectBackendConfigPath(rootPath, projectName);
        ServiceVersionEnums serviceVersion = ProjectUtil.getProjectServiceVersion(rootPath, projectName);
        // 读取yml内容
        Dict dict = YamlUtil.loadByPath(backendConfigPath);
        Map<String, Object> database = YmlUtil.getYmlConfigByParamsPath(dict, serviceVersion.getYmlConfigPath());
        // 如果不是空则返回
        if (StrUtil.isNotBlank(project.getDbName())) {
            // 获取数据库名
            Map<String, Object> dbConfigMap = (Map<String, Object>)database.get(project.getDbName());
            if (Objects.isNull(dbConfigMap)) {
                throw new DasException("工程选择的数据源不存在，请重新选择！！！");
            }
            String dialect = dbConfigMap.get("dialect").toString();
            String url = dbConfigMap.get("url").toString();
            DbConfig dbConfig = DBTypeEnums.extractFromJdbcUrl(dialect, url);
            // 组装返回值
            ProjectDBDto dto = new ProjectDBDto();
            dto.setCode(project.getDbName());
            dto.setName(dbConfig.getDbName());
            return Restful.okWithData(dto);
        }
        // 获取数据库名
        Map<String, Object> dbConfigMap = (Map<String, Object>)database.get(serviceVersion.getDefaultConfigName());
        if (Objects.isNull(dbConfigMap)) {
            throw new DasException("工程没有默认数据源！！！");
        }
        String dialect = dbConfigMap.get("dialect").toString();
        String url = dbConfigMap.get("url").toString();
        DbConfig dbConfig = DBTypeEnums.extractFromJdbcUrl(dialect, url);
        ProjectDBDto dto = new ProjectDBDto();
        dto.setCode(serviceVersion.getDefaultConfigName());
        dto.setName(dbConfig.getDbName());
        // 将其写到项目中
        project.setDbName(serviceVersion.getDefaultConfigName());
        ProjectUtil.writeDotProject(rootPath, project, projectName);
        return Restful.okWithData(dto);
    }

    @Override
    public Restful<?> chooseProjectDB(ProjectDBDto dto, String projectName) {
        BaseProjectMetadata project = ProjectUtil.readDotProject(rootPath, projectName);
        project.setDbName(dto.getCode());
        ProjectUtil.writeDotProject(rootPath, project, projectName);
        return Restful.ok("选择数据库成功");
    }

    @Override
    public Restful<List<PageMetadata.TableConfig>> getAllTables(String projectName) {
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        // 获取所有页面
        List<OmlMetadata.Reference> references = OmlUtil.findReferencesStartsWith(workPath, frontName, Constants.PAGE_CODE_PREFIX_PG);
        List<PageMetadata.TableConfig> list = new ArrayList<>();
        for (OmlMetadata.Reference reference : references) {
            // 读页面的info
            String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, reference.getBelong(), reference.getCode());
            PageMetadata pageMetadata = FileUtil.readJsonToBean(new File(pageInfoPath), PageMetadata.class);
            // 获取其中的表信息
            if (Objects.nonNull(pageMetadata.getSource().getTableConfigs())) {
                list.addAll(pageMetadata.getSource().getTableConfigs());
            }
        }
        return Restful.okWithData(list);
    }
}
