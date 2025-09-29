package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.design.pojo.entity.ERDiagram;
import com.sunsheen.mom.design.pojo.entity.PageDesignPicture;
import com.sunsheen.mom.design.repository.ERDiagramRepository;
import com.sunsheen.mom.design.repository.PageDesignPictureRepository;
import com.sunsheen.mom.design.service.ERDiagramService;
import com.sunsheen.mom.design.service.PageDesignPictureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 页面设计-图片保存
 */
@RestController
@RequestMapping("/PageDesignPictureController")
public class PageDesignPictureController {

    @Autowired
    private PageDesignPictureService pageDesignPictureService;

    @Autowired
    private PageDesignPictureRepository pageDesignPictureRepository;

    /**
     * 视图-图片保存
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

    /**
     * 视图-图片保存
     *
     * @param parent_directory 父目录节点id 例如：提检申请节点id
     * @param picture_base64   ER图片base64编码
     * @return true或false
     */
    @PostMapping("/viewPictureSave")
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