package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import com.sun.javafx.PlatformUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.utils.CmdUtil;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.dto.project.BaseProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.BaseSourceDownload;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectCreateBaseSourceDto;
import com.sunsheen.mom.generate.pojo.dto.project.TreeNodeDto;
import com.sunsheen.mom.generate.pojo.dto.project.web.MenuConfigDto;
import com.sunsheen.mom.generate.pojo.dto.view.ViewBaseDto;
import com.sunsheen.mom.generate.pojo.metadata.DomainMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageMetadata.Source;
import com.sunsheen.mom.generate.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.FlowDataMetadata;
import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ProjectService;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.version.common.pojo.GogsCreateReposPo;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.common.service.RepositoryService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectServiceImpl
 */
@Service
public class ProjectServiceImpl implements ProjectService {

    private static final Logger logger = LoggerFactory.getLogger(ProjectServiceImpl.class);

    private final GlobalProperties globalProperties;

    private final BaseSourceApi baseSourceApi;

    private final GogsProperties gogsProperties;

    private final RepositoryService repositoryService;

    private final JenkinsService jenkinsService;

    private final RepositoryCodeService repositoryCodeService;

    private final ApplicationContext applicationContext;

    private final String rootPath;

    public ProjectServiceImpl(GlobalProperties globalProperties, BaseSourceApi baseSourceApi,
                              RepositoryService repositoryService, JenkinsService jenkinsService,
                              RepositoryCodeService repositoryCodeService, ApplicationContext applicationContext,
                              GogsProperties gogsProperties) {
        this.globalProperties = globalProperties;
        this.baseSourceApi = baseSourceApi;
        this.repositoryService = repositoryService;
        this.jenkinsService = jenkinsService;
        this.repositoryCodeService = repositoryCodeService;
        this.rootPath = globalProperties.getProject().getRootPath();
        this.applicationContext = applicationContext;
        this.gogsProperties = gogsProperties;
    }

    @Override
    public Restful list(PageProjectDto pageProjectDto) {
        List<ProjectCreateBaseSourceDto> projectOperateDtos = ProjectUtil.getWorkspaceProject(rootPath);
        // 筛选
        List<ProjectListVo> result = new ArrayList<>();
        for (ProjectCreateBaseSourceDto projectCreateBaseSourceDto : projectOperateDtos) {
            String projectAsName = projectCreateBaseSourceDto.getProjectAsName();
            String paramName = pageProjectDto.getProjectName();
            if (StrUtil.isEmpty(paramName) || projectAsName.contains(paramName)) {
                ProjectListVo projectListVo = BeanUtil.copyProperties(projectCreateBaseSourceDto, ProjectListVo.class);
                result.add(projectListVo);
            }
        }
        ProjectUtil.sort(result, pageProjectDto.getOrder(), pageProjectDto.getSort());
        // 分页
        int page = Math.max((pageProjectDto.getPage() - 1), 0);
        List<ProjectListVo> pageItems = CollUtil.page(page, pageProjectDto.getLimit(), result);
        return Restful.builder().count(result.size()).data(pageItems).msg("查询工程").build();
    }

    @Override
    public Restful create(ProjectCreateBaseSourceDto projectCreateBaseSourceDto) {
        File projectFile = Paths.get(rootPath, projectCreateBaseSourceDto.getProjectName()).toFile();
        if (projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectCreateBaseSourceDto.getProjectName() + "]工程已存在").build();
        }

