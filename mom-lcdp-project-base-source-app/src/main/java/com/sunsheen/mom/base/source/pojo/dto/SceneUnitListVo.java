/**
 *
 */
package com.sunsheen.mom.base.source.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2024年4月25日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SceneUnitListVo {
	private String unitCode;
	private String unitName;
	private String isPub;
	private String type;
	private String typeId;
}
