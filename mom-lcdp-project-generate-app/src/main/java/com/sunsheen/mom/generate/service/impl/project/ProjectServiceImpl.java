package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import com.sun.javafx.PlatformUtil;
import com.sunsheen.jfids.das.common.helper.FileHelper;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.utils.CmdUtil;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.ProjectListDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectOperateDto;
import com.sunsheen.mom.generate.pojo.dto.project.BaseSourceDownload;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.web.MenuConfigDto;
import com.sunsheen.mom.generate.pojo.dto.view.ViewBaseDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageMetadata.Source;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ProjectService;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
import com.sunsheen.mom.version.common.pojo.GogsCreateHooksPo;
import com.sunsheen.mom.version.common.pojo.GogsCreateReposPo;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.common.service.RepositoryService;
import com.sunsheen.mom.version.gogs.pojo.CreateRepoDto;
import com.sunsheen.mom.version.gogs.pojo.GogsCreateHooksDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectServiceImpl
 */
@Service
public class ProjectServiceImpl implements ProjectService {

    private static final Logger logger = LoggerFactory.getLogger(ProjectServiceImpl.class);
    private final static String OPERATE_TYPE_DELETE = "delete";
    private final static String OPERATE_TYPE_ADD = "add";
    private final static String OPERATE_TYPE_UPDATE = "update";
    private final static String OPERATE_TYPE_REPLACE = "replace";

    private final GlobalProperties globalProperties;

    private final BaseSourceApi baseSourceApi;

    private final RepositoryService repositoryService;

    private final JenkinsService jenkinsService;

    private final RepositoryCodeService repositoryCodeService;

    private final ApplicationContext applicationContext;

    private final String rootPath;

    public ProjectServiceImpl(GlobalProperties globalProperties, BaseSourceApi baseSourceApi,
                              RepositoryService repositoryService, JenkinsService jenkinsService,
                              RepositoryCodeService repositoryCodeService, ApplicationContext applicationContext) {
        this.globalProperties = globalProperties;
        this.baseSourceApi = baseSourceApi;
        this.repositoryService = repositoryService;
        this.jenkinsService = jenkinsService;
        this.repositoryCodeService = repositoryCodeService;
        this.rootPath = globalProperties.getProject().getRootPath();
        this.applicationContext = applicationContext;
    }

    @Override
    public Restful list(ProjectListDto projectListDto) {
        List<ProjectCreateDto> projectOperateDtos = new ArrayList<>();
        // 获取所有数据
        String rootPath = globalProperties.getProject().getRootPath();
        File[] workSpaces = FileUtil.ls(rootPath);
        for (File project : workSpaces) {
            if (project.isFile()) {
                continue;
            }
            File dotProjectFile = Paths
                    .get(project.getAbsolutePath(), ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_PROJECT)
                    .toFile();
            if (dotProjectFile.exists()) {
                String contents = FileUtil.readString(dotProjectFile, CharsetUtil.CHARSET_UTF_8);
                projectOperateDtos.add(JSON.parseObject(contents, ProjectCreateDto.class));
            }
        }

        // 筛选
        List<ProjectCreateDto> result = new ArrayList<>();
        for (ProjectCreateDto projectCreateDto : projectOperateDtos) {
            String projectAsName = projectCreateDto.getProjectAsName();
            String paramName = projectListDto.getProjectName();
            if (StrUtil.isEmpty(paramName) || projectAsName.contains(paramName)) {
                result.add(projectCreateDto);
            }
        }

        // 排序
        boolean ascendingOrder = ProjectListDto.SORT_DESC_VALUE.equals(projectListDto.getSort()) ? false : true;
        Collections.sort(result, new Comparator<ProjectCreateDto>() {
            @Override
            public int compare(ProjectCreateDto o1, ProjectCreateDto o2) {
                if (ProjectListDto.ORDER_PROJECT_NAME_VALUE.equals(projectListDto.getOrder())) {
                    String name1 = o1.getProjectAsName();
                    String name2 = o2.getProjectAsName();
                    int comparisonResult = name1.compareTo(name2);
                    return ascendingOrder ? comparisonResult : -comparisonResult;
                } else {
                    long updateTime1 = o1.getUpdateTime();
                    long updateTime2 = o2.getUpdateTime();
                    int comparisonResult = Long.compare(updateTime1, updateTime2);
                    return ascendingOrder ? comparisonResult : -comparisonResult; // 控制升序或降序
                }
            }
        });

        // 分页
        int limit = projectListDto.getLimit();
        int page = projectListDto.getPage();
        // 计算起始索引
        int startIndex = Math.max((page - 1) * limit, 0);
        // 计算结束索引，不能超过列表的大小
        int endIndex = Math.min(startIndex + limit, result.size());
        // 获取分页数据
        List<ProjectCreateDto> pageItems = result.subList(startIndex, endIndex);
        return Restful.builder().count(result.size()).data(pageItems).msg("查询工程").build();
    }

