package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.exception.ProjectException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.utils.CmdUtil;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.constants.WebConstants;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.dto.das.DasResponse;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.web.MenuConfigDto;
import com.sunsheen.mom.generate.pojo.dto.project.web.ReactRouterDto;
import com.sunsheen.mom.generate.pojo.dto.project.web.WebConfigDto;
import com.sunsheen.mom.generate.pojo.dto.project.web.WebRouterConfigDto;
import com.sunsheen.mom.generate.pojo.dto.view.ViewBaseDto;
import com.sunsheen.mom.generate.pojo.enums.web.DisplayEnums;
import com.sunsheen.mom.generate.pojo.metadata.DomainMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageMetadata.Source;
import com.sunsheen.mom.generate.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageCompMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageComponentsTreeMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.FlowDataMetadata;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.pojo.metadata.project.ProjectBaseSourceMetadata;
import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ProjectService;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import com.sunsheen.mom.generate.strategy.WebStrtegy;
import com.sunsheen.mom.generate.utils.FileUtil;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.TransformUtil;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.json.JSONUtil;
import cn.hutool.system.SystemUtil;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectServiceImpl
 */
@Service
public class ProjectServiceImpl implements ProjectService {

    private static final Logger logger = LoggerFactory.getLogger(ProjectServiceImpl.class);

    private final GlobalProperties globalProperties;

    private final IamApi iamApi;

    private final GogsProperties gogsProperties;

    private final RepositoryService repositoryService;

    private final JenkinsService jenkinsService;

    private final ApplicationContext applicationContext;

    private final String rootPath;

    private final String gatewayUrl;

    public ProjectServiceImpl(RepositoryService repositoryService, GlobalProperties globalProperties, IamApi iamApi, JenkinsService jenkinsService, ApplicationContext applicationContext, GogsProperties gogsProperties) {
        this.globalProperties = globalProperties;
        this.repositoryService = repositoryService;
        this.jenkinsService = jenkinsService;
        this.rootPath = globalProperties.getProject().getRootPath();
        this.applicationContext = applicationContext;
        this.gogsProperties = gogsProperties;
        this.iamApi = iamApi;
        this.gatewayUrl = globalProperties.getGateway().getUrl();
    }

