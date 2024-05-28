package com.sunsheen.mom.base.source.pojo.entity;

import java.time.Instant;
import java.util.Objects;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SceneUnit {
	/**
	 * 数据库中字段
	 */
	private String unitId;
	private String scenId;
	private PrimaryObj primaryObj;
	private String primaryPageId;
	private String unitName;
	private String unitCode;
	private String unitDesc;

	/***** 可视化工具生成的字段 *****/
	private String unitContent;
	private String unitTree;
	private String i18n;

	/**
	 * 是否启用
	 */
	private String isPub;

	private String unitStorPath;
	private String version;
	private String createdBy;
	@Deprecated
	private String creationDate;
	private String creationIp;
	private String lastEditBy;
	@Deprecated
	private String lastEditDate;
	private String lastEditIp;
	protected Instant createdAt;
	protected Instant updatedAt;
	/***** 列表统计的个数，非数据库中字段 *****/
	// 关联对象个数
	private int objCnt;
	// 关联页面个数
	private int pageCnt;
	// 关联页面逻辑流个数
	private int logicCnt;

	private String libType;

	@Override
	public int hashCode() {
		return Objects.hash(i18n, unitCode, unitContent, unitTree);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		SceneUnit other = (SceneUnit) obj;
		return Objects.equals(i18n, other.i18n) && Objects.equals(unitCode, other.unitCode)
				&& Objects.equals(unitContent, other.unitContent) && Objects.equals(unitTree, other.unitTree);
	}
}
