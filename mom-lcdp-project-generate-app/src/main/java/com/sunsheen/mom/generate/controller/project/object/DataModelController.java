/**
 *
 */
package com.sunsheen.mom.generate.controller.project.object;

import com.sunsheen.mom.common.annotation.NotFilterXss;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.pojo.dto.project.object.DataModelDataIdTreeDto;
import com.sunsheen.mom.generate.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.log.OperateLogTypeEnums;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.pojo.dto.project.object.DataModelDto;
import com.sunsheen.mom.generate.service.DataModelService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

/**
 * @author zhengfan
 * @date 2025年4月15日
 */
@Tag(name = "数据模型")
@RestController
@RequestMapping("object/data-model")
@CheckHealth
public class DataModelController {

	private final DataModelService dataModelService;

	public DataModelController(DataModelService dataModelService) {
		this.dataModelService = dataModelService;
	}

	@Operation(summary = "搜索模型")
	@GetMapping("/search")
	public Restful<?> search(@RequestParam("projectName") String projectName, @RequestParam("keyword") String keyword) {
		return dataModelService.search(projectName, keyword);
	}

	@Operation(summary = "数据模型列表")
	@GetMapping("find")
	public Restful<?> find(@RequestParam("projectName") String projectName,
			@RequestParam(value = "unit", required = false) String unitCode) {
		return dataModelService.find(projectName, unitCode);
	}

	@GetMapping("get")
	public Restful<?> get(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
		return dataModelService.get(projectName, code);
	}

	@Operation(summary = "查询此数据模型所有的关联关系")
	@GetMapping("reference")
	public Restful<?> findReference(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
		return dataModelService.findReference(projectName, code);
	}

	@Operation(summary = "数据对象列表")
	@GetMapping("find-data-object")
	public Restful<?> findDataId(@RequestParam("projectName") String projectName,
			@RequestParam(value = "unit", required = false) String unitCode) {
		return dataModelService.findDataObject(projectName, unitCode);
	}

    @Log(msg = "保存数据模型", type = OperateLogTypeEnums.CREATE)
	@ValidatorLock
	@Operation(summary = "创建数据模型")
	@PostMapping("create")
	public Restful<?> create(@RequestBody DataModelDto dataSaveDto) {
		return dataModelService.create(dataSaveDto);
	}

    @Log(msg = "保存数据模型", type = OperateLogTypeEnums.UPDATE)
	@ValidatorLock
	@Operation(summary = "修改数据模型")
	@PutMapping("save")
    @NotFilterXss
	public Restful<?> save(@RequestBody DataModelDto dataSaveDto) {
		return dataModelService.save(dataSaveDto);
	}

    @Log(msg = "删除数据模型", type = OperateLogTypeEnums.DELETE)
	@ValidatorLock
	@Operation(summary = "删除数据模型")
	@DeleteMapping("delete")
	public Restful<?> delete(@RequestBody DataModelDto dataModelDto) {
		return dataModelService.delete(dataModelDto.getProjectName(), dataModelDto.getCode(), dataModelDto.getReference());
	}

    @Log(msg ="增加数据模型与场景单元的引用关系", type = OperateLogTypeEnums.UPDATE)
	@ValidatorLock
	@Operation(summary = "增加数据模型与场景单元的引用关系")
	@PostMapping("add-ref")
	public Restful<?> addRef(@RequestParam("projectName") String projectName, @RequestParam("code") String code,
			@RequestParam("unit") String unitCode) {
		return dataModelService.addRef(projectName, code, unitCode);
	}

    @Log(msg ="删除数据模型与场景单元的引用关系", type = OperateLogTypeEnums.DELETE)
	@ValidatorLock
	@Operation(summary = "删除数据模型与场景单元的引用关系")
	@DeleteMapping("delete-ref")
	public Restful<?> delete(@RequestParam("projectName") String projectName, @RequestParam("code") String code,
			@RequestParam("unit") String unitCode) {
		return dataModelService.deleteRef(projectName, code, unitCode);
	}

	@Operation(summary = "初始化数据模型")
	@PostMapping("init")
	public Restful<?> init(@RequestParam("projectName") String projectName) {
		return dataModelService.init(projectName);
	}

    @Log(msg = "上传DM文件", type = OperateLogTypeEnums.UPLOAD, resourceType = ResourceTypeEnums.DATA_MODEL)
	@ValidatorLock
	@Operation(summary = "上传DM文件")
	@PostMapping("upload")
	public Restful<?> upload(@RequestParam("projectName") String projectName, @RequestParam("file") MultipartFile file,
			@RequestParam(value = "code", required = false) String code) {
		return dataModelService.upload(projectName, file, code);
	}

	@ValidatorLock
	@Log(msg = "重命名数据模型", type = OperateLogTypeEnums.UPDATE)
	@Operation(summary = "重命名数据模型")
	@PostMapping("/rename")
	public Restful rename(@RequestBody DataModelDto dto) {
		return dataModelService.rename(dto.getProjectName(), dto.getCode(), dto.getName(), dto.getFileName());
	}

	@ValidatorLock
	@Log(msg = "上传数据模型到基础资源库", type = OperateLogTypeEnums.UPLOAD_TO_BASE)
	@Operation(summary = "上传数据模型到基础资源库")
	@PostMapping("/upload-to-resource")
	public Restful uploadToResource(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
		return dataModelService.uploadToResource(projectName, code);
	}

	@Operation(summary = "查询资源库中的数据模型")
	@GetMapping("/list-base-source")
	public Restful<?> listBaseSource() {
		return dataModelService.listBaseSource();
	}

	@ValidatorLock
	@Log(msg = "下载基础资源库中的数据模型", type = OperateLogTypeEnums.DOWNLOAD_FROM_BASE,
            resourceType = ResourceTypeEnums.DATA_MODEL, codeFieldName = "dataModelId")
	@Operation(summary = "下载基础资源库中的数据模型")
	@GetMapping("/download-base-source")
	public Restful<?> downloadBaseSourceDataModel(@RequestParam("projectName") String projectName,
											 @RequestParam("dataModelId") String dataModelId,
											 @RequestParam("parentCode") String parentCode) {
		return dataModelService.downloadBaseSourceDataModel(projectName, dataModelId, parentCode);
	}

    @Operation(summary = "获取工程中全部的数据模型的dataId")
    @GetMapping("get-all-data-id")
    public Restful<List<DataModelDataIdTreeDto>> getAllDataId(@RequestParam("projectName") String projectName) {
        return dataModelService.getAllDataId(projectName);
    }

}
