package com.sunsheen.mom.base.source.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.DomainMapper;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.entity.Domain;
import com.sunsheen.mom.base.source.pojo.entity.TreeData;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.DomainMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.base.source.service.DownLoadService;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.MinIOUtils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.json.JSONUtil;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;

@RestController
@CrossOrigin
@RequestMapping(path = "/api/down/")
public class DownloadController {
	
	@Autowired
	private CommonParameterCfg parameterCfg;
	
	@Autowired
	private DownLoadService downLoadService;

	@Autowired
	private DomainMapper domainMapper;

	private final MinIOUtils minIOUtils;
	
	private static final String ZIP_SUFFIX = ".hpk";
	
	public DownloadController(MinIoClientConfig minIoClientConfig) {
		minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
				minIoClientConfig.getSecretKey());
	}

	/**
	 * @return void || created at 2023/7/4 11:17
	 * @author LQ
	 * @Describe Minio的对象文件下载
	 * @params [fileName, response]
	 */
	@GetMapping(value = "/file")
	@SneakyThrows(Exception.class)
	public void download(@RequestParam("resType") String resType, @RequestParam("id") String id,
			HttpServletResponse response) {
		response.setCharacterEncoding("gb2312");
		Result result = new Result();

		try {
			String fileName = downLoadService.getNameByTypeAndId(id, resType);
			if (CharSequenceUtil.isEmpty(fileName)) {
				PrintWriter writer = response.getWriter();
				writer.write(String.format("ID【%s】信息有误，请检查或联系管理员", id));
				writer.flush();
				writer.close();
			}
			if (ResLibType.SCENE.toString().equals(resType) || ResLibType.PAGE_COMP.toString().equals(resType) || ResLibType.SCENE_UNIT.toString().equals(resType)) {
				ComponentStrategy downloadStrategy = SpringContextUtil.getBean(resType, ComponentStrategy.class);
				File file = downloadStrategy.downLoad(id, fileName);
				fileName = file.getName().replace(".zip", ".hpk");
				FileInputStream fis = new FileInputStream(file);
				response.setContentType("application/octet-stream");
				response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));
				IOUtils.copy(fis, response.getOutputStream());
				fis.close();
				response.getOutputStream().close();
				downLoadService.downLoadCnt(id, resType);
				return ;
			}
			List<TreeData> treeDataList = downLoadService.getTreeDataByTypeAndId(id, resType);
			// 如果为场景，则下载其下所有的场景单元
			if (ResLibType.SCENE.toString().equals(resType)) {
				treeDataList.addAll(downLoadService.getUnitTreeDataBySceneId(id));
			}
			Map millsToCodeMap = new HashMap();
			// 每一层树添加并修改文件名中的时间戳
//            downLoadService.addTimeMillsToCodeOrStorePath(treeDataList,millsToCodeMap);
			// 文件路径不存在则创建路径
			File filepath = FileUtil.mkdir(parameterCfg.getAnalysisTmpPath());

			File tempFile = File.createTempFile(fileName.substring(0, fileName.length() - 11), ZIP_SUFFIX, filepath);
			// 往临时文件里面压缩
			File downFile = downLoadService.getZipFilesFis(treeDataList, millsToCodeMap, tempFile);
			String directoryPath = null;
			if (fileName.split("/").length > 0) {
				directoryPath = FileUtil.mkdir(Paths.get(filepath.getAbsolutePath(), fileName.split("/")[0]).toFile())
						.getAbsolutePath();
				File file = ZipUtil.unzip(downFile);

				File[] sonFiles = FileUtil.ls(file.getAbsolutePath());
				for (File sonFile : sonFiles) {
					FileUtil.copy(sonFile, Paths.get(directoryPath, sonFile.getName()).toFile(), false);
				}
				String sceneName = directoryPath.substring(directoryPath.lastIndexOf(File.separator));
				// 遍历组装domain.info
				String content = FileUtil.readString(Paths.get(directoryPath, sceneName, fileName).toString(),
						CharsetUtil.CHARSET_UTF_8);
				SceneMetadata sceneMetadata = JSONUtil.toBean(content, SceneMetadata.class);
				Map<String, DomainMetadata> domainMetaJson = findDomainMetadataById(
						sceneMetadata.getReference().getBelong());
				FileUtil.writeString(JSONUtil.parseObj(domainMetaJson).toString(),
						Paths.get(directoryPath, sceneName, "domain.domn.info").toFile(), CharsetUtil.CHARSET_UTF_8);
				downFile = ZipUtil.zip(Paths.get(directoryPath, sceneName).toFile());
				FileUtil.del(file);
			}

			// 向上的目录
			FileInputStream fis = new FileInputStream(downFile);
			fileName = downFile.getName().replace(".zip", ".hpk");
			response.setContentType("application/octet-stream");
			response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));
			IOUtils.copy(fis, response.getOutputStream());
			fis.close();
			FileUtil.del(tempFile);
			response.getOutputStream().close();
			FileUtil.del(downFile);
			if (CharSequenceUtil.isNotEmpty(directoryPath)) {
				FileUtil.del(directoryPath);
			}
			downLoadService.downLoadCnt(id, resType);
		} catch (Exception e) {
			e.printStackTrace();
			if (e.getMessage().contains("The specified key does not exist.")) {
				result.setErr("资源不存在，请检查或联系管理员");
			} else {
				result.setErr(e.getMessage());
			}
			PrintWriter writer = response.getWriter();
			writer.write(result.toString());
			writer.flush();
			writer.close();

		}
	}

	/**
	 * @param belong
	 * @return
	 */
	private Map<String, DomainMetadata> findDomainMetadataById(String belong) {
		if (CharSequenceUtil.isEmpty(belong)) {
			return new HashMap<>();
		}
		Map<String, DomainMetadata> result = new HashMap<>();
		Domain domain = domainMapper.getDomainInfoById(belong);
		if (domain == null || CharSequenceUtil.isEmpty(domain.getDomnId())) {
			return result;
		}
		DomainMetadata domainMetadata = convertDomainToMetadata(domain);
		result.put(domain.getDomnCode(), domainMetadata);
		result.putAll(findDomainMetadataById(domain.getParDomnId()));
		return result;
	}

	/**
	 * @param domain
	 * @return
	 */
	private DomainMetadata convertDomainToMetadata(Domain domain) {
		DomainMetadata domainMetadata = new DomainMetadata();
		DomainMetadata.Meta meta = new DomainMetadata.Meta();
		DomainMetadata.Reference reference = new DomainMetadata.Reference();
		// DomainMetadata.Source source = new DomainMetadata.Source();
		Domain parentDomain = domainMapper.getDomainInfoById(domain.getParDomnId());

		meta.setCode(domain.getDomnCode());
		meta.setName(domain.getDomnName());
		meta.setVersion(domain.getVersion());
		meta.setDescribe(domain.getDomnDesc());
		if (parentDomain != null && CharSequenceUtil.isNotEmpty(parentDomain.getDomnCode())) {
			reference.setBelong(parentDomain.getDomnCode());
		}

		domainMetadata.setMeta(meta);
		domainMetadata.setReference(reference);
		return domainMetadata;
	}

}
