/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl.obj;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.pojo.entity.BusiDocument;
import com.sunsheen.mom.base.source.pojo.entity.BusiDocumentItem;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.DataMetadata;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.MinIOUtils;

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
@Service("data")
public class ObjDataStrategyImpl implements ComponentStrategy {

	private final MinIOUtils minIOUtils;

	public ObjDataStrategyImpl(MinIoClientConfig minIoClientConfig) {
		minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
				minIoClientConfig.getSecretKey());
	}

	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
			throws Exception {

		return CollUtil.toList(analysisObjDataConflict(relativePath, info, replace, filePath));
	}

	private Conflict analysisObjDataConflict(String relativePath, String info, String iml, String filePath)
			throws Exception {
		Conflict conflict = new Conflict();
		conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
		conflict.setOrgFilepath(filePath);
		conflict.setResIml(iml);
		conflict.setResContent(info);
		DataMetadata dataBasedata = BeanUtil.mapToBean(JSON.parseObject(info), DataMetadata.class, true,
				CopyOptions.create());
		BusiDocument busiDocument = describeToBusiDocument(dataBasedata);
		conflict.setId(UUID.randomUUID().toString());
		String minioStorPath = busiDocument.getDocuStorePath();
		conflict.setResFilepath(minioStorPath);
		// 判断存储的对象是否存在
		if (minIOUtils.isObjectExist(BucketLibType.DATA_BUCKET.toString(), minioStorPath)) {
			// 获取场景单元的内容比对
			InputStream is = minIOUtils.getObject(BucketLibType.DATA_BUCKET.toString(), minioStorPath);
			String content = IoUtil.read(is, Charset.forName("UTF-8"));
			boolean isEq = true;
			// 如果获取的文件内容不为空
			if (StringUtils.isNotEmpty(content)) {
				BusiDocument busiDocumentTarget = BeanUtil.mapToBean(
						(StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)),
						BusiDocument.class, true, CopyOptions.create());
				isEq = busiDocument.equals(busiDocumentTarget);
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
		conflict.setConfVersion(busiDocument.getVersion());
		conflict.setCreatedBy("system");
		conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
		conflict.setCreationIp(Ipv4Util.LOCAL_IP);
		conflict.setResType(ResLibType.OBEJCT_DATA.toString());
		conflict.setResId(busiDocument.getDocuCode());
		return conflict;
	}

	private BusiDocument describeToBusiDocument(DataMetadata metadata) {
		BusiDocument busiDocument = new BusiDocument();
		busiDocument.setDocuName(metadata.getMeta().getName());
		busiDocument.setDocuCode(metadata.getMeta().getCode());
		busiDocument.setDocuDesc(metadata.getMeta().getDescribe());
		busiDocument.setVersion(
				StringUtils.isNotEmpty(metadata.getMeta().getVersion()) ? metadata.getMeta().getVersion() : "1.00");
		busiDocument.setDocuId(metadata.getMeta().getCode() + "_" + busiDocument.getVersion());
		busiDocument.setDocuStorePath(metadata.getMeta().getCode() + "/" + metadata.getMeta().getCode()
				+ FileSuffixEnum.OBJ_DATA + FileEndEnum.INFO);
		busiDocument.setCreatedBy(metadata.getMeta().getCreator());
		busiDocument.setItems(metadata.getSource().getAttributes() != null
				? getDocumentItems(metadata.getSource().getAttributes(), busiDocument.getDocuId())
				: new ArrayList<BusiDocumentItem>());
		if (metadata.getMeta().getCreateTime() != 0) {
			busiDocument.setCreationDate(
					new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(metadata.getMeta().getCreateTime())));
		}
		if (metadata.getMeta().getUpdateTime() != 0) {
			busiDocument.setLastEditDate(
					new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(metadata.getMeta().getUpdateTime())));
		}
		return busiDocument;
	}

	private List<BusiDocumentItem> getDocumentItems(List<DataMetadata.Attribute> attributes, String docuId) {
		List<BusiDocumentItem> items = new ArrayList<>();
		for (DataMetadata.Attribute attribute : attributes) {
			BusiDocumentItem item = new BusiDocumentItem();
			item.setItemId(attribute.getId());
			item.setItemName(attribute.getName());
			item.setItemType(attribute.getType());
			item.setDocuId(docuId);
			items.add(item);
		}
		return items;
	}

}
