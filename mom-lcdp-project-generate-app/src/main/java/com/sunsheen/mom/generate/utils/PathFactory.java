package com.sunsheen.mom.generate.utils;

import cn.hutool.core.util.IdUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.generate.constants.ProjectConstants;

import com.sunsheen.mom.generate.pojo.enums.MrcSceneTypeEnums;

import java.io.File;
import java.nio.file.Paths;

/**
 * 路径构建工厂
 * @author wensong
 */
public class PathFactory {
    /**
     * 获取前端页面根目录
     * @param rootPath
     * @param projectName
     * @return
     */
    public static String getWebProjectWorkPath(String rootPath, String projectName) {
        return getProjectWorkPath(rootPath, projectName) + File.separator + StringFactory.getProjectFrontName(projectName)
                + File.separator + "src" + File.separator + "main" + File.separator + "web";
    }
    /**
     * 存放页面文件夹路径
     * @param rootPath
     * @param projectName
     * @param pageName
     * @return
     */
    public static String getWebProjectPageParentPath(String rootPath, String projectName, String pageName) {
        return getWebProjectWorkPath(rootPath, projectName) + File.separator + "src" + File.separator + "page" + File.separator + pageName;
    }
    /**
     * 存放页面文件路径
     * @param rootPath
     * @param projectName
     * @param pageName
     * @return
     */
    public static String getWebProjectPagePath(String rootPath, String projectName, String pageName) {
        return getWebProjectPageParentPath(rootPath, projectName, pageName) + File.separator + "index.vue";
    }

    /**
     * 存放页面扩展文件路径
     * @param rootPath
     * @param projectName
     * @param pageName
     * @param extendName
     * @return
     */
    public static String getWebProjectPageExtendPath(String rootPath, String projectName, String pageName, String extendName) {
        return getWebProjectPageParentPath(rootPath, projectName, pageName) + File.separator + extendName;
    }

    /**
     * 获取前端工程中的菜单配置文件路径
     * @param rootPath
     * @param projectName
     * @return
     */
    public static String getWebProjectPageMenuConfigPath(String rootPath, String projectName) {
        return getWebProjectWorkPath(rootPath, projectName) + File.separator + "public" + File.separator + "demo" + File.separator + "menu.json";
    }

    /**
     * 获取前端工程中的菜单项相对路径
     * @param pageName
     * @return
     */
    public static String getWebProjectPageMenuItemConfigPath(String pageName) {
        return "page/" + pageName + "/index.vue";
    }

    /**
     * 前端页面访问的url
     * @param url
     * @param projectName
     * @param route
     * @return
     */
    public static String getWebProjectUrl(String url, String projectName, String route) {
        return url + "/" + StringFactory.getProjectFrontName(projectName) + "/#/" + route;
    }

    /**
     * 页面信息文件路径
     * @param rootPath
     * @param projectName
     * @param belong 父级code
     * @param code 页面code
     * @return
     */
    public static String getWebProjectPageInfoPath(String rootPath, String projectName, String belong, String code) {
        return getWebProjectPageDirPath(rootPath, projectName, belong, code) + code + Constants.SUFFIX_PAGE_INFO;
    }
    /**
     * 存放页面信息文件目录
     * @param rootPath
     * @param projectName
     * @param belong 父级code
     * @param code 页面code
     * @return
     */
    public static String getWebProjectPageDirPath(String rootPath, String projectName, String belong, String code) {
        return getProjectWorkPath(rootPath, projectName) + File.separator + StringFactory.getProjectFrontName(projectName) + File.separator +
                ProjectConstants.BIZ_PARENT_UNIT + File.separator + belong +
                File.separator + code + File.separator ;
    }
    /**
     * 页面逻辑流信息文件路径
     * @param rootPath
     * @param projectName
     * @param pagePath 页面code
     * @param code 页面code
     * @param unitCode 业务单元code
     * @return
     */
    public static String getWebProjectPageFlowInfoPath(String rootPath, String projectName, String pagePath, String code, String unitCode) {
        return getProjectWorkPath(rootPath, projectName) + File.separator + StringFactory.getProjectFrontName(projectName) + File.separator +
                ProjectConstants.BIZ_PARENT_UNIT + File.separator + unitCode + File.separator + pagePath +
                File.separator + code + Constants.SUFFIX_PFLO_INFO;
    }

    /**
     * 获取项目工作目录
     * @param rootPath
     * @param projectName
     * @return
     */
    public static String getProjectFrontWork(String rootPath, String projectName) {
        return getProjectWorkPath(rootPath, projectName) + StringFactory.getProjectFrontName(projectName);
    }

