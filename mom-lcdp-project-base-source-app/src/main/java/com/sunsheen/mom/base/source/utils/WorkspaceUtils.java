package com.sunsheen.mom.base.source.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.db.Entity;
import cn.hutool.http.HttpStatus;
import com.sunsheen.mom.base.source.exception.GlobalException;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.springframework.beans.factory.annotation.Value;

import java.io.*;
import java.util.List;

/**
 * @author xiangwei
 */
public class WorkspaceUtils {
    private static String returnUrl;
    private static String projectHome;
    @Value("git.returnUrl")
    public void setReturnUrl(String url) {
        returnUrl = url;
    }

    @Value("{project-home}")
    public void setProjectHome(String url) {
        projectHome = url;
    }

    /**
     * 存在直接返回不存在创建
     *
     * @param userName 用户名
     * @return workspace 用户工作目录
     */
    public static String getWorkspace(String userName, String projectName) {
        //分隔符
        String separator = File.separator;
        //用户主目录
        String userHome = System.getProperties().getProperty("user.home");
        if (CharSequenceUtil.isNotEmpty(projectHome)) {
            userHome = projectHome;
        }
        String workspace = userHome + separator + "lowCodeIdea" + separator + userName + separator + projectName;
        File file = new File(workspace);
        if (!file.exists()) {
            FileUtil.mkdir(workspace);
        }
        return workspace;
    }

    /**
     * 获得模块目录
     *
     * @param projectDir 项目路径
     * @param domain     域名称
     * @param subdomain  子域名称
     * @param scenes 场景
     * @return 模块路径
     */
    public static String getModuleDir(String projectDir, String domain, String subdomain,String scenes) {
        //分隔符
        String separator = File.separator;
        if (CharSequenceUtil.isNotEmpty(subdomain) && CharSequenceUtil.isNotEmpty(scenes)) {
            return projectDir + separator + domain + separator + subdomain+separator+scenes;
        }
        return projectDir + separator + domain;
    }

    /**
     * 初始化项目文件夹目录等
     *
     * @param workSpace   工作空间目录
     * @param projectName 项目名称
     * @param username    git用户名
     * @param password    git密码
     * @return 是否初始化成功
     */
    public static Result initProject(String workSpace, String projectName, String username, String password,List<String> cooperation) throws GitAPIException, IOException {
        Result result;
        //分隔符
        String separator = File.separator;
        //创建项目目录
        String projectWorkSpace = workSpace + separator + projectName;
        File file = new File(projectWorkSpace);
        if (!file.exists()) {
            //初始化项目
            result = RepositoryTool.initProject(username, password, projectWorkSpace, projectName, returnUrl, "项目创建", true,cooperation);
        } else {
            return new Result(HttpStatus.HTTP_INTERNAL_ERROR, "项目名已存在", null);
        }
        //创建项目配置文件
        FileUtil.mkdir(projectWorkSpace + separator + "project.config");
        //创建项目根目录
        FileUtil.mkdir(projectWorkSpace + separator + "domain");
        return result;
    }

    /**
     * 查找bean对象
     *
     * @param beanName    实体名
     * @param projectPath 项目目录
     * @return 实体对象
     */
    public static Entity findBean(String beanName, String projectPath) {
        FileFilter fileFilter = pathname -> pathname.isFile() && pathname.getName().equals(beanName + ".eix");
        List<File> fileList = FileUtil.loopFiles(projectPath, fileFilter);
        Entity entity = null;
        if (CollUtil.isNotEmpty(fileList)) {
            try {
                FileInputStream fis = new FileInputStream(fileList.get(0).getPath());
                ObjectInputStream ojs = getObjectInputStream(fis);
                assert ojs != null;
                entity = (Entity) ojs.readObject();
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
                throw new GlobalException(e.getCause().getMessage());
            }

        }
        return entity;
    }

    /**
     * 获得 ObjectInputStream对象
     *
     * @param fis FileInputStream
     * @return ObjectInputStream
     */
    public static ObjectInputStream getObjectInputStream(FileInputStream fis) throws IOException {
        ObjectInputStream obis = null;
        try (ObjectInputStream ojs = new ObjectInputStream(fis)) {
            obis = ojs;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return obis;
    }

    /**
     * @param projectPath 项目路径 （用户工作空间/项目名）
     * @param projectName 项目名
     * @param username    git用户名
     * @param password    git密码
     * @return
     */
    public static Result delLocalAndRemoteProject(String projectPath, String projectName, String username, String password) {
        return RepositoryTool.delRepository(projectPath, projectName, username, password);
    }
}
