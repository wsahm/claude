/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.source.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2024年3月29日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SceneTreeConditionDto {

	private String condition;
	
	private String typeCode;
	
	private boolean fromScene;
}