        CreateProjectStrategy createProjectStrategy = applicationContext.getBean(projectCreateBaseSourceDto.getProjectMode(), CreateProjectStrategy.class);
        createProjectStrategy.createProject(projectCreateBaseSourceDto);


//        String projectName = projectCreateDto.getProjectName();
//        File projectFile = Paths.get(rootPath, projectCreateDto.getProjectName()).toFile();
//        if (projectFile.exists()) {
//            return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程已存在").build();
//        }
//        // 下载所选择的基础资源
//        List<BaseSourceDownload> baseSourceDownloads = downBaseSource(projectCreateDto.getBaseSourceDtos());
//        // 创建工程结构
//        createDirectoriesAndFiles(projectCreateDto);
//        // 加载导入的场景
//        loadScene(baseSourceDownloads, projectName);
//        // 将创建工程信息写入 ~/.business/.project文件下
//        writeDotProject(projectCreateDto);
//        // 编译工程各文件的引用关系,写入 ~/.business/.oml文件下
//        OmlUtil.buildOml(applicationContext, rootPath, projectName);
//        //初始化版本管理
//        ReposDto reposDto = createRepos(projectName, projectCreateDto.getDescription());
//        //初始化本地仓库,初始化提交
//        initRepository(projectName, reposDto.getCloneUrl());
//        //初始化jenkins作业
//        initJenkinsJob(projectCreateDto, reposDto.getCloneUrl());
//        logger.info("工程创建成功[" + projectName + "]");


