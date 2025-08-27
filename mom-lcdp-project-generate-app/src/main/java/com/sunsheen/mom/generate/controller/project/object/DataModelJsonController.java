/**
 *
 */
package com.sunsheen.mom.generate.controller.project.object;

import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.log.OperateLogTypeEnums;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.pojo.dto.project.object.DataModelDto;
import com.sunsheen.mom.generate.service.DataModelJsonService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * @author wensong
 * @date 2025年4月22日
 */
@Tag(name = "数据模型JSON")
@RestController
@RequestMapping("object/data-model-json")
@CheckHealth
public class DataModelJsonController {

	private final DataModelJsonService dataModelJsonService;

	public DataModelJsonController(DataModelJsonService dataModelJsonService) {
		this.dataModelJsonService = dataModelJsonService;
	}
	@Operation(summary = "搜索")
	@GetMapping("/search")
	public Restful<?> search(@RequestParam("projectName") String projectName, @RequestParam("keyword") String keyword) {
		return dataModelJsonService.search(projectName, keyword);
	}

	@Operation(summary = "根据DM的code获取json")
	@GetMapping("/get-by-dm-code")
	public Restful<?> getByDmCode(@RequestParam("projectName") String projectName, @RequestParam("dmCode") String dmCode) {
		return dataModelJsonService.getByDmCode(projectName, dmCode);
	}

	@Operation(summary = "JSON列表")
	@GetMapping("find")
	public Restful<?> find(@RequestParam("projectName") String projectName) {
		return dataModelJsonService.find(projectName);
	}

	@Operation(summary = "获取指定的JSON")
	@GetMapping("get")
	public Restful<?> get(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
		return dataModelJsonService.get(projectName, code);
	}

    @Log(msg = "修改JSON", type = OperateLogTypeEnums.UPDATE)
	@ValidatorLock
	@Operation(summary = "修改JSON")
	@PutMapping("update")
	public Restful<?> update(@RequestBody DataModelDto dataSaveDto) {
		return dataModelJsonService.update(dataSaveDto);
	}

    @Log(msg = "删除JSON", type = OperateLogTypeEnums.DELETE)
	@ValidatorLock
	@Operation(summary = "删除JSON")
	@DeleteMapping("delete")
	public Restful<?> delete(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
		return dataModelJsonService.delete(projectName, code);
	}

    @Log(msg = "上传JSON文件", type = OperateLogTypeEnums.UPLOAD, resourceType = ResourceTypeEnums.DATA_MODEL_JSON)
	@ValidatorLock(codeKey = "parentCode")
	@Operation(summary = "上传JSON文件")
	@PostMapping("upload")
	public Restful<?> upload(@RequestParam("projectName") String projectName,
							 @RequestParam("parentCode") String parentCode,
							 @RequestPart("file") MultipartFile file) {
		return dataModelJsonService.upload(projectName, parentCode, file);
	}

	@ValidatorLock
	@Log(msg = "上传数据模型结构到基础资源库", type = OperateLogTypeEnums.UPLOAD_TO_BASE)
	@Operation(summary = "上传数据模型结构到基础资源库")
	@PostMapping("/upload-to-resource")
	public Restful uploadToResource(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
		return dataModelJsonService.uploadToResource(projectName, code);
	}

	@Operation(summary = "查询资源库中的数据模型结构")
	@GetMapping("/list-base-source")
	public Restful<?> listBaseSource() {
		return dataModelJsonService.listBaseSource();
	}

	@ValidatorLock
	@Log(msg = "下载基础资源库中的数据模型", type = OperateLogTypeEnums.DOWNLOAD_FROM_BASE,
            resourceType = ResourceTypeEnums.DATA_MODEL_JSON, codeFieldName = "dataModelJsonId")
	@Operation(summary = "下载基础资源库中的数据模型")
	@GetMapping("/download-base-source")
	public Restful<?> downloadBaseSource(@RequestParam("projectName") String projectName,
												  @RequestParam("dataModelJsonId") String dataModelJsonId,
												  @RequestParam("parentCode") String parentCode) {
		return dataModelJsonService.downloadBaseSource(projectName, dataModelJsonId, parentCode);
	}

}
