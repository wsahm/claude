/**
 *
 */
package com.sunsheen.mom.base.source.service.impl;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.CompMapper;
import com.sunsheen.mom.base.source.dao.DomainMapper;
import com.sunsheen.mom.base.source.dao.DownloadCntMapper;
import com.sunsheen.mom.base.source.dao.SceneMapper;
import com.sunsheen.mom.base.source.dao.SceneUnitMapper;
import com.sunsheen.mom.base.source.pojo.Page;
import com.sunsheen.mom.base.source.pojo.PageLogic;
import com.sunsheen.mom.base.source.pojo.entity.BusiDocument;
import com.sunsheen.mom.base.source.pojo.entity.CompPage;
import com.sunsheen.mom.base.source.pojo.entity.Domain;
import com.sunsheen.mom.base.source.pojo.entity.FuncServ;
import com.sunsheen.mom.base.source.pojo.entity.ObjRole;
import com.sunsheen.mom.base.source.pojo.entity.Scene;
import com.sunsheen.mom.base.source.pojo.entity.SceneUnit;
import com.sunsheen.mom.base.source.pojo.entity.TreeData;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.BaseMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.DataMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.DomainMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.PageCompMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.PageMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.RoleMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.ServiceCompMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.ServiceMetadata;
import com.sunsheen.mom.base.source.service.DownLoadService;
import com.sunsheen.mom.base.source.utils.MinIOUtils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.json.JSONUtil;
import io.micrometer.common.util.StringUtils;

/**
 * @author zhengfan
 * @date 2024年3月29日
 */
@Service
public class DownloadServiceImpl implements DownLoadService {
	static final Logger logger = LoggerFactory.getLogger(DownloadServiceImpl.class);
	@Autowired
	private DownloadCntMapper downloadCntMapper;
	@Autowired
	private DomainMapper domainMapper;
	@Autowired
	private SceneMapper sceneMapper;
	@Autowired
	private SceneUnitMapper sceneUnitMapper;
	@Autowired
	private CompMapper compMapper;

	private final MinIOUtils minIOUtils;

