package com.sunsheen.mom.task.pojo.dto;

import java.util.List;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("portal_project")
public class PortalProject {
	
	@TableId
	private String id;
	
	private String code;
	
	private String name;
	
	private String descrip;
	
	private Integer sequence;
	/**
	 * 暂不考虑子项目，或者就没有子项目一说
	 */
	private String belong;
	
	private String rcode;
	
	@TableField(exist = false)
	private List<PortalProject> children;

}
