package com.sunsheen.mom.generate.constants;

import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.generate.pojo.enums.ProjectTypeEnums;

import java.io.File;
import java.nio.file.Paths;

/**
 * 关于工程目录的常量数据信息
 */
public class ProjectConstants {
	
	public static final String CREATE_TIME = "createTime";

	/**
	 * 工程模式-领域工程
	 */
	public static final String PROJECT_MODE_DOMAIN = "domain";

	/**
	 * 工程模式-基础工程
	 */
	public static final String PROJECT_MODE_BASE = "base";
	/**
	 * 后端工程模式-基础工程
	 */
	public static final String PROJECT_BACKEND_MODE_BASE = "backend-" + PROJECT_MODE_BASE;

    /**
     * 工程模式-在一个git仓库的工程
     */
    public static final String PROJECT_MODE_CONFORMITY = "conformity";
    /**
     * 工程模式-在一个git仓库的工程
     */
    public static final String PROJECT_MODE_CONFORMITY_LOCAL = "local-conformity";
	/**
	 * 工程模式-二次开发历史工程
	 */
	public static final String PROJECT_MODE_HISTORY = "history";

	/**
	 * 工程模式-pro端工程
	 */
	public static final String PROJECT_MODE_PRO = "pro";

	/**
	 * 工程模式-本地工程,不关联git和jenkins的工程
	 */
	public static final String LOCAL_MODE_BASE = "local";
	/**
	 * 后端工程模式-本地工程,不关联git和jenkins的工程
	 */
	public static final String LOCAL_BACKEND_MODE_BASE = "backend-" + LOCAL_MODE_BASE;

	/**
	 * 工程的.business目录
	 */
	public static final String DOT_BUSINESS = ".business";

	/**
	 * java启动类的名字
	 */
	public static final String BOOTSTRAP_JAVA = "Bootstrap.java";
	/**
	 * 前端资源访问配置文件
	 */
	public static final String VIEWS_CONFIG_JS = "config.ts";

	/**
	 * application.yml文件名
	 */
	public static final String APPLICATION_YML = "application.yml";

	/**
	 * 工程模板project.json
	 */
	public static final String PROJECT_JSON = "project.json";
	/**
	 * 后端工程模板project.json
	 */
	public static final String PROJECT_BACKEND_JSON = "project-backend.json";

	/**
	 * jenkins.xml模板文件名字
	 */
	public static final String JENKINS_XML = "jenkins.xml";

	/**
	 * default-create-definition.json模板文件名字
	 */
	public static final String DEFAULT_CREATE_DEFINITION_JSON = "default-create-definition.json";
	
	public static final String DEFAULT_NODE_PARAMS_JSON = "default-node-config-params.json";

	/**
	 * jenkins-component.xml模板文件名字,此模板用于创建部署maven私服的jenkins作业流程
	 */
	public static final String JENKINS_COMPONENT_XML = "jenkins-component.xml";

	/**
	 * pom.xml文件名字
	 */
	public static final String POM_XML = "pom.xml";

	/**
	 * 工程.oml文件
	 */
	public static final String DOT_OML = ".oml";

	public static final String DOT_PML = ".pml";

	public static final String DOT_COMPONENT = ".component";

	/**
	 * 工程中.oml的相对路径
	 */
	public static final String DOT_OML_RELATIVE_PATH = Paths.get(DOT_BUSINESS, DOT_OML).toString();

	public static final String DOT_PML_RELATIVE_PATH = Paths.get(DOT_BUSINESS, DOT_PML).toString();

	/**
	 * 树形视图
	 */
	public static final String TREE_VIEW = "tree";
	/**
	 * 模块级别
	 */
	public static final String UNIT_VIEW = "unit-view";

	/**
	 * 业务结构图视图
	 */
	public static final String PLAN_VIEW = "plan";

	/**
	 * 平铺分类展示视图
	 */
	public static final String TILE_VIEW = "tile";

	/**
	 * 也是树形，但只展示到场景，且场景间为列表
	 */
	public static final String BLOCK_VIEW = "block";

	/**
	 * classpath地址
	 */
	public static final String CLASSPATH_PATH = "classpath:";

