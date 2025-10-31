package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.CopyResourceDto;
import com.sunsheen.mom.generate.pojo.dto.project.DownloadUnitDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneUnitDto;
import com.sunsheen.mom.generate.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.log.OperateLogTypeEnums;
import com.sunsheen.mom.generate.pojo.vo.RepeatBaseResourceVo;
import com.sunsheen.mom.generate.service.SceneUnitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Objects;

@Tag(name = "场景单元管理")
@RestController
@RequestMapping("scene-unit")
@CheckHealth
public class SceneUnitController {

    private final SceneUnitService sceneUnitService;

    public SceneUnitController(SceneUnitService sceneUnitService) {
        this.sceneUnitService = sceneUnitService;
    }
    

    @Operation(summary = "获取场景单元列表")
    @GetMapping("list")
    public Restful list(@RequestParam("projectName") String projectName) {
    	return sceneUnitService.list(projectName);
    }

    @Operation(summary = "获取场景单元内容")
    @GetMapping("get")
    public Restful get(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return sceneUnitService.get(projectName, code);
    }

    @Operation(summary = "获取场景单元下的页面,页面逻辑流,服务等关系")
    @GetMapping("ref")
    public Restful getAllPageAndRef(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return sceneUnitService.getRef(projectName, code);
    }
    
    @Operation(summary = "获取场景单元编码")
    @GetMapping("find-code-by-type")
    public Restful findCodeBy(@RequestParam("projectName") String projectName, @RequestParam("code") String code, @RequestParam("type") String type) {
        return sceneUnitService.findCodeByType(projectName, code, type);
    }

    @ValidatorLock
    @Log(msg = "新增场景单元", type = OperateLogTypeEnums.CREATE)
    @Operation(summary = "新建场景单元")
    @PostMapping("create")
    public Restful create(@RequestBody AddDto addDto) {
        return sceneUnitService.create(addDto);
    }

    @ValidatorLock
    @Log(msg = "保存场景单元", type = OperateLogTypeEnums.UPDATE)
    @Operation(summary = "保存场景单元")
    @PostMapping("save")
    public Restful save(@RequestBody SceneUnitDto sceneUnitDto) {
        if (Objects.isNull(sceneUnitDto.getSceneUnit()) || StrUtil.isBlank(sceneUnitDto.getSceneUnit().getDescribe())) {
            return Restful.error("描述不能为空");
        }
        return sceneUnitService.save(sceneUnitDto);
    }

    @ValidatorLock
    @Log(msg = "删除场景单元", type = OperateLogTypeEnums.DELETE)
    @Operation(summary = "删除场景单元")
    @DeleteMapping("delete")
    public Restful delete(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return sceneUnitService.delete(projectName, code);
    }

    @ValidatorLock
    @Log(msg = "重命名了场景单元", type = OperateLogTypeEnums.UPDATE)
    @Operation(summary = "场景单元重命名")
    @PostMapping("/rename")
    public Restful rename(@RequestBody SceneUnitDto sceneUnitDto) {
        return sceneUnitService.rename(sceneUnitDto.getProjectName(), sceneUnitDto.getCode(), sceneUnitDto.getName());
    }

//    @Operation(summary = "导出场景单元")
//    @GetMapping("/{filename:.+\\.hpk}")
//    public ResponseEntity downHpk(@PathVariable("filename") String filename, @RequestParam("codes") String codes) {
//        if (CharSequenceUtil.isEmpty(codes)) {
//            return ResponseEntity.ok().body(Restful.builder().code(Restful.CODE_ERROR).msg("参数不能为空"));
//        }
//        String[] codeArray = codes.split(",");
//        Restful<File> restful = sceneUnitService.zipHpk(filename, Arrays.asList(codeArray));
//        // 创建文件资源
//        Resource resource = new FileSystemResource(restful.getData());
//        // 设置响应头
//        HttpHeaders headers = new HttpHeaders();
//        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename);
//        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
//        try {
//            return ResponseEntity.ok().headers(headers).contentLength(resource.contentLength()).body(resource);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//        return ResponseEntity.status(500).body(null);
//    }
//
    @Log(msg = "将选中的场景单元保存到基础资源库中", type = OperateLogTypeEnums.UPLOAD_TO_BASE)
    @Operation(summary = "将选中的场景单元保存到基础资源库中")
    @GetMapping("/save-to-base-source")
    public Restful<?> saveToBaseSource(@RequestParam("projectName") String projectName,
                                       @RequestParam("code") String code,
                                       @RequestParam(value = "mainBizDomain", required = false) String mainBizDomain) {
        return sceneUnitService.saveToBaseSource(projectName, code, mainBizDomain);
    }

    @Operation(summary = "获取基础资源库中全部的场景单元")
    @GetMapping("/list-base-source")
    public Restful<?> listBaseSource() {
        return sceneUnitService.listBaseSource();
    }

    @Log(msg = "下载基础资源库中的场景单元", type = OperateLogTypeEnums.DOWNLOAD_FROM_BASE,
            codeFieldName = "unitId", resourceType = ResourceTypeEnums.SCENE_UNIT)
    @Operation(summary = "下载场景单元")
    @GetMapping("/download-base-source-unit")
    public Restful<RepeatBaseResourceVo> downloadBaseSourceUnit(DownloadUnitDto dto) {
    	return sceneUnitService.downloadBaseSourceUnit(dto);
    }

    @Operation(summary = "获取有自动生成表单页面的场景单元")
    @GetMapping("/list-auto-form-page-unit")
    public Restful<?> listAutoFormPageUnit(@RequestParam("projectName") String projectName) {
        return sceneUnitService.listAutoFormPageUnit(projectName);
    }

    @Operation(summary = "复制场景单元")
    @PostMapping("/copy")
    public Restful<?> copy(@RequestBody CopyResourceDto copyDto) {
    	return sceneUnitService.copy(copyDto);
    }

    @Operation(summary = "上传重构候选模板")
    @Log(msg = "上传重构候选模板", type = OperateLogTypeEnums.UPLOAD_TO_BASE)
    @PostMapping("/upload-recon-template")
    public Restful<?> uploadReconTemplate(@RequestParam("projectName") String projectName,
                                          @RequestParam("code") String code,
                                          @RequestParam(value = "mainBizDomain", required = false) String mainBizDomain) {
    	return sceneUnitService.uploadReconTemplate(projectName, code, mainBizDomain);
    }

    @Operation(summary = "设置场景单元所属父级")
    @Log(msg = "设置场景单元所属父级", type = OperateLogTypeEnums.UPDATE)
    @PostMapping("/set-parent")
    public Restful<?> setParent(@RequestParam("projectName") String projectName, @RequestParam("code") String code,
                                @RequestParam("parentCode") String parentCode) {
        return sceneUnitService.setParent(projectName, code, parentCode);
    }
}
