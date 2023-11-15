/**
 *
 */
package com.sunsheen.mom.generate.strategy;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectCreateHistoryDto;

/**
 * @author zhengfan
 * @date 2023年11月14日
 */
public interface CreateProjectStrategy {
	Restful createProject(ProjectCreateHistoryDto projectCreateHistoryDto);

}
