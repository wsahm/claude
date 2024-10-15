package com.sunsheen.mom.generate.constants;

/**
 * 出码相关常量
 *
 * @author zhengfan
 */
public class WebConstants {
	
	public static final String PUBLIC = "public";

    public static final String TODO_PATH = "todoPage";

    public static final String MAIN_PATH = "/";

    public static final String LOGIN_PATH = "/login";

    public static final String PATH = "/";

    public static final String DEFAULT_MAIN_COMPONENT = "BasicLayout";

    public static final String TODO_COMPONENT = "Todo";

    public static final String TODO_IMPORT = "import " + TODO_COMPONENT + " from '@/pages/" + TODO_COMPONENT + "';\n";

    public static final String PAGE_VERSION_DEFAULT = "1.0.0";

    /**
     * 为出码时需要处理的一些文件
     */
    public static final String MAIN_PAGE_INFO = "Main/index.jsx";

    public static final String LOGIN_PAGE_INFO = "Login/index.jsx";

    public static final String ROUTER_JS = "routes.js";

    public static final String PAGE_NAV_JS = "src/layouts/BasicLayout/components/PageNav/index.jsx";

    public static final String MENU_CONFIG = "menuConfig.js";

    public static final String BASE_COMPONENT_JS = "src/layouts/BasicLayout/index.jsx";

    public static final String TS_CONFIG_JS = "tsconfig.json";

    public static final String PACKAGE_JSON = "package.json";

    public static final String BUILD_JSON = "build.json";

    public static final String GLOBAL_SCSS = "global.scss";

    public static final String DELETE_FILE = "delete_file";

    /**
     * 首字母大写的Main，默认主页
     */
    public static final String MAIN_UPPER_FIRST = "Main";

    /**
     * 首字母大写的Login字符串，默认登录页
     */
    public static final String LOGIN_UPPER_FIRST = "Login";

}


