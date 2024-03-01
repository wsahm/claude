package com.sunsheen.mom.base.source.controller;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.base.source.utils.Result;
import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.pojo.entity.Scene;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.service.SceneService;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Administrator
 */
@RestController
@CrossOrigin
@RequestMapping(path = "/api/scene")
public class SceneController {

    @Resource
    private RedisTemplate redisTemplate;
    @Resource
    private SceneService sceneService;
    @Resource
    private MinIoClientConfig clientConfig;
    Result result;
    //序列话工具
    private static final ObjectMapper mapper=new ObjectMapper();

    /**
    *
    * @author LQ
    * @Describe 新增临时业务场景到Redis中
    * @params [scene, response]
    * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/7/5 11:14
    *
    */
    @RequestMapping(value = "addTempScene",method = RequestMethod.POST)
    public Result addTempScene(@RequestBody Scene scene, HttpServletResponse response){
        result=new Result();
        User user= TokenUtil.getTokenUser();
        if(user==null){
            result.setErr("用户为空，请检查Token");
            return result;
        }
        try {
            redisTemplate.opsForValue().set(user.getUserid()+scene.getScenId(),mapper.writeValueAsString(scene));
            result.setOk(true);
        }catch (Exception e){
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
    * 
    * @author LQ
    * @Describe 读取redis中的值反序列化为对象
    * @params [sceneId, response]
    * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/7/5 14:01
    *
    */
    @RequestMapping(value = "getTempScene",method = RequestMethod.GET)
    public Result getTempScene(@RequestParam String sceneId,HttpServletResponse response){
        result=new Result();
        User user=TokenUtil.getTokenUser();
        if(user==null){
            result.setErr("用户为空，请检查Token");
            return result;
        }
        try {
            String sceneStr=redisTemplate.opsForValue().get(user.getUserid()+sceneId).toString();
            Scene scene=mapper.readValue(sceneStr,Scene.class);
            result.setOk(scene);
        }catch (Exception e){
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
    * 
    * @author LQ
    * @Describe 提交临时存储的场景到数据库和对象存储库中
    * @params [sceneIds, buckName, targetFilePath, response]
    * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/7/5 17:20 
    *
    */
    @RequestMapping(value = "submitScene",method = RequestMethod.POST)
    public Result submitScene(@RequestParam String sceneIds,String bucketName,String targetFilePath,HttpServletResponse response){
        result=new Result();
        User user=TokenUtil.getTokenUser();
        if(user==null){
            result.setErr("用户为空，请检查Token");
            return result;
        }
        try {
            result.setOk(sceneService.addScenes(sceneIds,user,bucketName,targetFilePath));
        }catch (Exception e){
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
     * @return void || created at 2023/7/4 11:17
     * @author LQ
     * @Describe Minio的对象文件下载
     * @params [fileName, response]
     */
    @GetMapping(value = "/init")
    @SneakyThrows(Exception.class)
    public Result init() {
        result = new Result();
        try {
            sceneService.initMinioFile();
            return result.setOk(true);
        }catch (Exception e){
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }
    }

    /**
    * 
    * @author LQ
    * @Describe 获取场景的列表
    * @params [scene]
    * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/8/22 15:02 
    *
    */
    @PostMapping(value = "/list")
    @UserLoginToken
    public Result getScenes(@RequestBody Map params, @RequestParam int pageNum, @RequestParam int pageSize) {
        result = new Result();
        try {
            return result.setOk(sceneService.getSceneDatas(params,pageNum,pageSize));
        }catch (Exception e){
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }
    }

    @UserLoginToken
    @PostMapping("/tree")
    public Result selectSceneTree(@RequestBody Map<String, Object> paramMap) {
        return sceneService.selectSceneTree(paramMap);
    }

    @UserLoginToken
    @GetMapping("/domainTypeTree")
    public Result selectDomainTypeTree() {
        return sceneService.selectDomainTypeTree();
    }

    @UserLoginToken
    @DeleteMapping("/delete")
    public Result deleteScene(@RequestBody JSONObject paramJson) {
        return sceneService.deleteScene(paramJson);
    }

    @UserLoginToken
    @PostMapping("/download")
    public Result downloadScene(@RequestBody JSONObject paramJson, HttpServletResponse response) {
        return sceneService.downloadScene(paramJson, response);
    }

    @UserLoginToken
    @PutMapping("/updateStatus")
    public Result updateSceneStatus(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        return sceneService.updateSceneStatus(paramMap, request);
    }

    @UserLoginToken
    @PutMapping("/update")
    public Result updateScene(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        return sceneService.updateScene(paramMap, request);
    }

    @UserLoginToken
    @PostMapping("/sceneList")
    public Result getSceneListByCondition(@RequestBody Map<String, Object> paramMap) {
        return sceneService.getSceneListByCondition(paramMap);
    }

    @UserLoginToken
    @GetMapping("/sceneInfo")
    public Result getSceneInfoById(@RequestParam String sceneId) {
        return sceneService.getSceneOverviewById(sceneId);
    }

    @UserLoginToken
    @GetMapping("/sceneFuncServ")
    public Result getSceneFuncServById(@RequestParam String sceneId) {
        return sceneService.getSceneLibById(sceneId, ResLibType.SERVICE.toString());
    }

    @UserLoginToken
    @GetMapping("/sceneObjectLib")
    public Result getSceneObjectLibById(@RequestParam String sceneId) {
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("roleList", sceneService.getSceneLibById(sceneId, ResLibType.OBJECT_ROLE.toString()).getData());
        resultMap.put("deviceList", sceneService.getSceneLibById(sceneId, ResLibType.OBJECT_DEVICE.toString()).getData());
        resultMap.put("materialList", sceneService.getSceneLibById(sceneId, ResLibType.OBJECT_MATERIAL.toString()).getData());
        resultMap.put("methodList", sceneService.getSceneLibById(sceneId, ResLibType.OBJECT_METHOD.toString()).getData());
        resultMap.put("environmentList", sceneService.getSceneLibById(sceneId, ResLibType.OBEJCT_ENVIR.toString()).getData());
        return new Result(200, "查询成功", resultMap);
    }

    @UserLoginToken
    @GetMapping("/sceneDataModel")
    public Result getSceneDataModelById(@RequestParam String sceneId) {
        return sceneService.getSceneLibById(sceneId, ResLibType.DATA_MODEL.toString());
    }

    @UserLoginToken
    @GetMapping("/sceneVersion")
    public Result getSceneVersionById(@RequestParam String sceneId) {
        return sceneService.getSceneVersionById(sceneId);
    }

    @UserLoginToken
    @GetMapping("/sceneTopologyMap")
    public Result getSceneTopologyMapById(@RequestParam String sceneId) throws Exception {
        return sceneService.getSceneTopologyMapById(sceneId);
    }
}