    /**
     * 获取项目后端工作目录
     * @param rootPath
     * @param projectName
     * @return
     */
    public static String getProjectBackendWork(String rootPath, String projectName) {
        return getProjectWorkPath(rootPath, projectName) + StringFactory.getProjectBackendName(projectName);
    }
    /**
     * 获取项目后端打包后的target目录
     * @param rootPath
     * @param projectName
     * @return
     */
    public static String getProjectBackendWorkTargetPath(String rootPath, String projectName) {
        return getProjectBackendWork(rootPath, projectName) + File.separator + "target";
    }
    
    public static String getProjectBackendCodePath(String rootPath, String projectName) {
        return getProjectBackendWork(rootPath, projectName) + File.separator + "src/main/java";
    }
    
    public static String getProjectBackendPomFile(String rootPath, String projectName) {
        return getProjectBackendWork(rootPath, projectName) + File.separator + "pom.xml";
    }
    
    public static String getProjectBackendCodeFilePath(String rootPath, String projectName, String className) {
    	String javaFileName = StringFactory.getJavaFileName(className);
		String packageName = "com.sunsheen.mom." + PackageUtil.sanitizePackageName(StringFactory.getProjectBackendName(projectName)) + ".component";
		String packagePath = packageName.replace(".", File.separator);
		return getProjectBackendCodePath(rootPath, projectName) + File.separator + packagePath + File.separator + javaFileName;
    }
    
    
    /**
     * 获取项目后端配置文件路径
     * @param rootPath
     * @param projectName
     * @return
     */
    public static String getProjectBackendConfigPath(String rootPath, String projectName) {
        return getProjectWorkPath(rootPath, projectName) + File.separator + StringFactory.getProjectBackendName(projectName) + File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "application.yml";
    }

    /**
     * 获取项目工作目录
     * @param rootPath
     * @param projectName
     * @return
     */
    public static String getProjectWorkPath(String rootPath, String projectName) {
        return rootPath + File.separator + projectName + File.separator;
    }

    /**
     * 获取项目工厂工作目录
     * @param rootPath
     * @param projectName
     * @return
     */
    public static String getProjectFactoryWork(String rootPath, String projectName) {
        return getProjectFrontWork(rootPath, projectName) + File.separator + ProjectConstants.BASE_PARENT_FOLDER + ProjectConstants.BIZ + File.separator + ProjectConstants.FACTORY;
    }

    /**
     * 获取工厂模型中对于类型文件的存放路径
     * @param rootPath
     * @param projectName
     * @param code
     * @param type
     * @return
     */
    public static String getProjectFactoryFilePath(String rootPath, String projectName, String code, MrcSceneTypeEnums type) {
        return getProjectFactoryWork(rootPath, projectName) + File.separator + type.getDirName() + File.separator + code + File.separator + code + type.getFileSuffix();
    }

    /**
     * 获取工厂模型中业务流程文件的存放路径
     * @param frontWork
     * @param frontName
     * @param parentCode
     * @param code
     * @return
     */
    public static String getProjectFactoryProcessInfoPath(String frontWork, String frontName, String parentCode, String code) {
        return frontWork + File.separator + frontName + File.separator + ProjectConstants.BIZ_PARENT_FACTORY + File.separator + ProjectConstants.FACTORY_DIR
                + File.separator + parentCode + File.separator + code + Constants.SUFFIX_PRO_FAC_PROC_INFO;
    }
    /**
     * 获取工厂模型文件的存放路径
     * @param frontWork
     * @param frontName
     * @param parentCode
     * @param code
     * @return
     */
    public static String getProjectFactoryModelInfoPath(String frontWork, String frontName, String parentCode, String code) {
        return frontWork + File.separator + frontName + File.separator + ProjectConstants.BIZ_PARENT_FACTORY + File.separator + ProjectConstants.FACTORY_DIR
                + File.separator + parentCode + File.separator + code + Constants.SUFFIX_PRO_FAC_MODEL_INFO;
    }
    /**
     * 获取工厂模型文件内容的存放路径
     * @param frontWork
     * @param frontName
     * @param parentCode
     * @param code
     * @return
     */
    public static String getProjectFactoryModelContentPath(String frontWork, String frontName, String parentCode, String code) {
        return frontWork + File.separator + frontName + File.separator + ProjectConstants.BIZ_PARENT_FACTORY + File.separator + ProjectConstants.FACTORY_DIR
                + File.separator + parentCode + File.separator + code + Constants.SUFFIX_PRO_FAC_MODEL_CONTENT_INFO;
    }
    /**
     * 获取工厂模型中工厂视图文件的存放路径
     * @param frontWork
     * @param frontName
     * @param parentCode
     * @param code
     * @return
     */
    public static String getProjectFactoryViewInfoPath(String frontWork, String frontName, String parentCode, String code) {
        return frontWork + File.separator + frontName + File.separator + ProjectConstants.BIZ_PARENT_FACTORY + File.separator + ProjectConstants.FACTORY_DIR
                + File.separator + parentCode + File.separator + code + Constants.SUFFIX_PRO_FAC_VIEW_INFO;
    }

