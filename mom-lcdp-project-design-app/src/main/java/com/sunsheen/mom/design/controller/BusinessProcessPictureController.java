package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.pojo.entity.BusinessProcessPicture;
import com.sunsheen.mom.design.repository.BusinessProcessPictureRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "业务流程-图片-接口类")
@RestController
@RequestMapping("/BusinessProcessPictureController")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
@Log4j2
public class BusinessProcessPictureController {
    @Autowired
    BusinessProcessPictureRepository businessProcessPictureRepository;

    @Operation(summary = "存储业务流程图片")
    @PostMapping("/save")
    @Log(value = "保存业务流程图片")
    public Object save(@RequestParam(name = "project_id") String project_id,
                       @RequestParam(name = "picture_base64") String picture_base64,
                       @RequestParam(name = "business_process_diagram_id") String businessProcessDiagramId) {

        Restful<Object> restful = new Restful<>();

        try {
            // 构建对象
            BusinessProcessPicture businessProcessPicture = new BusinessProcessPicture();
            businessProcessPicture.setProjectId(project_id);
            businessProcessPicture.setPictureBase64(picture_base64);
            businessProcessPicture.setBusinessProcessDiagramId(businessProcessDiagramId);

            // 判断是否已存过
            BusinessProcessPicture businessProcessPictureOld = businessProcessPictureRepository.findByBusinessProcessDiagramId(businessProcessDiagramId);
            if (businessProcessPictureOld!=null){
                businessProcessPicture.setId(businessProcessPictureOld.getId());
            }

            businessProcessPictureRepository.save(businessProcessPicture);
            restful.setMsg("保存成功！");
            restful.setCode(1);

        } catch (Exception e) {
            log.error(e.getMessage(), e);
            restful.setCode(-1);
            restful.setMsg("保存失败！");
        }
        return restful;
    }


}
