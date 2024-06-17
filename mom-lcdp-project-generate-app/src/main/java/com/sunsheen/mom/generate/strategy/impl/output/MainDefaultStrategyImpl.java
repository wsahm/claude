/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.output;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.CharsetUtil;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageComponentsTreeMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.constants.WebConstants;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.OutputCodeStrategy;
import com.sunsheen.mom.generate.utils.FileUtil;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;

import java.io.File;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhengfan
 * @date 2024年4月18日
 */
@Service(WebConstants.MAIN_PAGE_INFO)
public class MainDefaultStrategyImpl implements OutputCodeStrategy {
    private final String rootPath;

    private final String gatewayUrl;

    public MainDefaultStrategyImpl(GlobalProperties globalProperties) {
        this.rootPath = globalProperties.getProject().getRootPath();
        this.gatewayUrl = globalProperties.getGateway().getUrl();
    }

    @Override
    public void dealPageInfo(List<Map<String, Object>> componentsMap, List<Map<String, Object>> componentsTree,
                             String projectName) {
        // 从文件获取数据
        PageMetadata pageMetadata = com.sunsheen.mom.generate.utils.FileUtil.readJsonToBean(
                Paths.get(rootPath, projectName, ProjectConstants.BIZ_SYSTEM_PARENT_FOLDER, ProjectConstants.MAIN_JSON),
                PageMetadata.class);
        if (pageMetadata == null) {
            return;
        }
        // 页面本身数据
        PageMetadata.Source pageSource = pageMetadata.getSource();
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
            router.put("router", ProjectConstants.MAIN_JSON);
            validPageComponetsTree.put("meta", router);
            validPageComponetsTree.put("fileName", code);
            componentsTree.add(validPageComponetsTree);
        }
    }

    @Override
    public void recompile(String projectName, File file, MultiValueMap<String, String> pagePathMap) {
        String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);

        content = content.replace("iamIp=\"${gateway.das.sunsheen.cn}\"", "iamIp={`${window.gateway_ip}`}")
                .replace("\"${gateway.das.sunsheen.cn}", "`${window.gateway_ip}`+\"")
                .replace("'${gateway.das.sunsheen.cn}", "`${window.gateway_ip}`+'");
        FileUtil.writeString(content, file, CharsetUtil.CHARSET_UTF_8);
    }

}
