package com.sunsheen.mom.base.source.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.pojo.ObjectDto;
import com.sunsheen.mom.base.source.service.ObjectLibService;
import com.sunsheen.mom.base.source.utils.Result;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.bouncycastle.asn1.bc.ObjectData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.List;

@RestController
@CrossOrigin
@RequestMapping(path = "/objectLib")
public class ObjectLibController {

    @Autowired
    private ObjectLibService objectLibService;
    private Result result;

    // **************************对象库**************************
    // 查询每个库的数量
    @UserLoginToken
    @GetMapping("/selectObjectLibCount")
    public Result selectObjectLibCount() {
        return objectLibService.selectObjectLibCount();
    }

    // 查询对象库
//    @UserLoginToken
    @PostMapping("/selectObjectLib")
    public Result selectObjectLib(@RequestBody JSONObject paramJson) {
        return objectLibService.selectObjectLib(paramJson);
    }

    // 查询对象库
    @UserLoginToken
    @GetMapping("/info")
    public Result getObjectInfoById(@RequestParam("type") String type, @RequestParam("id")String id) {
        return objectLibService.getObjectInfoById(type, id);
    }

    // 删除对象库
    @UserLoginToken
    @DeleteMapping("/deleteObjectLib")
    public Result deleteObjectLib(@RequestBody List<ObjectDto> list) throws Exception {
        return objectLibService.deleteObjectLib(list);
    }

    // 更新对象库
    @UserLoginToken
    @PutMapping("/updateObjectLib")
    public Result updateObjectLib(@RequestBody JSONObject paramJson, HttpServletRequest request) {
        return objectLibService.updateObjectLib(paramJson, request);
    }

    // 更新对象库状态
    @UserLoginToken
    @PutMapping("/updateObjectLibPub")
    public Result updateObjectLibPub(@RequestBody JSONObject paramJson, HttpServletRequest request) {
        return objectLibService.updateObjectLibPub(paramJson, request);
    }

    // 下载对象库
    @UserLoginToken
    @PostMapping(value = "/downloadObjectLib")
    public Result downloadObjectLib(@RequestBody JSONObject paramJson, HttpServletResponse response) throws IOException {
        return objectLibService.downloadObjectLib(paramJson, response);
    }

    // 获取对象库的拓扑图
    @UserLoginToken
    @GetMapping("/topo")
    public Result getObjRoleTopologyMap(@RequestParam String roleId) {
        result = new Result();
        try {
            return result.setOk(objectLibService.getObjRoleTopologyMap(roleId));
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }

    }

    // 获取角色的页面权限列表
    @UserLoginToken
    @GetMapping("/perms")
    public Result getObjRolePagePerms(@RequestParam("roleId") String roleId) {
        result = new Result();
        try {
            return result.setOk(objectLibService.getObjRolePagePermsById(roleId));
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }

    }

