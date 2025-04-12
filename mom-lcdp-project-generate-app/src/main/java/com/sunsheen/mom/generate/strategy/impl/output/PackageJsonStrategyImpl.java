/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.output;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.generate.constants.WebConstants;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.properties.GlobalProperties.WebProperties;
import com.sunsheen.mom.generate.strategy.OutputCodeStrategy;

import cn.hutool.json.JSONUtil;

/**
 * @author zhengfan
 * @date 2024年4月18日
 */
@Service(WebConstants.PACKAGE_JSON)
public class PackageJsonStrategyImpl implements OutputCodeStrategy {
	private final WebProperties webProperties;
	
	public PackageJsonStrategyImpl(GlobalProperties globalProperties) {
		this.webProperties = globalProperties.getWeb();
	}

    @Override
    public void recompile(String projectName, File file, MultiValueMap<String, String> pagePathMap) {
        String content = FileUtil.readUtf8String(file);
        Map<String, Object> contentMap = JSONUtil.toBean(content, Map.class);
        Map<String, Object> devDendencies = (Map<String, Object>) contentMap.getOrDefault("devDependencies",
                new HashMap<>());
        Map<String, Object> dependencies = (Map<String, Object>) contentMap.getOrDefault("dependencies",
                new HashMap<>());
        devDendencies.remove("stylelint");
        devDendencies.remove("eslint");
        dependencies.remove("undefined");
        // 增加
        devDendencies.put("webpack", "^4.46.0");
        // 手动修改版本号
        dependencies.put("hearken-basic-components", webProperties.getHearkenBasicComponents());
        dependencies.put("react", "^18.2.0");
        dependencies.put("react-dom", "^18.2.0");
        dependencies.put("webpack", "^4.46.0");

        FileUtil.writeUtf8String(JSONUtil.toJsonStr(contentMap), file);
    }

}
