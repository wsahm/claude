/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.pojo.Page;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.PageMetadata;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.MinIOUtils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.json.JSONUtil;
import io.micrometer.common.util.StringUtils;

/**
 * @author zhengfan
 * @date 2024年4月11日
 */
@Service("page")
public class PageStrategyImpl implements ComponentStrategy{
	private final MinIOUtils minIOUtils;
	@Autowired
	private CommonParameterCfg parameterCfg;

	@Autowired
	private TmpMapper tmpMapper;

	public PageStrategyImpl(MinIoClientConfig minIoClientConfig) {
		minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
				minIoClientConfig.getSecretKey());
	}

	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
			throws Exception {
		return analysisPageConflict(relativePath, info, filePath);
	}
	
	private List<Conflict> analysisPageConflict(String relativePath, String info, String filePath) throws Exception {
		List<Conflict> conflicts = new ArrayList<>();
		Conflict conflict = new Conflict();
		conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
		conflict.setOrgFilepath(filePath);
		PageMetadata pageMetadata = BeanUtil.mapToBean(JSON.parseObject(info), PageMetadata.class, true,
				CopyOptions.create());
		conflict.setResIml(JSONUtil.toJsonStr(pageMetadata.getReference()));
		conflict.setResContent(info);
		conflict.setId(UUID.randomUUID().toString());
		Page page = describeToPage(pageMetadata);
		String minioStorPath = page.getPageStorePath();
		conflict.setResFilepath(minioStorPath);
		// 判断存储的对象是否存在
		if (minIOUtils.isObjectExist(BucketLibType.PAGE_BUCKET.toString(), minioStorPath)) {
			// 获取场景单元的内容比对
			InputStream is = minIOUtils.getObject(BucketLibType.PAGE_BUCKET.toString(), minioStorPath);
			String content = IoUtil.read(is, Charset.forName("UTF-8"));
			boolean isEq = true;
			// 如果获取的文件内容不为空
			if (StringUtils.isNotEmpty(content)) {
				Page pageTarget = BeanUtil.mapToBean(
						(StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), Page.class,
						true, CopyOptions.create());
				isEq = page.equals(pageTarget);
			} else {
				isEq = false;
			}
			conflict.setConfType(
					!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
			conflict.setConfCause(
					!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
		} else {
			conflict.setConfType(ConflictType.NOT_FOUND.toString());
			conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
		}
		conflict.setConfVersion(page.getVersion());
		conflict.setCreatedBy("system");
		conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
		conflict.setCreationIp(Ipv4Util.LOCAL_IP);
		conflict.setResType(ResLibType.PAGE.toString());
		conflict.setResId(page.getPageId());
		conflicts.add(conflict);
		/****************************************
		 * 获取页面组件列表的冲突信息
		 *****************************************/
//        List<PageCompMetadata> pageCompMetadatas = pageMetadata.getComponent()!=null?pageMetadata.getComponent():new ArrayList<>();
//        for (PageCompMetadata compMetadata : pageCompMetadatas) {
//            CompPage compPage = describeToCompPage(compMetadata);
//            Conflict compConflict = new Conflict();
//            compConflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
//            compConflict.setOrgFilepath(filePath);
//            compConflict.setResIml(JSONUtil.toJsonStr(compMetadata.getReference()));
//            compConflict.setResContent(JSONUtil.toJsonStr(compMetadata));
//            compConflict.setResFilepath(compPage.getPagePath());
//            compConflict.setId(UUID.randomUUID().toString());
//            //判断页面组件的存储桶是否存在
//            if (minIOUtils.bucketExists(BucketLibType.PAGECOMP_BUCKET.toString())) {
//                //判断存储的对象是否存在
//                if (minIOUtils.isObjectExist(BucketLibType.PAGECOMP_BUCKET.toString(), minioStorPath)) {
//                    //获取页面组件的内容比对
//                    InputStream is = minIOUtils.getObject(BucketLibType.PAGECOMP_BUCKET.toString(), minioStorPath);
//                    String content = IoUtil.read(is, Charset.forName("UTF-8"));
//                    boolean isEq = true;
//                    //如果获取的文件内容不为空
//                    if (StringUtils.isNotEmpty(content)) {
//                        PageCompMetadata pageCompTarget = BeanUtil.mapToBean((StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), PageCompMetadata.class, true, CopyOptions.create());
//                        isEq = compPage.equals(pageCompTarget);
//                    } else {
//                        isEq = false;
//                    }
//                    compConflict.setConfType(!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
//                    compConflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
//                } else {
//                    compConflict.setConfType(ConflictType.NOT_FOUND.toString());
//                    compConflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
//                }
//            } else {
//                compConflict.setConfType(ConflictType.NOT_FOUND.toString());
//                compConflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
//            }
//            compConflict.setConfVersion(compPage.getPageVersion() + "");
//            compConflict.setCreatedBy("system");
//            compConflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
//            compConflict.setCreationIp(Ipv4Util.LOCAL_IP);
//            compConflict.setResType(ResLibType.PAGE_COMP.toString());
//            compConflict.setResId(compPage.getPageId());
//            conflicts.add(compConflict);
//        }
		// 不需要解析页面组件后只要关联关系
//        JSONObject resIml=JSONObject.fromObject(pageMetadata.getReference());
//        resIml.put("components", pageMetadata.getComponent()!=null?pageMetadata.getComponent():new ArrayList<>());
//        conflict.setResIml(JSONUtil.toJsonStr(resIml));
		return conflicts;
	}
	
	private Page describeToPage(PageMetadata pageMetadata) {
		Page page = new Page();
		page.setPageCode(pageMetadata.getMeta().getCode());
		page.setPageName(pageMetadata.getMeta().getName());
		page.setPageDesc(pageMetadata.getMeta().getDescribe());
		page.setPageInfo(JSONUtil.toJsonStr(pageMetadata));
		page.setVersion(
				StringUtils.isNotEmpty(pageMetadata.getMeta().getVersion()) ? pageMetadata.getMeta().getVersion()
						: "1.00");
		page.setPageId(pageMetadata.getMeta().getCode() + "_" + page.getVersion());
		page.setPageStorePath(pageMetadata.getMeta().getCode() + "/" + pageMetadata.getMeta().getCode()
				+ FileSuffixEnum.PAGE + FileEndEnum.INFO);
		page.setCreatedBy(pageMetadata.getMeta().getCreator());
		page.setCompPages(pageMetadata.getComponent());
		if (pageMetadata.getMeta().getCreateTime() != 0) {
			page.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(pageMetadata.getMeta().getCreateTime())));
		}
		if (pageMetadata.getMeta().getUpdateTime() != 0) {
			page.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(pageMetadata.getMeta().getUpdateTime())));
		}
		return page;
	}

}
