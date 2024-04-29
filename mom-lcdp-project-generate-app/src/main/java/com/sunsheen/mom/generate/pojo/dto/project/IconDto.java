/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.project;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2024年4月29日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IconDto {
	private String fileKey;
	
	private String url;
	
	private boolean defaultIcon;
	
	public IconDto(String fileKey, String url) {
		this.fileKey = fileKey;
		this.url = url;
	}

}
