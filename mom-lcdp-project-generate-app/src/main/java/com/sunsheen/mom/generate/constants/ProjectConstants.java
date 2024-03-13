package com.sunsheen.mom.generate.constants;

import java.io.File;
import java.nio.file.Paths;

/**
 * 关于工程目录的常量数据信息
 */
public class ProjectConstants {

    /**
     * 工程模式-领域工程
     */
    public final static String PROJECT_MODE_DOMAIN = "domain";

    /**
     * 工程模式-基础工程
     */
    public final static String PROJECT_MODE_BASE = "base";

    /**
     * 工程模式-二次开发历史工程
     */
    public final static String PROJECT_MODE_HISTORY = "history";

    /**
     * 工程模式-pro端工程
     */
    public final static String PROJECT_MODE_PRO = "pro";

    /**
     * 工程的.business目录
     */
    public final static String DOT_BUSINESS = ".business";

    /**
     * java启动类的名字
     */
    public final static String BOOTSTRAP_JAVA = "Bootstrap.java";

    /**
     * application.yml文件名
     */
    public final static String APPLICATION_YML = "application.yml";

    /**
     * 工程模板project.json
     */
    public final static String PROJECT_JSON = "project.json";

    /**
     * jenkins.xml模板文件名字
     */
    public final static String JENKINS_XML = "jenkins.xml";

    /**
     * default-create-definition.json模板文件名字
     */
    public final static String DEFAULT_CREATE_DEFINITION_JSON = "default-create-definition.json";

    /**
     * jenkins-component.xml模板文件名字,此模板用于创建部署maven私服的jenkins作业流程
     */
    public final static String JENKINS_COMPONENT_XML = "jenkins-component.xml";

    /**
     * pom.xml文件名字
     */
    public final static String POM_XML = "pom.xml";

    /**
     * 工程.oml文件
     */
    public final static String DOT_OML = ".oml";

    /**
     * 工程中.oml的相对路径
     */
    public final static String DOT_OML_RELATIVE_PATH = Paths.get(DOT_BUSINESS, DOT_OML).toString();

    /**
     * 树形视图
     */
    public final static String TREE_VIEW = "tree";

    /**
     * 业务结构图视图
     */
    public final static String PLAN_VIEW = "plan";

    /**
     * 平铺分类展示视图
     */
    public final static String TILE_VIEW = "tile";

    /**
     * 也是树形，但只展示到场景，且场景间为列表
     */
    public static final String BLOCK_VIEW = "block";

    /**
     * classpath地址
     */
    public final static String CLASSPATH_PATH = "classpath:";

    /**
     * 文件模板存放的目录
     */
    public final static String TEMPLATE_CLASSPATH = CLASSPATH_PATH + "template/";

    /**
     * 默认图标库
     */
    public static final String ICON_LIBRARY_PATH = CLASSPATH_PATH + "icon/";

    /**
     * 图标说明文件，存储图标文件名，因为jar包中只能通过输入流或Reader来处理
     */
    public static final String ICON_LIBRARY_DESCRIPTION_PATH = ICON_LIBRARY_PATH + "data.txt";

    /**
     * 前端模版文件
     */
    public static final String WEB_CLASSPATH = TEMPLATE_CLASSPATH + "web/";
    /**
     * web下模版
     */
    public static final String LAYOUT_JS = "layout.js";

    public static final String PAGE_NAV_JS = "pageNav.js";

    public static final String GLOBAL_SCSS = "global.scss";

    public static final String MENU_CONFIG_JS = "menuConfig.js";

    public static final String TS_CONFIG_JSON = "tsconfig.json";
    
    /**
     * web-src下模板
     */
    public static final String APP_JS = "app.js";
    public static final String REQUEST_JS = "request.js";
    public static final String SERVER_JS = "server.js";
    /**
     * web-src
     */
    public static final String WEB_SRC_CLASSPATH = WEB_CLASSPATH + "src" + File.separator;
    /**
     * web-public
     */
    public static final String WEB_PUBLIC_CLASSPATH = WEB_CLASSPATH + "public" + File.separator;
    /**
     * public下存储需要放入出码public目录下的内容
     */
    public static final String WEB_PUBLIC_DESCRIPTION__CLASSPATH = WEB_PUBLIC_CLASSPATH + "data.txt";
    /**
     * 存储需要放入出码src目录下的内容
     */
    public static final String WEB_SRC_DESCRIPTION__CLASSPATH = WEB_SRC_CLASSPATH + "data.txt";

    /**
     * biz目录
     */
    public final static String BIZ = "biz";

    /**
     * java目录
     */
    public final static String JAVA = "java";

    /**
     * web目录
     */
    public final static String WEB = "web";
    
    public final static String WEB_SRC = "web" + File.separator + "src";

    /**
     * resources目录
     */
    public final static String RESOURCES = "resources";

    /**
     * src/main/目录
     */
    public final static String BASE_PARENT_FOLDER = "src" + File.separator + "main" + File.separator;

