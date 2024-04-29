package com.sunsheen.mom.base.source.service.impl;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.CompMapper;
import com.sunsheen.mom.base.source.dao.ConflictMapper;
import com.sunsheen.mom.base.source.dao.DataModelMapper;
import com.sunsheen.mom.base.source.dao.DomainMapper;
import com.sunsheen.mom.base.source.dao.FuncServMapper;
import com.sunsheen.mom.base.source.dao.LibTdlMapper;
import com.sunsheen.mom.base.source.dao.ObjectLibMapper;
import com.sunsheen.mom.base.source.dao.PageLogicMapper;
import com.sunsheen.mom.base.source.dao.PageMapper;
import com.sunsheen.mom.base.source.dao.RelMapper;
import com.sunsheen.mom.base.source.dao.SceneMapper;
import com.sunsheen.mom.base.source.dao.SceneUnitMapper;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.factory.ComponentStrategyFactory;
import com.sunsheen.mom.base.source.pojo.Page;
import com.sunsheen.mom.base.source.pojo.PageLogic;
import com.sunsheen.mom.base.source.pojo.entity.BusiDocument;
import com.sunsheen.mom.base.source.pojo.entity.BusiDocumentItem;
import com.sunsheen.mom.base.source.pojo.entity.CompPage;
import com.sunsheen.mom.base.source.pojo.entity.CompPagelogic;
import com.sunsheen.mom.base.source.pojo.entity.CompServ;
import com.sunsheen.mom.base.source.pojo.entity.CompType;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.DataModelMain;
import com.sunsheen.mom.base.source.pojo.entity.Domain;
import com.sunsheen.mom.base.source.pojo.entity.FuncServ;
import com.sunsheen.mom.base.source.pojo.entity.LibTdl;
import com.sunsheen.mom.base.source.pojo.entity.ObjRole;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.entity.Scene;
import com.sunsheen.mom.base.source.pojo.entity.SceneUnit;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.NpmPageCompMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.PageCompMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.PageFlowCompMetadata;
import com.sunsheen.mom.base.source.pojo.tmp.MomBrTbTmp;
import com.sunsheen.mom.base.source.service.AnalysisResService;
import com.sunsheen.mom.base.source.service.StorageService;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;
import com.sunsheen.mom.base.source.utils.TokenUtil;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.json.JSONUtil;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.Resource;

@Service
public class AnalysisResServiceImpl implements AnalysisResService{
	private static final Logger logger = LoggerFactory.getLogger(AnalysisResServiceImpl.class);
	private final static String ZIP_SUFFIX = ".hpk";
	private final static String HANDLE_TYPE_COVER = "cover";
	private final static String HANDLE_TYPE_CREATE = "create";
	private final static String NPM_CODE_SUFFIX = ".npmcode.zip";
	@Resource
	private ConflictMapper conflictMapper;
	@Resource
	private DomainMapper domainMapper;
	@Resource
	private SceneMapper sceneMapper;
	@Resource
	private CompMapper compMapper;
	@Resource
	private SceneUnitMapper sceneUnitMapper;
	@Resource
	private PageLogicMapper pageLogicMapper;
	@Resource
	private LibTdlMapper libTdlMapper;
	@Resource
	private DataModelMapper dataModelMapper;
	@Resource
	private ObjectLibMapper objectLibMapper;
	@Resource
	private FuncServMapper funcServMapper;
	@Resource
	private PageMapper pageMapper;
	@Resource
	private RelMapper relMapper;

	@Autowired
	private TmpMapper tmpMapper;
	@Resource
	private DataSourceTransactionManager transactionManager;

	private DefaultTransactionDefinition transactionDefinition;
	private TransactionStatus transactionStatus;
	@Autowired
	private StorageService memoryService;

	/**
	 * 存储场景、场景单元、页面与其对应版本
	 */
	private Map<String, String> versionMap = new HashMap<>();


	/**
	 * @return java.util.Map || created at 2023/8/18 9:25 //返回文件名对应文件内容的Map
	 * @author LQ
	 * @Describe 拉取Minio中的压缩文件解压到本地并读取
	 * @params [bucketName, filePath]
	 */
	@Override
	public Map<String, Object> decompressZipRes(String bucketName, String filePath, String targetFold)
			throws Exception {
		Map<String, Object> retMap = new ConcurrentHashMap<String, Object>();
		InputStream is = memoryService.getObject(bucketName, filePath);
		FileUtil.mkdir(targetFold);
		try {
			ZipUtil.unzip(is, new File(targetFold), CharsetUtil.CHARSET_GBK);
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
		}

		String unzipFoldName = (filePath.contains("/") ? filePath.substring(filePath.lastIndexOf("/") + 1) : filePath)
				.replace(ZIP_SUFFIX, "");

		String unzipFold = targetFold + File.separator
				+ (unzipFoldName.contains(".") ? unzipFoldName.substring(0, unzipFoldName.indexOf("."))
						: unzipFoldName);
		if (!FileUtil.exist(unzipFold)) {
			unzipFold = targetFold;
		}
		List<File> files = FileUtil.loopFiles(unzipFold);
		if (files.size() == 0) {
			throw new Exception("压缩格式有误，请检查是否为zip压缩格式或者压缩包的中是否至少包含了一层目录");
		}
		for (File file : files) {
			if (file.getName().endsWith(".zip") || file.getName().endsWith(".hpk")) {
				retMap.put(file.getPath().replaceAll("\\\\", "/").split(targetFold)[1].substring(1),
						new FileInputStream(file));
			} else {
				retMap.put(file.getPath().replaceAll("\\\\", "/").split(targetFold)[1].substring(1),
						FileUtil.readUtf8String(file));
			}
		}
		FileUtil.del(targetFold);

		return retMap;
	}

