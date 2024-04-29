/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.CompMapper;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.entity.CompPage;
import com.sunsheen.mom.base.source.pojo.entity.CompPagelogic;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.PageCompViewTool;
import com.sunsheen.mom.base.source.pojo.metadata.PageFlowCompMetadata;
import com.sunsheen.mom.base.source.service.StorageService;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.json.JSONUtil;
import io.micrometer.common.util.StringUtils;

/**
 * @author zhengfan
 * @date 2024年4月11日
 */
@Service(BaseSourceConstants.PAGE_LOGIC_COMP)
public class PageLogicCompStrategyImpl implements ComponentStrategy<CompPagelogic> {

	@Autowired
	private CompMapper compMapper;

	@Autowired
	private TmpMapper tmpMapper;

	@Autowired
	private StorageService memoryService;

	@Override
	public void inputLib(Conflict conflict, String resType, String minioStorPath, List<CompPagelogic> datas,
			Map<String, String> versionMap, String compImg, List<RelEntity>... relsEntities) throws Exception {
		if (!conflict.getResContent().trim().contains("{\"meta\":")) {
			inputPageLogicCompLib(conflict, resType, minioStorPath, datas, compImg, relsEntities[0]);
		} else {
			inputPageLogicCompLib(conflict, resType, minioStorPath, datas, relsEntities[0]);
		}
	}

	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
			throws Exception {

		return CollUtil.toList(analysisLogicCompConflict(relativePath, info, replace, filePath));
	}