    /**
     * 包含{@link ProjectConstants#BASE_PARENT_FOLDER}的biz目录
     */
    public final static String BIZ_PARENT_FOLDER = BASE_PARENT_FOLDER + BIZ;

    /**
     * 包含{@link ProjectConstants#BASE_PARENT_FOLDER}的java目录
     */
    public final static String JAVA_PARENT_FOLDER = BASE_PARENT_FOLDER + JAVA;

    /**
     * 存放域/子域信息的文件名字
     */
    public final static String DOMAIN_FILENAME = "domain.domn.info";

    /**
     * 域文件在项目中的相对地址
     */
    public final static String DOMAIN_BIZ_PARENT_FOLDER_PATH = Paths.get(BIZ_PARENT_FOLDER, DOMAIN_FILENAME).toString();

    /**
     * 工程的tmp文件夹
     */
    public final static String TMP_DIR = "tmp";

    /**
     * 临时文件后缀
     */
    public final static String DOT_TMP = ".tmp";

    /**
     * 场景文件后缀
     */
    public final static String SUFFIX_SCEN_INFO = ".scen.info";

    /**
     * 场景单元文件后缀
     */
    public final static String SUFFIX_UNIT_INFO = ".unit.info";

    /**
     * 页面文件后缀
     */
    public static final String SUFFIX_PAGE_INFO = ".page.info";

    /**
     * 页面逻辑流文件后缀
     */
    public static final String SUFFIX_PFLO_INFO = ".pflo.info";

    /**
     * 角色对象文件后缀
     */
    public final static String SUFFIX_ROLE_INFO = ".role.info";

    /**
     * 数据对象文件后缀
     */
    public final static String SUFFIX_DATA_INFO = ".data.info";

    public final static String SUFFIX_SERVICE_INFO = ".serv.info";


    public final static String PROJECT_GIT_FOLDER = ".git";


    /**
     * 首次提交的日志记录
     */
    public final static String FIRST_COMMIT_VALUE = "first commit";

    /**
     * 对象目录名字
     */
    public static final String OBJECT_DIR = "object";

    /**
     * 导出的包后缀
     */
    public final static String SUFFIX_HPK = ".hpk";

    /**
     * 出码临时文件后缀
     */
    public static final String SUFFIX_JSON = ".json";

    /**
     * 工程信息存储文件.project
     */
    public final static String DOT_PROJECT = ".project";

    /**
     * 场景 scene
     */
    public final static String SCENE = "scene";

    /**
     * 场景单元
     */
    public final static String SCENE_UNIT = "sceneUnit";

    /**
     * 页面
     */
    public final static String PAGE = "page";

    /**
     * 页面逻辑流
     */
    public final static String PAGE_FLOW = "pageFlow";

    /**
     * 场景物质编码的前缀
     */
    public final static String SCENE_CODE_PREFIX_CJ = "CJ";


    /**
     * 场景单元物质编码的前缀
     */
    public final static String SCENE_UNIT_CODE_PREFIX_DY = "DY";

    /**
     * 页面物质编码的前缀
     */
    public final static String PAGE_CODE_PREFIX_PG = "PG";

    /**
     * 页面逻辑流物质编码的前缀
     */
    public final static String PAGE_FLOW_CODE_PREFIX_PL = "PL";

    /**
     * 构件物质编码的前缀
     */
    public final static String COMPONENT_CODE_PREFIX_CP = "CP";

    /**
     * 业务逻辑流物质编码的前缀
     */
    public final static String BIZ_FLOW_CODE_PREFIX_BL = "BL";

    /**
     * 域物质编码的前缀
     */
    public final static String DOMAIN_CODE_PREFIX_YW = "YW";

    /**
     * 子域物质编码的前缀
     */
    public final static String SUB_DOMAIN_CODE_PREFIX_ZY = "ZY";

    /**
     * 对象物质编码的前缀
     */
    public final static String OBJECT_CODE_PREFIX_DX = "DX";

    /**
     * 角色对象物质编码的前缀
     */
    public final static String ROLE_CODE_PREFIX_DX_R = "DX.R";

    /**
     * 数据对象物质编码的前缀
     */
    public final static String DATA_CODE_PREFIX_DX_D = "DX.D";

    /**
     * 角色对象物质编码的前缀
     */
    public final static String SERVICE_CODE_PREFIX_DX_V = "DX.V";

    /**
     * 26位大写英文字母
     */
    public final static String CAPITAL_LETTER_26 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    /**
     * pm系统的系统名字
     */
    public final static String APP_NAME_PM = "PM";

    /**
     * 基础服务-系统的系统名字
     */
    public final static String APP_NAME_BASE_SERVICE = "BASE-SERVICE";

    /**
     * 任务面板-系统的系统名字
     */
    public final static String APP_NAME_TASK_PANEL = "TASK-PANEL";

}