	/**
	 * 文件模板存放的目录
	 */
	public static final String TEMPLATE_CLASSPATH = CLASSPATH_PATH + "template/";
	/**
	 * 默认域文件存放的文件
	 */
	public static final String DOMAIN_TEMPLATE_CLASSPATH = TEMPLATE_CLASSPATH + "domain.domn.info";
	/**
	 * 后端文件模板存放的目录
	 */
	public static final String BACKEND_TEMPLATE_CLASSPATH = TEMPLATE_CLASSPATH + "backend/";
	
	public static final String PM_TEMPLATE_CLASSPATH = TEMPLATE_CLASSPATH + "pm/";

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

	public static final String BLANK_PAGE_INFO = "blank.page.info";

	/**
	 * biz/system目录下描述文件
	 */
	public static final String SYSTEM_JSON = "system.json";

	/**
	 * 登录出码文件策略名
	 */
	public static final String LOGIN_JSON = "login.page.info";
	/**
	 * 主页出码文件策略名
	 */
	public static final String MAIN_JSON = "main.page.info";

	/**
	 * 首字母大写的Login字符串
	 */
	public static final String LOGIN_UPPER_FIRST = "Login";

	/**
	 * 增加的工作流待办页面文件夹
	 */
	public static final String TODO = "Todo";
	public static final String TODO_JS = "index.js";
	/**
	 * web-src
	 */
	public static final String WEB_SRC_CLASSPATH = WEB_CLASSPATH + "src" + File.separator;

	/**
	 * web-pm
	 */
	public static final String WEB_PM_CLASSPATH = WEB_CLASSPATH + "pm" + File.separator;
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
	 * web/pm下说明文件
	 */
	public static final String WEB_PM_DESCRIPTION__CLASSPATH = WEB_PM_CLASSPATH + "data.txt";

	public static final String ASSEMBLE_PREFIX = "hearkenServiceFront.";
	/**
	 * biz目录
	 */
	public static final String BIZ = "biz";

	/**
	 * story目录
	 */
	public static final String STORY = "story";

	public static final String ASSEMBLE = "assemble";

	
	public static final String ENTERPRISE = "enterprise";
	
	public static final String FACTORY = "factory";
	
	public static final String MODEL = "model";
    public static final String VCS = "warehouse";

	public static final String UNIT = "unit";
	
	public static final String FACTORY_OPERATIONS = "factoryOperations";
	
	/**
	 * 场景 scene
	 */
	public static final String SCENE = "scene";

	/**
	 * 场景单元
	 */
	public static final String SCENE_UNIT = "sceneUnit";

	/**
	 * 页面
	 */
	public static final String PAGE = "page";
	
	public static final String DATA_MODEL = "data-model";
	
	public static final String DATA_MODEL_JSON = "data-model-json";

	/**
	 * 页面逻辑流
	 */
	public static final String PAGE_FLOW = "page-flow";

	/**
	 * 服务装配
	 */
	public static final String SERVICE_ASSEMBLE = "service-assemble";
	/**
	 * 工厂业务流程
	 */
	public static final String FACTORY_PROCESS = "factory-process";
	/**
	 * 工厂视图
	 */
	public static final String FACTORY_VIEW= "factory-view";
	/**
	 * 工厂模型
	 */
	public static final String FACTORY_MODEL= "factory-model";
	/**
	 * 工厂流程节点
	 */
	public static final String FACTORY_PROCESS_NODE = "factory-process-node";
	/**
	 * 企业运营管控视图
	 */
	public static final String ENTERPRISE_VIEW= "enterprise-view";
	/**
	 * root-path对应bean名
	 */
	public static final String ROOT_PATH = "rootPath";
	/**
	 * backend-path对应bean名
	 */
	public static final String BACKEND_PATH = "backendPath";
	
	
	/**
	 * java目录
	 */
	public static final String JAVA = "java";

	/**
	 * web目录
	 */
	public static final String WEB = "web";

	public static final String BIZ_SYSTEM = "biz" + File.separator + "system";
	
	public static final String WEB_SRC = "web" + File.separator + "src";
	/**
	 * web/src/pages目录
	 */
	public static final String WEB_SRC_PAGES = "web" + File.separator + "src" + File.separator + "pages";
	
	public static final String WEB_SRC_VIEWS = WEB_SRC + File.separator + "views";

	/**
	 * resources目录
	 */
	public static final String RESOURCES = "resources";