        return Restful.builder().msg("工程目录创建成功").build();
    }

    @Override
    public Restful update(BaseProjectCreateDto baseProjectCreateDto) {
        String projectName = baseProjectCreateDto.getProjectName();
        File projectFile = Paths.get(rootPath, baseProjectCreateDto.getProjectName()).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程不存在").build();
        }
        File dotProjectFile = Paths
                .get(projectFile.getAbsolutePath(), ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_PROJECT)
                .toFile();
        if (dotProjectFile.exists()) {
            String contents = FileUtil.readString(dotProjectFile, CharsetUtil.CHARSET_UTF_8);
            ProjectCreateBaseSourceDto originProjectCreateBaseSourceDto = JSONUtil.toBean(contents, ProjectCreateBaseSourceDto.class);
            originProjectCreateBaseSourceDto.setUpdateTime(baseProjectCreateDto.getUpdateTime());
            originProjectCreateBaseSourceDto.setDescription(baseProjectCreateDto.getDescription());
            originProjectCreateBaseSourceDto.setProjectAsName(baseProjectCreateDto.getProjectAsName());
            originProjectCreateBaseSourceDto.setIcon(baseProjectCreateDto.getIcon());
            writeDotProject(originProjectCreateBaseSourceDto);
        }

        return Restful.builder().msg("工程目录修改成功").build();
    }

    @Override
    public Restful build(String projectName) {
        OmlUtil.buildOml(applicationContext, rootPath, projectName);
        return Restful.builder().msg("工程编译成功").build();
    }

    @Override
    public Restful history() {
        String userName = gogsProperties.getUsername();
        List<ProjectCreateBaseSourceDto> workspaces = ProjectUtil.getWorkspaceProject(rootPath);
        List<ProjectListVo> projectListVos = BeanUtil.copyToList(workspaces, ProjectListVo.class);
        Restful<List<ReposDto>> restful = repositoryService.getAllRepos();
        List<ReposDto> repos = restful.getData();
        for (ReposDto repo : repos) {
            ReposDto.Owner owner = repo.getOwner();
            if (!userName.equals(owner.getUsername())) {
                continue;
            }
            ProjectListVo plv = new ProjectListVo();
            plv.setProjectName(repo.getName());
            plv.setProjectAsName(repo.getDescription());
            plv.setCreateTime(DateUtil.parse(repo.getCreatedAt().toString()).getTime());
            plv.setUpdateTime(DateUtil.parse(repo.getUpdatedAt().toString()).getTime());
            plv.setIcon("");
            plv.setSourceType(ProjectListVo.SOURCE_TYPE_GOGS);
            if (!projectListVos.contains(plv)) {
                projectListVos.add(plv);
            }
        }
        return Restful.builder().msg("获取历史工程成功").data(projectListVos).count(projectListVos.size()).build();
    }

    @Override
    public Restful compile(String projectName) {
        deleteOldResource(projectName);
        Map<String, Object> result = assembleCompileJson(projectName);
        String dstPath = executeComplie(projectName, result.get("data").toString());
        compileAfter(projectName, dstPath, (MultiValueMap<String, String>) result.get("pagePath"));
        addPublic(projectName);

        return Restful.builder().msg("工程出码成功").build();
    }

    /**
     * @param projectName
     */
    private void deleteOldResource(String projectName) {
        String webPath = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.WEB)
                .toString();
        File[] files = FileUtil.ls(webPath);
        for (File file : files) {
            FileUtil.del(file);
        }

    }

    /**
     * 组装出码json
     *
     * @param projectName
     * @return
     */
    private Map<String, Object> assembleCompileJson(String projectName) {
        Map<String, Object> resultMap = new HashMap<>();
        MultiValueMap<String, String> pagePathMap = new LinkedMultiValueMap<>();
        PageMetadata.Source result = new PageMetadata.Source();
        List<Map<String, Object>> componentsMap = new ArrayList<>();
        List<Map<String, Object>> componentsTree = new ArrayList<>();

        result.setComponentsMap(componentsMap);
        result.setComponentsTree(componentsTree);
        boolean isFirst = true;
        OmlMetadata omlMeta = OmlUtil.readOml(rootPath, projectName);
        Map<String, OmlMetadata.Reference> omlMetadata = omlMeta.getReference();

        for (Map.Entry<String, OmlMetadata.Reference> entry : omlMetadata.entrySet()) {
            String code = entry.getKey();
            if (!code.startsWith(ProjectConstants.PAGE_CODE_PREFIX_PG)) {
                continue;
            }
            // 页面肯定在场景单元下，不管他了
            OmlMetadata.Reference pageReference = entry.getValue();
            String pageBelong = pageReference.getBelong();
            // 场景单元肯定在场景下，不用校验
            OmlMetadata.Reference sceneUnitReference = OmlUtil.get(rootPath, projectName, pageBelong);
            String sceneUnitCode = sceneUnitReference.getCode();
            // 子场景也无所谓
            OmlMetadata.Reference sceneReference = OmlUtil.get(rootPath, projectName, sceneUnitReference.getBelong());
            String sceneCode = sceneReference.getCode();
            PageMetadata pageMetadata = getPageMetadata(projectName, sceneCode, sceneUnitCode, code);
            // 页面本身数据
            Source pageSource = pageMetadata.getSource();
            if (pageSource == null) {
                continue;
            }
            String pageName = pageMetadata.getMeta().getName();
            pagePathMap.add(code, sceneCode + "-" + sceneUnitCode + "-" + code);
            pagePathMap.add(code, pageName);

            List<Map<String, Object>> pageComponetsMap = pageSource.getComponentsMap();
            if (CollUtil.isNotEmpty(pageComponetsMap)) {
                componentsMap.addAll(pageComponetsMap);
            }
            List<Map<String, Object>> pageComponetsTree = pageSource.getComponentsTree();
            if (CollUtil.isNotEmpty(pageComponetsTree)) {
                Map<String, Object> validPageComponetsTree = pageComponetsTree.get(0);
                Map<String, String> router = new HashMap<>();
                router.put("router", sceneCode + "-" + sceneUnitCode + "-" + code);
                validPageComponetsTree.put("meta", router);
                // validPageComponetsTree.put("fileName", pageName);
                validPageComponetsTree.put("fileName", code);
                componentsTree.add(validPageComponetsTree);
            }
            // 这部分是公有数据
            if (isFirst) {
                result.setVersion(pageSource.getVersion());
                result.setI18n(pageSource.getI18n());
                isFirst = false;
            }
        }
        resultMap.put("data", JSONUtil.toJsonStr(result));
        resultMap.put("pagePath", pagePathMap);
        return resultMap;
    }

    /**
     * 出码
     *
     * @param projectName
     * @param json
     */
    private String executeComplie(String projectName, String json) {
        // tmp文件路径
        String tmpFilePath = Paths
                .get(rootPath, projectName, ProjectConstants.TMP_DIR, projectName + ProjectConstants.SUFFIX_JSON)
                .toString();
        File file = FileUtil.writeUtf8String(json, FileUtil.touch(tmpFilePath));
        // 生成目标地址
        String dstPath = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.WEB)
                .toString();
        // 采用icejs3时不需要进行后置处理，但无法指定编译目录等
        String[] commands = {PlatformUtil.isWindows() ? "npx.cmd" : "npx", "@alilc/lowcode-code-generator", "-i",
                file.getName(), "-o", dstPath, "-s", "icejs"};
        // 执行命令
        CmdUtil.cmdByFolder(commands, file.getParent());
        // 删除临时文件
        FileUtil.del(file);

        return dstPath;
    }

    /**
     * 出码后对文件进行处理
     *
     * @param dstPath
     */
    private void compileAfter(String projectName, String dstPath, MultiValueMap<String, String> pagePathMap) {
        List<File> files = getFiles(dstPath);
        // 对每一个file进行操作
        for (File file : files) {
            rebuildFile(projectName, file, pagePathMap);
        }
    }

    /**
     * public目录增加模板
     *
     * @param projectName
     */
    private void addPublic(String projectName) {
        InputStream in = ResourceUtil.getStream(ProjectConstants.WEB_PUBLIC_DESCRIPTION__CLASSPATH);
        String[] values = IoUtil.readUtf8(in).split(",");

        String webPath = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.WEB)
                .toString();
        for (String value : values) {
            value = value.trim();
            InputStream item = ResourceUtil.getStream(ProjectConstants.WEB_PUBLIC_CLASSPATH + value);
            FileUtil.writeFromStream(item, Paths.get(webPath, "public", value).toString());
        }
    }

    /**
     * 对出码后的文件进行处理
     *
     * @param file
     */
    private void rebuildFile(String projectName, File file, MultiValueMap<String, String> pagePathMap) {
        String fileName = file.getName();
        String path = file.getAbsolutePath().replace(File.separator, "/");

        if (fileName.endsWith("index.html") || fileName.endsWith(".eslintrc.js") || fileName.endsWith(".eslintignore")
                || fileName.endsWith(".stylelintignore") || fileName.endsWith(".stylelintrc.js")) {
            FileUtil.del(file);
        } else if (fileName.endsWith("global.scss")) {
            InputStream in = ResourceUtil.getStream(ProjectConstants.WEB_CLASSPATH + ProjectConstants.GLOBAL_SCSS);
            FileUtil.writeFromStream(in, file);
        } else if (fileName.endsWith("build.json")) {
            String content = FileUtil.readUtf8String(file);
            Map<String, Object> contentMap = JSONUtil.toBean(content, Map.class);
            contentMap.put("outputDir", "../../../target/classes/static");
            contentMap.put("publicPath", "./");
            FileUtil.writeUtf8String(JSONUtil.toJsonStr(contentMap), file);
        } else if (fileName.endsWith("package.json")) {
            String content = FileUtil.readUtf8String(file);
            Map<String, Object> contentMap = JSONUtil.toBean(content, Map.class);
            Map<String, Object> devDendencies = (Map<String, Object>) contentMap.getOrDefault("devDependencies",
                    new HashMap<>());
            Map<String, Object> dependencies = (Map<String, Object>) contentMap.getOrDefault("dependencies",
                    new HashMap<>());
            devDendencies.remove("stylelint");
            devDendencies.remove("eslint");
            dependencies.remove("undefined");
            FileUtil.writeUtf8String(JSONUtil.toJsonStr(contentMap), file);
        } else if (fileName.endsWith("tsconfig.json")) {
            InputStream in = ResourceUtil.getStream(ProjectConstants.WEB_CLASSPATH + ProjectConstants.TS_CONFIG_JSON);
            FileUtil.writeFromStream(in, file);
        } else if (fileName.endsWith("menuConfig.js")) {
            FileUtil.writeUtf8String(assembleMenuConfigJson(projectName, pagePathMap), file);
        } else if (path.endsWith("src/layouts/BasicLayout/index.jsx")) {
            InputStream in = ResourceUtil.getStream(ProjectConstants.WEB_CLASSPATH + ProjectConstants.LAYOUT_JS);
            FileUtil.writeFromStream(in, file);
        } else if (path.endsWith("src/layouts/BasicLayout/components/PageNav/index.jsx")) {
            InputStream in = ResourceUtil.getStream(ProjectConstants.WEB_CLASSPATH + ProjectConstants.PAGE_NAV_JS);
            FileUtil.writeFromStream(in, file);
        }
    }

    /**
     * 组装menuConfig.js所需数据
     *
     * @param projectName
     * @param pagePathMap
     * @return
     */
    private String assembleMenuConfigJson(String projectName, MultiValueMap<String, String> pagePathMap) {
        if (pagePathMap == null) {
            String content = ResourceUtil.readUtf8Str(ProjectConstants.WEB_CLASSPATH + ProjectConstants.MENU_CONFIG_JS);
            content = content.replace("${asideMenuConfig}", "[]").replace("${name}", projectName);
            return content;
        }
        List<MenuConfigDto> menuConfigDtoList = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : pagePathMap.entrySet()) {
            String pageCode = entry.getKey();
            List<String> values = entry.getValue();
            String pagePath = values.get(0);
            String pageName = values.get(1);

            MenuConfigDto menuConfigDto = new MenuConfigDto();
            menuConfigDto.setKey(pageCode);
            menuConfigDto.setLink(pagePath);
            menuConfigDto.setName(pageName);

            menuConfigDtoList.add(menuConfigDto);
        }
        String content = ResourceUtil.readUtf8Str(ProjectConstants.WEB_CLASSPATH + ProjectConstants.MENU_CONFIG_JS);
        content = content.replace("${asideMenuConfig}", JSONUtil.toJsonStr(menuConfigDtoList)).replace("${name}",
                projectName);
        return content;
    }

    /**
     * 获取全部文件
     *
     * @param dstPath
     * @return
     */
    private List<File> getFiles(String dstPath) {
        File[] list = FileUtil.ls(dstPath);
        List<File> result = new ArrayList<>();
        for (File file : list) {
            if (file.isDirectory()) {
                result.addAll(getFiles(file.getAbsolutePath()));
            }
            result.add(file);
        }

        return result;
    }

    /**
     * 获取页面数据
     *
     * @param projectName
     * @param sceneCode
     * @param sceneUnitCode
     * @param pageCode
     * @return
     */
    private PageMetadata getPageMetadata(String projectName, String sceneCode, String sceneUnitCode, String pageCode) {
        File pageInfoFile = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode,
                sceneUnitCode, pageCode + ProjectConstants.SUFFIX_PAGE_INFO).toFile();
        if (!pageInfoFile.exists()) {
            return new PageMetadata();
        }
        String content = FileUtil.readString(pageInfoFile, StandardCharsets.UTF_8);
        return JSONUtil.toBean(content, PageMetadata.class);
    }

    @Override
    public Restful delete(String projectName) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (project.exists()) {
            if (FileUtil.del(project)) {
                // 删除jenkins的作业
                jenkinsService.delJob(projectName);
                // 删除版本管理系统上的代码仓库
                repositoryService.delRepos(projectName);
                logger.info("工程[" + projectName + "]删除成功!");
                return Restful.builder().msg("工程[" + projectName + "]删除成功!").build();
            } else {
                return Restful.builder().msg("工程[" + projectName + "]删除失败!").build();
            }
        }
        return Restful.builder().msg("工程[" + projectName + "]不存在!").build();
    }

    @Override
    public Restful<File> zipHpk(String filename, List<String> codes) {
        String projectName = filename.substring(0, filename.indexOf("."));
        String path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER).toString();
        Path tmpObjectDir = Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR, projectName);
        File domain = Paths.get(rootPath, projectName, ProjectConstants.DOMAIN_BIZ_PARENT_FOLDER_PATH).toFile();
        String domainText = FileUtil.readString(domain, CharsetUtil.CHARSET_UTF_8);
        Map<String, Object> domainMap = JSON.parseObject(domainText, Map.class);
        Map<String, DomainMetadata> domainResult = new HashMap<>();
        for (String code : codes) {
            File scene = Paths.get(path, code, code + ProjectConstants.SUFFIX_SCEN_INFO).toFile();
            String text = FileUtil.readString(scene, CharsetUtil.CHARSET_UTF_8);
            SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
            //处理域信息
            SceneMetadata.Reference reference = sceneMetadata.getReference();
            domainResult.putAll(findDomain(domainMap, reference));
            //处理对象信息
            SceneMetadata.Source source = sceneMetadata.getSource();
            copyObjectToTmp(projectName, source.getObjectData());
            Path path1 = Paths.get(path, code);
            FileUtil.copy(path1, tmpObjectDir);
        }
        File f1 = Paths.get(tmpObjectDir.toString(), ProjectConstants.DOMAIN_FILENAME).toFile();
        FileUtil.writeString(JSON.toJSONString(domainResult), f1, CharsetUtil.CHARSET_UTF_8);
        File zipFile = ZipUtil.zip(tmpObjectDir.toFile());
        //清空tmp目录
        deleteTmpFile(projectName);
        return Restful.<File>builder().msg("打包成功").data(zipFile).build();
    }

    private Map<String, DomainMetadata> findDomain(Map<String, Object> domainMap, SceneMetadata.Reference reference) {
        String belong = reference.getBelong();
        Map<String, DomainMetadata> domainResult = new HashMap<>();
        if (StrUtil.isNotEmpty(belong) && (belong.startsWith(ProjectConstants.DOMAIN_CODE_PREFIX_YW)
                || belong.startsWith(ProjectConstants.SUB_DOMAIN_CODE_PREFIX_ZY))) {
            DomainMetadata domainMetadata = JSON.parseObject(domainMap.get(belong).toString(), DomainMetadata.class);
            domainResult.putIfAbsent(belong, domainMetadata);
        }
        String mainBizDomain = reference.getMainBizDomain();
        if (StrUtil.isNotEmpty(mainBizDomain)) {
            DomainMetadata domainMetadata = JSON.parseObject(domainMap.get(mainBizDomain).toString(), DomainMetadata.class);
            domainResult.putIfAbsent(mainBizDomain, domainMetadata);
        }
        List<String> associateDomain = reference.getAssociateDomain();
        if (CollUtil.isNotEmpty(associateDomain)) {
            for (String ad : associateDomain) {
                DomainMetadata domainMetadata = JSON.parseObject(domainMap.get(ad).toString(), DomainMetadata.class);
                domainResult.putIfAbsent(ad, domainMetadata);
            }
        }
        return domainResult;
    }

    private void copyObjectToTmp(String projectName, FlowDataMetadata flowDataMetadata) {
        String objectDir = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER,
                ProjectConstants.OBJECT_DIR).toString();
        Path tmpObjectDir = Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR,
                projectName, ProjectConstants.OBJECT_DIR);
        FileUtil.mkdir(tmpObjectDir);
        flowDataMetadata.getData().forEach(s -> {
            String fileName = s + ProjectConstants.SUFFIX_DATA_INFO;
            Path src = Paths.get(objectDir, fileName);
            if (!Paths.get(tmpObjectDir.toString(), fileName).toFile().exists()) {
                FileUtil.copy(src, tmpObjectDir);
            }
        });
        flowDataMetadata.getRole().forEach(s -> {
            String fileName = s + ProjectConstants.SUFFIX_ROLE_INFO;
            Path src = Paths.get(objectDir, fileName);
            if (!Paths.get(tmpObjectDir.toString(), fileName).toFile().exists()) {
                FileUtil.copy(src, tmpObjectDir);
            }
        });
        flowDataMetadata.getService().forEach(s -> {
            String fileName = s.getCode() + ProjectConstants.SUFFIX_SERVICE_INFO;
            Path src = Paths.get(objectDir, fileName);
            if (!Paths.get(tmpObjectDir.toString(), fileName).toFile().exists()) {
                FileUtil.copy(src, tmpObjectDir);
            }
        });
    }

    @Override
    public Restful view(String projectName, String type, String nodeCode) {
        ViewStrategy viewStrategy = applicationContext.getBean(type, ViewStrategy.class);
        ViewBaseDto viewBaseDto = viewStrategy.view(projectName, nodeCode);
        return Restful.<ViewBaseDto>builder().msg("工程视图读取成功").data(viewBaseDto).build();
    }

    private void deleteTmpFile(String projectName) {
        File tmp = Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR).toFile();
        ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();
        scheduledExecutorService.schedule((new Runnable() {
            @Override
            public void run() {
                FileUtil.clean(tmp);
            }
        }), 60, TimeUnit.SECONDS);
    }

    /**
     * 创建工程结构
     */
    private void createDirectoriesAndFiles(ProjectCreateBaseSourceDto projectCreateBaseSourceDto) {
        String template = ResourceUtil.readUtf8Str(ProjectConstants.TEMPLATE_CLASSPATH + ProjectConstants.PROJECT_JSON);
        TemplateStrategy templateStrategy = applicationContext.getBean(ProjectConstants.PROJECT_JSON,
                TemplateStrategy.class);
        template = templateStrategy.replace(template, projectCreateBaseSourceDto);
        TreeNodeDto projectNodeDto = JSON.parseObject(template, TreeNodeDto.class);
        createDirectoriesAndFiles(rootPath, projectNodeDto, projectCreateBaseSourceDto);
    }

    private void createDirectoriesAndFiles(String absolutePath, TreeNodeDto projectNodeDto,
                                           ProjectCreateBaseSourceDto projectCreateBaseSourceDto) {
        // 创建文件夹
        absolutePath = Paths.get(absolutePath, projectNodeDto.getCode()).toString();
        File directory = new File(absolutePath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        // 创建文件
        for (TreeNodeDto.FileNode fileNode : projectNodeDto.getFiles()) {
            File file = Paths.get(absolutePath, fileNode.getCode()).toFile();
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
            InputStream inputStream = ResourceUtil
                    .getStreamSafe(ProjectConstants.TEMPLATE_CLASSPATH + fileNode.getCode());
            if (inputStream != null) {
                String template = IoUtil.read(inputStream, CharsetUtil.CHARSET_UTF_8);
                TemplateStrategy templateStrategy = applicationContext.getBean(fileNode.getCode(),
                        TemplateStrategy.class);
                template = templateStrategy.replace(template, projectCreateBaseSourceDto);
                FileUtil.writeString(template, file, CharsetUtil.CHARSET_UTF_8);
            }
        }
        // 递归创建子文件夹和文件
        for (TreeNodeDto childNode : projectNodeDto.getDirectories()) {
            createDirectoriesAndFiles(absolutePath, childNode, projectCreateBaseSourceDto);
        }
    }

    private void initJenkinsJob(ProjectCreateBaseSourceDto projectCreateBaseSourceDto, String cloneUrl) {
        String template = ResourceUtil.readUtf8Str(ProjectConstants.TEMPLATE_CLASSPATH + ProjectConstants.JENKINS_JSON);
        TemplateStrategy templateStrategy = applicationContext.getBean(ProjectConstants.JENKINS_JSON,
                TemplateStrategy.class);
        template = templateStrategy.replace(template, projectCreateBaseSourceDto, cloneUrl);
        jenkinsService.createJob(projectCreateBaseSourceDto.getProjectName(), template);
    }

    /**
     * 初始化仓库
     */
    private void initRepository(String projectName, String cloneUrl) {
        Path path = Paths.get(globalProperties.getProject().getRootPath(), projectName);
        // 初始化.git文件
        repositoryService.initGitDir(path);
        // 关联远程仓库
        repositoryService.relRemoteRepo(path, cloneUrl);
        // 提交代码
        repositoryCodeService.push(path.toString(), cloneUrl, ProjectConstants.FIRST_COMMIT_VALUE);
    }

    private ReposDto createRepos(String projectName, String description) {
        GogsCreateReposPo gogsCreateReposPo = new GogsCreateReposPo(projectName, description);
        gogsCreateReposPo.setPrivate(false);
        Restful<ReposDto> repos = repositoryService.createRepos(gogsCreateReposPo);
        return repos.getData();
    }

    private void loadScene(List<BaseSourceDownload> baseSourceDownloads, String projectName) {
        String outDir = Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR).toString();
        for (BaseSourceDownload baseSourceDownload : baseSourceDownloads) {
            if (ProjectConstants.SCENE.equals(baseSourceDownload.getSourceType())) {
                String code = baseSourceDownload.getSourceCode();
                // 解压场景hpk
                String hpkFilePath = Paths.get(globalProperties.getBaseSourceRepository().getLocalPath(), code,
                        baseSourceDownload.getSourceVersion(), code + ProjectConstants.SUFFIX_HPK).toString();
                ZipUtil.unzip(hpkFilePath, outDir);
                moveObjectContent(outDir, code, projectName);
                moveSceneContent(outDir, code, projectName);
                // 清空目录
                FileUtil.clean(outDir);
            }
        }
    }

    /**
     * 移动场景文件
     */
    private void moveSceneContent(String tmpPath, String sceneName, String projectName) {
        String scenePath = Paths.get(tmpPath, sceneName).toString();
        Path target = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.BIZ);
        File[] files = FileUtil.ls(scenePath);
        for (File file : files) {
            if (file.isDirectory() && file.getName().startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
                // 移动场景目录
                FileUtil.move(file.toPath(), target, false);
            }
        }
    }

    /**
     * 移动对象文件
     */
    private void moveObjectContent(String tmpPath, String sceneName, String projectName) {
        Path src = Paths.get(tmpPath, sceneName, ProjectConstants.OBJECT_DIR);
        Path target = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.BIZ,
                ProjectConstants.OBJECT_DIR);
        // 移动对象目录
        FileUtil.moveContent(src, target, false);
    }

    private List<BaseSourceDownload> downBaseSource(List<BaseSourceDownload> baseSourceDownloads) {
        for (BaseSourceDownload baseSourceDownload : baseSourceDownloads) {
            String type = baseSourceDownload.getSourceType();
            String version = baseSourceDownload.getSourceVersion();
            String code = baseSourceDownload.getSourceCode();
            File destinationFile = Paths
                    .get(globalProperties.getBaseSourceRepository().getLocalPath(), code, version, code + ".hpk")
                    .toFile();
            if (!destinationFile.exists()) {
                // 资源不存在再去下载
                String id = baseSourceDownload.getId();
                Resource resource = baseSourceApi.downloadFile(type, id);
                if (resource != null && resource.exists()) {
                    try (InputStream inputStream = resource.getInputStream()) {
                        FileUtil.writeFromStream(inputStream, destinationFile);
                        baseSourceDownload.setDownSuccess(true);
                    } catch (IOException e) {
                        baseSourceDownload.setDownSuccess(false);
                        logger.error("文件下载失败", e);
                    }
                } else {
                    baseSourceDownload.setDownSuccess(false);
                    logger.error("[" + baseSourceDownload.getAsName() + "]下载失败");
                }
            }
        }
        return baseSourceDownloads;
    }

    /**
     * 写入工程描述信息
     */
    private void writeDotProject(ProjectCreateBaseSourceDto projectCreateBaseSourceDto) {
        File file = Paths.get(rootPath, projectCreateBaseSourceDto.getProjectName(), ProjectConstants.DOT_BUSINESS,
                ProjectConstants.DOT_PROJECT).toFile();
        FileUtil.writeString(JSON.toJSONString(projectCreateBaseSourceDto), file, CharsetUtil.CHARSET_UTF_8);
    }
}
