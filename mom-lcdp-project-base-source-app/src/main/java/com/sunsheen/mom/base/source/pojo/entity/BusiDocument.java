package com.sunsheen.mom.base.source.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BusiDocument {
	private String docuId;
	private String objId;
	private String docuCode;
	private String docuName;
	private String docuDesc;
	private String docuStorePath;
	private String version;
	private String createdBy;
	@Deprecated
	private String creationDate;
	private String creationIp;
	private String lastEditBy;
	@Deprecated
	private String lastEditDate;
	private String lastEditIp;
	private String libType;
	protected Instant createdAt;
	protected Instant updatedAt;
	private List<BusiDocumentItem> items;

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		BusiDocument other = (BusiDocument) obj;
		return Objects.equals(docuCode, other.docuCode) && Objects.equals(docuName, other.docuName)
				&& Objects.equals(docuStorePath, other.docuStorePath);
	}

	@Override
	public int hashCode() {
		return Objects.hash(docuCode, docuName, docuStorePath);
	}

}