	/**
	 * src/main/目录
	 */
	public static final String BASE_PARENT_FOLDER = "src" + File.separator + "main" + File.separator;

	/**
	 * src/main/biz 包含{@link ProjectConstants#BASE_PARENT_FOLDER}的biz目录
	 */
	public static final String BIZ_PARENT_FOLDER = BASE_PARENT_FOLDER + BIZ + File.separator;

	/**
	 * src/main/biz/factory目录（工厂业务运行）
	 */
	public static final String BIZ_PARENT_FACTORY = BIZ_PARENT_FOLDER + "factory" + File.separator;
	/**
	 * src/main/biz/enterprise目录（企业运营管控）
	 */
	public static final String BIZ_PARENT_ENTERPRISE = BIZ_PARENT_FOLDER + "enterprise" + File.separator;
	/**
	 * src/main/biz/model目录
	 */
	public static final String BIZ_PARENT_MODEL = BIZ_PARENT_FOLDER + "model" + File.separator;
	/**
	 * src/main/biz/unit目录
	 */
	public static final String BIZ_PARENT_UNIT = BIZ_PARENT_FOLDER + "unit" + File.separator;

	/**
	 * src/main/biz/factory/scene目录（工厂业务运行）
	 */
	public static final String FACTORY_SCENE_PARENT_FOLDER = BIZ_PARENT_FACTORY + SCENE + File.separator;
	/**
	 * src/main/biz/factory/pro目录（工厂业务运行）
	 */
	public static final String FACTORY_PRO_PARENT_FOLDER = BIZ_PARENT_FACTORY + "pro" + File.separator;
	/**
	 * src/main/biz/factory/model目录（工厂业务运行）
	 */
	public static final String FACTORY_MODEL_PARENT_FOLDER = BIZ_PARENT_FACTORY + "model" + File.separator;
	/**
	 * src/main/biz/factory/view目录（工厂业务运行）
	 */
	public static final String FACTORY_VIEW_PARENT_FOLDER = BIZ_PARENT_FACTORY + "view" + File.separator;

	/**
	 * 包含{@link ProjectConstants#BASE_PARENT_FOLDER}的java目录
	 */
	public static final String JAVA_PARENT_FOLDER = BASE_PARENT_FOLDER + JAVA;

	/**
	 * biz下的system目录在项目中的相对地址
	 */
	public static final String BIZ_SYSTEM_PARENT_FOLDER = BASE_PARENT_FOLDER + BIZ_SYSTEM;
	
	/**
	 * src/main/web
	 */
	public static final String WEB_PARENT_FOLDER = BASE_PARENT_FOLDER +  WEB;
	/**
	 * web/src/pages目录在项目中的相对地址即src/main/web/src/pages
	 */
	public static final String WEB_SRC_PAGES_PARENT_FOLDER = BASE_PARENT_FOLDER + WEB_SRC_PAGES;
	
	/**
	 * src/main/web/src/views
	 */
	public static final String WEB_SRC_VIEWS_PARENT_FOLDER = BASE_PARENT_FOLDER + WEB_SRC_VIEWS;
	/**
	 * web目录下的public即src/main/web/public
	 */
	public static final String WEB_PUBLIC_PARENT_FOLDER = BASE_PARENT_FOLDER + WEB + File.separator + "public";

	public static final String BIZ_PARENT_STORY = BIZ_PARENT_FOLDER + File.separator + STORY;

	public static final String BIZ_PARENT_ASSEMBLE = BIZ_PARENT_FOLDER + File.separator + ASSEMBLE;

	/**
	 * 域文件在项目中的相对地址
	 */
	public static final String DOMAIN_BIZ_PARENT_FOLDER_PATH = Paths.get(BIZ_PARENT_FOLDER, Constants.DOMAIN_FILENAME)
			.toString();

	/**
	 * 工程的tmp文件夹
	 */
	public static final String TMP_DIR = "tmp";

	public static final String PROJECT_GIT_FOLDER = ".git";

	/**
	 * 首次提交的日志记录
	 */
	public static final String FIRST_COMMIT_VALUE = "first commit";

	/**
	 * 导出的包后缀
	 */
	public static final String SUFFIX_HPK = ".hpk";

	/**
	 * 出码临时文件后缀
	 */
	public static final String SUFFIX_JSON = ".json";