    /**
     * 获取企业运营管控视图文件的存放路径
     * @param frontWork
     * @param frontName
     * @param code
     * @return
     */
    public static String getProjectOperationViewInfoPath(String frontWork, String frontName, String code) {
        return frontWork + File.separator + frontName + File.separator + ProjectConstants.BIZ_PARENT_ENTERPRISE + File.separator + "view"
                + File.separator + code + File.separator + code + Constants.SUFFIX_PRO_ENT_VIEW_INFO;
    }

    /**
     * 场景单元文件夹路径
     * @param rootPath
     * @param projectName
     * @param code
     * @return
     */
    public static String getProjectSceneUnitPath(String rootPath, String projectName, String code) {
    	String frontWork = getProjectFrontWork(rootPath, projectName);
    	return frontWork + File.separator + ProjectConstants.BIZ_PARENT_UNIT + code;
    }
    
    /**
     * 场景单元的info文件的路径
     * @param rootPath
     * @param projectName
     * @param code
     * @return
     */
    public static String getProjectSceneUnitInfoPath(String rootPath, String projectName, String code) {
    	return Paths.get(getProjectSceneUnitPath(rootPath, projectName, code), code + Constants.SUFFIX_UNIT_INFO).toString();
    }

    /**
     * 获取场景的info文件路径
     * @param rootPath
     * @param projectName
     * @param sceneCode
     * @return
     */
    public static String getProjectSceneInfoPath(String rootPath, String projectName, String sceneCode) {
        String frontWork = getProjectFrontWork(rootPath, projectName);
        return frontWork + File.separator + ProjectConstants.FACTORY_SCENE_PARENT_FOLDER + sceneCode + File.separator + sceneCode + Constants.SUFFIX_SCEN_INFO;
    }

    /**
     * 获取临时导航栏文件路径
     * @return
     */
    public static String getTemporaryNavigationFilePath(String rootPath) {
        return rootPath + File.separator + "navigation" + File.separator + "temporary.json";
    }

    /**
     * 获取场景单元临时文件存放路径
     * @param rootPath
     * @param projectName
     * @param code
     * @return
     */
    public static String getProjectSceneUnitTmpPath(String rootPath, String projectName, String code) {
        return getProjectSceneUnitPath(rootPath, projectName, code) + File.separator + "tmp" + File.separator;
    }

    /**
     * 获取场景单元页面临时文件存放路径
     * @param rootPath
     * @param projectName
     * @param code
     * @return
     */
    public static String getProjectSceneUnitPageTmpPath(String rootPath, String projectName, String code) {
        return getProjectSceneUnitTmpPath(rootPath, projectName, code) + File.separator + "page" + File.separator;
    }
    /**
     * 获取场景单元服务装配临时文件存放路径
     * @param rootPath
     * @param projectName
     * @param code
     * @return
     */
    public static String getProjectSceneUnitAssembleTmpPath(String rootPath, String projectName, String code) {
        return getProjectSceneUnitTmpPath(rootPath, projectName, code) + File.separator + "sa" + File.separator;
    }
    /**
     * 获取场景单元数据模型临时文件存放路径
     * @param rootPath
     * @param projectName
     * @param code
     * @return
     */
    public static String getProjectSceneUnitDataModelTmpPath(String rootPath, String projectName, String code) {
        return getProjectSceneUnitTmpPath(rootPath, projectName, code) + File.separator + "model" + File.separator;
    }
    
    /**
     * 获取工程中的model路径
     * @param rootPath
     * @param projectName
     * @return
     */
    public static String getProjectModelPaht(String rootPath, String projectName) {
    	 String frontWork = getProjectFrontWork(rootPath, projectName);
    	 return Paths.get(frontWork, ProjectConstants.BIZ_PARENT_MODEL).toString();
    }
    
