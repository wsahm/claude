package com.sunsheen.mom.base.source.controller;

import com.alibaba.excel.EasyExcel;
import com.sunsheen.jfids.das.spring.common.pojo.dto.iam.Account;
import com.sunsheen.mom.base.source.pojo.dto.MomResourceComponentExcelDTO;
import com.sunsheen.mom.base.source.pojo.dto.ResourceReviewLimitDto;
import com.sunsheen.mom.base.source.pojo.dto.ResourceUploadDto;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.service.ResourceReviewService;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Tag(name = "资源审核管理")
@RestController
@RequestMapping("resource-review")
@RequiredArgsConstructor
public class ResourceReviewController {

	private final ResourceReviewService resourceReviewService;

	@Operation(summary = "分页查询上传的资源")
	@GetMapping("find")
	public Restful findAll(ResourceReviewLimitDto resourceReviewLimitDto) {
		return resourceReviewService.find(resourceReviewLimitDto);
	}

	@Operation(summary = "删除资源")
	@DeleteMapping("{id}")
	public Restful delete(@PathVariable("id") String id) {
		return resourceReviewService.delete(id);
	}

	@Operation(summary = "资源上传")
	@PostMapping("upload")
	public Restful upload(ResourceUploadDto resourceUploadDto) {
		Account user = TokenUtil.getTokenUser();
		return resourceReviewService.upload(resourceUploadDto, user);
	}

	@Operation(summary = "审批")
	@PostMapping("approve/{id}")
	public Restful approve(@PathVariable("id") String id, @RequestParam("state") String state) throws IOException {
		Account user = TokenUtil.getTokenUser();
		try {
			return resourceReviewService.approve(id, state, user);
		}catch (Exception e) {
			e.printStackTrace();
			return Restful.error("审批失败，" + e.getMessage());
		}
	}
	
	@Operation(summary = "资源上传")
	@PostMapping("upload-no-approve")
	public Restful uploadNoApprove(ResourceUploadDto resourceUploadDto) throws IOException {
		Account user = TokenUtil.getTokenUser();
		return resourceReviewService.uploadNoApprove(resourceUploadDto, user);
	}

	@Operation(summary = "下载")
	@GetMapping("download/{id}")
	public ResponseEntity download(@PathVariable("id") String id) {
		Restful<DownloadVo> fileRestful = resourceReviewService.zipHpk(id);
		DownloadVo downloadVo = fileRestful.getData();
		// 创建文件资源
		Resource resource = new FileSystemResource(downloadVo.getFile());
		// 设置响应头
		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + downloadVo.getFileName());
		headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
		try {
			return ResponseEntity.ok().headers(headers).contentLength(resource.contentLength()).body(resource);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return ResponseEntity.status(500).body(null);
	}

	@Operation(summary = "解析Excel文件")
	@PostMapping("upload-excel")
	public Restful<?> uploadExcel(ResourceUploadDto resourceUploadDto) {
		return resourceReviewService.uploadExcel(resourceUploadDto);
	}

	@Operation(summary = "导入指标Excel文件，回填构件描述")
	@PostMapping("import-mom-component-excel")
	public Restful<?> importMOMComponentExcel(@RequestParam("file") MultipartFile file) {
		if (file.isEmpty()) {
			return Restful.error("上传的文件不能为空");
		}
		
		try {
			// 读取指定sheet的数据
			List<MomResourceComponentExcelDTO> excelDataList = EasyExcel.read(file.getInputStream())
					.head(MomResourceComponentExcelDTO.class)
					.sheet("指标4.1.1-200个(改名)")
					.doReadSync();
			
			// 处理数据更新
			return resourceReviewService.updateComponentDescriptions(excelDataList);
		} catch (IOException e) {
			return Restful.error("读取Excel文件失败: " + e.getMessage());
		} catch (Exception e) {
			return Restful.error("导入失败: " + e.getMessage());
		}
	}
}