	/********************************************************************************
	 * 根据上传的临时文件进行与现有库比对获取各对象的冲突信息
	 *******************************************************************************/
	/**
	 * @return java.util.List<com.sunsheen.cn.mombr.entity.Conflict> || created at
	 *         2023/8/22 14:12
	 * @author LQ
	 * @Describe 分析冲突信息形成冲突列表
	 * @params [fileMap]
	 */
	@Override
	public List<Conflict> analysisConflict(Map<String, Object> fileMap, String filePath, String targetPath)
			throws Exception {
		List<Conflict> conflicts = new ArrayList<>();
		for (String key : fileMap.keySet()) {
			if (!key.endsWith(BaseSourceConstants.INFO_SUFFIX)) {
				continue;
			}
			int n = key.length();
			int lastIndex = StrUtil.lastIndexOf(key, ".", n, false);
			int tmp = StrUtil.lastIndexOf(key, ".", lastIndex - 1, false);
			FileSuffixEnum suffixEnum = FileSuffixEnum.getByContainsValue(key.substring(tmp, lastIndex));
			FileEndEnum fileEndEnum = FileEndEnum.getByValue(key.substring(key.lastIndexOf(".")));
			// suffixEnum不为空并且为info时
			if (suffixEnum != null && fileEndEnum != null && fileEndEnum.equals(FileEndEnum.INFO)) {
				String replace = key.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString());
				String type = ConvertUtil.convertFileSuffixToType(suffixEnum);
				ComponentStrategy componentStrategy = SpringContextUtil.getBean(type, ComponentStrategy.class);
				List<Conflict> coflictItemList = componentStrategy.analysisConflict(key, fileMap.get(key).toString(),
						replace, filePath);
				conflicts.addAll(coflictItemList);
				// 如果是npm的源码压缩包则直接上传导源码库中
			} else if (key.endsWith(NPM_CODE_SUFFIX)) {
				memoryService.uploadFile(BucketLibType.NPM_CODE_BUCKET.toString(), key, (FileInputStream) fileMap.get(key));
			}
		}
		FileUtil.del(targetPath);
		return conflicts;
	}

	/**
	 * @return int || created at 2023/8/25 11:24
	 * @author LQ
	 * @Describe 保存冲突信息到数据库
	 * @params [conflicts]
	 */
	@Transactional(rollbackFor = TransactionalException.class)
	public int addConflicts(List<Conflict> conflicts, String templibId) throws TransactionalException {
		int n = 0;
		try {
			n = conflictMapper.addConflicts(conflicts, templibId);
		} catch (Exception e) {
			throw new TransactionalException("保存冲突信息异常");
		}
		return n;
	}

	/********************************************************************************
	 * 根据冲突信息进行审批入库操作
	 *******************************************************************************/
	/**
	 * @return void || created at 2023/8/29 10:21
	 * @author LQ
	 * @Describe 根据处理的冲突ID进行资源入库操作
	 * @params [ids]
	 */
	@Override
