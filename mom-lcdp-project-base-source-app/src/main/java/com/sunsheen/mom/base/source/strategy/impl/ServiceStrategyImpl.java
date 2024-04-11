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
import com.sunsheen.mom.base.source.dao.CompMapper;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.FuncServ;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.ServiceMetadata;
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
@Service("service")
public class ServiceStrategyImpl implements ComponentStrategy {

	private final MinIOUtils minIOUtils;
	@Autowired
	private CommonParameterCfg parameterCfg;

	@Autowired
	private CompMapper compMapper;

	@Autowired
	private TmpMapper tmpMapper;

	public ServiceStrategyImpl(MinIoClientConfig minIoClientConfig) {
		minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
				minIoClientConfig.getSecretKey());
	}


	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)  throws Exception {
		
		return analysisServiceConflict(relativePath, info, filePath);
	}

	private List<Conflict> analysisServiceConflict(String relativePath, String info, String filePath) throws Exception {
		List<Conflict> conflicts = new ArrayList<>();

		Conflict conflict = new Conflict();
		conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
		conflict.setOrgFilepath(filePath);
		ServiceMetadata serviceMetadata = BeanUtil.mapToBean(JSON.parseObject(info), ServiceMetadata.class, true,
				CopyOptions.create());
		conflict.setResIml(JSONUtil.toJsonStr(serviceMetadata.getReference()));
		conflict.setResContent(info);
		FuncServ funcServ = describeToService(serviceMetadata);
		conflict.setId(UUID.randomUUID().toString());
		String minioStorPath = funcServ.getStorePath();
		conflict.setResFilepath(minioStorPath);
		// 判断存储的对象是否存在
		if (minIOUtils.isObjectExist(BucketLibType.SERVICE_BUCKET.toString(), minioStorPath)) {
			// 获取场景单元的内容比对
			InputStream is = minIOUtils.getObject(BucketLibType.SERVICE_BUCKET.toString(), minioStorPath);
			String content = IoUtil.read(is, Charset.forName("UTF-8"));
			boolean isEq = true;
			// 如果获取的文件内容不为空
			if (StringUtils.isNotEmpty(content)) {
				FuncServ servTarget = BeanUtil.mapToBean(
						(StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)),
						FuncServ.class, true, CopyOptions.create());
				isEq = funcServ.equals(servTarget);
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
		conflict.setConfVersion(funcServ.getVersion() + "");
		conflict.setCreatedBy("system");
		conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
		conflict.setCreationIp(Ipv4Util.LOCAL_IP);
		conflict.setResType(ResLibType.SERVICE.toString());
		conflict.setResId(funcServ.getId());
		conflicts.add(conflict);
//        /****************************************获取服务构件列表的冲突信息*****************************************/
//        List<ServiceCompMetadata> serviceCompMetadatas = serviceMetadata.getComponent() != null ? serviceMetadata.getComponent() : new ArrayList<ServiceCompMetadata>();
//        for (ServiceCompMetadata compMetadata : serviceCompMetadatas) {
//            CompServ compServ = describeToCompSerivce(compMetadata);
//            Conflict compConflict = new Conflict();
//            compConflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
//            compConflict.setOrgFilepath(filePath);
//            compConflict.setResIml(JSONUtil.toJsonStr(compMetadata.getReference()));
//            compConflict.setResContent(JSONUtil.toJsonStr(compMetadata));
//            compConflict.setResFilepath(compServ.getServPath());
//            compConflict.setId(UUID.randomUUID().toString());
//            //判断页面组件的存储桶是否存在
//            if (minIOUtils.bucketExists(BucketLibType.SERVCOMP_BUCKET.toString())) {
//                //判断存储的对象是否存在
//                if (minIOUtils.isObjectExist(BucketLibType.SERVCOMP_BUCKET.toString(), minioStorPath)) {
//                    //获取页面组件的内容比对
//                    InputStream is = minIOUtils.getObject(BucketLibType.SERVCOMP_BUCKET.toString(), minioStorPath);
//                    String content = IoUtil.read(is, Charset.forName("UTF-8"));
//                    boolean isEq = true;
//                    //如果获取的文件内容不为空
//                    if (StringUtils.isNotEmpty(content)) {
//                        ServiceCompMetadata servCompTarget = BeanUtil.mapToBean((StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), ServiceCompMetadata.class, true, CopyOptions.create());
//                        isEq = compServ.equals(servCompTarget);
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
//            compConflict.setConfVersion(compServ.getServVersion() + "");
//            compConflict.setCreatedBy("system");
//            compConflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
//            compConflict.setCreationIp(Ipv4Util.LOCAL_IP);
//            compConflict.setResType(ResLibType.SERV_COMP.toString());
//            compConflict.setResId(compServ.getServId());
//            conflicts.add(compConflict);
//        }
		// 不解析构件只要关联关系
//        JSONObject resIml=JSONObject.fromObject(serviceMetadata.getReference());
//        resIml.put("components",serviceMetadata.getComponent()!=null?serviceMetadata.getComponent():new ArrayList<>());
//        conflict.setResIml(JSONUtil.toJsonStr(resIml));
		return conflicts;
	}
	
	private FuncServ describeToService(ServiceMetadata serviceMetadata) {
		FuncServ funcServ = new FuncServ();
		funcServ.setCode(serviceMetadata.getMeta().getCode());
		funcServ.setName(serviceMetadata.getMeta().getName());
		funcServ.setDesc(serviceMetadata.getMeta().getDescribe());
		funcServ.setStorePath(serviceMetadata.getMeta().getCode() + "/" + serviceMetadata.getMeta().getCode()
				+ FileSuffixEnum.SERVICE + FileEndEnum.INFO);
		funcServ.setVersion(Double.parseDouble(
				StringUtils.isNotEmpty(serviceMetadata.getMeta().getVersion()) ? serviceMetadata.getMeta().getVersion()
						: "1.00"));
		funcServ.setId(serviceMetadata.getMeta().getCode() + "_" + funcServ.getVersion());
		funcServ.setUrl(serviceMetadata.getMeta().getAddr());
		funcServ.setArgs(JSONUtil.toJsonStr(serviceMetadata.getMeta().getArgs()));
		funcServ.setRet(serviceMetadata.getMeta().getRet());
		funcServ.setLibType(serviceMetadata.getMeta().getType());
		funcServ.setHkdasInfo(JSONUtil.toJsonStr(serviceMetadata));
		funcServ.setCreatedBy(serviceMetadata.getMeta().getCreator());
		funcServ.setCompServices(serviceMetadata.getComponent());
		if (serviceMetadata.getMeta().getCreateTime() != 0) {
			funcServ.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(serviceMetadata.getMeta().getCreateTime())));
		}
		if (serviceMetadata.getMeta().getUpdateTime() != 0) {
			funcServ.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(serviceMetadata.getMeta().getUpdateTime())));
		}
		return funcServ;
	}

}
