/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.output;

import java.io.File;

import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.generate.constants.WebConstants;
import com.sunsheen.mom.generate.strategy.OutputCodeStrategy;

/**
 * @author zhengfan
 * @date 2024年4月18日
 */
@Service(WebConstants.DELETE_FILE)
public class DeleteFileStrategyImpl implements OutputCodeStrategy {

	@Override
	public void recompile(String projectName, File file, MultiValueMap<String, String> pagePathMap) {
		FileUtil.del(file);
	}

}
