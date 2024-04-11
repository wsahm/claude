/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl.obj;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.CompMapper;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.ObjRole;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.RoleMetadata;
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
@Service("role")
public class ObjRoleStrategyImpl implements ComponentStrategy {

	private final MinIOUtils minIOUtils;
	@Autowired
	private CommonParameterCfg parameterCfg;

	@Autowired
	private CompMapper compMapper;

	@Autowired
	private TmpMapper tmpMapper;

	public ObjRoleStrategyImpl(MinIoClientConfig minIoClientConfig) {
		minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
				minIoClientConfig.getSecretKey());
	}


	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)  throws Exception {
		
		return CollUtil.toList(analysisObjRoleConflict(relativePath, info, filePath));
	}

	private Conflict analysisObjRoleConflict(String relativePath, String info, String filePath) throws Exception {
		Conflict conflict = new Conflict();
		conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
		conflict.setOrgFilepath(filePath);
		RoleMetadata roleMetadata = BeanUtil.mapToBean(JSON.parseObject(info), RoleMetadata.class, true,
				CopyOptions.create());
		conflict.setResIml(JSONUtil.toJsonStr(roleMetadata.getReference()));
		conflict.setResContent(JSONUtil.toJsonStr(roleMetadata));
		ObjRole role = describeToRole(roleMetadata);
		conflict.setId(UUID.randomUUID().toString());
		String minioStorPath = role.getStorPath();
		conflict.setResFilepath(minioStorPath);
		// 判断存储的对象是否存在
		if (minIOUtils.isObjectExist(BucketLibType.SCENEUNIT_BUCKET.toString(), minioStorPath)) {
			// 获取场景单元的内容比对
			InputStream is = minIOUtils.getObject(BucketLibType.SCENEUNIT_BUCKET.toString(), minioStorPath);
			String content = IoUtil.read(is, Charset.forName("UTF-8"));
			boolean isEq = true;
			// 如果获取的文件内容不为空
			if (StringUtils.isNotEmpty(content)) {
				ObjRole roleTarget = BeanUtil.mapToBean(
						(StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)),
						ObjRole.class, true, CopyOptions.create());
				isEq = role.equals(roleTarget);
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
		conflict.setConfVersion(role.getVersion() + "");
		conflict.setCreatedBy("system");
		conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
		conflict.setCreationIp(Ipv4Util.LOCAL_IP);
		conflict.setResType(ResLibType.OBJECT_ROLE.toString());
		conflict.setResId(role.getCode());
		return conflict;
	}

	private ObjRole describeToRole(RoleMetadata roleMetadata) {
		ObjRole role = new ObjRole();
		role.setName(roleMetadata.getMeta().getName());
		role.setCode(roleMetadata.getMeta().getCode());
		role.setDesc(roleMetadata.getMeta().getDescribe());
		role.setVersion(Double.parseDouble(
				StringUtils.isNotEmpty(roleMetadata.getMeta().getVersion()) ? roleMetadata.getMeta().getVersion()
						: "1.00"));
		role.setId(roleMetadata.getMeta().getCode() + "_" + role.getVersion());
		role.setStorPath(roleMetadata.getMeta().getCode() + "/" + roleMetadata.getMeta().getCode()
				+ FileSuffixEnum.OBJ_ROLE + FileEndEnum.INFO);
		role.setCreatedBy(roleMetadata.getMeta().getCreator());
		if (roleMetadata.getMeta().getCreateTime() != 0) {
			role.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(roleMetadata.getMeta().getCreateTime())));
		}
		if (roleMetadata.getMeta().getUpdateTime() != 0) {
			role.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(roleMetadata.getMeta().getUpdateTime())));
		}
		return role;
	}
}
