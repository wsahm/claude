package com.sunsheen.mom.generate.pojo.dto.view;

import java.util.Objects;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TreeViewDto extends ViewBaseDto {

    private String code;

    private String name;

    private Set<TreeViewDto> children;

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

	/**
	 * @param code
	 * @param name
	 */
	public TreeViewDto(String code, String name) {
		super();
		this.code = code;
		this.name = name;
	}
	
}
