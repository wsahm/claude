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
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.pojo.PageLogic;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.PageFlowMetadata;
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
@Service(BaseSourceConstants.PAGE_LOGIC)
public class PageLogicStrategyImpl implements ComponentStrategy{
	private final MinIOUtils minIOUtils;
	@Autowired
	private CommonParameterCfg parameterCfg;

	@Autowired
	private TmpMapper tmpMapper;

	public PageLogicStrategyImpl(MinIoClientConfig minIoClientConfig) {
		minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
				minIoClientConfig.getSecretKey());
	}

	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
			throws Exception {
		return analysisPageLogicConflict(relativePath, info, filePath);
	}
	
	/**
	 * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/11/6 16:21
	 * @author LQ
	 * @Describe 解析页面逻辑流获取冲突信息
	 * @params [relativePath, info, filePath]
	 */
	private List<Conflict> analysisPageLogicConflict(String relativePath, String info, String filePath)
			throws Exception {
		List<Conflict> conflicts = new ArrayList<>();
		Conflict conflict = new Conflict();
		conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
		conflict.setOrgFilepath(filePath);
		PageFlowMetadata flowMetadata = BeanUtil.mapToBean(JSON.parseObject(info), PageFlowMetadata.class, true,
				CopyOptions.create());
		conflict.setResIml(JSONUtil.toJsonStr(flowMetadata.getReference()));
		conflict.setResContent(info);
		conflict.setId(UUID.randomUUID().toString());
		PageLogic pageLogic = describeToPageLogic(flowMetadata);
		String minioStorPath = pageLogic.getLogiStorePath();
		conflict.setResFilepath(minioStorPath);
		// 判断存储的对象是否存在
		if (minIOUtils.isObjectExist(BucketLibType.PAGELOGIC_BUCKET.toString(), minioStorPath)) {
			// 获取场景单元的内容比对
			InputStream is = minIOUtils.getObject(BucketLibType.PAGELOGIC_BUCKET.toString(), minioStorPath);
			String content = IoUtil.read(is, Charset.forName("UTF-8"));
			boolean isEq = true;
			// 如果获取的文件内容不为空
			if (StringUtils.isNotEmpty(content)) {
				PageLogic pagelogicTarget = BeanUtil.mapToBean(
						(StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)),
						PageLogic.class, true, CopyOptions.create());
				isEq = pageLogic.equals(pagelogicTarget);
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
		conflict.setConfVersion(pageLogic.getVersion());
		conflict.setCreatedBy("system");
		conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
		conflict.setCreationIp(Ipv4Util.LOCAL_IP);
		conflict.setResType(ResLibType.PAGE_LOGIC.toString());
		conflict.setResId(pageLogic.getLogiId());
		conflicts.add(conflict);
//        /****************************************获取页面组件列表的冲突信息*****************************************/
//        List<PageFlowCompMetadata> pageFlowCompMetadatas = flowMetadata.getComponent()!=null?flowMetadata.getComponent():new ArrayList<>();
//        for (PageFlowCompMetadata compMetadata : pageFlowCompMetadatas) {
//            CompPagelogic compPagelogic = describeToCompPageLogic(compMetadata);
//            Conflict compConflict = new Conflict();
//            compConflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
//            compConflict.setOrgFilepath(filePath);
//            compConflict.setResIml(JSONUtil.toJsonStr(compMetadata.getReference()));
//            compConflict.setResContent(JSONUtil.toJsonStr(compMetadata));
//            compConflict.setResFilepath(compPagelogic.getPagelogicPath());
//            compConflict.setId(UUID.randomUUID().toString());
//            //判断逻辑流组件的存储桶是否存在
//            if (minIOUtils.bucketExists(BucketLibType.PAGELOGICCOMP_BUCKET.toString())) {
//                //判断存储的对象是否存在
//                if (minIOUtils.isObjectExist(BucketLibType.PAGELOGICCOMP_BUCKET.toString(), minioStorPath)) {
//                    //获取逻辑流构件的内容比对
//                    InputStream is = minIOUtils.getObject(BucketLibType.PAGELOGICCOMP_BUCKET.toString(), minioStorPath);
//                    String content = IoUtil.read(is, Charset.forName("UTF-8"));
//                    boolean isEq = true;
//                    //如果获取的文件内容不为空
//                    if (StringUtils.isNotEmpty(content)) {
//                        CompPagelogic pageFlowCompTarget = BeanUtil.mapToBean((StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), CompPagelogic.class, true, CopyOptions.create());
//                        isEq = compPagelogic.equals(pageFlowCompTarget);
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
//            compConflict.setConfVersion(compPagelogic.getPagelogicVersion() + "");
//            compConflict.setCreatedBy("system");
//            compConflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
//            compConflict.setCreationIp(Ipv4Util.LOCAL_IP);
//            compConflict.setResType(ResLibType.PAGE_LOGIC_COMP.toString());
//            compConflict.setResId(compPagelogic.getPagelogicId());
//            conflicts.add(compConflict);
//        }
//        JSONObject resIml=JSONObject.fromObject(flowMetadata.getReference());
//        resIml.put("components",flowMetadata.getComponent()!=null?flowMetadata.getComponent():new ArrayList<>());
//        conflict.setResIml(JSONUtil.toJsonStr(resIml));
		return conflicts;
	}
	
	private PageLogic describeToPageLogic(PageFlowMetadata flowMetadata) {
		PageLogic pageLogic = new PageLogic();
		pageLogic.setLogiCode(flowMetadata.getMeta().getCode());
		pageLogic.setLogiName(flowMetadata.getMeta().getName());
		pageLogic.setLogiDesc(flowMetadata.getMeta().getDescribe());
		pageLogic.setLogiInfo(JSONUtil.toJsonStr(flowMetadata));
		pageLogic.setVersion(
				StringUtils.isNotEmpty(flowMetadata.getMeta().getVersion()) ? flowMetadata.getMeta().getVersion()
						: "1.00");
		pageLogic.setLogiId(flowMetadata.getMeta().getCode() + "_" + pageLogic.getVersion());
		pageLogic.setLogiStorePath(flowMetadata.getMeta().getCode() + "/" + flowMetadata.getMeta().getCode()
				+ FileSuffixEnum.PAGE + FileEndEnum.INFO);
		pageLogic.setCreatedBy(flowMetadata.getMeta().getCreator());
		if (flowMetadata.getMeta().getCreateTime() != 0) {
			pageLogic.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(flowMetadata.getMeta().getCreateTime())));
		}
		if (flowMetadata.getMeta().getUpdateTime() != 0) {
			pageLogic.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(flowMetadata.getMeta().getUpdateTime())));
		}
		return pageLogic;
	}

}
