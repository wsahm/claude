package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.ERDiagramService;
import com.sunsheen.mom.design.service.PageDesignPictureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 页面设计-图片保存
 */
@RestController
@RequestMapping("/PageDesignPictureController")
@Tag(name = "页面设计-图片保存管理")
public class PageDesignPictureController {

    @Autowired
    private PageDesignPictureService pageDesignPictureService;

    @Autowired
    private PageDesignPictureRepository pageDesignPictureRepository;
    @Autowired
    private PageDesignViewRepository pageDesignViewRepository;
    @Autowired
    private UseCaseDiagramRepository useCaseDiagramRepository;
    @Autowired
    private PageDesignPLRepository pageDesignPLRepository;
    @Autowired
    private PageDesignSARepository pageDesignSARepository;

    /**
     * 视图-图片查询
     *
     * @param directory_id 父目录节点id 或 页面逻辑列表id
     * @return 图片列表
     */
    @GetMapping("/queryPicture")
    public ResponseEntity<Map<String, Object>> queryPicture(@RequestParam(name = "directory_id") String directory_id) {
        Map<String, Object> response = new LinkedHashMap<>();
        try {

            List<PageDesignPicture> data = pageDesignPictureService.queryByDirectoryId(directory_id);

            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", data);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "查询失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @Operation(summary = "获取场景汇总页的页面视图图片")
    @GetMapping("/scenePageView/{sceneId}")
    public Restful getScenePageView(@PathVariable("sceneId") String sceneId){
        List<UseCaseDiagram> useCaseDiagramList = useCaseDiagramRepository.findAllBySceneId(sceneId);
        List<Map<String, String>> pageViewList = new ArrayList<>();
        for (UseCaseDiagram useCaseDiagram : useCaseDiagramList) {
            String useCaseId = useCaseDiagram.getId();
            Optional<PageDesignPicture> pageDesignPicture = pageDesignPictureRepository.findByTypeAndDirectoryId("page", useCaseId);
            PageDesignView pageDesignView = pageDesignViewRepository.findByUseCaseDiagramId(useCaseId);
            Map<String, String> pageView = new HashMap<>();
            pageDesignPicture.ifPresent(pageDesignPicture1 -> {
                pageView.put("img", pageDesignPicture1.getPicture_base64());
                pageView.put("module", useCaseDiagram.getName());
            });
            if (pageDesignView!=null){
                pageView.put("title", pageDesignView.getName());
            }
            if (!pageView.isEmpty()){
                pageViewList.add(pageView);
            }
        }
        return Restful.builder().data(pageViewList).build();
    }

    @Operation(summary = "获取场景汇总页的页面逻辑图片")
    @GetMapping("/scenePageLogic/{sceneId}")
    public Restful scenePageLogic(@PathVariable("sceneId") String sceneId){
        List<UseCaseDiagram> useCaseDiagramList = useCaseDiagramRepository.findAllBySceneId(sceneId);
        List<Map<String, String>> pageLogicList = new ArrayList<>();
        for (UseCaseDiagram useCaseDiagram : useCaseDiagramList) {
            String useCaseId = useCaseDiagram.getId();
            List<PageDesignPL> pageDesignPLList = pageDesignPLRepository.findByUseCaseDiagramId(useCaseId);
            for (PageDesignPL pageDesignPL : pageDesignPLList) {
                Map<String, String> pageLogic = new HashMap<>();
                Optional<PageDesignPicture> pageDesignPicture = pageDesignPictureRepository.findByTypeAndDirectoryId("page_logic", pageDesignPL.getItemId());
                pageDesignPicture.ifPresent(pageDesignPicture1 -> {
                    pageLogic.put("img", pageDesignPicture1.getPicture_base64());
                });
                pageLogic.put("title", pageDesignPL.getName());
                pageLogic.put("module", useCaseDiagram.getName());
                pageLogicList.add(pageLogic);
            }
        }
        return Restful.builder().data(pageLogicList).build();
    }

    @Operation(summary = "获取场景汇总页的业务逻辑图片")
    @GetMapping("/sceneBusinessLogic/{sceneId}")
    public Restful sceneBusinessLogic(@PathVariable("sceneId") String sceneId){
        List<UseCaseDiagram> useCaseDiagramList = useCaseDiagramRepository.findAllBySceneId(sceneId);
        List<Map<String, String>> businessLogicList = new ArrayList<>();
        for (UseCaseDiagram useCaseDiagram : useCaseDiagramList) {
            String useCaseId = useCaseDiagram.getId();
            List<PageDesignSA> pageDesignSAList = pageDesignSARepository.findByUseCaseDiagramId(useCaseId);
            for (PageDesignSA pageDesignSA : pageDesignSAList) {
                Map<String, String> businessLogic = new HashMap<>();
                Optional<PageDesignPicture> pageDesignPicture = pageDesignPictureRepository.findByTypeAndDirectoryId("service_logic", pageDesignSA.getItemId());
                pageDesignPicture.ifPresent(pageDesignPicture1 -> {
                    businessLogic.put("img", pageDesignPicture1.getPicture_base64());
                });
                businessLogic.put("title", pageDesignSA.getName());
                businessLogic.put("module", useCaseDiagram.getName());
                businessLogicList.add(businessLogic);
            }
        }
        return Restful.builder().data(businessLogicList).build();
    }

    /**
     * 视图-图片保存
     *
     * @param parent_directory 父目录节点id 例如：提检申请节点id
     * @param picture_base64   ER图片base64编码
     * @return true或false
     */
    @PostMapping("/viewPictureSave")
    @Log(value = "保存视图图片")
    public ResponseEntity<Map<String, Object>> viewPictureSave(
            @RequestParam(name = "parent_directory") String parent_directory,
            @RequestParam(name = "picture_base64") String picture_base64) {
        Map<String, Object> response = new LinkedHashMap<>();
        String type = "page";
        try {
            PageDesignPicture pageDesignPicture = new PageDesignPicture();
            pageDesignPicture.setType(type);
            pageDesignPicture.setDirectory_id(parent_directory);
            pageDesignPicture.setPicture_base64(picture_base64);
            PageDesignPicture saveData = pageDesignPictureService.saveOrUpdateByTypeAndDirectory(pageDesignPicture);


            if (saveData != null && saveData.getId() != null) {
                response.put("success", true);
                response.put("message", "保存成功");
            } else {
                response.put("success", false);
                response.put("message", "保存失败");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "保存失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 页面逻辑-图片保存
     *
     * @param directory_id   页面逻辑列表id
     * @param picture_base64 ER图片base64编码
     * @return true或false
     */
    @PostMapping("/pageLogicSave")
    @Log(value = "保存页面逻辑图片")
    public ResponseEntity<Map<String, Object>> pageLogicSave(
            @RequestParam(name = "directory_id") String directory_id,
            @RequestParam(name = "picture_base64") String picture_base64) {
        Map<String, Object> response = new LinkedHashMap<>();
        String type = "page_logic";
        try {
            PageDesignPicture pageDesignPicture = new PageDesignPicture();
            pageDesignPicture.setType(type);
            pageDesignPicture.setDirectory_id(directory_id);
            pageDesignPicture.setPicture_base64(picture_base64);
            PageDesignPicture saveData = pageDesignPictureService.saveOrUpdateByTypeAndDirectory(pageDesignPicture);


            if (saveData != null && saveData.getId() != null) {
                response.put("success", true);
                response.put("message", "保存成功");
            } else {
                response.put("success", false);
                response.put("message", "保存失败");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "保存失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 业务逻辑-图片保存
     *
     * @param directory_id   业务逻辑列表id
     * @param picture_base64 ER图片base64编码
     * @return true或false
     */
    @PostMapping("/serviceLogicSave")
    @Log(value = "保存业务逻辑图片")
    public ResponseEntity<Map<String, Object>> serviceLogicSave(
            @RequestParam(name = "directory_id") String directory_id,
            @RequestParam(name = "picture_base64") String picture_base64) {
        Map<String, Object> response = new LinkedHashMap<>();
        String type = "service_logic";
        try {
            PageDesignPicture pageDesignPicture = new PageDesignPicture();
            pageDesignPicture.setType(type);
            pageDesignPicture.setDirectory_id(directory_id);
            pageDesignPicture.setPicture_base64(picture_base64);
            PageDesignPicture saveData = pageDesignPictureService.saveOrUpdateByTypeAndDirectory(pageDesignPicture);


            if (saveData != null && saveData.getId() != null) {
                response.put("success", true);
                response.put("message", "保存成功");
            } else {
                response.put("success", false);
                response.put("message", "保存失败");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "保存失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

}