    /**
     * 获取数据模型信息文件存放路径
     * @param rootPath
     * @param projectName
     * @param code
     * @return
     */
    public static String getProjectDataModelInfoPath(String rootPath, String projectName, String code) {
        String frontWork = getProjectFrontWork(rootPath, projectName);
        return frontWork + File.separator + ProjectConstants.BIZ_PARENT_MODEL + code + Constants.SUFFIX_DM_INFO;
    }
    /**
     * 获取数据模型信息文件存放路径
     * @param rootPath
     * @param projectName
     * @param code
     * @return
     */
    public static String getProjectDataModelJsonInfoPath(String rootPath, String projectName, String code) {
        String frontWork = getProjectFrontWork(rootPath, projectName);
        return frontWork + File.separator + ProjectConstants.BIZ_PARENT_MODEL + code + Constants.SUFFIX_DM_JSON_INFO;
    }
    /**
     * 获取内外部接口文件路径
     * @param rootPath
     * @param projectName
     * @param code
     * @return
     */
    public static String getProjectDataServiceInfoPath(String rootPath, String projectName, String code) {
        String frontWork = getProjectFrontWork(rootPath, projectName);
        return frontWork + File.separator + ProjectConstants.BIZ_PARENT_MODEL + code + Constants.SUFFIX_SERVICE_INFO;
    }

    /**
     * 获取场景单元作业流临时文件存放路径
     * @param rootPath
     * @param projectName
     * @param code
     * @return
     */
    public static String getProjectSceneUnitTaskTmpPath(String rootPath, String projectName, String code) {
        return getProjectSceneUnitTmpPath(rootPath, projectName, code) + File.separator + "pm" + File.separator;
    }

    /**
     * 后端dm文件存放路径
     * @param rootPath
     * @param projectName
     * @param path 相对路径使用.分隔，例如：src.main
     * @param name
     * @return
     */
    public static String getProjectBackendDataModelPath(String rootPath, String projectName, String path, String name) {
        String realPath = path.replace(".", File.separator);
        return getProjectBackendWork(rootPath, projectName) + File.separator + realPath + File.separator + name ;
    }

    /**
     * 服务装配info文件路径
     * @param rootPath
     * @param projectName
     * @param unitCode
     * @param code
     * @return
     */
    public static String getProjectSceneUnitAssembleInfoPath(String rootPath, String projectName, String unitCode, String code) {
        return getProjectFrontWork(rootPath, projectName) + File.separator + ProjectConstants.BIZ_PARENT_UNIT + unitCode + File.separator + code + File.separator + code + Constants.SUFFIX_SA_INFO;
    }

    /**
     * 获取角色信息文件存放路径
     * @param rootPath
     * @param projectName
     * @param code
     * @return
     */
    public static String getProjectRoleInfoPath(String rootPath, String projectName, String code) {
        return getProjectFrontWork(rootPath, projectName) + File.separator + ProjectConstants.BIZ_PARENT_MODEL + code + Constants.SUFFIX_ROLE_INFO;
    }
    /**
     * 获取服务信息文件存放路径
     * @param rootPath
     * @param projectName
     * @param code
     * @return
     */
    public static String getProjectServiceInfoPath(String rootPath, String projectName, String code) {
        return getProjectFrontWork(rootPath, projectName) + File.separator + ProjectConstants.BIZ_PARENT_MODEL + code + Constants.SUFFIX_SERVICE_INFO;
    }

    /**
     * 获取工程中存储服务装配构件的文件路径
     * @param rootPath
     * @param projectName
     * @return
     */
    public static String getProjectComponentInfoPath(String rootPath, String projectName) {
        return getProjectFrontWork(rootPath, projectName) + File.separator + ProjectConstants.DOT_BUSINESS + File.separator + ProjectConstants.DOT_COMPONENT;
    }

    /**
     * 获取临时文件存放路径
     * @param rootPath
     * @param projectName
     * @param code
     */
    public static String getProjectTmpPath(String rootPath, String projectName, String code) {
        return getProjectWorkPath(rootPath, projectName) + File.separator + ProjectConstants.TMP_DIR + File.separator + code + StrUtil.getPrimaryKey() + File.separator;
    }


    /**
     * 专业 json 文件路径
     * @param rootPath
     * @param projectName
     * @param code
     * @return
     */
    public static String getProjectSpecializedInfoPath(String rootPath, String projectName, String code) {
        return Paths.get(getProjectFrontWork(rootPath, projectName), ProjectConstants.BIZ_PARENT_FACTORY, ProjectConstants.FACTORY_SPECIALIZED_DIR, code, code + Constants.SUFFIX_PRO_INFO).toString();
    }

    /**
     * 工厂 json 文件路径
     * @param rootPath
     * @param projectName
     * @param code
     * @return
     */
    public static String getProjectFactoryInfoPath(String rootPath, String projectName, String code) {
        return Paths.get(getProjectFrontWork(rootPath, projectName), ProjectConstants.BIZ_PARENT_FACTORY, ProjectConstants.FACTORY_DIR, code, code + Constants.SUFFIX_PRO_FAC_INFO).toString();
    }
}