    @Override
    public Restful list(PageProjectDto pageProjectDto) {
        List<BaseProjectMetadata> projects = ProjectUtil.getWorkspaceProject(rootPath);
        List<String> parents = pageProjectDto.getParent();
        String paramName = pageProjectDto.getProjectName();
        String creator = pageProjectDto.getCreator();
        // 筛选
        List<ProjectListVo> result = new ArrayList<>();
        for (BaseProjectMetadata projectBaseSource : projects) {
            String projectAsName = projectBaseSource.getProjectAsName();
            String parent = projectBaseSource.getParent();
            String projectCreator = projectBaseSource.getCreator();
            if ((StrUtil.isEmpty(paramName) || projectAsName.contains(paramName)) && (CollUtil.isEmpty(parents) || parents.contains(parent)) && (StrUtil.isEmpty(creator) || StrUtil.isEmpty(projectCreator) || creator.equals(projectCreator))) {
                ProjectListVo projectListVo = BeanUtil.copyProperties(projectBaseSource, ProjectListVo.class);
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
    public Restful findProjectByCode(String projectName) {
        File dotProjectFile = Paths.get(rootPath, projectName, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_PROJECT).toFile();
        if (dotProjectFile.exists()) {
            BaseProjectMetadata projectBaseSource = FileUtil.readJsonToBean(dotProjectFile, BaseProjectMetadata.class);
            ProjectListVo projectListVo = BeanUtil.copyProperties(projectBaseSource, ProjectListVo.class);
            return Restful.builder().count(1).data(projectListVo).msg("查询工程详情").build();
        }
        return Restful.builder().code(Restful.CODE_ERROR).msg("[projectName]工程不存在").build();
    }

    @Override
    public Restful create(ProjectCreateDto projectCreateDto) {
        String projectName = projectCreateDto.getProjectName();
        Restful restful = projectExist(projectName);
        if (restful.getCode() == Restful.CODE_ERROR) {
            return restful;
        }
        CreateProjectStrategy createProjectStrategy = applicationContext.getBean(projectCreateDto.getProjectMode(), CreateProjectStrategy.class);
        try {
            restful = createProjectStrategy.createProject(projectCreateDto);
        } catch (RuntimeException e) {
            delete(projectName);
            throw new ProjectException(e.getMessage(), e.fillInStackTrace());
        }
        return restful;
    }

    private Restful projectExist(String projectName) {
        File projectFile = Paths.get(rootPath, projectName).toFile();
        if (projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("代码仓库[" + projectName + "]工程已存在").build();
        }
        Restful<Boolean> r1 = jenkinsService.isJobExist(projectName);
        if (r1.getData()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("Git[" + projectName + "]工程已存在").build();
        }
        Restful<Boolean> r2 = repositoryService.isReposExist(projectName);
        if (r2.getData()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("Jenkins[" + projectName + "]工程已存在").build();
        }
        return Restful.builder().build();
    }

    @Override
    public Restful update(BaseProjectMetadata baseProjectMetadata) {
        String projectName = baseProjectMetadata.getProjectName();
        File projectFile = Paths.get(rootPath, baseProjectMetadata.getProjectName()).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程不存在").build();
        }
        File dotProjectFile = Paths.get(projectFile.getAbsolutePath(), ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_PROJECT).toFile();
        if (dotProjectFile.exists()) {
            String contents = FileUtil.readString(dotProjectFile, CharsetUtil.CHARSET_UTF_8);
            ProjectBaseSourceMetadata originProjectBaseSourceMetadata = JSONUtil.toBean(contents, ProjectBaseSourceMetadata.class);
            originProjectBaseSourceMetadata.setUpdateTime(baseProjectMetadata.getUpdateTime());
            originProjectBaseSourceMetadata.setDescription(baseProjectMetadata.getDescription());
            originProjectBaseSourceMetadata.setProjectAsName(baseProjectMetadata.getProjectAsName());
            originProjectBaseSourceMetadata.setIcon(baseProjectMetadata.getIcon());
            originProjectBaseSourceMetadata.setParent(baseProjectMetadata.getParent());
            ProjectUtil.writeDotProject(rootPath, originProjectBaseSourceMetadata);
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
        List<BaseProjectMetadata> workspaces = ProjectUtil.getWorkspaceProject(rootPath);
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
        File dotProjectFile = Paths.get(rootPath, projectName, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_PROJECT).toFile();
        if (!dotProjectFile.exists()) {
            return Restful.builder().msg("工程不存在").build();
        }
        BaseProjectMetadata projectBaseSource = FileUtil.readJsonToBean(dotProjectFile, BaseProjectMetadata.class);
        String projectAsName = projectBaseSource.getProjectAsName();
        // 组装出码json
        Map<String, Object> result = assembleCompileJson(projectName);
        Restful<String> compileRestful = executeComplie(projectName, result.get("data").toString());
        if (compileRestful.getCode() == Restful.CODE_ERROR) {
            return compileRestful;
        }
        String dstPath = compileRestful.getData();
        // 出码后置操作
        compileAfter(projectName, dstPath, (MultiValueMap<String, String>) result.get("pagePath"));
        addPublic(projectName, projectAsName);
        addSrc(projectName);
        addPm(projectName);
        return Restful.builder().msg("工程出码成功").build();
    }

    /**
     * @param projectName
     */
    private void deleteOldResource(String projectName) {
        String webPath = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.WEB).toString();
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
        // 值为编码与名称与页面顶级场景名
        MultiValueMap<String, String> pagePathMap = new LinkedMultiValueMap<>();

        //PageMetadata.Source result = new PageMetadata.Source();
        //List<PageComponentsTreeMetadata> componentsTree = new ArrayList<>();
        List<Map<String, Object>> componentsMap = new ArrayList<>();
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> componentsTree = new ArrayList<>();
        //result.setComponentsMap(componentsMap);
        //result.setComponentsTree(componentsTree);
        result.put("componentsMap", componentsMap);
        result.put("componentsTree", componentsTree);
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
            OmlMetadata.Reference sceneUnitReference = OmlUtil.readOmlReferenceByCode(omlMeta, pageBelong);
            String sceneUnitCode = sceneUnitReference.getCode();
            // 子场景也无所谓
            OmlMetadata.Reference sceneReference = OmlUtil.readOmlReferenceByCode(omlMeta, sceneUnitReference.getBelong());
            String sceneCode = sceneReference.getCode();
//            PageMetadata pageMetadata = getPageMetadata(projectName, sceneCode, sceneUnitCode, code);
            File pageInfoFile = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneUnitCode, code + ProjectConstants.SUFFIX_PAGE_INFO).toFile();
            PageMetadata pageMetadata;
            if (!pageInfoFile.exists()) {
                continue;
            }
            String content = FileUtil.readString(pageInfoFile, CharsetUtil.CHARSET_UTF_8);
            pageMetadata = JSON.parseObject(content, PageMetadata.class);// JSONUtil.toBean(content,
            // PageMetadata.class);
            // 页面本身数据
            Source pageSource = pageMetadata.getSource();
            if (pageSource == null) {
                continue;
            }
            String pageName = pageMetadata.getMeta().getName();
            // 获取页面的顶级场景
            String sceneBelong = sceneReference.getBelong();
            while (!sceneBelong.startsWith(ProjectConstants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
                sceneReference = OmlUtil.readOmlReferenceByCode(omlMeta, sceneBelong);
                sceneBelong = sceneReference.getBelong();
            }
            // code = code.replace(".", "_");
            pagePathMap.add(code, code);
            pagePathMap.add(code, pageName);
            pagePathMap.add(code, sceneReference.getCode());
            pagePathMap.add(code, sceneReference.getName());

            List<Map<String, Object>> pageComponetsMap = pageSource.getComponentsMap();
            if (CollUtil.isNotEmpty(pageComponetsMap)) {
                componentsMap.addAll(pageComponetsMap);
            }

            // 页面逻辑流内容转换到页面文件上
            List<PageComponentsTreeMetadata> sourceTree = pageMetadata.getSource().getComponentsTree();
            List<PageCompMetadata> pageCompMetadata = Optional.ofNullable(pageMetadata.getComponent()).orElse(new ArrayList<>());
            TransformUtil.pageFlowJsMethodTransform(pageInfoFile.getParent(), sourceTree, pageCompMetadata);
            List<Map<String, Object>> componetTree = convertedComponentsTree(sourceTree);
            //List<PageComponentsTreeMetadata> componetTree = sourceTree;
            if (CollUtil.isNotEmpty(componetTree)) {
                //PageComponentsTreeMetadata validPageComponetsTree = componetTree.get(0);
                Map<String, Object> validPageComponetsTree = componetTree.get(0);
                Map<String, String> router = new HashMap<>();
                router.put("router", code);
                validPageComponetsTree.put("meta", router);
                // validPageComponetsTree.put("fileName", pageName);
                validPageComponetsTree.put("fileName", code);
                componentsTree.add(validPageComponetsTree);
            }
            // 这部分是公有数据
            if (isFirst) {
                // pageSource中值可能为空
                String version = pageSource.getVersion();
                if (CharSequenceUtil.isEmpty(version)) {
                    version = WebConstants.PAGE_VERSION_DEFAULT;
                }
                result.put("version", version);
                result.put("i18n", new HashMap<>());
                isFirst = false;
            }
        }
        result.put("version", result.getOrDefault("version", WebConstants.PAGE_VERSION_DEFAULT));
        result.put("i18n", result.getOrDefault("i18n", new HashMap<>()));
        // 单独处理登录页面，router设为login即可
        dealLoginPage(componentsMap, componentsTree, projectName);
        // 单独处理主页面，router设为/
        //dealMainPage(componentsMap, componentsTree, projectName);
        resultMap.put("data", JSONUtil.toJsonStr(result));
        resultMap.put("pagePath", pagePathMap);
        return resultMap;
    }

    /**
     * @param componentsMap
     * @param componentsTree
     */
    private void dealLoginPage(List<Map<String, Object>> componentsMap, List<Map<String, Object>> componentsTree, String projectName) {
        // 从文件获取数据
        PageMetadata pageMetadata = com.sunsheen.mom.generate.utils.FileUtil.readJsonToBean(Paths.get(rootPath, projectName, ProjectConstants.BIZ_SYSTEM_PARENT_FOLDER, ProjectConstants.LOGIN_JSON), PageMetadata.class);
        if (pageMetadata == null) {
            return;
        }
        // 页面本身数据
        Source pageSource = pageMetadata.getSource();
        if (pageSource == null) {
            return;
        }
        String code = pageMetadata.getMeta().getCode();
        List<Map<String, Object>> pageComponetsMap = pageSource.getComponentsMap();
        if (CollUtil.isNotEmpty(pageComponetsMap)) {
            componentsMap.addAll(pageComponetsMap);
        }
        List<PageComponentsTreeMetadata> sourceTree = pageSource.getComponentsTree();
        // 转换
        List<Map<String, Object>> componetsTree = convertedComponentsTree(sourceTree);

        if (CollUtil.isNotEmpty(componetsTree)) {
            Map<String, Object> validPageComponetsTree = componetsTree.get(0);
            Map<String, String> router = new HashMap<>();
            router.put("router", "/login");
            validPageComponetsTree.put("meta", router);
            validPageComponetsTree.put("fileName", code);
            componentsTree.add(validPageComponetsTree);
        }
    }

    private void dealMainPage(List<Map<String, Object>> componentsMap, List<Map<String, Object>> componentsTree, String projectName) {
        // 从文件获取数据
        PageMetadata pageMetadata = com.sunsheen.mom.generate.utils.FileUtil.readJsonToBean(Paths.get(rootPath, projectName, ProjectConstants.BIZ_SYSTEM_PARENT_FOLDER, ProjectConstants.LOGIN_JSON), PageMetadata.class);
        if (pageMetadata == null) {
            return;
        }
        // 页面本身数据
        Source pageSource = pageMetadata.getSource();
        if (pageSource == null) {
            return;
        }
        String code = pageMetadata.getMeta().getCode();
        List<Map<String, Object>> pageComponetsMap = pageSource.getComponentsMap();
        if (CollUtil.isNotEmpty(pageComponetsMap)) {
            componentsMap.addAll(pageComponetsMap);
        }
        List<PageComponentsTreeMetadata> sourceTree = pageSource.getComponentsTree();
        // 转换
        List<Map<String, Object>> componetsTree = convertedComponentsTree(sourceTree);

        if (CollUtil.isNotEmpty(componetsTree)) {
            Map<String, Object> validPageComponetsTree = componetsTree.get(0);
            Map<String, String> router = new HashMap<>();
            router.put("router", "/login");
            validPageComponetsTree.put("meta", router);
            validPageComponetsTree.put("fileName", code);
            componentsTree.add(validPageComponetsTree);
        }
    }

    private List<Map<String, Object>> convertedComponentsTree(List<PageComponentsTreeMetadata> sourceTree) {
        if (CollUtil.isEmpty(sourceTree)) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> componetsTree = new ArrayList<>();
        for (PageComponentsTreeMetadata componentsTreeMetadata : sourceTree) {
            componetsTree.add(BeanUtil.beanToMap(componentsTreeMetadata));
        }
        return componetsTree;
    }

    /**
     * 出码
     *
     * @param projectName
     * @param json
     */
    private Restful<String> executeComplie(String projectName, String json) {
        // tmp文件路径
        String tmpFilePath = Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR, projectName + ProjectConstants.SUFFIX_JSON).toString();
        File file = FileUtil.writeUtf8String(json, FileUtil.touch(tmpFilePath));
        // 生成目标地址
        String dstPath = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.WEB).toString();
        // 采用icejs3时不需要进行后置处理，但无法指定编译目录等
        String[] commands = {SystemUtil.getOsInfo().isWindows() ? "npx.cmd" : "npx", "@alilc/lowcode-code-generator", "-i", file.getName(), "-o", dstPath, "-s", "icejs"};
        // 执行命令
        String consoleResult = CmdUtil.cmdByFolder(commands, file.getParent());
        if (CharSequenceUtil.isNotEmpty(consoleResult)) {
            logger.error(consoleResult);
            return Restful.<String>builder().code(Restful.CODE_ERROR).data("出码错误：" + consoleResult).build();
        }
        // 删除临时文件
        FileUtil.del(file);

