/**
 *
 */
package com.sunsheen.mom.base.source.pojo;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2024年3月21日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ObjectDto {
	private String libType;
	
	private List<String> idList;

}
