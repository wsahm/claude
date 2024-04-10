/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.web;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.web.WebDataDto;
import com.sunsheen.mom.generate.pojo.dto.view.ViewDto;
import com.sunsheen.mom.generate.strategy.WebStrtegy;

/**
 * @author zhengfan
 * @date 2024年4月10日
 */
@Service("web-display")
public class DisplayStrategyImpl implements WebStrtegy {

	@Override
	public Restful<WebDataDto> getWebData(String rootPath,String projectName) {
		List<ViewDto> display = getDisPlayData();
		WebDataDto webDataDto = new WebDataDto(null, display);
		return Restful.<WebDataDto>builder().data(webDataDto).build();
	}

}
