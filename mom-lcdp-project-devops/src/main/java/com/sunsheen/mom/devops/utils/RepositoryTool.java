package com.sunsheen.mom.devops.utils;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import com.sunsheen.mom.devops.exception.GlobalException;
import org.apache.commons.io.FileUtils;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.lib.StoredConfig;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.eclipse.jgit.transport.RefSpec;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author xiangwei
 */
@Component
public class RepositoryTool {
    private static String repositoryBaseUrl;
    private static String collaboratorsPermission;

    @Value("${git.repositoryBaseUrl}")
    public void setRepositoryBaseUrl(String baseUrl) {
        repositoryBaseUrl = baseUrl;
    }

    @Value("git.collaboratorsPermission")
    public void setPermission(String permission) {
        collaboratorsPermission = permission;
    }

    /**
     * 项目第一次提交
     *
     * @param cloneUrl  远程地址
     * @param localPath 本地项目路径
     * @param username  用户名
     * @param password  密码
     */
    public static void initCommitAll(String cloneUrl, String localPath, String username, String password) {
        try (Git git = Git.open(new File(localPath))) {
            git.add().addFilepattern(".").call();
            //提交
            git.commit().setMessage("初始化提交").call();
            //推送
            RefSpec refSpec = new RefSpec("master");
            git.push().setCredentialsProvider(new UsernamePasswordCredentialsProvider(username, password)).setRemote(cloneUrl).setRefSpecs(refSpec).call();

        } catch (Exception e) {
            e.printStackTrace();

        }
    }

    /**
     * 初始化项目创建.git文件
     *
     * @param localPath 本地项目路径
     * @throws GitAPIException
     */
    public static void init(String localPath) throws GitAPIException {
        // run the init-call
        File dir = new File(localPath);
        Git.init()
                .setDirectory(dir)
                .call();
    }

    public static Result getToken(String username, String password) {
        Map<String, Object> params = new HashMap<>(2);
        params.put("name", username);
        String url = repositoryBaseUrl + "/" + "users/+" + username + "/tokens";
        String basic = username + ":" + password;
        String encoding = Base64.encode(basic.getBytes(StandardCharsets.UTF_8));
        HttpResponse result = HttpRequest.post(url)
                //设置请求头
                .header("Content-Type", "application/json")
                .header("Authorization", String.format("Basic %s", encoding))
                //传输参数
                .body(new JSONObject(params).toString())
                .execute();
        int statusCode = result.getStatus();
        String ret = result.body();
        if (statusCode != HttpStatus.HTTP_CREATED) {
            return new Result(statusCode, "用户名不存在或密码错误", ret);
        }
        Map<String, Object> resultMap = Convert.toMap(String.class, Object.class, new JSONObject(ret));
        return new Result(HttpStatus.HTTP_CREATED, "获取成功", resultMap.get("sha1").toString());
    }

    /**
     * 添加用户
     *
     * @param username 要添加的用户名
     * @param password 要添加用户的密码
     * @param token    仓库权限token
     * @param email    邮箱
     * @return
     */
    public static Result registerUser(String username, String password, String token, String email) {
        String url = repositoryBaseUrl + "/admin/users/?token=" + token;
        Map<String, Object> params = new HashMap<>();
        params.put("username", username);
        params.put("password", password);
        params.put("email", email);
        params.put("send_notify", false);
        HttpResponse result = HttpRequest.post(url)
                //设置请求头
                .header("Content-Type", "application/json")
                //传输参数
                .body(new JSONObject(params).toString())
                .execute();
        int statusCode = result.getStatus();
        String ret = result.body();
        if (statusCode == HttpStatus.HTTP_CREATED) {
            JSONConfig jsonConfig = JSONConfig.create().setIgnoreNullValue(true);
            return new Result(HttpStatus.HTTP_CREATED, "创建用户成功", new JSONObject(ret, jsonConfig).toString());
        }
        return new Result(statusCode, ret, null);
    }

    /**
     * @param username    要修改的用户名
     * @param newPassword 要修改的密码
     * @param token
     * @return
     */
    public static Result editGitPassword(String username, String newPassword, String email, String token) {
        String url = repositoryBaseUrl + "/admin/users/" + username + "/?token=" + token;
        Map<String, Object> params = new HashMap<>();
        params.put("login_name", username);
        params.put("full_name", username);
        params.put("password", newPassword);
        params.put("email", email);
        HttpResponse result = HttpRequest.patch(url)
                //设置请求头
                .header("Content-Type", "application/json")
                //传输参数
                .body(new JSONObject(params).toString())
                .execute();
        int statusCode = result.getStatus();
        String ret = result.body();
        if (statusCode == HttpStatus.HTTP_OK) {
            JSONConfig jsonConfig = JSONConfig.create().setIgnoreNullValue(true);
            return new Result(HttpStatus.HTTP_CREATED, "修改密码成功", new JSONObject(ret, jsonConfig).toString());
        }
        return new Result(statusCode, ret, null);
    }