    // 预览文件
//    @UserLoginToken
    @GetMapping("/filevw")
    public void getObjRolePagePerms(@RequestParam("filePath") String filePath, HttpServletResponse response) {
        try {
            ServletOutputStream os = response.getOutputStream();
            // 坑，我第一次只设置了响应头和相应类型，但是后来前端发现获取response响应头中的Content-Disposition头中的文件名时为undefined.
            //去网上翻阅了一下发现原因是因为: 默认情况下，header 只有7种 simple response headers （简单响应首部）可以暴露给外部,其中不包括Content-Disposition，所以客户端只能是看得到吃不到
            //Access-Control-Expose-Headers 就是控制“暴露”的开关
            response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            response.setHeader("Content-Disposition", "attachment;fileName=" + URLEncoder.encode(filePath.contains("/") ? filePath.substring(filePath.lastIndexOf("/")) : filePath, "UTF-8"));
            response.setContentType("application/octet-stream;charset=UTF-8");
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] b = new byte[1024];
            int n;
            InputStream stream = objectLibService.getFileInputStream("meth", filePath);
            while ((n = stream.read(b)) != -1) {
                baos.write(b, 0, n);
            }
            os.write(baos.toByteArray());
            stream.close();
            baos.close();
            os.flush();
            os.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    // 获取单据信息
//    @UserLoginToken
    @GetMapping("/docu")
    public Result getDocuItems(@RequestParam String id) {
        result = new Result();
        try {
            return result.setOk(objectLibService.getDocuItems(id));
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }

    }
//    // **************************角色库**************************
//    @UserLoginToken
//    @RequestMapping("/selectRole")
//    public Result selectRole(@RequestBody Map<String, Object> paramMap){
//        return objectLibService.selectRole(paramMap);
//    }
//
//    /*@UserLoginToken
//    @PostMapping("/insertRole")
//    public Result insertRole(@RequestBody MultipartFile files, HttpServletRequest request) throws Exception {
//        return objectLibService.insertRole(files, request);
//    }*/
//
//    @UserLoginToken
//    @DeleteMapping("/deleteRole")
//    public Result deleteRole(@RequestBody JSONObject paramJson){
//        return objectLibService.deleteRole(paramJson);
//    }
//
//    @UserLoginToken
//    @PutMapping("/updateRole")
//    public Result updateRole(@RequestBody Role role, HttpServletRequest request){
//        return objectLibService.updateRole(role, request);
//    }
//
//    @UserLoginToken
//    @PostMapping("/uploadRole")
//    public Result uploadRole(@RequestParam("file") MultipartFile file, HttpServletRequest request){
//        return objectLibService.uploadRole(file, request);
//    }
//
//    @UserLoginToken
//    @PutMapping("/updateRolePub")
//    public Result updateRolePub(@RequestBody Map<String, Object> paramMap, HttpServletRequest request){
//        return objectLibService.updateRolePub(paramMap, request);
//    }
//
//    @UserLoginToken
//    @RequestMapping("/downloadRole")
//    public Result downloadRole(@RequestBody JSONObject paramJson){
//        return objectLibService.downloadRole(paramJson);
//    }
//
//    // **************************设备库**************************
//    @UserLoginToken
//    @RequestMapping("/selectDevc")
//    public Result selectDevc(@RequestBody Map<String, Object> paramMap){
//        return objectLibService.selectDevc(paramMap);
//    }
//
//    @UserLoginToken
//    @DeleteMapping("/deleteDevc")
//    public Result deleteDevc(@RequestBody JSONObject paramJson){
//        return objectLibService.deleteDevc(paramJson);
//    }
//
//    @UserLoginToken
//    @PutMapping("/updateDevc")
//    public Result updateDevc(@RequestBody Devc devc, HttpServletRequest request){
//        return objectLibService.updateDevc(devc, request);
//    }
//
//    @UserLoginToken
//    @PostMapping("/uploadDevc")
//    public Result uploadDevc(@RequestParam("file") MultipartFile file, HttpServletRequest request){
//        return objectLibService.uploadDevc(file, request);
//    }
//
//    @UserLoginToken
//    @PutMapping("/updateDevcPub")
//    public Result updateDevcPub(@RequestBody Map<String, Object> paramMap, HttpServletRequest request){
//        return objectLibService.updateDevcPub(paramMap, request);
//    }
//
//    @UserLoginToken
//    @RequestMapping("/downloadDevc")
//    public Result downloadDevc(@RequestBody JSONObject paramJson){
//        return objectLibService.downloadDevc(paramJson);
//    }
//
//    // **************************物料库**************************
//    @UserLoginToken
//    @RequestMapping("/selectMetr")
//    public Result selectMetr(@RequestBody Map<String, Object> paramMap){
//        return objectLibService.selectMetr(paramMap);
//    }
//
//    @UserLoginToken
//    @DeleteMapping("/deleteMetr")
//    public Result deleteMetr(@RequestBody JSONObject paramJson){
//        return objectLibService.deleteMetr(paramJson);
//    }
//
//    @UserLoginToken
//    @PutMapping("/updateMetr")
//    public Result updateMetr(@RequestBody Metr metr, HttpServletRequest request){
//        return objectLibService.updateMetr(metr, request);
//    }
//
//    @UserLoginToken
//    @PostMapping("/uploadMetr")
//    public Result uploadMetr(@RequestParam("file") MultipartFile file, HttpServletRequest request){
//        return objectLibService.uploadMetr(file, request);
//    }
//
//    @UserLoginToken
//    @PutMapping("/updateMetrPub")
//    public Result updateMetrPub(@RequestBody Map<String, Object> paramMap, HttpServletRequest request){
//        return objectLibService.updateMetrPub(paramMap, request);
//    }
//
//    @UserLoginToken
//    @RequestMapping("/downloadMetr")
//    public Result downloadMetr(@RequestBody JSONObject paramJson){
//        return objectLibService.downloadMetr(paramJson);
//    }
//
//    // **************************方法库**************************
//    @UserLoginToken
//    @RequestMapping("/selectMeth")
//    public Result selectMeth(@RequestBody Map<String, Object> paramMap){
//        return objectLibService.selectMeth(paramMap);
//    }
//
//    @UserLoginToken
//    @DeleteMapping("/deleteMeth")
//    public Result deleteMeth(@RequestBody JSONObject paramJson){
//        return objectLibService.deleteMeth(paramJson);
//    }
//
//    @UserLoginToken
//    @PutMapping("/updateMeth")
//    public Result updateMeth(@RequestBody Meth meth, HttpServletRequest request){
//        return objectLibService.updateMeth(meth, request);
//    }
//
//    @UserLoginToken
//    @PostMapping("/uploadMeth")
//    public Result uploadMeth(@RequestParam("file") MultipartFile file, HttpServletRequest request){
//        return objectLibService.uploadMeth(file, request);
//    }
//
//    @UserLoginToken
//    @PutMapping("/updateMethPub")
//    public Result updateMethPub(@RequestBody Map<String, Object> paramMap, HttpServletRequest request){
//        return objectLibService.updateMethPub(paramMap, request);
//    }
//
//    @UserLoginToken
//    @RequestMapping("/downloadMeth")
//    public Result downloadMeth(@RequestBody JSONObject paramJson){
//        return objectLibService.downloadMeth(paramJson);
//    }
//
//    // **************************环境库**************************
//    @UserLoginToken
//    @RequestMapping("/selectEnvr")
//    public Result selectEnvr(@RequestBody Map<String, Object> paramMap){
//        return objectLibService.selectEnvr(paramMap);
//    }
//
//    @UserLoginToken
//    @DeleteMapping("/deleteEnvr")
//    public Result deleteEnvr(@RequestBody JSONObject paramJson){
//        return objectLibService.deleteEnvr(paramJson);
//    }
//
//    @UserLoginToken
//    @PutMapping("/updateEnvr")
//    public Result updateEnvr(@RequestBody Envr envr, HttpServletRequest request){
//        return objectLibService.updateEnvr(envr, request);
//    }
//
//    @UserLoginToken
//    @PostMapping("/uploadEnvr")
//    public Result uploadEnvr(@RequestParam("file") MultipartFile file, HttpServletRequest request){
//        return objectLibService.uploadEnvr(file, request);
//    }
//
//    @UserLoginToken
//    @PutMapping("/updateEnvrPub")
//    public Result updateEnvrPub(@RequestBody Map<String, Object> paramMap, HttpServletRequest request){
//        return objectLibService.updateEnvrPub(paramMap, request);
//    }
//
//    @UserLoginToken
//    @RequestMapping("/downloadEnvr")
//    public Result downloadEnvr(@RequestBody JSONObject paramJson){
//        return objectLibService.downloadEnvr(paramJson);
//    }

}
