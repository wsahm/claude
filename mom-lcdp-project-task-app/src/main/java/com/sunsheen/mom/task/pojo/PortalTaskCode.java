package com.sunsheen.mom.task.pojo;

import com.baomidou.mybatisplus.annotation.TableId;

import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * 
 * @author xiangwei,zhengfan
 * @Type TypeCode
 */
@NoArgsConstructor
@Data
public class PortalTaskCode {
	/**
	 * 实际值
	 */
	@TableId
    private String code;
	/**
	 * 显示值
	 */
    private String text;
    private String memo;
    private String belongto;
    private Integer sequence;
}
