/**
 * 
 */
package com.sunsheen.mom.generate.api;

import java.util.List;

import com.sunsheen.mom.generate.pojo.dto.momrc.MrcProjectDto;
import com.sunsheen.mom.generate.pojo.dto.momrc.MrcTaskAchieveDto;
import com.sunsheen.mom.generate.pojo.dto.momrc.MrcUserOperationLogDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.momrc.MrcSceneDto;

/**
 * 任务协同平台
 * @author wensong
 */
@FeignClient(name = "momrc", url = "${mom.momrc.url}")
public interface MomrcApi {
	@GetMapping(value = "/version/api/v1/web/mrcScene/tree/{id}")
	ResponseEntity<Restful<List<MrcSceneDto>>> getMrcSceneTree(@PathVariable("id") String id);

    /**
     * 增加用户行为日志
     * @param dto
     * @return
     */
    @PutMapping("/momtc/api/v1/web/mtcOperatingLog/add")
    Restful createMrcScene(@RequestBody MrcUserOperationLogDto dto);

    /**
     * 根据任务获取前置任务成果的接口
     */
    @GetMapping("/momtc/api/v1/taskAchieve/get")
    Restful<List<MrcTaskAchieveDto>> getTaskAchieve(@RequestParam("taskId") String taskId);

    /**
     * 下载文件
     * @param id
     * @return
     */
    @GetMapping("{path}")
    Resource downloadFile(@PathVariable("path") String path);

    /**
     * 获取项目信息
     * @param projectId
     * @return
     */
    @GetMapping("/interface/api/v1/web/mrcEngineering/{projectId}")
    Restful<MrcProjectDto> getMrcEngineering(@PathVariable("projectId") String projectId);
}