        return Restful.<String>builder().data(dstPath).build();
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
     * web/public目录增加模板
     *
     * @param projectName
     */
    private void addPublic(String projectName, String projectAsName) {
        InputStream in = ResourceUtil.getStream(ProjectConstants.WEB_PUBLIC_DESCRIPTION__CLASSPATH);
        String[] values = IoUtil.readUtf8(in).split(",");

        String webPath = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.WEB).toString();
        if (CharSequenceUtil.isEmpty(projectAsName)) {
            projectAsName = projectName;
        }
        for (String value : values) {
            value = value.trim();
            InputStream item = ResourceUtil.getStream(ProjectConstants.WEB_PUBLIC_CLASSPATH + value);
            if (value.equals("index.html")) {
                String content = IoUtil.read(item, CharsetUtil.CHARSET_UTF_8);
                content = content.replace("${projectName}", projectAsName);
                FileUtil.writeString(content, Paths.get(webPath, "public", value).toString(), CharsetUtil.CHARSET_UTF_8);
                continue;
            }
            FileUtil.writeFromStream(item, Paths.get(webPath, "public", value).toString());
        }
    }

    /**
     * web/src目录下增加模板
     *
     * @param projectName
     */
    private void addSrc(String projectName) {
        InputStream in = ResourceUtil.getStream(ProjectConstants.WEB_SRC_DESCRIPTION__CLASSPATH);
        String[] values = IoUtil.readUtf8(in).split(",");
        String webSrcPath = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.WEB_SRC).toString();
        for (String value : values) {
            value = value.trim();
            InputStream item = ResourceUtil.getStream(ProjectConstants.WEB_SRC_CLASSPATH + value);
            String content = IoUtil.read(item, CharsetUtil.CHARSET_UTF_8);
            // 先写死，之后需要换为项目配置方式
            content = content.replace("${gateway.das.sunsheen.cn}", gatewayUrl);
            FileUtil.writeString(content, Paths.get(webSrcPath, value).toString(), CharsetUtil.CHARSET_UTF_8);
        }
    }

    /**
     * 页面增加工作流相关
     *
     * @param projectName
     */
    private void addPm(String projectName) {
        InputStream in = ResourceUtil.getStream(ProjectConstants.WEB_PM_DESCRIPTION__CLASSPATH);
        String[] values = IoUtil.readUtf8(in).split(",");

        File file = FileUtil.mkdir(Paths.get(rootPath, projectName, ProjectConstants.WEB_SRC_PAGES_PARENT_FOLDER, ProjectConstants.TODO).toFile());
        for (String value : values) {
            value = value.trim();
            InputStream item = ResourceUtil.getStream(ProjectConstants.WEB_PM_CLASSPATH + value);
            if (value.equals(ProjectConstants.TODO_JS)) {
                String content = IoUtil.read(item, CharsetUtil.CHARSET_UTF_8);
                content = content.replace("${gateway.das.sunsheen.cn}", gatewayUrl);
                FileUtil.writeString(content, Paths.get(file.getAbsolutePath(), value).toFile(), CharsetUtil.CHARSET_UTF_8);
                continue;
            }

            FileUtil.writeFromStream(item, Paths.get(file.getAbsolutePath(), value).toString());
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

        if (fileName.endsWith("index.html") || fileName.endsWith(".eslintrc.js") || fileName.endsWith(".eslintignore") || fileName.endsWith(".stylelintignore") || fileName.endsWith(".stylelintrc.js")) {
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
            Map<String, Object> devDendencies = (Map<String, Object>) contentMap.getOrDefault("devDependencies", new HashMap<>());
            Map<String, Object> dependencies = (Map<String, Object>) contentMap.getOrDefault("dependencies", new HashMap<>());
            devDendencies.remove("stylelint");
            devDendencies.remove("eslint");
            dependencies.remove("undefined");
            // 增加
            devDendencies.put("webpack", "^4.46.0");
            // 手动修改版本号
            dependencies.put("hearken-basic-components", "^0.2.13");
            dependencies.put("react", "^18.2.0");
            dependencies.put("react-dom", "^18.2.0");
            dependencies.put("webpack", "^4.46.0");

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
        } else if (path.endsWith("routes.js")) {
            dealRouterConfigFile(file, projectName);
        } else if (path.endsWith(assembleLoginPath(projectName))) {
            String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
            content = content.replace("${gateway.das.sunsheen.cn}", gatewayUrl);
            FileUtil.writeString(content, file, CharsetUtil.CHARSET_UTF_8);
        }
    }

    private void dealRouterConfigFile(File file, String projectName) {
        String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        int index = content.indexOf("routerConfig");
        if (index == -1) {
            return;
        }
        String tmp = content.substring(index);
        String routerConfig = tmp.substring(tmp.indexOf("["), tmp.lastIndexOf("]") + 1);
        String prefix = content.substring(0, content.indexOf(routerConfig));
        String suffix = content.substring(content.indexOf(routerConfig) + routerConfig.length());
        List<ReactRouterDto> data = JSONUtil.toList(routerConfig, ReactRouterDto.class);
        if (CollUtil.isEmpty(data)) {
            return;
        }
        File webFile = Paths.get(rootPath, projectName, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_WEB).toFile();
        if (!webFile.exists()) {
            dealRouterWithSingle(data, null);
        } else {
            WebConfigDto webConfigDto = FileUtil.readJsonToBean(webFile, WebConfigDto.class);
            if (webConfigDto == null || !DisplayEnums.MULTI.getValue().equals(webConfigDto.getDisplay())) {
                dealRouterWithSingle(data, webConfigDto);
            } else {
                // 处理多页面方式
                dealRouterWithMulti(data, webConfigDto);
            }
        }
        content = WebConstants.TODO_IMPORT + prefix + JSONUtil.toJsonStr(data) + suffix;
        // 去除""
        content = content.replaceAll("\"component\":\"([^\"]+)\"", "\"component\":$1");
        FileUtil.writeString(content, file, CharsetUtil.CHARSET_UTF_8);
    }

    /**
     * @param file
     */
    private void dealRouterWithMulti(List<ReactRouterDto> data, WebConfigDto webConfigDto) {
        // 子路由抽取出来
        List<ReactRouterDto> multi = new ArrayList<>();
        ReactRouterDto main = new ReactRouterDto();
        for (ReactRouterDto item : data) {
            if (!WebConstants.DEFAULT_MAIN_COMPONENT.equals(item.getComponent())) {
                continue;
            }
            if (WebConstants.MAIN_PATH.equals(item.getPath())) {
                if (CharSequenceUtil.isNotEmpty(webConfigDto.getMain())) {
                    item.setComponent(webConfigDto.getMain());
                }
                main = item;
            }
            List<ReactRouterDto> children = Optional.of(item.getChildren()).orElse(new ArrayList<>());
            Iterator<ReactRouterDto> iterator = children.iterator();
            while (iterator.hasNext()) {
                ReactRouterDto child = iterator.next();
                if (WebConstants.LOGIN_PATH.equals(child.getPath()) && (webConfigDto != null && CharSequenceUtil.isNotEmpty(webConfigDto.getLogin()))) {
                    child.setComponent(webConfigDto.getLogin());

                }
                multi.add(child);
                iterator.remove();
            }
        }
        ReactRouterDto todo = new ReactRouterDto(WebConstants.TODO_PATH, ProjectConstants.TODO);
        data.addAll(multi);
        data.add(todo);
        data.addLast(main);
        data.remove(0);
        // 处理login及main对应的组件
        dealRouterConfig(data, webConfigDto);
        // 添加/
        for (ReactRouterDto item : data) {
            if (!item.getPath().startsWith(WebConstants.PATH)) {
                item.setPath(WebConstants.PATH + item.getPath());
            }
        }
    }

    private void dealRouterWithSingle(List<ReactRouterDto> data, WebConfigDto webConfigDto) {
        ReactRouterDto login = new ReactRouterDto();
        // 将登录抽取到路由顶级
        for (ReactRouterDto item : data) {
            if (!WebConstants.DEFAULT_MAIN_COMPONENT.equals(item.getComponent())) {
                continue;
            }
            if (WebConstants.MAIN_PATH.equals(item.getPath()) && (webConfigDto != null && CharSequenceUtil.isNotEmpty(webConfigDto.getMain()))) {
                item.setComponent(webConfigDto.getMain());

            }
            List<ReactRouterDto> children = Optional.of(item.getChildren()).orElse(new ArrayList<>());
            ReactRouterDto todo = new ReactRouterDto(WebConstants.TODO_PATH, ProjectConstants.TODO);
            Iterator<ReactRouterDto> iterator = children.iterator();
            while (iterator.hasNext()) {
                ReactRouterDto child = iterator.next();
                if (!WebConstants.LOGIN_PATH.equals(child.getPath())) {
                    continue;
                }
                if (webConfigDto != null && CharSequenceUtil.isNotEmpty(webConfigDto.getLogin())) {
                    login.setComponent(webConfigDto.getLogin());
                } else {
                    login = child;
                }
                iterator.remove();
                break;
            }
            children.add(todo);
        }
        data.add(0, login);
        dealRouterConfig(data, webConfigDto);
    }

    /**
     * @param data
     */
    private void dealRouterConfig(List<ReactRouterDto> data, WebConfigDto webConfigDto) {
        if (webConfigDto == null) {
            return;
        }
        String loginCode = webConfigDto.getLogin();
        String mainCode = webConfigDto.getMain();
        boolean loginIsEmpty = CharSequenceUtil.isEmpty(loginCode);
        boolean mainIsEmpty = CharSequenceUtil.isEmpty(mainCode);
        if (loginIsEmpty && mainIsEmpty) {
            return;
        }
        // 或者直接循环取值，.分隔，再首字母大写小写其他字母合并
        ReactRouterDto login = null;
        ReactRouterDto main = null;
        String loginComponet = null;
        String mainComponet = null;
        for (ReactRouterDto item : data) {
            String path = item.getPath();
            if (!loginIsEmpty) {
                WebRouterConfigDto webRouterConfigDto = adjust(item, loginCode, path, loginComponet, login, WebConstants.LOGIN_PATH);
                loginComponet = webRouterConfigDto.getComponent();
                login = webRouterConfigDto.getReactRouterDto();
                loginIsEmpty = webRouterConfigDto.isEmpty();
            }
            if (!mainIsEmpty) {
                WebRouterConfigDto webRouterConfigDto = adjust(item, mainCode, path, mainComponet, main, WebConstants.MAIN_PATH);
                mainComponet = webRouterConfigDto.getComponent();
                main = webRouterConfigDto.getReactRouterDto();
                mainIsEmpty = webRouterConfigDto.isEmpty();
            } else {
                break;
            }
        }
    }

    private WebRouterConfigDto adjust(ReactRouterDto item, String code, String path, String componet, ReactRouterDto dst, String dstPath) {
        WebRouterConfigDto result = new WebRouterConfigDto(componet, dst);
        if (code.equals(path)) {
            componet = item.getComponent();
            result.setComponent(componet);
            if (dst != null) {
                dst.setComponent(componet);
                result.setEmpty(true);
                return result;
            }
        } else if (dstPath.equals(path)) {
            dst = item;
            result.setReactRouterDto(dst);
            if (CharSequenceUtil.isNotEmpty(componet)) {
                dst.setComponent(componet);
                result.setEmpty(true);
                return result;
            }
        }
        result.setEmpty(false);
        return result;
    }

    private String assembleLoginPath(String projectName) {
        projectName = CharSequenceUtil.upperFirst(projectName);
        Pattern pattern = Pattern.compile("_(\\w)");
        Matcher matcher = pattern.matcher(projectName);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(result, matcher.group(1).toUpperCase());
        }
        matcher.appendTail(result);
        result.append(ProjectConstants.LOGIN_UPPER_FIRST + "/index.jsx");
        return result.toString();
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
        Map<String, MenuConfigDto> map = new HashMap<>();
        for (Map.Entry<String, List<String>> entry : pagePathMap.entrySet()) {
            String pageCode = entry.getKey();
            List<String> values = entry.getValue();
            String pagePath = values.get(0);
            String pageName = values.get(1);

            String sceneCode = values.get(2);
            String sceneName = values.get(3);

            MenuConfigDto child = new MenuConfigDto();
            child.setKey(pageCode);
            child.setLink(pagePath);
            child.setName(pageName);

            if (!map.containsKey(sceneCode)) {
                MenuConfigDto menuConfigDto = new MenuConfigDto();
                menuConfigDto.setKey(sceneCode);
                menuConfigDto.setLink(sceneCode);
                menuConfigDto.setName(sceneName);
                map.put(sceneCode, menuConfigDto);
                menuConfigDtoList.add(menuConfigDto);
            }
            MenuConfigDto menuConfigDto = map.getOrDefault(sceneCode, new MenuConfigDto());
            List<MenuConfigDto> children = Optional.ofNullable(menuConfigDto.getChildren()).orElse(new ArrayList<>());
            children.add(child);
            menuConfigDto.setChildren(children);
        }
        String content = ResourceUtil.readUtf8Str(ProjectConstants.WEB_CLASSPATH + ProjectConstants.MENU_CONFIG_JS);
        content = content.replace("${asideMenuConfig}", JSONUtil.toJsonStr(menuConfigDtoList)).replace("${name}", projectName);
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
     * @return
     */
    private PageMetadata getPageMetadata(String projectName, String sceneCode, String sceneUnitCode, String pageCode) {
        File pageInfoFile = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneUnitCode, pageCode + ProjectConstants.SUFFIX_PAGE_INFO).toFile();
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
            FileUtil.del(project);
            logger.info("工作空间[" + projectName + "]删除成功!");
        }
        Restful<Boolean> restful = jenkinsService.isJobExist(projectName);
        if (restful.getData()) {
            jenkinsService.delJob(projectName);
            logger.info("Jenkins[" + projectName + "]删除成功!");
        }
        Restful<Boolean> result = repositoryService.isReposExist(projectName);
        if (result.getData()) {
            repositoryService.delRepos(projectName);
            logger.info("代码仓库[" + projectName + "]删除成功!");
        }
        ResponseEntity<DasResponse> dasResponseResponseEntity = iamApi.getTypeByCode(projectName);
        DasResponse dasResponse = dasResponseResponseEntity.getBody();
        if (dasResponse.getStatus() && ObjectUtil.isNotEmpty(dasResponse.getData())) {
            iamApi.delType(projectName);
            logger.info("权限类型[" + projectName + "]删除成功!");
        }
        return Restful.builder().msg("工程[" + projectName + "]删除成功!").build();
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
            // 处理域信息
            SceneMetadata.Reference reference = sceneMetadata.getReference();
            domainResult.putAll(findDomain(domainMap, reference));
            // 处理对象信息
            SceneMetadata.Source source = sceneMetadata.getSource();
            copyObjectToTmp(projectName, source.getObjectData());
            Path path1 = Paths.get(path, code);
            FileUtil.copy(path1, tmpObjectDir);
        }
        File f1 = Paths.get(tmpObjectDir.toString(), ProjectConstants.DOMAIN_FILENAME).toFile();
        FileUtil.writeString(JSON.toJSONString(domainResult), f1, CharsetUtil.CHARSET_UTF_8);
        File zipFile = ZipUtil.zip(tmpObjectDir.toFile());
        // 清空tmp目录
        deleteTmpFile(projectName);
        return Restful.<File>builder().msg("打包成功").data(zipFile).build();
    }

    private Map<String, DomainMetadata> findDomain(Map<String, Object> domainMap, SceneMetadata.Reference reference) {
        String belong = reference.getBelong();
        Map<String, DomainMetadata> domainResult = new HashMap<>();
        if (StrUtil.isNotEmpty(belong) && (belong.startsWith(ProjectConstants.DOMAIN_CODE_PREFIX_YW) || belong.startsWith(ProjectConstants.SUB_DOMAIN_CODE_PREFIX_ZY))) {
            DomainMetadata domainMetadata = JSON.parseObject(domainMap.get(belong).toString(), DomainMetadata.class);
            domainResult.putIfAbsent(belong, domainMetadata);
        }
        String mainBizDomain = reference.getMainBizDomain();
        if (StrUtil.isNotEmpty(mainBizDomain)) {
            Object mainBizDomainData = domainMap.get(mainBizDomain);
            if (mainBizDomainData != null) {
                DomainMetadata domainMetadata = JSON.parseObject(mainBizDomainData.toString(), DomainMetadata.class);
                domainResult.putIfAbsent(mainBizDomain, domainMetadata);
            }
        }
        List<String> associateDomain = reference.getAssociateDomain();
        if (CollUtil.isNotEmpty(associateDomain)) {
            for (String ad : associateDomain) {
                if (ad.startsWith(ProjectConstants.SUB_DOMAIN_CODE_PREFIX_ZY) || ad.startsWith(ProjectConstants.DOMAIN_CODE_PREFIX_YW)) {
                    DomainMetadata domainMetadata = JSON.parseObject(domainMap.get(ad).toString(), DomainMetadata.class);
                    domainResult.putIfAbsent(ad, domainMetadata);
                }
            }
        }
        return domainResult;
    }

    @Override
    public Restful view(String projectName, String type, String nodeCode) {
        ViewStrategy viewStrategy = applicationContext.getBean(type, ViewStrategy.class);
        ViewBaseDto viewBaseDto = viewStrategy.view(rootPath, projectName, nodeCode);
        return Restful.<ViewBaseDto>builder().msg("工程视图读取成功").data(viewBaseDto).build();
    }

    @Override
    public Restful web(String projectName) {
        File file = Paths.get(rootPath, projectName, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_WEB).toFile();
        file = FileUtil.touch(file);
        WebConfigDto webConfigDto = FileUtil.readJsonToBean(file, WebConfigDto.class);
        if (webConfigDto == null) {
            webConfigDto = new WebConfigDto();
            webConfigDto.setUrl(gatewayUrl);
            webConfigDto.setDisplay(DisplayEnums.SINGLE.getValue());
            webConfigDto.setLogin(ProjectConstants.LOGIN_JSON);
            FileUtil.writeString(JSONUtil.toJsonStr(webConfigDto), file, CharsetUtil.CHARSET_UTF_8);
        }
        String url = webConfigDto.getUrl();
        if (CharSequenceUtil.isEmpty(url)) {
            webConfigDto.setUrl(gatewayUrl);
        }
        return Restful.builder().msg("获取工程前端配置成功").data(webConfigDto).build();
    }

    @Override
    public Restful web(WebConfigDto webConfigDto) {
        String projectName = webConfigDto.getProjectName();
        File file = Paths.get(rootPath, projectName, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_WEB).toFile();
        file = FileUtil.touch(file);
        FileUtil.writeString(JSONUtil.toJsonStr(webConfigDto), file, CharsetUtil.CHARSET_UTF_8);
        return Restful.builder().msg("配置工程前端成功").build();
    }

    @Override
    public Restful web(String projectName, String mode) {
        WebStrtegy webStrtegy = applicationContext.getBean(mode, WebStrtegy.class);
        return webStrtegy.getWebData(rootPath, projectName);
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

    private void copyObjectToTmp(String projectName, FlowDataMetadata flowDataMetadata) {
        String objectDir = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIR).toString();
        Path tmpObjectDir = Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR, projectName, ProjectConstants.OBJECT_DIR);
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
}