    @Override
    public Restful create(ProjectCreateDto projectCreateDto) {
        String projectName = projectCreateDto.getProjectName();
        File projectFile = Paths.get(rootPath, projectCreateDto.getProjectName()).toFile();
        if (projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程已存在").build();
        }
        // 下载所选择的基础资源
        List<BaseSourceDownload> baseSourceDownloads = downBaseSource(projectCreateDto.getBaseSourceDtos());
        // 创建工程结构
        createDirectoriesAndFiles(projectCreateDto);
        // 加载导入的场景
        loadScene(baseSourceDownloads, projectName);
        // 将创建工程信息写入 ~/.business/.project文件下
        writeDotProject(projectCreateDto);
        // 编译工程各文件的引用关系,写入 ~/.business/.oml文件下
        buildProject(baseSourceDownloads, projectName);
//        //初始化版本管理
//        CreateRepoDto createRepoDto = createRepos(projectName, projectCreateDto.getDescription());
//        //初始化本地仓库,初始化提交
//        initRepository(projectName, createRepoDto.getCloneUrl());
//        //初始化jenkins作业
//        initJenkinsJob(projectCreateDto, createRepoDto.getCloneUrl());
//        //创建远程仓库的钩子
//        createHooks(projectName);
        logger.info("工程创建成功[" + projectName + "]");
        return Restful.builder().msg("工程目录创建成功").build();
    }

    @Override
    public Restful update(ProjectCreateDto projectCreateDto) {
        String projectName = projectCreateDto.getProjectName();
        File projectFile = Paths.get(rootPath, projectCreateDto.getProjectName()).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程不存在").build();
        }
        File dotProjectFile = Paths
                .get(projectFile.getAbsolutePath(), ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_PROJECT)
                .toFile();
        if (dotProjectFile.exists()) {
            String contents = FileUtil.readString(dotProjectFile, CharsetUtil.CHARSET_UTF_8);
            ProjectCreateDto originProjectCreateDto = JSONUtil.toBean(contents, ProjectCreateDto.class);
            originProjectCreateDto.setUpdateTime(projectCreateDto.getUpdateTime());
            originProjectCreateDto.setDescription(projectCreateDto.getDescription());
            originProjectCreateDto.setProjectAsName(projectCreateDto.getProjectAsName());
            originProjectCreateDto.setIcon(projectCreateDto.getIcon());
            writeDotProject(originProjectCreateDto);
        }

