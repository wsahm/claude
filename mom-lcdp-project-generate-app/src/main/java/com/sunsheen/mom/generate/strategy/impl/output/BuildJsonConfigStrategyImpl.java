/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.output;

import java.io.File;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.generate.constants.WebConstants;
import com.sunsheen.mom.generate.strategy.OutputCodeStrategy;

import cn.hutool.json.JSONUtil;

/**
 * @author zhengfan
 * @date 2024年4月18日
 */
@Service(WebConstants.BUILD_JSON)
public class BuildJsonConfigStrategyImpl implements OutputCodeStrategy {

	@Override
	public void recompile(String projectName, File file, MultiValueMap<String, String> pagePathMap) {
		String content = FileUtil.readUtf8String(file);
		Map<String, Object> contentMap = JSONUtil.toBean(content, Map.class);
		contentMap.put("outputDir", "../../../target/classes/static");
		contentMap.put("publicPath", "./");
		FileUtil.writeUtf8String(JSONUtil.toJsonStr(contentMap), file);
	}

}
