/**
 *
 */
package com.sunsheen.mom.base.source.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2024年4月8日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SceneLib {
	private String id;
	private String scenId;
	private String libId;
	private String libType;

	private String createdBy;
	private String creationDate;
	private String creationIp;

	private String lastEditBy;
	private String lastEditDate;
	private String lastEditIp;
}
