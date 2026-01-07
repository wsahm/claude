package com.sunsheen.mom.generate.api;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.MavenDto;
import com.sunsheen.mom.common.pojo.dto.ProjectReferenceRecordDto;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;
import com.sunsheen.mom.common.pojo.vo.PageResourceVo;
import com.sunsheen.mom.common.pojo.vo.ResourceTreeVo;
import com.sunsheen.mom.generate.pojo.dto.BaseSourceDto;
import com.sunsheen.mom.generate.pojo.dto.source.BaseSourceResponse;
import com.sunsheen.mom.generate.pojo.dto.source.IndustryDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.ResourceUploadDto;
import feign.Headers;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "base-source", url = "${mom.base-source.url}")
public interface BaseSourceApi {

	@GetMapping("/resource/download/{id}")
	@Headers("Accept: application/octet-stream")
	Resource downloadFile(@PathVariable("id") String id);

	@GetMapping("/page-component/find")
	ResponseEntity<Restful<List<PageComponentVo>>> findPageComponent();

	@GetMapping("/business-component/tree")
	ResponseEntity<Restful<?>> businessComponentTree();

	@GetMapping("/business-component/find-all")
	ResponseEntity<Restful<?>> findBusinessComponentAll();

	/**
	 * 获取业务组件树
	 * @return
	 */
	@GetMapping("/business-component/tree")
	Restful<?> getBusinessComponentTree();

	@GetMapping("/domain/tree")
	ResponseEntity<Restful<List<ResourceTreeVo>>> treeFromDomain(@RequestParam(value = "skip") List<String> skip,
			@RequestParam(value = "onlyDomain", defaultValue = "false") Boolean onlyDomain);

	@GetMapping("/object-data/find")
	ResponseEntity<Restful> findObjectData(@RequestParam("page") int page, @RequestParam("limit") int limit,
			@RequestParam("name") String name, @RequestParam("type") String type);

	@PutMapping("/maven/add")
	@Headers("Accept: application/json")
	ResponseEntity<BaseSourceResponse<Object>> uploadMaven(@RequestBody MavenDto mavenDto);

	@GetMapping("/maven/all")
	ResponseEntity<BaseSourceResponse<List<MavenDto>>> getMaven();

	@PostMapping(value = "/resource-review/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	ResponseEntity<Restful> uploadResource(ResourceUploadDto resourceUploadDto);

	@PostMapping(value = "/resource-review/upload-no-approve", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	ResponseEntity<Restful<?>> uploadNoApprove(ResourceUploadDto resourceUploadDto);

	@GetMapping(value = "/page-flow/find", consumes = MediaType.APPLICATION_JSON_VALUE)
	ResponseEntity<Restful> flowList();

	@GetMapping("/scene-unit/find-all")
	ResponseEntity<Restful<List<SceneMetadata>>> findAllSceneUnit();

	@GetMapping("/scene-unit/list")
	ResponseEntity<Restful> sceneUnitList();

	@GetMapping("/page-flow-component/find-all")
	ResponseEntity<Restful<?>> findAllPageFlowComponent();

	@GetMapping("/page-flow-component/find-base-js")
	Resource findBaseJs();

	/**
	 * 获取资源详细信息
	 * 
	 * @param id
	 * @return
	 */
	@GetMapping("/resource/find/{id}")
	ResponseEntity<Restful<?>> findResource(@PathVariable("id") String id);

	/**
	 * 获取页面详情
	 * 
	 * @param id
	 * @return
	 */
	@GetMapping("/page/find-details")
	ResponseEntity<Restful<PageResourceVo>> findByPageId(@RequestParam("id") String id);

	/**
	 * 查找页面
	 * 
	 * @return
	 */
	@GetMapping("/page/find")
	ResponseEntity<Restful<?>> find();

	/**
	 * 插入项目引用记录
	 */
	@PostMapping("/project-reference-record/insert")
	ResponseEntity<Restful<?>> insertProjectReferenceRecord(@RequestBody ProjectReferenceRecordDto dto);

	/**
	 * 删除项目引用记录
	 */
	@DeleteMapping("/project-reference-record/delete")
	ResponseEntity<Restful<?>> deleteProjectReferenceRecord(@RequestParam("projectName") String projectName,
			@RequestParam("code") String code);

	/**
	 * 删除项目引用记录
	 */
	@DeleteMapping("/project-reference-record/delete-by-codes")
	ResponseEntity<Restful<?>> deleteProjectReferenceRecord(@RequestParam("projectName") String projectName,
			@RequestParam("codes") List<String> codes);

	/**
	 * 获取数据模型全部数据
	 */
	@GetMapping("/data/model/list")
	ResponseEntity<Restful<?>> dataModelList();

	/**
	 * 获取服务装配全部数据
	 */
	@GetMapping("/assemble/find-all")
	ResponseEntity<Restful<?>> serviceAssembleList();

	/**
	 * 获取对象数据全部数据
	 * @return
	 */
	@GetMapping("/object-data/find-all/data")
	ResponseEntity<Restful<?>> findAllData();

    /**
     * 获取角色全部数据
     * @return
     */
    @GetMapping("/object-data/find-all/role")
    Restful<?> findAllRole();

    /**
     * 获取资源摘要
     * @param id
     * @return
     */
    @GetMapping("/resource/find-summary/{id}")
    Restful<BaseSourceDto> findResourceSummary(@PathVariable("id") String id);

    /**
     * 根据资源编码查询最新的资源
     * @param code
     * @return
     */
    @GetMapping("/resource/find-latest-by-code")
    Restful<BaseSourceDto> findLatestByCode(@RequestParam("code") String code);


	/**
	 * 按照域分类查询页面逻辑流树
	 * @return
	 */
	@GetMapping("/page-flow-component/tree-by-domain")
	Restful<?> findPageFlowTree();

    /**
     * 获取所有行业
     */
    @GetMapping("/industry/getAll")
    Restful<List<IndustryDto>> getIndustryAll();
}
