package com.sunsheen.mom.base.source.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.factory.UtilAndBeanFactory;
import com.sunsheen.mom.base.source.pojo.entity.TreeData;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.service.DownLoadService;
import com.sunsheen.mom.base.source.utils.Result;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/api/down/")
public class DownloadController {
	@Autowired
	private UtilAndBeanFactory utilAndBeanFactory;
	@Autowired
	private CommonParameterCfg parameterCfg;
	@Autowired
	private DownLoadService downLoadService;
	private Result result;

	@Autowired
	private DataSourceTransactionManager transactionManager;

	private DefaultTransactionDefinition transactionDefinition;
	private TransactionStatus transactionStatus;

	private final static String ZIP_SUFFIX = ".hpk";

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
		result = new Result();

		try {
			String fileName = downLoadService.getNameByTypeAndId(id, resType);
			if (StrUtil.isEmpty(fileName)) {
				PrintWriter writer = response.getWriter();
				writer.write(String.format("ID【%s】信息有误，请检查或联系管理员", id));
				writer.flush();
				writer.close();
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
			File filepath = new File(parameterCfg.getAnalysisTmpPath());
			if (!filepath.exists()) {
				filepath.mkdirs();
			}
			File tempFile = File.createTempFile(fileName.substring(0, fileName.length() - 11), ZIP_SUFFIX, filepath);
			// 往临时文件里面压缩
			File downFile = downLoadService.getZipFilesFis(treeDataList, millsToCodeMap, tempFile);

//        File downFile=downLoadService.getZipFis(fileName,resType);
			// 向上的目录
			FileInputStream fis = new FileInputStream(downFile);
			fileName = fileName.substring(fileName.lastIndexOf("/") + 1, fileName.length() - 10)
					+ downFile.getName().substring(downFile.getName().length() - 4);

			response.setContentType("application/octet-stream");
			response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));
			IOUtils.copy(fis, response.getOutputStream());
			fis.close();
			FileUtil.del(tempFile);
			response.getOutputStream().close();
			// 手动事务管理
			transactionDefinition = new DefaultTransactionDefinition();
			// 创建新的事务
			transactionDefinition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
			transactionStatus = transactionManager.getTransaction(transactionDefinition);
			downLoadService.downLoadCnt(id, resType);
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			e.printStackTrace();
			transactionManager.rollback(transactionStatus);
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

}
