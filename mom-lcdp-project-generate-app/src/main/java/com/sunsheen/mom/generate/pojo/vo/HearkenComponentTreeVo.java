package com.sunsheen.mom.generate.pojo.vo;

import com.sunsheen.mom.generate.pojo.dto.HearkenComponentItem;
import lombok.Data;

import java.util.List;

@Data
public class HearkenComponentTreeVo {
	private String name;
	
	private HearkenComponentItem data;
	
	private List<HearkenComponentTreeVo> children;
}