	private void inputPageLogicCompLib(Conflict conflict, String resType, String minioStorPath,
			List<CompPagelogic> compPagelogics, String compImg, List<RelEntity> busiBaseCompRels) throws Exception {
		try {
			// 将文件内容转化为可视化工具的的实例
			PageCompViewTool compViewTool = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()),
					PageCompViewTool.class, true, CopyOptions.create());
			// 创建待存放的页面构件对象
			CompPagelogic compPagelogic = new CompPagelogic();
			// 路径为物资编码文件夹/物资编码+文件后缀（二级，如.domn.info）
			compPagelogic.setPagelogicPath(compViewTool.getCode() + "/" + compViewTool.getCode()
					+ FileSuffixEnum.COMPONENT_PAGELOGIC + FileEndEnum.INFO);
			CompPage cp = compMapper.selectCompPageMaxVersionByCode(compViewTool.getComponentName());
			compPagelogic.setPagelogicVersion((cp != null && cp.getPageVersion() != null)
					? ConvertUtil.getDoubleVersion(cp.getPageVersion().toString(), Double.NaN)
					: 1.00);
			compPagelogic.setPagelogicInfo(JSONUtil.parse(compViewTool).toString());
			compPagelogic.setPagelogicId(compViewTool.getId());
			compPagelogic.setParentId(compViewTool.getParentId());
			compPagelogic.setPagelogicCode(compViewTool.getCode());
			compPagelogic.setPagelogicName(StringUtils.isNotEmpty(compViewTool.getName()) ? compViewTool.getName()
					: compViewTool.getComponentName());
			compPagelogic.setCreatedBy("system");
			compPagelogic.setPagelogicDesc(
					"解析：【" + conflict.getOrgFilepath() + "】中获得的页面组件【" + compPagelogic.getPagelogicName() + "】");
			compPagelogic.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
			compPagelogic.setCreationIp(Ipv4Util.LOCAL_IP);
			compPagelogic.setPagelogicView(compImg);
			// 覆盖
			if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
				// 修改数据库信息()
				compMapper.updateCompPagelogicMaxVersion(compPagelogic);
				// 删除原来的对象
				memoryService.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
				// 创建新版本
			} else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
				compPagelogics.add(compPagelogic);
			}

			// 添加构件间的关联关系
			RelEntity rel = new RelEntity();
			if (compPagelogic != null && StringUtils.isNotEmpty(compPagelogic.getParentId())) {
				rel.setPreId(compPagelogic.getParentId());
				rel.setAfterId(compPagelogic.getPagelogicId());
				rel.setCompType(ResLibType.PAGE_LOGIC_COMP.toString());
				rel.setIsUpdw("Y");
				rel.setRelStorePath(compPagelogic.getPagelogicPath());
				busiBaseCompRels.add(rel);
			}
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					compPagelogic.getPagelogicPath(),
					new ByteArrayInputStream(JSONUtil.toJsonStr(compPagelogic).getBytes()));
			// 上传iml文件内容
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
					new ByteArrayInputStream(JSONUtil.toJsonStr(rel).getBytes()));
			// 上传src文件内容（源文件）
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
					new ByteArrayInputStream(conflict.getResContent().getBytes()));

		} catch (Exception e) {
			throw new TransactionalException("页面逻辑流构件入库异常：" + e.getMessage(), e);
		}
	}

	private void inputPageLogicCompLib(Conflict conflict, String resType, String minioStorPath,
			List<CompPagelogic> compPagelogics, List<RelEntity> busiBaseCompRels) throws Exception {
		try {
			PageFlowCompMetadata compMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()),
					PageFlowCompMetadata.class, true, CopyOptions.create());
			CompPagelogic compPagelogic = describeToCompPageLogic(compMetadata);
			// 覆盖
			if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
				// 修改数据库信息()
				compMapper.updateCompPagelogicMaxVersion(compPagelogic);
				// 删除原来的对象
				memoryService.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
				// 创建新版本
			} else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
				compPagelogics.add(compPagelogic);
			}

			// 添加构件间的关联关系
			RelEntity rel = new RelEntity();
			if (compPagelogic != null && StringUtils.isNotEmpty(compPagelogic.getParentId())) {
				rel.setPreId(compPagelogic.getParentId());
				rel.setAfterId(compPagelogic.getPagelogicId());
				rel.setCompType(ResLibType.PAGE_LOGIC_COMP.toString());
				rel.setIsUpdw("Y");
				rel.setRelStorePath(compPagelogic.getPagelogicPath());
				busiBaseCompRels.add(rel);
			}
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					compPagelogic.getPagelogicPath(),
					new ByteArrayInputStream(JSONUtil.toJsonStr(compPagelogic).getBytes()));
			// 上传iml文件内容
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
					new ByteArrayInputStream(JSONUtil.toJsonStr(rel).getBytes()));
			// 上传src文件内容（源文件）
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
					new ByteArrayInputStream(conflict.getResContent().getBytes()));

		} catch (Exception e) {
			throw new TransactionalException("页面逻辑流构件入库异常：" + e.getMessage(), e);
		}
	}

	private Conflict analysisLogicCompConflict(String relativePath, String info, String iml, String filePath)
			throws Exception {
		Conflict conflict = new Conflict();
		conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
		conflict.setOrgFilepath(filePath);
		conflict.setResIml(iml);
		conflict.setResContent(info);
		PageFlowCompMetadata pageFlowCompMetadata = BeanUtil.mapToBean(JSON.parseObject(info),
				PageFlowCompMetadata.class, true, CopyOptions.create());
		CompPagelogic compPagelogic = describeToCompPageLogic(pageFlowCompMetadata);
		conflict.setId(UUID.randomUUID().toString());
		String minioStorPath = compPagelogic.getPagelogicPath();
		conflict.setResFilepath(minioStorPath);
		// 判断存储的对象是否存在
		if (memoryService.isObjectExist(BucketLibType.PAGELOGICCOMP_BUCKET.toString(), minioStorPath)) {
			// 获取场景单元的内容比对
			InputStream is = memoryService.getObject(BucketLibType.PAGELOGICCOMP_BUCKET.toString(), minioStorPath);
			String content = IoUtil.read(is, Charset.forName("UTF-8"));
			boolean isEq = true;
			// 如果获取的文件内容不为空
			if (StringUtils.isNotEmpty(content)) {
				CompPagelogic compPagelogicTarget = BeanUtil.mapToBean(
						(StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)),
						CompPagelogic.class, true, CopyOptions.create());
				isEq = compPagelogic.equals(compPagelogicTarget);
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
		conflict.setConfVersion(compPagelogic.getPagelogicVersion() + "");
		conflict.setCreatedBy("system");
		conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
		conflict.setCreationIp(Ipv4Util.LOCAL_IP);
		conflict.setResType(ResLibType.PAGE_LOGIC_COMP.toString());
		conflict.setResId(compPagelogic.getPagelogicCode());
		return conflict;
	}

	private CompPagelogic describeToCompPageLogic(PageFlowCompMetadata compMetadata) {
		CompPagelogic compPagelogic = new CompPagelogic();
		compPagelogic.setParentId(compMetadata.getReference().getBelong());
		compPagelogic.setPagelogicName(compMetadata.getMeta().getName());
		compPagelogic.setPagelogicCode(compMetadata.getMeta().getCode());
		compPagelogic.setPagelogicDesc(compMetadata.getMeta().getDescribe());
		compPagelogic.setPagelogicVersion(Double.parseDouble(
				StringUtils.isNotEmpty(compMetadata.getMeta().getVersion()) ? compMetadata.getMeta().getVersion()
						: "1.00"));
		compPagelogic.setPagelogicId(compMetadata.getMeta().getCode() + "_" + compPagelogic.getPagelogicVersion());
		compPagelogic.setPagelogicPath(compMetadata.getMeta().getCode() + "/" + compMetadata.getMeta().getCode()
				+ FileSuffixEnum.COMPONENT_PAGELOGIC + FileEndEnum.INFO);
		compPagelogic.setPagelogicInfo(JSONUtil.toJsonStr(compMetadata));
		compPagelogic.setCreatedBy(compMetadata.getMeta().getCreator());
		if (compMetadata.getMeta().getCreateTime() != 0) {
			compPagelogic.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(compMetadata.getMeta().getCreateTime())));
		}
		if (compMetadata.getMeta().getUpdateTime() != 0) {
			compPagelogic.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(compMetadata.getMeta().getUpdateTime())));
		}
		return compPagelogic;
	}

}
