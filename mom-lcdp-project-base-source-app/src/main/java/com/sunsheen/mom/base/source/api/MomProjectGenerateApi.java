/**
 *
 */
package com.sunsheen.mom.base.source.api;

import com.sunsheen.mom.base.source.pojo.dto.OmlMetadata;
import com.sunsheen.mom.base.source.pojo.dto.ProjectMetadataDto;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.QueryRefInfoDto;
import com.sunsheen.mom.common.pojo.dto.QueryRefParams;
import com.sunsheen.mom.common.pojo.dto.RefInfoDto;
import com.sunsheen.mom.common.pojo.vo.QueryRefInfoVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @author ws
 */
@FeignClient(name = "mom", url = "${mom.project-generate.url}")
public interface MomProjectGenerateApi {
	/**
	 * 查询项目
	 * @param projectNames
	 * @return
	 */
	@GetMapping(value = "/project/find-by-names")
	ResponseEntity<Restful<List<ProjectMetadataDto>>> findProjectByNames(@RequestParam("projectNames") List<String> projectNames);

	/**
	 * 获取项目中引用了基础库构件的物质的树形信息
	 * @param queryRefInfoDtos
	 * @return
	 */
	@PostMapping("/project/get-material-tree")
	ResponseEntity<Restful<List<QueryRefInfoVo>>> getMaterialTree(@RequestBody List<QueryRefInfoDto> queryRefInfoDtos);

    @GetMapping("/tmp/get-oml")
    Restful<Map<String, OmlMetadata>> getOml(@RequestParam("projects") List<String> projects);

    /**
     * 查询code的信息
     * @param queryRefParams
     * @return
     */
    @PostMapping("/project/find-code-info")
    Restful<List<RefInfoDto>> getCodeInfo(@RequestBody List<QueryRefParams> queryRefParams);
}