//    @Transactional(rollbackFor = TransactionalException.class)
	public void inputLibByTempFileId(List<Conflict> conflicts, String templibId) throws TransactionalException {

		List<Domain> domains = new ArrayList<>();
		List<Scene> scenes = new ArrayList<>();
		List<SceneUnit> sceneunits = new ArrayList<>();
		// 组件类型
		List<CompType> compTypes = new ArrayList<>();

		// 场景单元和数据对象、角色、页面的关联关系
		List<RelEntity> unitAndLibRels = new ArrayList<>();
		List<CompPagelogic> pagelogiccomps = new ArrayList<>();
		List<PageLogic> pagelogics = new ArrayList<>();
		// 页面逻辑流与页面逻辑流构件
		List<RelEntity> flowAndCompRels = new ArrayList<>();
		// 逻辑流构件内部关联关系
		List<RelEntity> flowCompInnerRels = new ArrayList<>();

		List<DataModelMain> dataModels = new ArrayList<>();
		List<ObjRole> roles = new ArrayList<>();
		List<BusiDocument> datas = new ArrayList<>();

		List<FuncServ> servs = new ArrayList<>();
		List<CompServ> compServs = new ArrayList<>();
		// 服务构件和业务逻辑流的关联关系
		List<RelEntity> compServAndFlowRels = new ArrayList<>();
		// 服务与服务构件
		List<RelEntity> servAndCompRels = new ArrayList<>();
		// 服务与服务构件
		List<RelEntity> servCompInnerRels = new ArrayList<>();

		// 页面、页面组件、页面和组件关系、
		List<Page> pages = new ArrayList<>();
		List<CompPage> compPages = new ArrayList<>();
		// 页面和组件的关联关系
		List<RelEntity> pageAndCompRels = new ArrayList<>();
		// 页面组件内部关联关系
		List<RelEntity> pageCompInnerRels = new ArrayList<>();
		// 页面组件和逻辑流的关联关系
		List<RelEntity> compPageAndFlowRels = new ArrayList<>();

		// 获取冲突的信息
		List<Conflict> norMalConflicts = conflictMapper.getConflictsListByTemplibIdAndConfType(templibId, "normal");
		conflicts.addAll(norMalConflicts);
		// 手动事务管理
		transactionDefinition = new DefaultTransactionDefinition();
		// 创建新的事务
		transactionDefinition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		transactionStatus = transactionManager.getTransaction(transactionDefinition);
		// 获取临时库中构件的预览图
		LibTdl libTdl = libTdlMapper.selectLibTdlById(templibId);
		String compImg = libTdl != null ? libTdl.getCompImg() : "";

		// 只当有需要处理的文件，才能继续
		if (conflicts.size() == 0) {
			return;
		}
		try {
			for (Conflict conflict : conflicts) {
				ComponentStrategyFactory.inputLib(conflict, domains, scenes, sceneunits, compTypes, pagelogiccomps,
						pagelogics, dataModels, roles, datas, servs, compServs, pages, compPages, unitAndLibRels,
						flowAndCompRels, flowCompInnerRels, compServAndFlowRels, servAndCompRels, servCompInnerRels,
						pageAndCompRels, pageCompInnerRels, compPageAndFlowRels, compImg, versionMap);
				// 以字节流的方式保存到正式库中去
				String resType = conflict.getResType().contains("_")
						? conflict.getResType().substring(conflict.getResType().lastIndexOf("_"))
						: conflict.getResType();
				ResLibType resLibType = ResLibType.getByValue(conflict.getResType());
				// 比对的文件则是一级目录/文件
				String minioStorPath = conflict.getResFilepath()
						.substring(StrUtil.lastIndexOf(conflict.getResFilepath(), "/", 2, false) + 1);
				switch (resLibType) {
				case COMP_TYPE:
					inputCompTypeLib(conflict, resType, minioStorPath, compTypes, transactionStatus);
					break;
				default:
					break;
				}
			}
			updateVersionMap(templibId);
			updateRelEntity(unitAndLibRels, pageAndCompRels, flowAndCompRels, pageCompInnerRels, flowCompInnerRels,
					servCompInnerRels);
			// 批量执行新增域
			saveDamian(domains);
			// 批量执行新增场景
			saveScene(scenes);
			// 批量执行新增场景单元
			saveSceneUnit(sceneunits, unitAndLibRels);
			// 批量保存页面信息
			savePages(pages, pageAndCompRels);
			// 批量保存页面逻辑流信息
			savePageLogics(pagelogics, flowAndCompRels);
			// 批量保存服务信息
			saveFuncServs(servs, servAndCompRels);
			// 保存构件类型
			saveCompTypes(compTypes);
			// 批量执行新增页面组件
			savePageComp(compPages, pageCompInnerRels);
			// 批量执行新增页面逻辑流构件
			savePageLogicComp(pagelogiccomps, flowCompInnerRels);
			// 批量保存服务构件
			saveServComp(compServs, servCompInnerRels);
			// 批量保存数据模型信息 TODO 发现mapper中没有add对应sql
			// saveDataModel(dataModels);
			// 批量保存角色信息
			saveObjRole(roles);
			// 批量保存数据对象信息
			saveObjData(datas);
			String path = libTdl.getStorePath();
			saveTmp(domains, scenes, sceneunits, pages, pagelogics, compPages, path);
			// 提交事务
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// 回滚事务
			transactionManager.rollback(transactionStatus);
			logger.error(e.getMessage(), e);
			throw new TransactionalException("资源入库异常：" + e.getMessage());
		}
		// 临时库中的压缩包是按照 打包的文件夹存储的
//        sceneConflicts.forEach(conflict -> {
//            String minioStorPath = conflict.getResFilepath().substring(StringUtils.lastOrdinalIndexOf(conflict.getResFilepath(), "/", 2) + 1);
//            //在场景下增加页面和逻辑流的关联关系
////            String page_pageFlowPath = conflict.getResFilepath().substring(0, conflict.getResFilepath().lastIndexOf("/")) + "/" + SceneSubFold.SCENE_PAGE_LOGIC_BUSINESS + "/.page_pageflow.iml";
////            //当关联关系文件不为空时
////            if (dataMap.get(page_pageFlowPath) != null && StringUtils.isNotEmpty(dataMap.get(page_pageFlowPath)) && !"[]".equals(dataMap.get(page_pageFlowPath))) {
////                pageAndLogicList.set(JSONUtil.toList((dataMap.get(page_pageFlowPath)), PageAndLogic.class));
////            } else {
//            pageAndLogicList.set(tmplist);
////            }
//            try {
//                inputScenePageAndLogicRels(minioStorPath, pageAndLogicList.get());
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        });

	}

	/**
	 * @param domains
	 * @param scenes
	 * @param sceneunits
	 * @param pages
	 * @param pagelogics
	 * @param path
	 */
	private void saveTmp(List<Domain> domains, List<Scene> scenes, List<SceneUnit> sceneunits, List<Page> pages,
			List<PageLogic> pagelogics, List<CompPage> compPages, String path) {
		List<MomBrTbTmp> tmps = new ArrayList<>();
		tmps.addAll(geTmpsByScenes(scenes, path));
		tmps.addAll(getTmpsByPageComps(compPages, path));
		tmps.addAll(getTmpsBySceneUnits(sceneunits, path));
		if (CollUtil.isEmpty(tmps)) {
			return;
		}
		tmpMapper.addTmps(tmps);
	}

	private Collection<? extends MomBrTbTmp> getTmpsBySceneUnits(List<SceneUnit> sceneunits, String path) {
		if (CollUtil.isEmpty(sceneunits)) {
			return Collections.emptyList();
		}
		List<MomBrTbTmp> result = new ArrayList<>();
		for (SceneUnit sceneUnit : sceneunits) {
			MomBrTbTmp momBrTbTmp = new MomBrTbTmp();
			String code = sceneUnit.getUnitCode();
			String version = versionMap.getOrDefault(code, BaseSourceConstants.INIT_VERSION).toString();
			momBrTbTmp.setId(code + "_" + version);
			momBrTbTmp.setPath(path);
			result.add(momBrTbTmp);
		}
		return result;
	}

	private List<MomBrTbTmp> getTmpsByPageComps(List<CompPage> compPages, String path) {
		if (CollUtil.isEmpty(compPages)) {
			return Collections.emptyList();
		}
		List<MomBrTbTmp> result = new ArrayList<>();
		for (CompPage compPage : compPages) {
			MomBrTbTmp momBrTbTmp = new MomBrTbTmp();
			String code = compPage.getPageCode();
			String version = versionMap.getOrDefault(code, BaseSourceConstants.INIT_VERSION).toString();
			momBrTbTmp.setId(code + "_" + version);
			momBrTbTmp.setPath(path);
			result.add(momBrTbTmp);
		}
		return result;
	}

	private List<MomBrTbTmp> geTmpsByScenes(List<Scene> scenes, String path) {
		if (CollUtil.isEmpty(scenes)) {
			return new ArrayList<>();
		}
		List<MomBrTbTmp> result = new ArrayList<>();
		for (Scene scene : scenes) {
			MomBrTbTmp momBrTbTmp = new MomBrTbTmp();
			String code = scene.getScenCode();
			String version = versionMap.getOrDefault(code, BaseSourceConstants.INIT_VERSION).toString();
			momBrTbTmp.setId(code + "_" + version);
			momBrTbTmp.setPath(path);
			result.add(momBrTbTmp);
		}
		return result;
	}

	/**
	 * 从冲突表中读取正常的配置用以指定某些内容版本
	 */
	private void updateVersionMap(String templibId) {
		List<Conflict> normalConflicts = conflictMapper.getConflictsListByTemplibIdAndConfType(templibId,
				ConflictType.NORMAL.toString());
		if (CollUtil.isEmpty(normalConflicts)) {
			return;
		}
		for (Conflict conflict : normalConflicts) {
			String resId = conflict.getResId();
			// 去除版本信息
			resId = resId.replaceAll("_.*", "");
			versionMap.put(resId, conflict.getConfVersion());
		}

	}

	private void updateRelEntity(List<RelEntity>... relEntityList) {
		if (relEntityList == null || relEntityList.length == 0) {
			return;
		}
		for (List<RelEntity> relEntitys : relEntityList) {
			if (CollUtil.isEmpty(relEntitys)) {
				continue;
			}
			for (RelEntity relEntity : relEntitys) {
				String code = relEntity.getPreId();
				if (!code.contains("_")) {
					String version = versionMap.getOrDefault(code, BaseSourceConstants.INIT_VERSION);
					relEntity.setPreId(code + "_" + version);
				}
				code = relEntity.getAfterId();
				code = code.replaceAll("_.*", "");
				String version = versionMap.getOrDefault(code, BaseSourceConstants.INIT_VERSION);
				relEntity.setAfterId(code + "_" + version);
			}

		}
	}

	/**
	 * @return void || created at 2023/10/23 15:53
	 * @author LQ
	 * @Describe 服务数据入库
	 * @params [conflict, resType, minioStorPath, datas]
	 */
	private void inputCompTypeLib(Conflict conflict, String resType, String minioStorPath, List<CompType> compTypes,
			TransactionStatus transactionStatus) throws Exception {
		try {
			NpmPageCompMetadata compMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()),
					NpmPageCompMetadata.class, true, CopyOptions.create());
			CompType compType = describeToCompType(compMetadata);
			// 覆盖
			if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
				// 修改数据库信息
				compMapper.updateCompTypeMaxVersion(compType);
				// 删除原来的对象
				memoryService.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
				// 创建新版本
			} else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
				compTypes.add(compType);
			}
			// 上传info文件内容
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath,
					new ByteArrayInputStream(JSONUtil.toJsonStr(compType).getBytes()));
			// 上传iml文件内容
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
					new ByteArrayInputStream(conflict.getResIml().getBytes()));
			// 上传src文件内容（源文件）
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
					new ByteArrayInputStream(conflict.getResContent().getBytes()));
		} catch (Exception e) {
			// 回滚事务
			transactionManager.rollback(transactionStatus);
			e.printStackTrace();
			throw new TransactionalException("构件类型入库异常：" + e.getMessage());
		}
	}

	/**
	 * @return void || created at 2023/10/20 9:47
	 * @author LQ
	 * @Describe 数据模型入库
	 * @params [conflict, resType, minioStorPath, dataModels]
	 */

	/**
	 * @return void || created at 2023/10/11 15:29
	 * @author LQ
	 * @Describe 页面组件入库
	 * @params [conflict, dataMap, resType, minioStorPath, pagelogics, compImg]
	 */
	private void inputPageCompLib(Conflict conflict, String resType, String minioStorPath, List<CompPage> compPages,
			List<RelEntity> busiBaseCompRels, List<RelEntity> compPageAndFlowRels, TransactionStatus transactionStatus)
			throws Exception {
		try {
			// 将文件内容转化为可视化工具的的实例
			PageCompMetadata compMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()),
					PageCompMetadata.class, true, CopyOptions.create());
			CompPage compPage = describeToCompPage(compMetadata);
