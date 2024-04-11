/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.file.Paths;
import java.text.DecimalFormat;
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
import com.sunsheen.mom.base.source.dao.CompMapper;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.pojo.entity.CompPage;
import com.sunsheen.mom.base.source.pojo.entity.CompType;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.NpmPageCompMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.PageCompMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.PageCompViewTool;
import com.sunsheen.mom.base.source.pojo.tmp.MomBrTbTmp;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.MinIOUtils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.json.JSONUtil;
import io.micrometer.common.util.StringUtils;

/**
 * @author zhengfan
 * @date 2024年4月11日
 */
@Service("pagecomp")
public class PageCompStrategyImpl implements ComponentStrategy {

	private final MinIOUtils minIOUtils;
	@Autowired
	private CommonParameterCfg parameterCfg;

	@Autowired
	private CompMapper compMapper;

	@Autowired
	private TmpMapper tmpMapper;

	public PageCompStrategyImpl(MinIoClientConfig minIoClientConfig) {
		minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
				minIoClientConfig.getSecretKey());
	}

	@Override
	public File downLoad(String id, String fileName) {
		try {
			fileName = fileName.substring(0, fileName.indexOf("/"));
			MomBrTbTmp momBrTbTmp = tmpMapper.selecTbTmpById(id);
			String path = momBrTbTmp.getPath();
			int index = path.indexOf("/");
			String bucketName = path.substring(0, index);
			InputStream in = minIOUtils.getObject(bucketName, path.substring(index + 1));

			File file = Paths.get(parameterCfg.getAnalysisTmpPath(), fileName + BaseSourceConstants.ZIP_SUFFIX)
					.toFile();

			FileUtil.writeFromStream(in, file);
			return file;
		} catch (Exception e) {
			// TODO: handle exception
		}

		return null;
	}

	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
			throws Exception {
		if (info.contains("\"meta\"")) {
			return analysisPageCompConflict(relativePath, info, filePath);
		}
		// 参数：本地文件路径，解析出来的文件内容，文件系统中向导路径
		return analysisPageCompConflict(relativePath, info, replace, filePath);
	}

	private List<Conflict> analysisPageCompConflict(String relativePath, String info, String filePath)
			throws Exception {
		List<Conflict> conflicts = new ArrayList<>();
		// 把解析出来的文件内容转化为工具端的页面组件实例
		NpmPageCompMetadata npmPageCompMetadata = BeanUtil.mapToBean(
				(StringUtils.isEmpty(info) ? JSONUtil.createObj() : JSONUtil.parseObj(info)), NpmPageCompMetadata.class,
				true, CopyOptions.create());
		// 构件类型冲突
		Conflict conflict = new Conflict();
		conflict.setResFilepath(relativePath);
		conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
		conflict.setOrgFilepath(filePath);
		conflict.setId(UUID.randomUUID().toString());
		conflict.setResContent(JSONUtil.toJsonStr(npmPageCompMetadata));
		CompType compType = compMapper.getCompTypeById(npmPageCompMetadata.getCode());
		DecimalFormat decimalFormat = new DecimalFormat("#.##");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String nowTime = sdf.format(new Date());
		if (compType != null) {
			conflict.setConfType(ConflictType.VERSION_INCONSISTENCY.toString());
			conflict.setConfCause(ConflictType.VERSION_INCONSISTENCY_TEXT.toString());
			// 原文件的大小和创建时间
			conflict.setOrgSize(
					decimalFormat.parse((JSONUtil.toJsonStr(compType).getBytes().length / 1024d) + "").doubleValue());
			conflict.setOrgCtime(compType.getCreationDate());
		} else {
			conflict.setConfType(ConflictType.NOT_FOUND.toString());
			conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
		}
		conflict.setConfVersion("");
		conflict.setCreatedBy("system");
		conflict.setCreationDate(nowTime);
		conflict.setCreationIp(Ipv4Util.LOCAL_IP);
		conflict.setResType(ResLibType.COMP_TYPE.toString());
		conflict.setResId(npmPageCompMetadata.getCode());
		conflict.setNpmCodeAddr(BucketLibType.NPM_CODE_BUCKET + "/" + npmPageCompMetadata.getCode() + ".npmcode.zip");
		conflict.setNowSize(decimalFormat.parse(info.getBytes().length / 1024d + "").doubleValue());
		conflict.setNowCtime(nowTime);
		conflicts.add(conflict);
		// 构件冲突
		if (npmPageCompMetadata.getChildren() != null) {
			// 遍历查看组件是否存储
			for (PageCompMetadata compMetadata : npmPageCompMetadata.getChildren()) {
				CompPage compPage = describeToCompPage(compMetadata);
				conflict = new Conflict();
				conflict.setResFilepath(compPage.getPagePath());
				conflict.setResFilename(compPage.getPageCode() + FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO);
				conflict.setOrgFilepath(filePath);
				conflict.setId(UUID.randomUUID().toString());
				compMetadata.getMeta().setOrgCodeAddr(filePath + "/" + compPage.getPageCode() + ".npmcode.zip");
				conflict.setResContent(JSONUtil.toJsonStr(compMetadata));
				// 把上级类型的code给下级的构件信息中
				compMetadata.getReference().setBelong(npmPageCompMetadata.getCode());
				/*********** 当前这个设置有问题，待调整 *********/
				conflict.setResIml(JSONUtil.toJsonStr(compMetadata.getReference()));
				// 判断页面构件的存储桶是否存在
				if (minIOUtils.bucketExists(BucketLibType.PAGECOMP_BUCKET.toString())) {
					String minioPath = compMetadata.getMeta().getCode() + "/" + compMetadata.getMeta().getCode()
							+ FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO;
					conflict.setResFilename(
							compMetadata.getMeta().getCode() + FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO);
					if (minIOUtils.isObjectExist(BucketLibType.PAGECOMP_BUCKET.toString(), minioPath)) {
						// 获取页面组件的内容比对
						InputStream is = minIOUtils.getObject(BucketLibType.PAGECOMP_BUCKET.toString(), minioPath);
						String content = IoUtil.read(is, Charset.forName("UTF-8"));
						// 获取存储在文件系统中的文件
						CompPage compPageTarget = BeanUtil.mapToBean(JSONUtil.parseObj(content), CompPage.class, true,
								CopyOptions.create());
						// 判断当前组件是否冲突
						boolean isEq = compPageTarget.equals(compPage);
						conflict.setConfType(
								!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
						conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString()
								: ConflictType.NORMAL_TEXT.toString());
						conflict.setOrgSize(
								decimalFormat.parse((JSONUtil.toJsonStr(compPageTarget).getBytes().length / 1024d) + "")
										.doubleValue());
						conflict.setOrgCtime(compPageTarget.getCreationDate());
					} else {
						conflict.setConfType(ConflictType.NOT_FOUND.toString());
						conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
					}
				} else {
					conflict.setConfType(ConflictType.NOT_FOUND.toString());
					conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
				}
				conflict.setNpmCodeAddr(
						BucketLibType.NPM_CODE_BUCKET + "/" + npmPageCompMetadata.getCode() + ".npmcode.zip");
				conflict.setNowSize(
						decimalFormat.parse(JSONUtil.toJsonStr(compPage).getBytes().length / 1024d + "").doubleValue());
				conflict.setNowCtime(nowTime);
				conflict.setConfVersion("");
				conflict.setCreatedBy("system");
				conflict.setCreationDate(nowTime);
				conflict.setCreationIp(Ipv4Util.LOCAL_IP);
				conflict.setResType(ResLibType.PAGE_COMP.toString());
				conflict.setResId(compPage.getPageId());
				conflicts.add(conflict);
			}
		}
		return conflicts;
	}

	private List<Conflict> analysisPageCompConflict(String relativePath, String info, String iml, String filePath)
			throws Exception {
		List<Conflict> conflicts = new ArrayList<>();
		// 把解析出来的文件内容转化为工具端的页面组件实例
		PageCompViewTool pageCompViewTool = BeanUtil.mapToBean(
				(StringUtils.isEmpty(info) ? JSONUtil.createObj() : JSONUtil.parseObj(info)), PageCompViewTool.class,
				true, CopyOptions.create());
		String code = relativePath.replace(BaseSourceConstants.PAGE_COMP_SUFFIX, "");
//        String minioStorPath = conflict.getResFilepath().substring(StringUtils.lastOrdinalIndexOf(conflict.getResFilepath(), "/", 2) + 1);
//        String[] paths = SceneSubFold.SCENE_UNIT.toString().split("/");
		// 将page_flow目录替换为页面逻辑流的编码（文件夹）
//        minioStorPath = minioStorPath.replace(paths[paths.length - 1], conflict.getResFilename().split(FileSuffixEnum.COMPONENT_PAGE.toString())[0]);
		pageCompViewTool.setCode(code);
		List<PageCompViewTool> compViewTools = new ArrayList<>();
		// 获取组合组件下所以的基础组件
		getPageComps(pageCompViewTool, compViewTools);
		// 遍历查看组件是否存储
		for (PageCompViewTool compViewTool : compViewTools) {

			Conflict conflict = new Conflict();
			conflict.setResFilepath(relativePath);
			conflict.setOrgFilepath(filePath);
			conflict.setId(UUID.randomUUID().toString());
			conflict.setResContent(JSON.toJSONString(compViewTool));
			/*********** 当前这个设置有问题，待调整 *********/
			conflict.setResIml(iml);
			String minioPath = compViewTool.getCode() + "/" + compViewTool.getCode() + FileSuffixEnum.COMPONENT_PAGE
					+ FileEndEnum.INFO;
			conflict.setResFilename(compViewTool.getCode() + FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO);
			if (minIOUtils.isObjectExist(BucketLibType.PAGECOMP_BUCKET.toString(), minioPath)) {
				// 获取页面组件的内容比对
				InputStream is = minIOUtils.getObject(BucketLibType.PAGECOMP_BUCKET.toString(), minioPath);
				String content = IoUtil.read(is, Charset.forName("UTF-8"));
				// 获取存储在文件系统中的文件
				PageCompViewTool pageCompViewToolTarget = BeanUtil.mapToBean(JSONUtil.parseObj(content),
						PageCompViewTool.class, true, CopyOptions.create());
				// 判断当前组件是否冲突
				boolean isEq = compViewTool.equals(pageCompViewToolTarget);
				conflict.setConfType(
						!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
				conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString()
						: ConflictType.NORMAL_TEXT.toString());
			} else {
				conflict.setConfType(ConflictType.NOT_FOUND.toString());
				conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
			}
			conflict.setConfVersion("");
			conflict.setCreatedBy("system");
			conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
			conflict.setCreationIp(Ipv4Util.LOCAL_IP);
			conflict.setResType(ResLibType.PAGE_COMP.toString());
			conflict.setResId(compViewTool.getId());
			conflicts.add(conflict);
		}
		return conflicts;
	}

	private void getPageComps(PageCompViewTool pageCompViewTool, List<PageCompViewTool> retPageComps) {
		if (StringUtils.isEmpty(pageCompViewTool.getParentId())) {
			pageCompViewTool.setParentId("copComp");
		}
		retPageComps.add(pageCompViewTool);
		// 如果要解析下面的基础组件
//        if (pageCompViewTool.getChildren() != null && StringUtils.isNotEmpty(pageCompViewTool.getChildren())) {
//            if(pageCompViewTool.getChildren().startsWith("[")&&pageCompViewTool.getChildren().endsWith("]")) {
//                net.sf.json.JSONArray jsonArray = net.sf.json.JSONArray.fromObject(pageCompViewTool.getChildren());
//                for (int i = 0; i < jsonArray.size(); i++) {
//                    JSONObject jsonObject = jsonArray.getJSONObject(i);
//                    PageCompViewTool compViewTool = BeanUtil.mapToBean(jsonObject, PageCompViewTool.class, true, CopyOptions.create());
//                    compViewTool.setParentId(pageCompViewTool.getId());
//                    //递归获取页面组件对象
//                    getPageComps(compViewTool, retPageComps);
//                }
//            }
//        }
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

}
