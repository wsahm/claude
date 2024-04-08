/**
 *
 */
package com.sunsheen.mom.base.source.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2024年4月7日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SceneUnitLib {
	private String id;
	private String unitId;
	private String libId;
	private String libType;

	private String createdBy;
	private String creationDate;
	private String creationIp;

	private String lastEditBy;
	private String lastEditDate;
	private String lastEditIp;

}
