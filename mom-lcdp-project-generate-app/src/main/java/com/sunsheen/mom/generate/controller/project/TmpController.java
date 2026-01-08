/**
 *
 */
package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.TmpService;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author zhengfan
 * @date 2025年5月28日
 */
@Tag(name = "一些测试接口，及兼容历史数据的处理接口")
@RestController
@RequestMapping("tmp")
public class TmpController {
	private final TmpService tmpService;

	public TmpController(TmpService tmpService) {
		this.tmpService = tmpService;
	}

	@GetMapping("/init-scene")
	public Restful<?> initScene(@RequestParam("projectName") String projectName) {
		return tmpService.changeScene(projectName);
	}
	
	@GetMapping("/init-scene-unit")
	public Restful<?> initSceneUnit(@RequestParam("projectName") String projectName) {
		return tmpService.changeSceneUnit(projectName);
	}

	@GetMapping("copy-iam")
	public Restful<?> copyIamData(@RequestParam("type") String type, @RequestParam("oldIamUrl") String oldIamUrl,
			@RequestParam("newIamUrl") String newIamUrl) {
		return tmpService.copyIamData(type, oldIamUrl, newIamUrl);
	}

	@GetMapping("update-data")
	public Restful<?> updateData(@RequestParam("projectName") String projectName) {
		return tmpService.updateData(projectName);
	}
	@ValidatorLock
	@GetMapping("/test-lock/{projectName}/{code}")
	public Restful<?> testLock(@PathVariable("projectName") String projectName, @PathVariable("code") String code) throws InterruptedException {
		Thread.sleep(20000L);
		return Restful.ok("");
	}

	@GetMapping("update-sa-dir")
	public Restful<?> updateSaDir(@RequestParam("projectName") String projectName) {
		return tmpService.updateSaDir(projectName);
	}

	@GetMapping("init-page-mode")
	public Restful<?> initPageMode(@RequestParam("projectName") String projectName) {
		return tmpService.initPageMode(projectName);
	}

	@GetMapping("add-all-project-permission")
	public Restful<?> addAllProjectPermission() {
		return tmpService.addAllProjectPermission();
	}

    @GetMapping("/init-page-auth")
    public Restful<?> initPageAuth(@RequestParam("projectName") String projectName) {
        return tmpService.initPageAuth(projectName);
    }

    @Operation(summary = "初始化全部项目按钮权限")
    @GetMapping("/init-project-btn-auth")
    public Restful<?> initProjectBtnAuth() {
        return tmpService.initProjectBtnAuth();
    }

    @Operation(summary = "初始化项目按钮权限")
    @GetMapping("/init-project-btn-auth/{projectName}")
    public Restful<?> initProjectBtnAuth(@PathVariable("projectName") String projectName) {
        return tmpService.initProjectBtnAuth(projectName);
    }

    /**
     * 解决由于页面逻辑流meta属性被删除的问题
     */
    @GetMapping("/settle")
    public Restful<?> settle(@RequestParam("projectName") String projectName) {
        return tmpService.settle(projectName);
    }

    @GetMapping("/按照场景单元的所在目录名称设置其code")
    public Restful<?> setCodeBySceneUnitDirName(@RequestParam("projectName") String projectName) {
        return tmpService.setCodeBySceneUnitDirName(projectName);
    }


    @GetMapping("/init-scene-domain")
    public Restful<?> initSceneDomain(@RequestParam("projectName") String projectName) {
        return tmpService.initSceneDomain(projectName);
    }

    @Operation(summary = "修改场景单元下的资源名称为场景单元-资源名称")
    @GetMapping("/update-unit-resource-name")
    public Restful<?> updateUnitResourceName(@RequestParam("projectName") String projectName) {
        return tmpService.updateUnitResourceName(projectName);
    }

    @Operation(summary = "导出全部项目中重复调用过的接口")
    @GetMapping("/export-repeat-api")
    public ResponseEntity exportRepeatApi() {
        Restful<File> restful = tmpService.exportRepeatApi();
        // 创建文件资源
        Resource resource = new FileSystemResource(restful.getData());
        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=export.xlsx");
        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
        try {
            return ResponseEntity.ok().headers(headers).contentLength(resource.contentLength()).body(resource);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ResponseEntity.status(500).body(null);
    }

    @Operation(summary = "为项目中全部逻辑流调用的组件加上SA，如果已经有的跳过")
    @GetMapping("/add-sa-to-logic-flow")
    public Restful<?> addSaToLogicFlow(@RequestParam("projectName") String projectName) {
    	return tmpService.addSaToLogicFlow(projectName);
    }

    @Operation(summary = "根据excel文档中的数据增加构件使用")
    @PostMapping("/add-component-use")
    public Restful<?> addComponentUse(@RequestParam("file") MultipartFile file) throws Exception {
        return tmpService.addComponentUse(file);
    }

    @Operation(summary = "导出工程的代码行数详细信息")
    @GetMapping("/export-project-code-line")
    public ResponseEntity exportProjectCodeLine(@RequestParam("projectName") String projectName) {
        Restful<File> restful = tmpService.exportProjectCodeLine(projectName);
        // 创建文件资源
        Resource resource = new FileSystemResource(restful.getData());
        String filename = URLEncoder.encode(restful.getData().getName(), StandardCharsets.UTF_8);
        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename);
        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
        try {
            return ResponseEntity.ok().headers(headers).contentLength(resource.contentLength()).body(resource);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ResponseEntity.status(500).body(null);
    }

    @Operation(summary = "重命名页面（场景单元名-页面名）")
    @GetMapping("/rename-page")
    public Restful<?> renamePage(@RequestParam("projectName") String projectName) {
        return tmpService.renamePage(projectName);
    }
    @Operation(summary = "重命名页面逻辑流（页面名-页面逻辑流）")
    @GetMapping("/rename-page-logic-flow")
    public Restful<?> renamePageLogicFlow(@RequestParam("projectName") String projectName) {
        return tmpService.renamePageLogicFlow(projectName);
    }

    @Operation(summary = "获取指定项目的oml")
    @GetMapping("get-oml")
    public Restful<Map<String, OmlMetadata>> getOml(@RequestParam("projects") List<String> projects) {
        return tmpService.getOml(projects);
    }
}