    /**
     * 删除用户账号
     *
     * @param username 用户名
     * @param token
     * @return
     */
    public static Result deleteGitUser(String username, String token) {
        String url = repositoryBaseUrl + "/admin/users/" + username + "/?token=" + token;
        HttpResponse result = HttpRequest.delete(url)
                //设置请求头
                .header("Content-Type", "application/json")
                //传输参数
                .execute();
        int statusCode = result.getStatus();
        if (statusCode == HttpStatus.HTTP_NO_CONTENT) {
            return new Result(HttpStatus.HTTP_CREATED, "删除成功", null);
        }
        return new Result(HttpStatus.HTTP_INTERNAL_ERROR, "删除失败", null);
    }


    /**
     * m
     * 创建仓库
     *
     * @param projectName 项目名
     * @param token       用户token
     * @param description 描述
     * @param pri         是否私有
     */
    public Result createRepositories(String projectName, String token, String description, Boolean pri) {

        if (CharSequenceUtil.isEmpty(projectName)) {
            return new Result(HttpStatus.HTTP_NOT_FOUND, "参数不能为空", null);
        }
        String url = repositoryBaseUrl + "/user/repos/?token=" + token;
        Map<String, Object> params = new HashMap<>(7);
        params.put("name", projectName);
        if (description != null) {
            params.put("description", description);
        }
        if (pri != null) {
            params.put("private", pri);
        }
/*        if (autoInit != null) {
            params.put("auto_init", autoInit);
        }
        if (gitignores != null) {
            params.put("gitignores", gitignores);
        }
        if (license != null) {
            params.put("license", license);
        }
        if (readme != null) {
            params.put("readme", readme);
        }*/
        HttpResponse result = HttpRequest.post(url)
                //设置请求头
                .header("Content-Type", "application/json")
                //传输参数
                .body(new JSONObject(params).toString())
                .execute();
        int statusCode = result.getStatus();
        String ret = result.body();
        if (statusCode == HttpStatus.HTTP_CREATED) {
            JSONConfig jsonConfig = JSONConfig.create().setIgnoreNullValue(true);
            return new Result(HttpStatus.HTTP_CREATED, "创建仓库成功", new JSONObject(ret, jsonConfig).toString());
        }
        return new Result(statusCode, ret, null);
    }


    /**
     * 创建监听仓库的事件
     * events 事件名
     * rename 仓库名
     * active 是否立即生效 默认false
     */
    public static Result createHooksEvent(String username, String rename, List<String> events, Boolean active, String returnUrl, String token) {
        if (CharSequenceUtil.isEmpty(token)) {
            return new Result(HttpStatus.HTTP_NOT_FOUND, "token不能为空", null);
        }
        if (CollUtil.isEmpty(events)) {
            return new Result(HttpStatus.HTTP_NOT_FOUND, "events不能为空", null);
        }
        if (CharSequenceUtil.isEmpty(rename)) {
            return new Result(HttpStatus.HTTP_NOT_FOUND, "rename不能为空", null);
        }
        String url = repositoryBaseUrl + "/repos/" + username + "/" + rename + "/hooks?token=" + token;
        Map<String, Object> params = new HashMap<>(4);
        params.put("type", "gogs");
        Map<String, Object> config = new HashMap<>(2);
        config.put("url", returnUrl);
        config.put("content_type", "json");
        params.put("config", config);
        params.put("events", events);
        params.put("active", active);
        HttpResponse result = HttpRequest.post(url)
                //设置请求头
                .header("Content-Type", "application/json")
                //传输参数
                .body(new JSONObject(params).toString())
                .execute();
        int statusCode = result.getStatus();
        String ret = result.body();
        if (statusCode == HttpStatus.HTTP_CREATED) {
            return new Result(statusCode, "创建事件成功", ret);
        } else {
            return new Result(statusCode, ret, null);
        }
    }