	/**
	 * 工程信息存储文件.project
	 */
	public static final String DOT_PROJECT = ".project";

	/**
	 * 前端存储信息，如：登录页面、主页面、展示方式等等
	 */
	public static final String DOT_WEB = ".web";

	public static final String DOT_LOG = ".log";



	/**
	 * 26位大写英文字母
	 */
	public static final String CAPITAL_LETTER_26 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
	/**
	 * 26位大写英文字母
	 */
	public static final String LOWERCASE_LETTER_26 = "abcdefghijklmnopqrstuvwxyz";

	/**
	 * pm系统的系统名字
	 */
	public static final String APP_NAME_PM = "PM";

	/**
	 * 基础服务-系统的系统名字
	 */
	public static final String APP_NAME_BASE_SERVICE = "BASE-SERVICE";

	/**
	 * 任务面板-系统的系统名字
	 */
	public static final String APP_NAME_TASK_PANEL = "TASK-PANEL";

	/**
	 * 文件桶
	 */
	public final static String BUCKET = "bucket";
	/**
	 * 文件服务器,上下问路径地址
	 */
	public final static String FILE_SERVER_CONTEXT = "file";
	/**
	 * biz目录下的image桶
	 */
	public final static String PROJECT_IMAGE_BUCKET = "image";
	/**
	 * 文件桶下文件夹名
	 */
	public static final String BUCKET_DEFAULT = "default-project-icon";
	/**
	 * 上传的自定义图标桶名
	 */
	public static final String ICON_UPLOAD = "project-icon";
	/**
	 * 默认图标库桶名
	 */
	public static final String ICON_DEFAULT = "default-project-icon";
	/**
	 * 默认图标名
	 */
	public static final String DEFAULT_ICON_NAME = "default";

	/**
	 * topic名称
	 */
	public static final String PROJECT_MANAGER_EXCHANGE_TOPICS = "exchange_topics_project-manager";

	/**
	 * 队列名称
	 */
	public static final String PROJECT_MANAGER_QUEUE = "project-manager";
	
	public static final String MEMORY_LOCK = "memory-lock";

	/**
	 * 工厂模型专业存放目录
	 */
	public static final String FACTORY_SPECIALIZED_DIR = "pro";
	/**
	 * 工厂模型工厂存放目录
	 */
	public static final String FACTORY_DIR = "factory";
	
	/**
	 * 工厂模型域存放目录
	 */
	public static final String FACTORY_REGION_DIR = "region";
	/**
	 * 工厂模型计划存放目录
	 */
	public static final String FACTORY_SCENE_DIR = "scene";
	
	/**
	 * factory/scene
	 */
	public static final String BIZ_FACTORY_SCENE_DIR = "factory" + File.separator + FACTORY_SCENE_DIR;
	/**
	 * 创建工厂模型专业物质编码bean的名称
	 */
	public static final String FACTORY_SPECIALIZED_CODE_BEAN_NAME = "specialized-code";
	/**
	 * 创建工厂模型工厂物质编码bean的名称
	 */
	public static final String FACTORY_VIEW_CODE_BEAN_NAME = "factory-code";

    /**
     * 删除MOM工程策略
     */
    public static final String DELETE_BASE_STRATEGY = "delete-separate";
    /**
     * 删除核格工程策略
     */
    public static final String DELETE_CONFORMITY_STRATEGY = "delete-conformity";
    /**
     * 发布MOM工程策略
     */
    public static final String BASE_PAGE_PUSH = "push-page-separate";
    /**
     * 发布核格工程策略
     */
    public static final String CONFORMITY_PAGE_PUSH = "push-page-conformity";
    /**
     * src/views目录
     */
    public static final String SRC_VIEWS = "src" + File.separator + "views";

    /**
     * 创建场景单元的物资编码bean的名称
     */
    public static final String SCENE_UNIT_CODE_STRATEGY = "scene-unit";
    /**
     * 业务构件的物资编码bean的名称
     */
    public static final String COMPONENT_CODE_STRATEGY = "component";
    /**
     * 创建场景的报表模板
     */
    public static final String SCENE_REORT_TEMPLATE = "/template/scene-report-template.docx";
    /**
     * 创建场景单元的报表模板
     */
    public static final String SCENE_UNIT_REORT_TEMPLATE = "/template/unit-report-template.docx";
}
