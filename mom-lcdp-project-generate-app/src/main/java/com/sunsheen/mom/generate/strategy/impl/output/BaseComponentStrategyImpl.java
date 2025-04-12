/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.output;

import java.io.File;
import java.io.InputStream;

import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.constants.WebConstants;
import com.sunsheen.mom.generate.strategy.OutputCodeStrategy;

import cn.hutool.core.io.resource.ResourceUtil;

/**
 * @author zhengfan
 * @date 2024年4月18日
 */
@Service(WebConstants.BASE_COMPONENT_JS)
public class BaseComponentStrategyImpl implements OutputCodeStrategy {

	@Override
	public void recompile(String projectName, File file, MultiValueMap<String, String> pagePathMap) {
		InputStream in = ResourceUtil.getStream(ProjectConstants.WEB_CLASSPATH + ProjectConstants.LAYOUT_JS);
		FileUtil.writeFromStream(in, file);
		
	}

}
