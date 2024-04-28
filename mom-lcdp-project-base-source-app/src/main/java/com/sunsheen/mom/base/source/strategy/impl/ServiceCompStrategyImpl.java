/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionStatus;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.CompMapper;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.entity.CompServ;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.ServiceCompMetadata;
import com.sunsheen.mom.base.source.service.MemoryService;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.json.JSONUtil;

/**
 * @author zhengfan
 * @date 2024年4月11日
 */
@Service(BaseSourceConstants.SERVICE_COMP)
public class ServiceCompStrategyImpl implements ComponentStrategy<CompServ> {

	@Autowired
	private CommonParameterCfg parameterCfg;

	@Autowired
	private CompMapper compMapper;

	@Autowired
	private TmpMapper tmpMapper;

	@Autowired
	private MemoryService memoryService;

	@Override
	public void inputLib(Conflict conflict, String resType, String minioStorPath, List<CompServ> datas,
			Map<String, String> versionMap, String compImg, List<RelEntity>... relsEntities) throws Exception {
		// TODO Auto-generated method stub
		ComponentStrategy.super.inputLib(conflict, resType, minioStorPath, datas, versionMap, compImg, relsEntities);
	}

	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
			throws Exception {

		return Collections.emptyList();
	}

	private void inputServCompLib(Conflict conflict, String resType, String minioStorPath, List<CompServ> compServs,
			List<RelEntity>... relsEntities)
			throws Exception {
		try {
			List<RelEntity> busiBaseCompRels = relsEntities[0];
			List<RelEntity> compServAndFlowRels = relsEntities[1];
			// 将文件内容转化为可视化工具的的实例
			ServiceCompMetadata compMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()),
					ServiceCompMetadata.class, true, CopyOptions.create());
			CompServ compServ = ConvertUtil.describeToCompSerivce(compMetadata);
			// 覆盖
			if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
				// 修改数据库信息()
				compMapper.updateCompServMaxVersion(compServ);
				// 删除原来的对象
				memoryService.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
				// 创建新版本
			} else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
				compServs.add(compServ);
			}
			List<RelEntity> rels = new ArrayList<>();
			// 添加构件间的关联关系
			RelEntity rel = new RelEntity();
			rel.setPreId(compMetadata.getReference().getBelong());
			rel.setAfterId(compServ.getServId());
			rel.setCompType(ResLibType.SERV_COMP.toString());
			rel.setIsUpdw("Y");
			rel.setRelStorePath(compServ.getServPath());
			busiBaseCompRels.add(rel);
			rels.add(rel);
			// 添加服务组件与业务逻辑流关联关系
			List<String> flows = compMetadata.getReference().getBusiFlow();
			if (null != flows) {
				for (String pageFlow : flows) {
					rel = new RelEntity();
					rel.setPreId(compServ.getServId());
					rel.setAfterId(pageFlow);
					rel.setCompType(ResLibType.SERV_COMP.toString());
					rel.setIsUpdw("N");
					rel.setRelStorePath(compServ.getServPath());
					rels.add(rel);
					compServAndFlowRels.add(rel);
				}
			}
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(), compServ.getServPath(),
					new ByteArrayInputStream(JSONUtil.toJsonStr(compServ).getBytes()));
			// 上传iml文件内容
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
					new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
			// 上传src文件内容（源文件）
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
					new ByteArrayInputStream(conflict.getResContent().getBytes()));

		} catch (Exception e) {
			throw new TransactionalException("服务构件入库异常：" + e.getMessage(), e);
		}
	}

}