    /**
     * @param username    授予权限用户名
     * @param projectName 仓库名/项目名
     * @param permission  权限类型   read, write and admin
     */
    public static Result addCollaborator(String username, String name, String projectName, String permission, String token) {
        if (CharSequenceUtil.isEmpty(username) || CharSequenceUtil.isEmpty(projectName) || CharSequenceUtil.isEmpty(permission) || CharSequenceUtil.isEmpty(token) || CharSequenceUtil.isEmpty(repositoryBaseUrl)) {
            return new Result(HttpStatus.HTTP_CREATED, "所有参数都不能为空", null);
        }
        String url = repositoryBaseUrl + "/repos/" + username + "/" + projectName + "/collaborators/" + name + "?token=" + token;
        Map<String, Object> params = new HashMap<>(1);
        params.put("permission", permission);
        HttpResponse result = HttpRequest.put(url).body(new JSONObject(params).toString()).execute();
        int statusCode = result.getStatus();
        String ret = result.body();
        if (statusCode == HttpStatus.HTTP_CREATED) {
            return new Result(statusCode, "授权用户成功", ret);
        }
        return new Result(statusCode, ret, null);
    }

    public static Result removeCollaborator(String username, String projectName, String token) {
        String url = repositoryBaseUrl + "/repos/" + username + "/" + projectName + "/collaborators/" + collaboratorsPermission + "?token=" + token;
        Map<String, Object> params = new HashMap<>(1);
        HttpResponse result = HttpRequest.delete(url).body(new JSONObject(params).toString()).execute();
        int statusCode = result.getStatus();
        String ret = result.body();
        if (statusCode == HttpStatus.HTTP_OK) {
            return new Result(statusCode, "移除项目成功", ret);
        }
        return new Result(statusCode, ret, null);
    }

    /**
     * username 用户名
     * password 密码
     * localPath 本地项目文件夹地址
     * projectName 项目名
     * returnUrl 事件推送地址
     * desc 描述
     * private 是否私有
     * cooperation 协作者
     */
    public static Result initProject(String username, String password, String localPath, String projectName, String returnUrl, String desc, Boolean pri, List<String> cooperation) throws IOException, GitAPIException {
        RepositoryTool repositoryTool = new RepositoryTool();
        //获取当前项目路径
        //首先清除.git文件
        String separator = File.separator;
        FileUtil.del(localPath + separator + ".git");
        //根据用户名密码获取git仓库token
        Result result1 = RepositoryTool.getToken(username, password);
        if (result1.getCode() != HttpStatus.HTTP_CREATED) {
            return new Result(result1.getCode(), "初始化仓库失败", result1.getData());
        }
        String token = result1.getData().toString();
        if (projectName == null || CharSequenceUtil.isEmpty(username) || CharSequenceUtil.isEmpty(password) || CharSequenceUtil.isEmpty(repositoryBaseUrl)) {
            return new Result(HttpStatus.HTTP_NOT_FOUND, "参数不能为空", null);
        }
        if (CharSequenceUtil.isEmpty(token)) {
            return new Result(HttpStatus.HTTP_NOT_FOUND, "用户名不存在或密码错误", null);
        }
        //创建仓库
        Result res = repositoryTool.createRepositories(projectName, token, desc, pri);
        if (res.getCode() != HttpStatus.HTTP_CREATED && res.getCode() != HttpStatus.HTTP_NO_CONTENT) {
            return res;
        }
        Map<String, Object> resMap = Convert.toMap(String.class, Object.class, new JSONObject(res.getData()));
        if (resMap.get("clone_url") == null) {
            return new Result(HttpStatus.HTTP_NOT_FOUND, "存储库已存在或者其他问题", null);
        }
        //添加默认协作者
        Result ret1 = RepositoryTool.addCollaborator(username, username, projectName, collaboratorsPermission, token);
        if (ret1.getCode() != HttpStatus.HTTP_CREATED && ret1.getCode() != HttpStatus.HTTP_NO_CONTENT) {
            return ret1;
        }
/*        //添加协作者
        Result ret2 = RepositoryTool.addCollaborator(username, username, projectName, "write", token);
        if (ret2.getCode() != HttpStatus.HTTP_CREATED && ret2.getCode() != HttpStatus.HTTP_NO_CONTENT) {
            return ret2;
        }*/
        //添加其他协作者
        for (String usernameStr : cooperation) {
            RepositoryTool.addCollaborator(username, usernameStr, projectName, collaboratorsPermission, token);
        }
        //添加钩子
        List<String> strings = new ArrayList<>();
        strings.add("push");
        strings.add("release");
        Result result = RepositoryTool.createHooksEvent(username, projectName, strings, true, returnUrl, token);
        if (result.getCode() != HttpStatus.HTTP_CREATED && result.getCode() != HttpStatus.HTTP_NO_CONTENT) {
            return result;
        }
        String cloneUrl = resMap.get("clone_url").toString();
        //初始化当前项目生成.git文件
        RepositoryTool.init(localPath);
        Repository repository = new FileRepositoryBuilder().readEnvironment().setGitDir(new File(localPath + separator + ".git")).findGitDir().build();
        StoredConfig config = repository.getConfig();
        config.setString("credential", null, "helper", "store");
        config.setString("remote", "origin", "url", cloneUrl);
        config.setString("remote", "origin", "fetch", "+refs/heads/*:refs/remotes/origin/*");
        config.setString("branch", "master", "remote", "remote");
        config.setString("branch", "master", "merge", "refs/heads/master");
        config.setString("user", null, "name", username);
        config.setString("user", null, "user", username);
        config.setString("user", null, "password", password);
        config.setString("user", null, "email", cloneUrl);
        config.save();
        String localUrl = repository.getDirectory().getPath();
        RepositoryTool.initCommitAll(cloneUrl, localUrl, username, password);
        return new Result(HttpStatus.HTTP_OK, "初始化仓库以及git成功", null);
    }

