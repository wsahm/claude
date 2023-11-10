/**
 * 
 */
package com.sunsheen.mom.generate.pojo.metadata.engine;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author zhengfan
 * @Date 2023年6月14日
 * @Type DenpendencyMetadata
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DependencyMetadata {
	/**
	 * maven groupId标签
	 */
	private String groupId;
	/**
	 * maven denpendency子标签
	 */
	private String artifactId;
	/**
	 * maven denpendency子标签
	 */
	private String version;
	/**
	 * maven denpendency子标签
	 */
	private String classfier;
	
	public DependencyMetadata(String groupId, String artifactId) {
		setGroupId(groupId);
		setArtifactId(artifactId);
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
        int result = 1;
        result = prime * result + ((getGroupId() == null) ? 0 : getGroupId().hashCode());
        result = prime * result + ((getArtifactId() == null) ? 0 : getArtifactId().hashCode());
        return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (this.getClass() != obj.getClass()) {
			return false;
		}
		DependencyMetadata other = (DependencyMetadata) obj;
		
		if (getGroupId().equals(other.getGroupId()) && getArtifactId().equals(other.getArtifactId())) {
			return true;
		}
		
		return false;
	}
	
	
}
