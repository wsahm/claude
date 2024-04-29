/**
 *
 */
package com.sunsheen.mom.base.source.pojo.dto;

import java.util.List;

import com.sunsheen.mom.base.source.pojo.entity.RelEntity;

import lombok.Data;

/**
 * @author zhengfan
 * @date 2024年4月29日
 */
@Data
public class RelEntityDto {
	private List<RelEntity> unitAndLibRels;
	private List<RelEntity> pageAndCompRels;
	private List<RelEntity> pageCompInnerRels;
	private List<RelEntity> flowCompInnerRels;
	private List<RelEntity> servCompInnerRels;

}