    /**
     * @Author: LQ
     * @Description: 添加协作者
     * @DateTime: 2022/8/15 16:06
     * @Params: [managerAcount, managerPasswd, projectName, cooperators]
     * @return: void
     **/
    public static void addCooperators(String managerAcount, String managerPasswd, String projectName, List<String> cooperators) {
        Result result = RepositoryTool.getToken(managerAcount, managerPasswd);
        String token = result.getData().toString();
        //添加其他协作者
        for (String usernameStr : cooperators) {
            RepositoryTool.addCollaborator(managerAcount, usernameStr, projectName, collaboratorsPermission, token);
        }
    }

    /**
     * 删除本地项目以及远程仓库
     *
     * @param localProjectPath 本地项目目录，注意要具体到项目否则将删除目录下所有文件
     * @param projectName      项目名称
     * @param username         git用户名
     * @param password         git密码
     * @return
     */
    public static Result delRepository(String localProjectPath, String projectName, String username, String password) {
        //删除本地项目
        try {
            FileUtils.deleteDirectory(new File(localProjectPath));
        } catch (IOException e) {
            e.printStackTrace();
            throw new GlobalException(e.getCause().getMessage());
        }
        //根据用户名密码获取git仓库token
        Result result1 = RepositoryTool.getToken(username, password);
        if (result1.getCode() == HttpStatus.HTTP_CREATED) {
            String token = result1.getData().toString();
            String url = repositoryBaseUrl + "/repos/" + username + "/" + projectName + "?token=" + token;
            HttpResponse result = HttpRequest.delete(url).execute();
            int statusCode = result.getStatus();
            String ret = result.body();
            if (statusCode == HttpStatus.HTTP_NO_CONTENT) {
                return new Result(HttpStatus.HTTP_OK, "删除成功", ret);
            } else {
                return new Result(statusCode, "删除失败", ret);
            }
        } else {
            return new Result(HttpStatus.HTTP_INTERNAL_ERROR, "请检查用户名密码", null);
        }

    }

    /**
     * 删除本地项目以及远程仓库
     *
     * @param localProjectPath 本地项目目录，注意要具体到项目否则将删除目录下所有文件
     * @param projectName      项目名称
     * @param username         git用户名
     * @param password         git密码
     * @param onlyDelGitFold   是否只删除git目录
     * @return
     */
    public static Result delRepository(String localProjectPath, String projectName, String username, String password, boolean onlyDelGitFold) {
        //删除本地项目
        try {
            if (onlyDelGitFold) {
                FileUtils.deleteDirectory(new File(localProjectPath + "/.git"));
            } else {
                FileUtils.deleteDirectory(new File(localProjectPath));
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw new GlobalException(e.getCause().getMessage());
        }
        //根据用户名密码获取git仓库token
        Result result1 = RepositoryTool.getToken(username, password);
        if (result1.getCode() == HttpStatus.HTTP_CREATED) {
            String token = result1.getData().toString();
            String url = repositoryBaseUrl + "/repos/" + username + "/" + projectName + "?token=" + token;
            HttpResponse result = HttpRequest.delete(url).execute();
            int statusCode = result.getStatus();
            String ret = result.body();
            if (statusCode == HttpStatus.HTTP_NO_CONTENT) {
                return new Result(HttpStatus.HTTP_OK, "删除成功", ret);
            } else {
                return new Result(statusCode, "删除失败", ret);
            }
        } else {
            return new Result(HttpStatus.HTTP_INTERNAL_ERROR, "请检查用户名密码", null);
        }

    }
}