	public DownloadServiceImpl(MinIoClientConfig minIoClientConfig) {
		minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
				minIoClientConfig.getSecretKey());
	}

	/**
	 * @author LQ
	 * @Describe 根据下载的ID和类型记录
	 */
	@Override
	public boolean downLoadCnt(String libId, String libType) {
		if (downloadCntMapper.isExists(libId, libType) > 0) {
			return downloadCntMapper.editDownCntRecord(libId, libType) > 0;
		} else {
			return downloadCntMapper.addDownCntRecord(libId, libType) > 0;
		}
	}

	/**
	 * @author LQ
	 * @Describe 根据ID获取存储路径和文件名
	 */
	@Override
	public String getNameByTypeAndId(String libId, String libType) throws Exception {
		ResLibType resLibType = ResLibType.getByValue(libType);
		switch (resLibType) {
		case DOAMIN:
			return domainMapper.getStorePathById(libId);
		case SCENE:
			return sceneMapper.getStorePathById(libId);
		case SCENE_UNIT:
			return sceneUnitMapper.getStorePathById(libId);
		case PAGE_COMP:
			return compMapper.selectPageCompInfoById(libId).getPagePath();
		default:
			throw new Exception("当前不支持该类型的资源下载");
		}
	}

	/**
	 * @return java.util.List<com.sunsheen.cn.mombr.entity.TreeData> || created at
	 *         2023/8/24 10:46
	 * @author LQ
	 * @Describe 往上递归查询父级数据
	 * @params [libId, libType]
	 */
	@Override
	public List<TreeData> getTreeDataByTypeAndId(String libId, String libType) {
		ResLibType resLibType = ResLibType.getByValue(libType);
		switch (resLibType) {
		case DOAMIN:
			return domainMapper.getListDomain(libId);
		case SCENE:
			return domainMapper.getListDomain(libId);
		case SCENE_UNIT:
			return domainMapper.getListDomain(libId);
		case PAGE_COMP:
			return compMapper.getCompPageTreeData(libId);
		default:
			return null;
		}
	}

	/**
	 * @author LQ
	 * @Describe 根据场景ID获取其下所有的场景单元
	 */
	@Override
	public List<TreeData> getUnitTreeDataBySceneId(String sceneId) throws Exception {
		try {
			return sceneUnitMapper.getUnitTreeDataBySceneId(sceneId);
		} catch (Exception e) {
			throw new Exception("获取当前场景下的场景单元时发生异常，请联系管理员");
		}
	}

	/**
	 * @return java.io.File || created at 2023/8/24 10:47
	 * @author LQ
	 * @Describe 压缩文件
	 * @params [fileName, libType]
	 */
	@Override
	public File getZipFilesFis(List<TreeData> treeDatas, Map<String, Object> millsToCodeMap, File file) {
		// 初始化数组大小为每个文件夹下的个数乘以具体有多少个文件夹(树状文件夹+场景)
		List<String> innerFiles = new ArrayList<>();
		List<InputStream> fileInputStreams = new ArrayList<>();
		InputStream in = null;
		String fileName = "";
		Map<String, BaseMetadata> domianInfo = new HashMap<>();
		List<ObjRole> roles = new ArrayList<>();
		List<BusiDocument> busiDocuments = new ArrayList<>();
		List<FuncServ> funcServs = new ArrayList<>();
		for (TreeData treeData : treeDatas) {
			BucketLibType bucketLibType = BucketLibType.getByContainsValue(treeData.getType());

			fileName = treeData.getCode().split("_")[0];
			String localScenePath = "";
			try {
				String miniopath = treeData.getStorePath().replaceAll(treeData.getCode(), fileName);
				in = minIOUtils.getObject(bucketLibType.toString(),
						miniopath.substring(StrUtil.lastIndexOf(miniopath, "/", 2, false) + 1));
				localScenePath = getParentPath(treeDatas, treeData, treeData.getCode());
				// 如果是域则只需要拼接信息 不需要存储目录和文件，信息最后存储到最外层的domain.domn.info中
				if (bucketLibType.equals(BucketLibType.DOMAIN_BUCKET)) {
					getInfoFileMetaData(bucketLibType, in, domianInfo);
					continue;
					// 如果为场景单元
				} else if (bucketLibType.equals(BucketLibType.SCENEUNIT_BUCKET)) {
					SceneUnit unit = BeanUtil.mapToBean(JSON.parseObject(IoUtil.read(in, Charset.forName("utf-8"))),
							SceneUnit.class, true, CopyOptions.create());
					String unitId = unit.getUnitId();
					// 添加与场景单元相关的角色对象
					roles.addAll(sceneUnitMapper.getObjRoleByUnit(unitId));
					// 添加与场景单元相关的数据对象单据
					busiDocuments.addAll(sceneUnitMapper.getObjDataByUnit(unitId));
					// 添加与场景单元相关的服务的数据信息
					funcServs.addAll(sceneUnitMapper.getObjServByUnit(unitId));
					// 将页面信息放置在当前场景单元的目录下
					List<Page> pages = sceneUnitMapper.getMaxPageByUnit(unitId);
					if (CollUtil.isNotEmpty(pages)) {
						for (Page page : pages) {
							BaseMetadata baseMetadata = new BaseMetadata();
							pageToInfoFileMeta(page, baseMetadata, unit.getUnitCode(), unit.getVersion());
							innerFiles.add(localScenePath + page.getPageCode() + FileSuffixEnum.PAGE + FileEndEnum.INFO);
							fileInputStreams.add(new ByteArrayInputStream(JSONUtil.toJsonStr(baseMetadata).getBytes()));
						}
					}
					List<PageLogic> pageLogics = sceneUnitMapper.getMaxPageLogicByUnit(unitId);
					if (CollUtil.isNotEmpty(pageLogics)) {
						// 将逻辑流信息放置在当前场景单元的目录下
						for (PageLogic pageLogic : pageLogics) {
							BaseMetadata baseMetadata = new BaseMetadata();
							pageLogicToInfoFileMeta(pageLogic, baseMetadata, unit.getUnitCode(), unit.getVersion());
							innerFiles.add(
									localScenePath + pageLogic.getLogiCode() + FileSuffixEnum.PAGELOGIC + FileEndEnum.INFO);
							fileInputStreams.add(new ByteArrayInputStream(JSONUtil.toJsonStr(baseMetadata).getBytes()));
						}
					}
					
					BaseMetadata baseMetadata = new BaseMetadata();
					sceneUnitToInfoFileMeta(unit, baseMetadata);
					in = new ByteArrayInputStream(JSONUtil.toJsonStr(baseMetadata).getBytes());
				} else {
					in = getInfoFileMetaData(bucketLibType, in, domianInfo);
				}
			} catch (Exception e) {
				e.printStackTrace();
				if (e.getMessage().contains("The specified key does not exist")) {
					in = new ByteArrayInputStream("{}".getBytes());
				}
			}
			if (in == null && logger.isDebugEnabled()) {
				logger.debug(String.format("当前文件【%s】内容为空：", treeData.getStorePath()));
			} else {
				innerFiles.add(localScenePath
						+ treeData.getStorePath().substring(treeData.getStorePath().lastIndexOf("/") + 1));
				fileInputStreams.add(in);
			}
		}
		if (domianInfo != null && !domianInfo.isEmpty()) {
			// 将域的全集信息放置在最外层
			innerFiles.add("domain.domn.info");
			fileInputStreams.add(new ByteArrayInputStream(JSONUtil.toJsonStr(domianInfo).getBytes()));
		}
		try {
			// 将对象-角色信息放置在最外层的object目录下
			for (ObjRole objRole : roles) {
				BaseMetadata roleMetadata = new BaseMetadata();
				objRoleToInfoFileMeta(objRole, roleMetadata);
				innerFiles.add("object/" + objRole.getCode() + FileSuffixEnum.OBJ_ROLE + FileEndEnum.INFO);
				fileInputStreams.add(new ByteArrayInputStream(JSONUtil.toJsonStr(roleMetadata).getBytes()));
			}
			// 将对象-数据信息放置在最外层的object目录下
			for (BusiDocument busiDocument : busiDocuments) {
				BaseMetadata baseMetadata = new BaseMetadata();

				objDocuToInfoFileMeta(busiDocument, baseMetadata);
				innerFiles.add("object/" + busiDocument.getDocuCode() + FileSuffixEnum.OBJ_DATA + FileEndEnum.INFO);
				fileInputStreams.add(new ByteArrayInputStream(JSONUtil.toJsonStr(baseMetadata).getBytes()));
			}
			// 将对象-服务信息放置在最外层的object目录下
			for (FuncServ funcServ : funcServs) {
				BaseMetadata baseMetadata = new BaseMetadata();
				objServToInfoFileMeta(funcServ, baseMetadata);
				innerFiles.add("object/" + funcServ.getCode() + FileSuffixEnum.SERVICE + FileEndEnum.INFO);
				fileInputStreams.add(new ByteArrayInputStream(JSONUtil.toJsonStr(baseMetadata).getBytes()));
			}
		} catch (ParseException e) {
			logger.error(e.getMessage());
		}
		String[] filepaths = innerFiles.toArray(new String[innerFiles.size()]);
		InputStream[] fiss = fileInputStreams.stream().toArray(InputStream[]::new);

		ZipUtil.zip(file, filepaths, fiss);
		return file;
	}

	/**
	 * @return java.io.InputStream || created at 2023/10/16 16:33
	 * @author LQ
	 * @Describe 根据类型转化数据流为infoMeta信息
	 * @params [bucketLibType, in]
	 */
	private InputStream getInfoFileMetaData(BucketLibType bucketLibType, InputStream in,
			Map<String, BaseMetadata> domainInfo) throws ParseException {
		BaseMetadata fileMetadata = null;
		switch (bucketLibType) {
		case DOMAIN_BUCKET:
			Domain domain = BeanUtil.mapToBean(JSON.parseObject(IoUtil.read(in, Charset.forName("utf-8"))),
					Domain.class, true, CopyOptions.create());
			if (domain != null) {
				domainToInfoFileMeta(domain, domainInfo);
			}
			break;
		case SCENE_BUCKET:
			Scene scene = BeanUtil.mapToBean(JSON.parseObject(IoUtil.read(in, Charset.forName("utf-8"))), Scene.class,
					true, CopyOptions.create());
			if (scene != null) {
				fileMetadata = new SceneMetadata();
				sceneToInfoFileMeta(scene, fileMetadata);
			}
			break;
		case SCENEUNIT_BUCKET:
			SceneUnit sceneUnit = BeanUtil.mapToBean(JSON.parseObject(IoUtil.read(in, Charset.forName("utf-8"))),
					SceneUnit.class, true, CopyOptions.create());
			if (sceneUnit != null) {
				fileMetadata = new SceneUnitMetadata();
				sceneUnitToInfoFileMeta(sceneUnit, fileMetadata);
			}
			break;
		case PAGECOMP_BUCKET:
			CompPage compPage = BeanUtil.mapToBean(JSON.parseObject(IoUtil.read(in, Charset.forName("utf-8"))),
					CompPage.class, true, CopyOptions.create());
			if (compPage != null) {
				fileMetadata = new PageCompMetadata();
				compPageToInfoFileMeta(compPage, fileMetadata);
			}
			break;
		}
		return new ByteArrayInputStream(JSON.toJSONString(fileMetadata).getBytes());
	}

	/**
	 * @return void || created at 2023/10/16 16:28
	 * @author LQ
	 * @Describe 页面逻辑流转infoMeta实体
	 * @params [domain, fileMetadata]
	 */
	private void pageLogicToInfoFileMeta(PageLogic pageLogic, BaseMetadata fileMetadata, String unitCode,
			String unitVersion) throws ParseException {
		PageFlowMetadata.Meta meta = new PageFlowMetadata.Meta();
		PageFlowMetadata.Reference reference = new PageFlowMetadata.Reference();
		meta.setCode(pageLogic.getLogiCode());
		meta.setName(pageLogic.getLogiName());
		meta.setVersion(pageLogic.getVersion() + "");
		meta.setDescribe(pageLogic.getLogiDesc());
		meta.setCreator(pageLogic.getCreatedBy());
		if (pageLogic.getCreationDate() != null) {
			meta.setCreateTime(
					new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(pageLogic.getCreationDate()).getTime());
		}
		if (pageLogic.getLastEditDate() != null) {
			meta.setUpdateTime(
					new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(pageLogic.getLastEditDate()).getTime());
		}
		fileMetadata.setMeta(meta);
		fileMetadata.setReference(reference);
	}

	/**
	 * @return void || created at 2023/10/16 16:28
	 * @author LQ
	 * @Describe 页面转infoMeta实体
	 * @params [domain, fileMetadata]
	 */
	private void compPageToInfoFileMeta(CompPage compPage, BaseMetadata fileMetadata) throws ParseException {
		PageCompMetadata.Meta meta = new PageCompMetadata.Meta();
		PageCompMetadata.Reference reference = new PageCompMetadata.Reference();
		meta.setCode(compPage.getPageCode());
		meta.setName(compPage.getPageName());
		meta.setVersion(compPage.getPageVersion() + "");
		meta.setDescribe(compPage.getPageDesc());
		meta.setCreator(compPage.getCreatedBy());
		meta.setCompView(compPage.getPageView());
		meta.setCompDemo(compPage.getPageDemo());
		List<PageCompMetadata> pageCompMetadataList = new ArrayList<>();
		if (compPage.getPageInfo().trim().startsWith("{\"meta\":")) {
			PageCompMetadata compMetadata = BeanUtil.mapToBean(JSON.parseObject(compPage.getPageInfo()),
					PageCompMetadata.class, true, CopyOptions.create());
			pageCompMetadataList = compMetadata.getMeta().getChildren();
		}
		meta.setChildren(pageCompMetadataList);
		if (compPage.getCreationDate() != null) {
			meta.setCreateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(compPage.getCreationDate()).getTime());
		}
		if (compPage.getLastEditDate() != null) {
			meta.setUpdateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(compPage.getLastEditDate()).getTime());
		}
		reference.setBelong(compPage.getParentId());
		fileMetadata.setMeta(meta);
		fileMetadata.setReference(reference);
	}

	/**
	 * @return void || created at 2023/10/16 16:28
	 * @author LQ
	 * @Describe 页面转infoMeta实体
	 * @params [domain, fileMetadata]
	 */
	private void pageToInfoFileMeta(Page page, BaseMetadata fileMetadata, String unitCode, String unitVersion)
			throws ParseException {
		PageMetadata.Meta meta = new PageMetadata.Meta();
		PageMetadata.Reference reference = new PageMetadata.Reference();
		meta.setCode(page.getPageCode());
		meta.setName(page.getPageName());
		meta.setVersion(page.getVersion() + "");
		meta.setDescribe(page.getPageDesc());
		meta.setCreator(page.getCreatedBy());
		if (page.getCreationDate() != null) {
			meta.setCreateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(page.getCreationDate()).getTime());
		}
		if (page.getLastEditDate() != null) {
			meta.setUpdateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(page.getLastEditDate()).getTime());
		}
		reference.setBelong(unitCode);
		fileMetadata.setMeta(meta);
		fileMetadata.setReference(reference);
	}

	/**
	 * @return void || created at 2023/10/16 16:28
	 * @author LQ
	 * @Describe 服务转infoMeta实体
	 * @params [domain, fileMetadata]
	 */
	private void objServToInfoFileMeta(FuncServ funcServ, BaseMetadata fileMetadata) throws ParseException {
		ServiceMetadata.Meta meta = new ServiceMetadata.Meta();
		ServiceMetadata.Reference reference = new ServiceMetadata.Reference();
		meta.setCode(funcServ.getCode());
		meta.setName(funcServ.getName());
		meta.setVersion(funcServ.getVersion() + "");
		meta.setDescribe(funcServ.getDesc());
		meta.setCreator(funcServ.getCreatedBy());
		if (funcServ.getCreationDate() != null) {
			meta.setCreateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(funcServ.getCreationDate()).getTime());
		}
		if (funcServ.getLastEditDate() != null) {
			meta.setUpdateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(funcServ.getLastEditDate()).getTime());
		}
		fileMetadata.setMeta(meta);
		fileMetadata.setReference(reference);
	}

	/**
	 * @return void || created at 2023/10/16 16:28
	 * @author LQ
	 * @Describe 数据对象转infoMeta实体
	 * @params [domain, fileMetadata]
	 */
	private void objDocuToInfoFileMeta(BusiDocument busiDocument, BaseMetadata fileMetadata) throws ParseException {
		DataMetadata.Meta meta = new DataMetadata.Meta();
		DataMetadata.Reference reference = new DataMetadata.Reference();
		meta.setCode(busiDocument.getDocuCode());
		meta.setName(busiDocument.getDocuName());
		meta.setVersion(busiDocument.getVersion() + "");
		meta.setDescribe(busiDocument.getDocuDesc());
		meta.setCreator(busiDocument.getCreatedBy());
		if (busiDocument.getCreationDate() != null) {
			meta.setCreateTime(
					new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(busiDocument.getCreationDate()).getTime());
		}
		if (busiDocument.getLastEditDate() != null) {
			meta.setUpdateTime(
					new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(busiDocument.getLastEditDate()).getTime());
		}
		reference.setBelong(busiDocument.getObjId());
		fileMetadata.setMeta(meta);
		fileMetadata.setReference(reference);
	}

	/**
	 * @return void || created at 2023/10/16 16:28
	 * @author LQ
	 * @Describe 场景转infoMeta实体
	 * @params [domain, fileMetadata]
	 */
	private void objRoleToInfoFileMeta(ObjRole objRole, BaseMetadata fileMetadata) throws ParseException {
		RoleMetadata.Meta meta = new RoleMetadata.Meta();
		RoleMetadata.Reference reference = new RoleMetadata.Reference();
		meta.setCode(objRole.getCode());
		meta.setName(objRole.getName());
		meta.setVersion(objRole.getVersion() + "");
		meta.setDescribe(objRole.getDesc());
		meta.setCreator(objRole.getCreatedBy());
		if (objRole.getCreationDate() != null) {
			meta.setCreateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(objRole.getCreationDate()).getTime());
		}
		if (objRole.getLastEditDate() != null) {
			meta.setUpdateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(objRole.getLastEditDate()).getTime());
		}
		fileMetadata.setMeta(meta);
		fileMetadata.setReference(reference);
	}

	/**
	 * @return void || created at 2023/10/16 16:28
	 * @author LQ
	 * @Describe 场景转infoMeta实体
	 * @params [domain, fileMetadata]
	 */
	private void sceneUnitToInfoFileMeta(SceneUnit sceneUnit, BaseMetadata fileMetadata) throws ParseException {
		SceneUnitMetadata.Meta meta = new SceneUnitMetadata.Meta();
		SceneUnitMetadata.Reference reference = new SceneUnitMetadata.Reference();
		meta.setCode(sceneUnit.getUnitCode());
		meta.setName(sceneUnit.getUnitName());
		meta.setVersion(sceneUnit.getVersion());
		meta.setDescribe(sceneUnit.getUnitDesc());
		meta.setCreator(sceneUnit.getCreatedBy());
		if (sceneUnit.getCreationDate() != null) {
			meta.setCreateTime(
					new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(sceneUnit.getCreationDate()).getTime());
		}
		if (sceneUnit.getLastEditDate() != null) {
			meta.setUpdateTime(
					new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(sceneUnit.getLastEditDate()).getTime());
		}
		reference.setMainBizObject(sceneUnit.getPrimaryObj() != null ? sceneUnit.getPrimaryObj().getPrimObjId() : "");
		reference.setPrimaryPage(sceneUnit.getPrimaryPageId());
		Scene scene = sceneMapper.getSceneInfoById(sceneUnit.getScenId());
		reference.setBelong(scene != null ? scene.getScenCode() : "");

		fileMetadata.setMeta(meta);
		fileMetadata.setReference(reference);
	}

	/**
	 * @return void || created at 2023/10/16 16:28
	 * @author LQ
	 * @Describe 场景转infoMeta实体
	 * @params [domain, fileMetadata]
	 */
	private void sceneToInfoFileMeta(Scene scene, BaseMetadata fileMetadata) throws ParseException {
		SceneMetadata.Meta meta = new ServiceCompMetadata.Meta();
		SceneMetadata.Reference reference = new SceneMetadata.Reference();
		meta.setCode(scene.getScenCode());
		meta.setName(scene.getScenName());
		meta.setDescribe(scene.getScenDesc());
		meta.setVersion(scene.getVersion());
		meta.setCreator(scene.getCreatedBy());
		if (scene.getCreationDate() != null) {
			meta.setCreateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(scene.getCreationDate()).getTime());
		}
		if (scene.getLastEditDate() != null) {
			meta.setUpdateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(scene.getLastEditDate()).getTime());
		}
		Scene parScene = sceneMapper.getSceneInfoById(scene.getParScenId());
		Scene preScene = sceneMapper.getSceneInfoById(scene.getPreScenId());
		String sceneDomainId = scene.getDomnId();
		Domain domain = domainMapper.getDomainInfoById(sceneDomainId);
		if (domain != null && CharSequenceUtil.isNotEmpty(domain.getDomnId())) {
			sceneDomainId = domain.getDomnId();
		}
		Domain rootDomain = domainMapper.getRootDomainInfoById(scene.getDomnId());
		reference.setBelong(parScene != null ? parScene.getScenCode() : domain.getDomnCode());
		reference.setPreScene(preScene != null ? preScene.getScenCode() : "");
		List<String> assdomains = new ArrayList<>();
		assdomains.add(domain.getDomnCode());
		reference.setAssociateDoamin(domain != null ? assdomains : new ArrayList<>());
		reference.setMainBizDomain(rootDomain != null ? rootDomain.getDomnCode() : "");
		reference.setMainBizObject(scene.getScenMobj());

		fileMetadata.setMeta(meta);
		fileMetadata.setReference(reference);
	}

	/**
	 * @return void || created at 2023/10/16 16:28
	 * @author LQ
	 * @Describe 域转infoMeta实体
	 * @params [domain, fileMetadata]
	 */
	private void domainToInfoFileMeta(Domain domain, Map<String, BaseMetadata> retMetadata) throws ParseException {
		BaseMetadata fileMetadata = new BaseMetadata();
		DomainMetadata.Meta meta = new BaseMetadata.Meta();
		DomainMetadata.Reference reference = new BaseMetadata.Reference();
		meta.setCode(domain.getDomnCode());
		meta.setName(domain.getDomnName());
		meta.setDescribe(domain.getDomnDesc());
		meta.setVersion(domain.getVersion());
		meta.setCreator(domain.getCreatedBy());
		if (domain.getCreationDate() != null) {
			meta.setCreateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(domain.getCreationDate()).getTime());
		}
		if (domain.getLastEditDate() != null) {
			meta.setUpdateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(domain.getLastEditDate()).getTime());
		}
		Domain parDomain = domainMapper.getDomainInfoById(domain.getParDomnId());
		reference.setBelong(parDomain != null ? parDomain.getDomnCode() : "");
		fileMetadata.setMeta(meta);
		fileMetadata.setReference(reference);
		fileMetadata.setSource(new HashMap<>());
		retMetadata.put(domain.getDomnCode(), fileMetadata);
	}

	/**
	 * @return java.lang.String || created at 2023/8/24 17:18
	 * @author LQ
	 * @Describe 递归查找父级路径
	 * @params [list, node, path]
	 */
	private String getParentPath(List<TreeData> list, TreeData node, String path) {
		if (null != node.getPid() && StringUtils.isNotEmpty(node.getPid()) && !node.getType().endsWith("domain")) {
			if (!node.getType().endsWith(ResLibType.SCENE.toString())) {
				// 找到对应父级节点
				node = findNodeFormList(list, node.getPid());
				if (node == null) {
					return path + "/";
				}
				path = node.getCode() + "/" + path;
				// 递归拼接路径
				return getParentPath(list, node, path);
			} else {
				return path + "/";
			}
		} else {
			return path + "/";
		}
	}

	/**
	 * @return com.sunsheen.cn.mombr.entity.TreeData || created at 2023/8/24 17:17
	 * @author LQ
	 * @Describe 查找列表中对应的节点数据
	 * @params [list, pid]
	 */
	private TreeData findNodeFormList(List<TreeData> list, String pid) {
		for (TreeData treeData : list) {
			if (treeData.getId().equals(pid) && !treeData.getType().endsWith("domain")
					&& !treeData.getType().endsWith("unit")) {
				return treeData;
			}
		}
		return null;
	}
}
