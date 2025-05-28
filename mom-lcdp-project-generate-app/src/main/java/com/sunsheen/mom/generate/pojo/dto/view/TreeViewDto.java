package com.sunsheen.mom.generate.pojo.dto.view;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TreeViewDto extends ViewBaseDto {

	private String code;

	private String name;

	private Map<String, Object> attachments;

	private List<TreeViewDto> children;

	public void addAttachment(String key, Object value) {
		if (attachments == null) {
			attachments = new HashMap<>();
		}
		attachments.put(key, value);
	}
	
	public long getAttachmentLong(String key) {
		if (attachments == null) {
			return 0L;
		}
		return Long.parseLong(attachments.getOrDefault(key, "0").toString());
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		TreeViewDto other = (TreeViewDto) obj;
		return Objects.equals(code, other.code);
	}

	@Override
	public int hashCode() {
		return Objects.hash(code);
	}

	public TreeViewDto(String code, String name) {
		super();
		this.code = code;
		this.name = name;
	}

	/**
	 * @param code
	 * @param name
	 * @param children
	 */
	public TreeViewDto(String code, String name, List<TreeViewDto> children) {
		super();
		this.code = code;
		this.name = name;
		this.children = children;
	}

}