        return Restful.builder().msg("工程目录修改成功").build();
    }

    @Override
    public Restful compile(String projectName) {
        Map<String, Object> result = assembleCompileJson(projectName);
        String dstPath = executeComplie(projectName, result.get("data").toString());
        compileAfter(projectName, dstPath, (MultiValueMap<String, String>) result.get("pagePath"));

        return Restful.builder().msg("工程出码成功").build();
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
                .get(rootPath, projectName, ProjectConstants.SAVE_TMP_DIR, projectName + ProjectConstants.SUFFIX_JSON)
                .toString();
        File file = FileUtil.writeUtf8String(json, FileUtil.touch(tmpFilePath));
        // 生成目标地址
        String dstPath = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.WEB).toString();
        String[] commands = {PlatformUtil.isWindows() ? "npx.cmd" : "npx", "@alilc/lowcode-code-generator", "-i",
                file.getName(), "-o", dstPath, "-s", "icejs3"};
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
                validPageComponetsTree.put("fileName", pageName);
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

    /**
     * 编译工程文件各引用信息
     */
    private void buildProject(List<BaseSourceDownload> baseSourceDownloads, String projectName) {
        String biz = Paths
                .get(globalProperties.getProject().getRootPath(), projectName, ProjectConstants.BIZ_PARENT_FOLDER)
                .toString();
        Map<String, OmlMetadata.Reference> oml = new HashMap<>();
        for (BaseSourceDownload baseSourceDownload : baseSourceDownloads) {
            String code = baseSourceDownload.getSourceCode();
            String scenePath = Paths.get(biz, code).toString();
            oml.putAll(buildScene(scenePath));
        }
        // 将解析后数据写入.oml文件内
        OmlMetadata omlMetadata = new OmlMetadata();
        omlMetadata.setReference(oml);
        writeDotOml(omlMetadata, projectName);
    }

    private Map<String, OmlMetadata.Reference> buildScene(String path) {
        File[] files = FileUtil.ls(path);
        Map<String, OmlMetadata.Reference> result = new HashMap<>();
        for (File file : files) {
            if (file.isFile()) {
                // 文件
                OmlMetadata.Reference reference = buildFile(file);
                if (reference != null) {
                    result.put(reference.getCode(), reference);
                }
            } else {
                result.putAll(buildScene(file.getAbsolutePath()));
            }
        }
        return result;
    }

    /**
     * 编译文件
     */
    private OmlMetadata.Reference buildFile(File file) {
        String fileName = file.getName();
        if (!fileName.endsWith(".info")) {
            return null;
        }
        String suffix = fileName.substring(fileName.length() - 10);
        CompileStrategy compileStrategy = applicationContext.getBean(suffix, CompileStrategy.class);
        return compileStrategy.compile(file.getPath());
    }

    @Override
    public Restful save(ProjectOperateDto projectOperateDto) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectOperateDto.getProjectName())
                .toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        String folder = projectOperateDto.getFolder();
        Path path = Paths.get(project.getAbsolutePath(), ProjectConstants.BASE_PARENT_FOLDER);
        if (StrUtil.isNotEmpty(folder)) {
            path = Paths.get(path.toString(), folder);
        }
        String type = projectOperateDto.getProjectType();
        if (!ProjectConstants.JAVA.equals(type) && !ProjectConstants.WEB.equals(type)
                && !ProjectConstants.BIZ.equals(type)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("暂不支持" + projectOperateDto.getProjectType() + "项目")
                    .build();
        }
        return save(projectOperateDto, path, folder, project.getAbsolutePath());
    }

    @Override
    public Restful save(ProjectOperateDto projectOperateDto, Path path, String fullPath, String projectPath) {
        MultipartFile file = projectOperateDto.getFile();
        String operate = projectOperateDto.getOperate();
        String asName = projectOperateDto.getAsName();
        File fileFolder = path.toFile();
        if (!fileFolder.exists()) {
            fileFolder.mkdirs();
        }
        File reactFile = Paths.get(fileFolder.getAbsolutePath(), file.getOriginalFilename()).toFile();
        if (OPERATE_TYPE_ADD.equals(operate)) {
            fileAdd(file, reactFile);

            // TODO: 2023/10/17 后续由前端直接传递过来id,就不需要在这里转一层了
            String id = ProjectNodeUtil.findNodeIdByFullPath(projectPath, fullPath);

            // 然后修改树形映射关系
            ProjectNodeDto.FileNode newFileNode = new ProjectNodeDto.FileNode(file.getOriginalFilename());
            newFileNode.setId(StrUtil.uuid());
            newFileNode.setVersion("1.0");
            ProjectNodeUtil.addFileToNode(projectPath, id, newFileNode);

        } else if (OPERATE_TYPE_UPDATE.equals(operate)) {
            fileAdd(file, reactFile);
        } else if (OPERATE_TYPE_DELETE.equals(operate)) {
            if (reactFile.exists()) {
                FileUtil.del(reactFile);
            }

            // TODO: 2023/10/17 后续由前端直接传递过来id,就不需要在这里转一层了
            String filePath = Paths.get(fullPath, file.getOriginalFilename()).toString();

            String id = ProjectNodeUtil.findNodeIdByFullPath(projectPath, fullPath);
            String fileId = ProjectNodeUtil.findFileIdByFullPath(projectPath, filePath);
            ProjectNodeUtil.deleteFileToNode(projectPath, id, fileId);

        } else if (OPERATE_TYPE_REPLACE.equals(operate)) {
            if (!file.getOriginalFilename().endsWith(".zip")) {
                return Restful.builder().code(Restful.CODE_ERROR).msg("react工程替换,必须是zip文件").build();
            }

            if (!FileUtil.isDirEmpty(fileFolder)) {
                FileUtil.clean(fileFolder);
            }
            File tmpFile = createTmp(file, projectPath);
            tmpFile = Paths.get(tmpFile.getAbsolutePath(), file.getOriginalFilename().split("\\.")[0]).toFile();
            FileUtil.copyContent(tmpFile, fileFolder, true);
            FileUtil.clean(tmpFile.getParentFile());

        } else {
            return Restful.builder().code(Restful.CODE_ERROR).msg("不支持的文件操作:[" + operate + "]").build();
        }
        return Restful.builder().msg("文件操作成功,操作:[" + operate + "]").build();
    }

    @Override
    public Restful<ProjectNodeDto> fileList(String projectName, String id) {
        File project = Paths.get(rootPath, projectName).toFile();
        Path path = Paths.get(project.getAbsolutePath(), ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_IML);
        ProjectNodeDto projectNodeDto = ProjectNodeUtil.findNodeById(path, id);
        // 构建fullPath字段
        Path p1 = Paths.get(projectNodeDto.getFullPath());
        p1 = p1.subpath(3, path.getNameCount() - 1);
        ProjectNodeUtil.buildFullPath(projectNodeDto, p1.toString());
        return Restful.<ProjectNodeDto>builder().msg("文件结构读取成功").data(projectNodeDto).build();
    }

    @Override
    public Restful readFile(String projectName, String fullName) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        File file = Paths.get(project.getAbsolutePath(), ProjectConstants.BASE_PARENT_FOLDER, fullName).toFile();
        if (!file.isFile()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("读取的目标不是文件").build();
        }
        String content = FileUtil.readString(file, "UTF-8");
        return Restful.builder().msg("文件读取成功").data(content).build();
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
    public Restful<Path> zipHpk(String filename) {
        String projectName = filename.substring(0, filename.indexOf("."));
        Path path = Paths.get(globalProperties.getProject().getRootPath(), projectName);
        if (!path.toFile().exists()) {
            return Restful.<Path>builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        // 将项目中关于场景的数据信息一起打包过去
        buildHpkImlFile(projectName);

        String srcPath = Paths.get(path.toString(), ProjectConstants.BIZ_PARENT_FOLDER).toString();
        String outDir = Paths
                .get(globalProperties.getProject().getRootPath(), projectName, ProjectConstants.SAVE_TMP_DIR, filename)
                .toString();
        File zipFile = ZipUtil.zip(srcPath, outDir);
        Path path1 = Paths.get(zipFile.getAbsolutePath());
        deleteTmpFile(zipFile, projectName);
        return Restful.<Path>builder().data(path1).build();
    }

    @Override
    public Restful view(String projectName, String type) {
        String path = Paths.get(rootPath, projectName, ProjectConstants.DOT_OML_RELATIVE_PATH).toString();
        ViewStrategy viewStrategy = applicationContext.getBean(type, ViewStrategy.class);
        ViewBaseDto viewBaseDto = viewStrategy.view(path);
        return Restful.<ViewBaseDto>builder().msg("工程视图读取成功").data(viewBaseDto).build();
    }

    private void buildHpkImlFile(String projectName) {
        String rootPath = globalProperties.getProject().getRootPath();
        File imlFile = Paths.get(globalProperties.getProject().getRootPath(), projectName,
                ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_IML).toFile();
        ProjectNodeDto p1 = ProjectNodeUtil.buildProjectNodTree(imlFile, ProjectConstants.BIZ);
        String s1 = JSON.toJSONString(p1);
        File f1 = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.DOT_BUSINESS,
                ProjectConstants.DOT_IML).toFile();
        FileUtil.writeString(s1, f1, CharsetUtil.CHARSET_UTF_8);
    }

    private void deleteTmpFile(File zipFile, String projectName) {
        File tmp1 = Paths.get(globalProperties.getProject().getRootPath(), projectName,
                ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.DOT_BUSINESS).toFile();
        if (tmp1.exists()) {
            FileUtil.del(tmp1);
        }
        // 定时线程,删除下载完成后,无用的zip文件
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                Boolean noStop = true;
                while (noStop) {
                    try {
                        // 3分钟后删除临时文件
                        TimeUnit.SECONDS.sleep(180);
                        if (FileHelper.deleteFile(zipFile)) {
                            noStop = false;
                        }
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                        logger.error("删除应用文件出错-" + e.getMessage());
                    }
                }
            }
        });
    }

    /**
     * 创建工程结构
     */
    private void createDirectoriesAndFiles(ProjectCreateDto projectCreateDto) {
        String template = ResourceUtil.readUtf8Str(ProjectConstants.TEMPLATE_CLASSPATH + ProjectConstants.PROJECT_JSON);
        TemplateStrategy templateStrategy = applicationContext.getBean(ProjectConstants.PROJECT_JSON,
                TemplateStrategy.class);
        template = templateStrategy.replace(template, projectCreateDto);
        ProjectNodeDto projectNodeDto = JSON.parseObject(template, ProjectNodeDto.class);
        createDirectoriesAndFiles(rootPath, projectNodeDto, projectCreateDto);
    }

    private void createDirectoriesAndFiles(String absolutePath, ProjectNodeDto projectNodeDto,
                                           ProjectCreateDto projectCreateDto) {
        // 创建文件夹
        absolutePath = Paths.get(absolutePath, projectNodeDto.getName()).toString();
        File directory = new File(absolutePath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        // 创建文件
        for (ProjectNodeDto.FileNode fileNode : projectNodeDto.getFiles()) {
            File file = Paths.get(absolutePath, fileNode.getName()).toFile();
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
            InputStream inputStream = ResourceUtil
                    .getStreamSafe(ProjectConstants.TEMPLATE_CLASSPATH + fileNode.getName());
            if (inputStream != null) {
                String template = IoUtil.read(inputStream, CharsetUtil.CHARSET_UTF_8);
                TemplateStrategy templateStrategy = applicationContext.getBean(fileNode.getName(),
                        TemplateStrategy.class);
                template = templateStrategy.replace(template, projectCreateDto);
                FileUtil.writeString(template, file, CharsetUtil.CHARSET_UTF_8);
            }
        }
        // 递归创建子文件夹和文件
        for (ProjectNodeDto childNode : projectNodeDto.getDirectories()) {
            createDirectoriesAndFiles(absolutePath, childNode, projectCreateDto);
        }
    }

    private void initJenkinsJob(ProjectCreateDto projectCreateDto, String cloneUrl) {
        String template = ResourceUtil.readUtf8Str(ProjectConstants.TEMPLATE_CLASSPATH + ProjectConstants.JENKINS_JSON);
        TemplateStrategy templateStrategy = applicationContext.getBean(ProjectConstants.JENKINS_JSON,
                TemplateStrategy.class);
        template = templateStrategy.replace(template, projectCreateDto, cloneUrl);
        jenkinsService.createJob(projectCreateDto.getProjectName(), template);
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

    private GogsCreateHooksDto createHooks(String projectName) {
        GogsCreateHooksPo gogsCreateHooksPo = new GogsCreateHooksPo();
        gogsCreateHooksPo.setType(GogsCreateHooksPo.HOOK_TYPE_GOGS_VALUE);
        gogsCreateHooksPo.setActive(true);
        gogsCreateHooksPo.setEvents(
                Arrays.asList(GogsCreateHooksPo.HOOK_EVENT_PUSH_VALUE, GogsCreateHooksPo.HOOK_EVENT_RELEASE_VALUE));
        GogsCreateHooksPo.Config config = new GogsCreateHooksPo.Config();
        Restful<String> hook = jenkinsService.getHookUrl(projectName);
        config.setUrl(hook.getData());
        config.setContentType(ProjectConstants.CONTENT_TYPE_VALUE);
        gogsCreateHooksPo.setConfig(config);
        Restful<GogsCreateHooksDto> restful = repositoryService.createHooks(projectName, gogsCreateHooksPo);
        return restful.getData();
    }

    private CreateRepoDto createRepos(String projectName, String description) {
        GogsCreateReposPo gogsCreateReposPo = new GogsCreateReposPo(projectName, description);
        gogsCreateReposPo.setPrivate(false);
        Restful<CreateRepoDto> repos = repositoryService.createRepos(gogsCreateReposPo);
        return repos.getData();
    }

    private void loadScene(List<BaseSourceDownload> baseSourceDownloads, String projectName) {
        String outDir = Paths.get(rootPath, projectName, ProjectConstants.SAVE_TMP_DIR).toString();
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
        Path src = Paths.get(tmpPath, sceneName, ProjectConstants.OBJECT_DIRECTORY);
        Path target = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.BIZ,
                ProjectConstants.OBJECT_DIRECTORY);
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
    private void writeDotProject(ProjectCreateDto projectCreateDto) {
        File file = Paths.get(rootPath, projectCreateDto.getProjectName(), ProjectConstants.DOT_BUSINESS,
                ProjectConstants.DOT_PROJECT).toFile();
        FileUtil.writeString(JSON.toJSONString(projectCreateDto), file, CharsetUtil.CHARSET_UTF_8);
    }

    /**
     * 写入工程描述信息
     */
    private void writeDotOml(OmlMetadata oml, String projectName) {
        File file = Paths.get(rootPath, projectName, ProjectConstants.DOT_OML_RELATIVE_PATH).toFile();
        FileUtil.writeString(JSON.toJSONString(oml), file, CharsetUtil.CHARSET_UTF_8);
    }

    private void fileAdd(MultipartFile file, File file1) {
        if (file1.exists()) {
            // 存再就删除
            FileUtil.del(file1);
        }
        try {
            file.transferTo(file1);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private File createTmp(MultipartFile file, String projectPath) {
        File tmpFile = Paths.get(projectPath, ProjectConstants.SAVE_TMP_DIR, file.getOriginalFilename()).toFile();
        if (tmpFile.exists()) {
            // 存再就删除
            FileUtil.del(tmpFile);
        }
        try {
            file.transferTo(tmpFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ZipUtil.unzip(tmpFile, Paths.get(projectPath, ProjectConstants.SAVE_TMP_DIR).toFile());
    }
}