//			String code = compPage.getPageCode();
//			String originVersion = compPage.getPageVersion();
			// 覆盖
			if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
				// 修改数据库信息()
				compMapper.updateCompPageMaxVersion(compPage);
				// 删除原来的对象
				memoryService.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
				// 创建新版本
			} else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
				compPages.add(compPage);
			}
			List<RelEntity> rels = new ArrayList<>();
			RelEntity rel = new RelEntity();
			if (compPage != null && StringUtils.isNotEmpty(compPage.getParentId())) {
				// 添加构件间的关联关系
				rel.setPreId(compPage.getParentId());
				rel.setAfterId(compPage.getPageId());
				rel.setCompType(ResLibType.PAGE_COMP.toString());
				rel.setIsUpdw("Y");
				rel.setRelStorePath(compPage.getPagePath());
				busiBaseCompRels.add(rel);
				rels.add(rel);
			}
			// 添加页面组件与逻辑流关联关系
			List<PageCompMetadata.PageFlow> flows = compMetadata.getReference().getPageFlows() != null
					? compMetadata.getReference().getPageFlows()
					: new ArrayList<>();
			for (PageCompMetadata.PageFlow pageFlow : flows) {
				rel = new RelEntity();
				rel.setPreId(compPage.getPageId());
				rel.setAfterId(pageFlow.getPageFlowCode());
				rel.setCompType(ResLibType.PAGE_COMP.toString());
				rel.setIsUpdw("N");
				rel.setRelStorePath(compPage.getPagePath());
				rels.add(rel);
				compPageAndFlowRels.add(rel);
			}
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(), compPage.getPagePath(),
					new ByteArrayInputStream(JSONUtil.toJsonStr(compPage).getBytes()));
			// 上传iml文件内容
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
					new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
			// 上传src文件内容（源文件）
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
					new ByteArrayInputStream(conflict.getResContent().getBytes()));

		} catch (Exception e) {
			e.printStackTrace();
			// 回滚事务
			transactionManager.rollback(transactionStatus);
			throw new TransactionalException("页面构件入库异常：" + e.getMessage());
		}
	}

	/**
	 * @return void || created at 2023/10/11 15:29
	 * @author LQ
	 * @Describe 服务组件入库
	 * @params [conflict, dataMap, resType, minioStorPath, pagelogics, compImg]
	 */
	

	/**
	 * @return void || created at 2023/10/11 15:29
	 * @author LQ
	 * @Describe 页面逻辑流组件入库
	 * @params [conflict, dataMap, resType, minioStorPath, pagelogics, compImg]
	 */
	
	/**
	 * @return void || created at 2023/10/11 15:29
	 * @author LQ
	 * @Describe 页面逻辑流组件入库
	 * @params [conflict, dataMap, resType, minioStorPath, pagelogics, compImg]
	 */
	

	/**
	 * @return com.sunsheen.cn.mombr.entity.FuncServ || created at 2023/10/23 15:42
	 * @author LQ
	 * @Describe 将info和iml文件中的信息转化为FuncServ服务对象
	 * @params [infoDescribe, imlDescribe]
	 */
	
	/**
	 * @return com.sunsheen.cn.mombr.entity.DataModelMain || created at 2023/10/20
	 *         10:36
	 * @author LQ
	 * @Describe 根据info和iml文件内容将其组装成CompPageLogic逻辑流构件对象
	 * @params [infoDescribe, imlDescribe]
	 */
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

	/**
	 * @return com.sunsheen.cn.mombr.entity.DataModelMain || created at 2023/10/20
	 *         10:36
	 * @author LQ
	 * @Describe 根据info和iml文件内容将其组装成CompPage页面对象
	 * @params [compMetadata]
	 */
	private CompPage describeToCompPage(PageCompMetadata compMetadata) {
		CompPage compPage = new CompPage();
		compPage.setPageType(compMetadata.getReference().getBelong());
		compPage.setPageCode(compMetadata.getMeta().getCode());
		compPage.setPageName(compMetadata.getMeta().getName());
		compPage.setPageDesc(compMetadata.getMeta().getDescribe());
		compPage.setPageInfo(JSONUtil.toJsonStr(compMetadata));
		compPage.setPageVersion(Double.parseDouble(
				StringUtils.isNotEmpty(compMetadata.getMeta().getVersion()) ? compMetadata.getMeta().getVersion()
						: "1.00"));
		compPage.setPageId(compMetadata.getMeta().getCode() + "_" + compPage.getPageVersion());
		compPage.setPagePath(compMetadata.getMeta().getCode() + "/" + compMetadata.getMeta().getCode()
				+ FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO);
		compPage.setCreatedBy(compMetadata.getMeta().getCreator());
		compPage.setPageView(compMetadata.getMeta().getCompView());
		compPage.setPageDemo(compMetadata.getMeta().getCompDemo());
		if (compMetadata.getMeta().getNpmAddr() != null
				&& StringUtils.isNotEmpty(compMetadata.getMeta().getNpmAddr())) {
			compPage.setNpmAddr(compMetadata.getMeta().getNpmAddr());
		}
		if (compMetadata.getMeta().getCreateTime() != 0) {
			compPage.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(compMetadata.getMeta().getCreateTime())));
		}
		if (compMetadata.getMeta().getUpdateTime() != 0) {
			compPage.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(compMetadata.getMeta().getUpdateTime())));
		}
		return compPage;
	}

	/**
	 * @return com.sunsheen.cn.mombr.entity.DataModelMain || created at 2023/10/20
	 *         10:36
	 * @author LQ
	 * @Describe 根据info和iml文件内容将其组装成CompType组件类型对象
	 * @params [infoDescribe, imlDescribe]
	 */
	private CompType describeToCompType(NpmPageCompMetadata compMetadata) {
		CompType compType = new CompType();
		compType.setCompTypeId(compMetadata.getCode());
		compType.setCompTypeCode(compMetadata.getCode());
		compType.setCompTypeName(compMetadata.getName());
		compType.setCompGridName("mom_br_tb_comp_page");
		compType.setCreatedBy(TokenUtil.getTokenUserId());
		compType.setCreationIp(Ipv4Util.LOCAL_IP);
		return compType;
	}

	/********************************************************************************
	 * 各库入库的方法
	 *******************************************************************************/

	/**
	 * @return double || created at 2023/8/29 9:43
	 * @author LQ
	 * @Describe 根据传入的最大版本字符串转化为下一个版本（默认+0.01）
	 * @params [maxVersion]
	 */
	private double getDoubleVersion(String maxVersion, double addValue) {
		// 设置默认值
		if (Double.isNaN(addValue)) {
			addValue = 0.01d;
		}
		return Double.parseDouble(maxVersion != null ? maxVersion : "0.99") + addValue;
	}

	/**
	 * @return int || created at 2023/8/25 17:37
	 * @author LQ
	 * @Describe 域批量入数据库
	 * @params [domains]
	 */
	private int saveDamian(List<Domain> domains) throws Exception {
		try {
			if (domains.size() > 0)
				return domainMapper.addDomains(domains);
		} catch (Exception e) {
			if (e.getMessage().contains("Duplicate entry")) {
				throw new Exception("其中有数据已存在，请考虑切换操作方式");
			} else {
				throw new Exception(e.getCause());
			}
		}
		return 0;
	}

	/**
	 * @return int || created at 2023/8/25 17:37
	 * @author LQ
	 * @Describe 场景批量入数据库
	 * @params [scenes]
	 */
	private void saveScene(List<Scene> scenes) throws Exception {
		try {
			if (scenes.size() > 0) {
				sceneMapper.addScenes(scenes);
				// 新增的场景都入临时库（其他）
//                sceneMapper.addSceneDomainRel(scenes);
			}
		} catch (Exception e) {
			if (e.getMessage().contains("Duplicate entry")) {
				throw new Exception("其中有数据已存在，请考虑切换操作方式");
			} else {
				throw new Exception(e.getCause());
			}
		}
	}

	/**
	 * @return int || created at 2023/8/25 17:38
	 * @author LQ
	 * @Describe 场景单元批量入数据库
	 * @params [sceneUnits]
	 */
	private int saveSceneUnit(List<SceneUnit> sceneUnits, List<RelEntity> unitAndLibRels) throws Exception {
		try {
			int n = 0;
			if (sceneUnits.size() > 0) {
				if ((n = sceneUnitMapper.addSceneUnits(sceneUnits)) > 0) {
					// 添加对象 数据对象、角色、页面
					if (unitAndLibRels.size() > 0) {
						n = relMapper.addUnitAndLibRels(unitAndLibRels);
					}
				}
				return n;
			} else {
				// 添加对象 数据对象、角色、页面
				if (unitAndLibRels.size() > 0) {
					n = relMapper.addUnitAndLibRels(unitAndLibRels);
				}
			}
		} catch (Exception e) {
			throw new Exception(e);

		}
		return 0;
	}

	/**
	 * @return int || created at 2023/8/25 17:59
	 * @author LQ
	 * @Describe 页面逻辑流批量入数据库
	 * @params [compPagelogics]
	 */
	private int savePageLogicComp(List<CompPagelogic> compPagelogics, List<RelEntity> flowCompInnerRels)
			throws Exception {
		try {
			if (compPagelogics.size() > 0) {
				int n = 0;
				if ((n = compMapper.addCompPagelogics(compPagelogics)) > 0) {
					if (flowCompInnerRels.size() > 0) {
						// 添加逻辑流构件内部关联信息
						return relMapper.addCompInnerRels(flowCompInnerRels);
					}
				}
			} else {
				if (flowCompInnerRels.size() > 0) {
					// 添加逻辑流构件内部关联信息
					return relMapper.addCompInnerRels(flowCompInnerRels);
				}
			}
		} catch (Exception e) {
			if (e.getMessage().contains("Duplicate entry")) {
				throw new Exception("其中有数据已存在，请考虑切换操作方式");
			} else {
				throw new Exception(e.getCause());
			}
		}
		return 0;
	}

	/**
	 * @return int || created at 2023/8/25 17:59
	 * @author LQ
	 * @Describe 页面构件批量入数据库
	 * @params [compPagelogics]
	 */
	private int savePageComp(List<CompPage> compPages, List<RelEntity> busiBaseComps) throws Exception {
		try {
			if (compPages.size() > 0) {
				// 添加组件信息
				if (compMapper.addCompPages(compPages) > 0) {
					if (busiBaseComps.size() > 0) {
						// 添加组件引用信息
						return relMapper.addCompInnerRels(busiBaseComps);
					}
				}
			} else {
				if (busiBaseComps.size() > 0) {
					// 添加组件引用信息
					return relMapper.addCompInnerRels(busiBaseComps);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			if (e.getMessage().contains("Duplicate entry")) {
				throw new Exception("其中有数据已存在，请考虑切换操作方式");
			} else {
				throw new Exception(e.getCause());
			}
		}
		return 0;
	}

	/**
	 * @return int || created at 2023/8/25 17:59
	 * @author LQ
	 * @Describe 服务构件批量入数据库
	 * @params [compPagelogics]
	 */
	private int saveServComp(List<CompServ> compServs, List<RelEntity> servCompInnerRels) throws Exception {
		try {
			if (compServs.size() > 0) {
				// 添加组件信息
				if (compMapper.addCompServs(compServs) > 0) {
					if (servCompInnerRels.size() > 0) {
						// 添加组件引用信息
						return relMapper.addCompInnerRels(servCompInnerRels);
					}
				}
			} else {
				if (servCompInnerRels.size() > 0) {
					// 添加组件引用信息
					return relMapper.addCompInnerRels(servCompInnerRels);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			if (e.getMessage().contains("Duplicate entry")) {
				throw new Exception("其中有数据已存在，请考虑切换操作方式");
			} else {
				throw new Exception(e.getCause());
			}
		}
		return 0;
	}

	/**
	 * @return int || created at 2023/8/25 17:59
	 * @author LQ
	 * @Describe 数据模型批量入数据库
	 * @params [compPagelogics]
	 */
	private int saveDataModel(List<DataModelMain> dataModels) throws Exception {
		try {
			if (dataModels.size() > 0) {
				// 添加数据模型信息
				int n = 0;
				if ((n = dataModelMapper.addDataModels(dataModels)) > 0) {
					// 添加数据源信息

					// 添加模型与数据源关联信息

					// 添加数据源表及详情信息

					// 添加数据源文件信息
					return n;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			if (e.getMessage().contains("Duplicate entry")) {
				throw new Exception("其中有数据已存在，请考虑切换操作方式");
			} else {
				throw new Exception(e.getCause());
			}
		}
		return 0;
	}

	/**
	 * @return int || created at 2023/8/25 17:59
	 * @author LQ
	 * @Describe 对象角色批量入数据库
	 * @params [compPagelogics]
	 */
	private int saveObjRole(List<ObjRole> roles) throws Exception {
		try {
			if (roles.size() > 0) {
				// 添加数据模型信息
				int n = 0;
				if ((n = objectLibMapper.addObjRoles(roles)) > 0) {
					// 添加数据源信息

					// 添加模型与数据源关联信息

					// 添加数据源表及详情信息

					// 添加数据源文件信息
					return n;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			if (e.getMessage().contains("Duplicate entry")) {
				throw new Exception("其中有数据已存在，请考虑切换操作方式");
			} else {
				throw new Exception(e.getCause());
			}
		}
		return 0;
	}

	/**
	 * @return int || created at 2023/8/25 17:59
	 * @author LQ
	 * @Describe 数据对象批量入数据库
	 * @params [compPagelogics]
	 */
	private int saveObjData(List<BusiDocument> datas) throws Exception {
		try {
			if (datas.size() > 0) {
				// 添加数据模型信息
				int n = 0;
				if ((n = objectLibMapper.addBusiDocus(datas)) > 0) {
					List<BusiDocumentItem> items = new ArrayList<>();
					datas.forEach(data -> {
						items.addAll(data.getItems());
					});
					// 添加对象从表信息
					if (items.size() > 0) {
						n = objectLibMapper.addBusiDocuItems(items);
					}
					return n;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			if (e.getMessage().contains("Duplicate entry")) {
				throw new Exception("其中有数据已存在，请考虑切换操作方式");
			} else {
				throw new Exception(e.getCause());
			}
		}
		return 0;
	}

	/**
	 * @return int || created at 2023/8/25 17:59
	 * @author LQ
	 * @Describe 服务批量入数据库
	 * @params [servs]
	 */
	private int saveFuncServs(List<FuncServ> servs, List<RelEntity> rels) throws Exception {
		try {
			if (servs.size() > 0) {
				// 添加数据模型信息
				int n = 0;
				if ((n = funcServMapper.addFuncServs(servs)) > 0) {
					if (rels.size() > 0) {
						return relMapper.addServAndCompRels(rels);
					}
				}
			} else {
				if (rels.size() > 0) {
					return relMapper.addServAndCompRels(rels);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			if (e.getMessage().contains("Duplicate entry")) {
				throw new Exception("其中有数据已存在，请考虑切换操作方式");
			} else {
				throw new Exception(e.getCause());
			}
		}
		return 0;
	}

	/**
	 * @return int || created at 2023/8/25 17:59
	 * @author LQ
	 * @Describe 页面批量入数据库
	 * @params [pages, pageAndCompRels, busiBaseCompRels]
	 */
	private int savePages(List<Page> pages, List<RelEntity> pageAndCompRels) throws Exception {
		try {
			if (pages.size() > 0) {
				// 添加页面信息
				int n = 0;
				if ((n = pageMapper.addPages(pages)) > 0) {
					/* 添加页面和组件的关系 */
					if (pageAndCompRels.size() > 0) {
						n = relMapper.addPageAndCompRels(pageAndCompRels);
					}
				}
				return n;
			} else {
				if (pageAndCompRels.size() > 0) {
					return relMapper.addPageAndCompRels(pageAndCompRels);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			if (e.getMessage().contains("Duplicate entry")) {
				throw new Exception("其中有数据已存在，请考虑切换操作方式");
			} else {
				throw new Exception(e.getCause());
			}
		}
		return 0;
	}

	/**
	 * @return int || created at 2023/8/25 17:59
	 * @author LQ
	 * @Describe 页面逻辑流批量入数据库
	 * @params [pages]
	 */
	private int savePageLogics(List<PageLogic> logics, List<RelEntity> flowAndCompRels) throws Exception {
		try {
			if (logics.size() > 0) {
				// 添加数据模型信息
				int n = 0;
				if ((n = pageLogicMapper.addPageLogics(logics)) > 0) {
					if (flowAndCompRels.size() > 0) {
						return relMapper.addFlowAndCompRels(flowAndCompRels);
					}
				}
			} else {
				if (flowAndCompRels.size() > 0) {
					return relMapper.addFlowAndCompRels(flowAndCompRels);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			if (e.getMessage().contains("Duplicate entry")) {
				throw new Exception("其中有数据已存在，请考虑切换操作方式");
			} else {
				throw new Exception(e.getCause());
			}
		}
		return 0;
	}

	/**
	 * @return int || created at 2023/8/25 17:59
	 * @author LQ
	 * @Describe 构件类型批量入数据库
	 * @params [pages]
	 */
	private int saveCompTypes(List<CompType> compTypes) throws Exception {
		try {
			if (compTypes.size() > 0) {
				// 添加构件类型信息
				return compMapper.addCompTypes(compTypes);
			}
		} catch (Exception e) {
			e.printStackTrace();
			if (e.getMessage().contains("Duplicate entry")) {
				throw new Exception("其中有数据已存在，请考虑切换操作方式");
			} else {
				throw new Exception(e.getCause());
			}
		}
		return 0;
	}
}
