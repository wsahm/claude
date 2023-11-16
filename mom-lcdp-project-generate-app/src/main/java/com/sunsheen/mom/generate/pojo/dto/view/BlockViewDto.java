/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.view;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2023年11月16日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BlockViewDto extends ViewBaseDto{
	private String code;

    private String name;

    private List<BlockViewDto> children;
}
