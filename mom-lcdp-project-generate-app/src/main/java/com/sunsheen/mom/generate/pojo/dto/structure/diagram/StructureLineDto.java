/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.structure.diagram;

import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2023年10月27日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StructureLineDto {
	
	private String id;
	
	private String source;
	
	private String target;

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		StructureLineDto other = (StructureLineDto) obj;
		return Objects.equals(source, other.source) && Objects.equals(target, other.target);
	}

	@Override
	public int hashCode() {
		return Objects.hash(source, target);
	}
}
