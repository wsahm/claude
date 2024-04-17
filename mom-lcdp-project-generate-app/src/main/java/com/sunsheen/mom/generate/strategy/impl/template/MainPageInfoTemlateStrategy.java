/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.template;

import org.springframework.stereotype.Service;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseMetadata;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;

/**
 * @author zhengfan
 * @date 2024年4月17日
 */
@Service(ProjectConstants.MAIN_JSON)
public class MainPageInfoTemlateStrategy implements TemplateStrategy{

	@Override
	public String replace(String content, BaseMetadata projectCreateDto, String... params) {
		content = content.replace("${project-name}", projectCreateDto.getProjectName());
		content = content.replace("${projectAsName}", projectCreateDto.getProjectAsName());
		return content;
	}
}
