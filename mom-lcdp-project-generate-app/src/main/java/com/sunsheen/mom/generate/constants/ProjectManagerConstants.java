package com.sunsheen.mom.generate.constants;

import java.io.File;

/**
 * 关于工程目录的常量数据信息
 */
public class ProjectManagerConstants {


    public final static String DOT_BUSINESS = ".business";

    public final static String DOT_IML = ".iml";

    public final static String CLASSPATH_PATH = "classpath:";

    public final static String PROJECT_CLASSPATH_PATH = CLASSPATH_PATH + "project/";
    /**
     * 默认图标库
     */
    public static final String ICON_LIBRARY_PATH = PROJECT_CLASSPATH_PATH + "icon/";
    /**
     * 图标说明文件，存储图标文件名，因为jar包中只能通过输入流或Reader来处理
     */
    public static final String ICON_LIBRARY_DESCRIPTION_PATH = ICON_LIBRARY_PATH + "data.txt";

    public final static String SCENE_JONS_PATH = ProjectManagerConstants.PROJECT_CLASSPATH_PATH + "scene.json";
    public final static String SCENE_UNIT_JONS_PATH = ProjectManagerConstants.PROJECT_CLASSPATH_PATH + "scene_unit.json";

    public final static String JENKINS_CLASSPATH_PATH = CLASSPATH_PATH + "jenkins/";

    public final static String POM_XML_VALUE = "pom.xml";

    public final static String BOOTSTRAP_JAVA_VALUE = "Bootstrap.java";

    public final static String APPLICATION_YML_VALUE = "application.yml";

    public final static String BIZ = "biz";

    public final static String JAVA = "java";

    public final static String REACT = "react";

    public final static String WEB = "web";

    public final static String BASE_PARENT_FOLDER = "src" + File.separator + "main" + File.separator;

    public final static String BIZ_PARENT_FOLDER = BASE_PARENT_FOLDER + BIZ;
    
    public final static String BIZ_TRAGET_PARENT_FOLDER = BASE_PARENT_FOLDER + "biz_target";

    public final static String SAVE_TMP_DIR = "tmp";

    public final static String SUFFIX_SCEN_CFG = ".scen.cfg";

    public final static String SUFFIX_SCEN_INFO = ".scen.info";

    public final static String SUFFIX_SCEN_IML = ".scen.iml";
    
    public final static String SUFFIX_SCEN_OML = ".scen.iml";

    public final static String SUFFIX_UNIT_CFG = ".unit.cfg";

    public final static String SUFFIX_UNIT_INFO = ".unit.info";

    public final static String SUFFIX_UNIT_IML = ".unit.iml";
    
    public final static String SUFFIX_UNIT_OML = ".unit.oml";

    public final static String SUFFIX_ROLE_INFO = ".role.info";

    public final static String SUFFIX_DATA_INFO = ".data.info";

    public final static String SUFFIX_IN_SERVICE_INFO = ".iser.info";

    public final static String SUFFIX_OUT_SERVICE_INFO = ".oser.info";

    public final static String PROJECT_GIT_FOLDER = ".git";

    public static final String COMMIT_HISTORY_LOG = "commit-history.log";
    
    public static final String SUFFIX_COMMIT_LOG = ".commit.log";

    public final static String SUFFIX_DOMN_INFO = ".domn.info";

}

