/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.project.web;

import java.util.List;

import com.sunsheen.mom.generate.pojo.dto.view.ViewDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2024年4月10日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebDataDto {
	
	private List<ViewDto> page;
	
	private List<ViewDto> display;

}
