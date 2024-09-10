/**
 *
 */
package com.sunsheen.mom.generate.utils;

import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;

import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.json.JSONUtil;

/**
 * @author zhengfan
 * @date 2024年4月30日
 */
public class PageUtil {
	private static final PageMetadata blankPageMetadata = getBlankPageMetadata();

	public static PageMetadata getBlankPageMetadata() {
		if (blankPageMetadata != null) {
			return blankPageMetadata;
		}
		String data = ResourceUtil.readUtf8Str(ProjectConstants.WEB_CLASSPATH + ProjectConstants.BLANK_PAGE_INFO);
		PageMetadata pageMetadata = JSONUtil.toBean(data, PageMetadata.class);
		return pageMetadata;
	}
	
}
