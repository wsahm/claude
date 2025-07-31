package com.sunsheen.mom.base.source.pojo.vo;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wanfulin
 * @date 2024.8.15
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageFlowComponentVo {

	private Resource resource;

	private PageFlowMetadata.Source source;

	private String uploader;

	private List<Resource> versionList;
}
