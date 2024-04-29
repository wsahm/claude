/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.PageMapper;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.Page;
import com.sunsheen.mom.base.source.pojo.entity.CompPage;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.PageCompMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.PageMetadata;
import com.sunsheen.mom.base.source.service.StorageService;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import io.micrometer.common.util.StringUtils;

/**
 * @author zhengfan
 * @date 2024年4月11日
 */
@Service(BaseSourceConstants.PAGE)
public class PageStrategyImpl implements ComponentStrategy<Page> {

	@Autowired
	private PageMapper pageMapper;

	@Autowired
	private TmpMapper tmpMapper;
	@Autowired
	private StorageService memoryService;

	@Override
	public void inputLib(Conflict conflict, String resType, String minioStorPath, List<Page> datas,
			Map<String, String> versionMap, String compImg, List<RelEntity>... relsEntities) throws Exception {
		inputPageLib(conflict, resType, minioStorPath, datas, versionMap,relsEntities);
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
		com.sunsheen.mom.common.pojo.metadata.PageMetadata pageMetadata = JSONUtil.toBean(info,
				com.sunsheen.mom.common.pojo.metadata.PageMetadata.class);

		conflict.setResIml(JSONUtil.toJsonStr(pageMetadata.getReference()));
		conflict.setResContent(info);
		conflict.setId(UUID.randomUUID().toString());
		Page page = ConvertUtil.convertPageMetadataToPage(pageMetadata);
		String minioStorPath = page.getPageStorePath();
		conflict.setResFilepath(minioStorPath);
		// 判断存储的对象是否存在
		if (memoryService.isObjectExist(BucketLibType.PAGE_BUCKET.toString(), minioStorPath)) {
			// 获取场景单元的内容比对
			InputStream is = memoryService.getObject(BucketLibType.PAGE_BUCKET.toString(), minioStorPath);
			String content = IoUtil.read(is, StandardCharsets.UTF_8);
			boolean isEq = true;
			// 如果获取的文件内容不为空
			if (StringUtils.isNotEmpty(content)) {
				Page pageTarget = BeanUtil.mapToBean(JSONUtil.parseObj(content), Page.class, true,
						CopyOptions.create());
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
		return conflicts;
	}

	private void inputPageLib(Conflict conflict, String resType, String minioStorPath, List<Page> pages,
			Map<String, String> versionMap, List<RelEntity>... relsEntities) throws Exception {
		try {
			List<RelEntity> rels = relsEntities[0];
			List<RelEntity> unitAndPageRels = relsEntities[1];
			PageMetadata pageMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()),
					PageMetadata.class, true, CopyOptions.create());
			Page page = ConvertUtil.describeToPage(pageMetadata);
			String code = page.getPageCode();
			String originVersion = page.getVersion();
			// 覆盖
			if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
				versionMap.put(code, originVersion);
				// 修改数据库信息
				pageMapper.updatePageMaxVersion(page);
				// 删除原来的对象
				memoryService.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
				// 创建新版本
			} else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
				String version = pageMapper.getMaxVersionByCode(code);
				if (CharSequenceUtil.isEmpty(version)) {
					versionMap.put(code, originVersion);
				} else {
					double actualVersion = Double.parseDouble(version) + BaseSourceConstants.ADD_VERSION;
					versionMap.put(code, actualVersion + "");
				}

				pages.add(page);
			}

			/************* 页面中组装关联关系 ***************/
			RelEntity rel = null;
			List<PageCompMetadata> compMetadataList = page.getCompPages() != null ? page.getCompPages()
					: new ArrayList<>();
			for (PageCompMetadata compMetadata : compMetadataList) {
				rel = new RelEntity();
				CompPage compPage = ConvertUtil.describeToCompPage(compMetadata);
				// 如果是页面和组件的关系
				if ((StringUtils.isNotEmpty(compMetadata.getReference().getBelong())
						&& compMetadata.getReference().getBelong().startsWith(page.getPageCode()))
						|| StringUtils.isEmpty(compMetadata.getReference().getBelong())) {
					rel.setPreId(page.getPageId());
					rel.setAfterId(compPage.getPageId());
					rel.setRelStorePath(page.getPageStorePath());
					rels.add(rel);
				}
			}
			// 去重
			rels = new ArrayList<>(new LinkedList<>(rels));
			/************* 页面和场景单元的关联关系 ***************/
			if (pageMetadata.getReference().getBelong() != null
					&& StringUtils.isNotEmpty(pageMetadata.getReference().getBelong())) {
				rel = new RelEntity();
				// 此处未指定场景单元版本
				rel.setPreId(pageMetadata.getReference().getBelong());
				rel.setIsUpdw("N");
				rel.setAfterId(page.getPageId());
				rel.setRelStorePath(page.getPageStorePath());
				rel.setCompType(ResLibType.PAGE.toString());
				unitAndPageRels.add(rel);
			}
			// 去重
			unitAndPageRels = new ArrayList<>(new LinkedHashSet<>(unitAndPageRels));
			// 上传info文件内容
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath,
					new ByteArrayInputStream(JSONUtil.toJsonStr(page).getBytes()));
			// 上传iml文件内容
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
					new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
			// 上传src文件内容（源文件）
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
					new ByteArrayInputStream(conflict.getResContent().getBytes()));
		} catch (Exception e) {
			throw new TransactionalException("页面入库发生异常：" + e.getMessage(), e);
		}
	}

}
