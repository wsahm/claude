package com.sunsheen.mom.base.source.pojo.entity;

import java.util.Objects;

import lombok.Data;

@Data
public class RelEntity {
	private String relId;
	private String preId;
	private String afterId;
	private String compType;
	private String isUpdw;
	private String relStorePath;
	private String creationDate;

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		RelEntity other = (RelEntity) obj;
		return Objects.equals(afterId, other.afterId) && Objects.equals(preId, other.preId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(afterId, preId);
	}

}
