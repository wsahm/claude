/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.output;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.constants.WebConstants;
import com.sunsheen.mom.generate.pojo.dto.project.web.ReactRouterDto;
import com.sunsheen.mom.generate.pojo.dto.project.web.WebConfigDto;
import com.sunsheen.mom.generate.pojo.dto.project.web.WebRouterConfigDto;
import com.sunsheen.mom.generate.pojo.enums.web.DisplayEnums;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.OutputCodeStrategy;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.json.JSONUtil;

/**
 * @author zhengfan
 * @date 2024年4月18日
 */
@Service(WebConstants.ROUTER_JS)
public class RouterStrategyImpl implements OutputCodeStrategy {

    private final String rootPath;

    public RouterStrategyImpl(GlobalProperties globalProperties) {
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public void recompile(String projectName, File file, MultiValueMap<String, String> pagePathMap) {
        dealRouterConfigFile(file, projectName);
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
        File webFile = Paths.get(rootPath, projectName, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_WEB)
                .toFile();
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

    private void dealRouterWithMulti(List<ReactRouterDto> data, WebConfigDto webConfigDto) {
        // 子路由抽取出来
        List<ReactRouterDto> multi = new ArrayList<>();
        ReactRouterDto main = new ReactRouterDto();
        for (ReactRouterDto item : data) {
            if (!WebConstants.DEFAULT_MAIN_COMPONENT.equals(item.getComponent())) {
                continue;
            }
            if (WebConstants.MAIN_PATH.equals(item.getPath())) {
                String mainPageCode = webConfigDto.getMain();
                if (CharSequenceUtil.isNotEmpty(mainPageCode)) {
                    item.setComponent(mainPageCode);
                }
                main = item;
            }
            List<ReactRouterDto> children = Optional.of(item.getChildren()).orElse(new ArrayList<>());
            Iterator<ReactRouterDto> iterator = children.iterator();
            while (iterator.hasNext()) {
                ReactRouterDto child = iterator.next();
                if (WebConstants.LOGIN_PATH.equals(child.getPath())
                        && (webConfigDto != null && CharSequenceUtil.isNotEmpty(webConfigDto.getLogin())
                        && !ProjectConstants.LOGIN_JSON.equals(webConfigDto.getLogin()))) {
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
            if (WebConstants.MAIN_PATH.equals(item.getPath())
                    && (webConfigDto != null && CharSequenceUtil.isNotEmpty(webConfigDto.getMain()))) {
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
                login = child;
                if (webConfigDto != null && CharSequenceUtil.isNotEmpty(webConfigDto.getLogin())
                        && !ProjectConstants.LOGIN_JSON.equals(webConfigDto.getLogin())) {
                    login.setComponent(webConfigDto.getLogin());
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
     * @param data，只能取到多页面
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
        // 兼容单页面形式
        List<ReactRouterDto> tmp = convertReactRouter(data);
        // 或者直接循环取值，.分隔，再首字母大写小写其他字母合并
        ReactRouterDto login = null;
        ReactRouterDto main = null;
        String loginComponet = null;
        String mainComponet = null;
        // 一个循环完成，效率更高
        for (ReactRouterDto item : tmp) {
            String path = item.getPath();
            if (!loginIsEmpty) {
                WebRouterConfigDto webRouterConfigDto = adjust(item, loginCode, path, loginComponet, login,
                        WebConstants.LOGIN_PATH);
                loginComponet = webRouterConfigDto.getComponent();
                login = webRouterConfigDto.getReactRouterDto();
                loginIsEmpty = webRouterConfigDto.isEmpty();
            }
            if (!mainIsEmpty) {
                WebRouterConfigDto webRouterConfigDto = adjust(item, mainCode, path, mainComponet, main,
                        WebConstants.MAIN_PATH);
                mainComponet = webRouterConfigDto.getComponent();
                main = webRouterConfigDto.getReactRouterDto();
                mainIsEmpty = webRouterConfigDto.isEmpty();
            } else {
                break;
            }
        }
    }

    /**
     * @param data
     */
    private List<ReactRouterDto> convertReactRouter(List<ReactRouterDto> data) {
        if (CollUtil.isEmpty(data)) {
            return Collections.emptyList();
        }
        List<ReactRouterDto> result = new ArrayList<>();
        for (ReactRouterDto item : data) {
            result.add(item);
            result.addAll(convertReactRouter(item.getChildren()));
        }
        return result;

    }

    private WebRouterConfigDto adjust(ReactRouterDto item, String code, String path, String componet,
                                      ReactRouterDto dst, String dstPath) {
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

}
