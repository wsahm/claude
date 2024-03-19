package com.sunsheen.mom.base.source.service;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.ServletUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.LogMapper;
import com.sunsheen.mom.base.source.dao.ObjectLibMapper;
import com.sunsheen.mom.base.source.pojo.entity.*;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.utils.MinIOUtils;
import com.sunsheen.mom.base.source.utils.Result;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class ObjectLibService {
    @Resource
    private LogMapper logMapper;
    @Resource
    private ObjectLibMapper objectLibMapper;
    @Resource
    private MinIoClientConfig clientConfig;
    private MinIOUtils minIOUtils;

    public void init() {
        minIOUtils = new MinIOUtils(this.clientConfig.getEndpoint(), this.clientConfig.getAccessKey(), this.clientConfig.getSecretKey());
    }

    // 查询每个库的数量
    public Result selectObjectLibCount() {
        Result result = new Result(500, "查询失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        Integer roleCount = objectLibMapper.selectRoleCount(new HashMap<>());
        Integer devcCount = objectLibMapper.selectDevcCount(new HashMap<>());
        Integer metrCount = objectLibMapper.selectMetrCount(new HashMap<>());
        Integer methCount = objectLibMapper.selectMethCount(new HashMap<>());
        Integer envrCount = objectLibMapper.selectEnvrCount(new HashMap<>());
        Map<String, Integer> resultMap = new HashMap<>();
        resultMap.put("roleCount", roleCount);
        resultMap.put("devcCount", devcCount);
        resultMap.put("metrCount", metrCount);
        resultMap.put("methCount", methCount);
        resultMap.put("envrCount", envrCount);
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(resultMap);
        return result;
    }

    // **************************根据库类型选择不同方法**************************
    // 查询对象库
    public Result selectObjectLib(JSONObject paramJson) {
        Result result = new Result(500, "查询失败", null);
        String objectLibType = paramJson.getString("objectLibType");
        int pageIndex = 0;
        int pageSize = 0;
        Map<String, Object> dataMap = (Map<String, Object>) paramJson.get("data");
        if (dataMap.get("pageIndex") != null) {
            pageIndex = Integer.parseInt(dataMap.get("pageIndex").toString()) - 1;
            dataMap.put("pageIndex", pageIndex > 0 ? pageIndex : 0);
        }
        if (dataMap.get("pageSize") != null) {
            pageSize = Integer.parseInt(dataMap.get("pageSize").toString());
        }
        if (StrUtil.isEmpty(objectLibType)) {
            List<Map> retList = new ArrayList<>();

            dataMap.remove("pageIndex");
            dataMap.remove("pageSize");
            
            JSONObject roleResult = JSON.parseObject(JSONObject.toJSON(selectRole(dataMap).getData()).toString()),
                    devcResult = JSON.parseObject(JSONObject.toJSON(selectDevc(dataMap).getData()).toString()),
                    metrResult = JSON.parseObject(JSONObject.toJSON(selectMetr(dataMap).getData()).toString()),
                    methResult = JSON.parseObject(JSONObject.toJSON(selectMeth(dataMap).getData()).toString());
            int count = 0;
            count = roleResult.getInteger("count") + devcResult.getInteger("count") +
                    metrResult.getInteger("count") + methResult.getInteger("count");
            retList.addAll(roleResult.getJSONArray("list").toJavaList(Map.class));
            retList.addAll(devcResult.getJSONArray("list").toJavaList(Map.class));
            retList.addAll(metrResult.getJSONArray("list").toJavaList(Map.class));
            retList.addAll(methResult.getJSONArray("list").toJavaList(Map.class));
            if (pageSize != 0 && count != 0) {
                if ((pageIndex + 1) * pageSize <= count) {
                    retList = retList.subList(pageIndex * pageSize, (pageIndex + 1) * pageSize);
                } else if (pageIndex * pageSize < count) {
                    retList = retList.subList(pageIndex * pageSize, count);
                } else {
                    return result.setErr("按照当前的pageSize,并无此页码");
                }
            }
            JSONObject retJson = new JSONObject();
            retJson.put("count", count);
            retJson.put("list", retList);
            return result.setOk(retJson);
        }
        if (objectLibType.equals("role")) {
            return selectRole(dataMap);
        }
        if (objectLibType.equals("devc")) {
            return selectDevc(dataMap);
        }
        if (objectLibType.equals("metr")) {
            return selectMetr(dataMap);
        }
        if (objectLibType.equals("meth")) {
            return selectMeth(dataMap);
        }
        if (objectLibType.equals("envr")) {
            return selectEnvr(dataMap);
        }
        return result;
    }

    // **************************根据库类型选择不同方法**************************
    // 查询对象库
    public Result getObjectInfoById(String type, String id) {
        Result result = new Result(500, "查询失败", null);
        if (StrUtil.isEmpty(type)) {
            return result.setErr("对象类型【objectLibType】为空");
        }
        if (type.equals("role")) {
            return result.setOk(objectLibMapper.selectRoleById(id));
        }
        if (type.equals("devc")) {
            return result.setOk(objectLibMapper.selectDevcById(id));
        }
        if (type.equals("metr")) {
            return result.setOk(objectLibMapper.selectMetrById(id));
        }
        if (type.equals("meth")) {
            return result.setOk(objectLibMapper.selectMethById(id));
        }
        if (type.equals("envr")) {
            return result.setOk(objectLibMapper.selectEnvrById(id));
        }
        return result;
    }

    // 删除对象库
    public Result deleteObjectLib(JSONObject paramJson) throws Exception {
        Result result = new Result(500, "删除失败", null);
        String objectLibType = (String) paramJson.get("objectLibType");
        if (StrUtil.isEmpty(objectLibType)) {
            result.setMsg("objectLibType为空");
            return result;
        }
        Map<String, Object> dataMap = (Map<String, Object>) paramJson.get("data");
        if (objectLibType.equals("role")) {
            return deleteRole(dataMap);
        }
        if (objectLibType.equals("devc")) {
            return deleteDevc(dataMap);
        }
        if (objectLibType.equals("metr")) {
            return deleteMetr(dataMap);
        }
        if (objectLibType.equals("meth")) {
            return deleteMeth(dataMap);
        }
        if (objectLibType.equals("envr")) {
            return deleteEnvr(dataMap);
        }
        return result;
    }

    // 更新对象库
    public Result updateObjectLib(JSONObject paramJson, HttpServletRequest request) {
        Result result = new Result(500, "更新失败", null);
        String objectLibType = (String) paramJson.get("objectLibType");
        if (StrUtil.isEmpty(objectLibType)) {
            result.setMsg("objectLibType为空");
            return result;
        }
        Map<String, Object> dataMap = (Map<String, Object>) paramJson.get("data");
        if (objectLibType.equals("role")) {
            ObjRole objRole = new ObjRole();
            // 从Map中获取对应的值，并设置到ObjRole对象的属性中
            objRole.setId((String) dataMap.get("id"));
            objRole.setName((String) dataMap.get("name"));
            objRole.setDesc((String) dataMap.get("desc"));
            return updateRole(objRole, request);
        }
        if (objectLibType.equals("devc")) {
            ObjDevc objDevc = new ObjDevc();
            // 从Map中获取对应的值，并设置到ObjDevc对象的属性中
            objDevc.setId((String) dataMap.get("id"));
            objDevc.setName((String) dataMap.get("name"));
            objDevc.setDesc((String) dataMap.get("desc"));
            return updateDevc(objDevc, request);
        }
        if (objectLibType.equals("metr")) {
            ObjMetr objMetr = new ObjMetr();
            // 从Map中获取对应的值，并设置到ObjMetr对象的属性中
            objMetr.setId((String) dataMap.get("id"));
            objMetr.setName((String) dataMap.get("name"));
            objMetr.setDesc((String) dataMap.get("desc"));
            return updateMetr(objMetr, request);
        }
        if (objectLibType.equals("meth")) {
            ObjMeth objMeth = new ObjMeth();
            // 从Map中获取对应的值，并设置到ObjMeth对象的属性中
            objMeth.setId((String) dataMap.get("id"));
            objMeth.setName((String) dataMap.get("name"));
            objMeth.setDesc((String) dataMap.get("desc"));
            return updateMeth(objMeth, request);
        }
        if (objectLibType.equals("envr")) {
            ObjEnvr objEnvr = new ObjEnvr();
            // 从Map中获取对应的值，并设置到ObjEnvr对象的属性中
            objEnvr.setId((String) dataMap.get("id"));
            objEnvr.setName((String) dataMap.get("name"));
            objEnvr.setDesc((String) dataMap.get("desc"));
            return updateEnvr(objEnvr, request);
        }
        return result;
    }

    // 更新对象库状态
    public Result updateObjectLibPub(JSONObject paramJson, HttpServletRequest request) {
        Result result = new Result(500, "更新失败", null);
        String objectLibType = (String) paramJson.get("objectLibType");
        if (StrUtil.isEmpty(objectLibType)) {
            return result.setErr("对象类型【objectLibType】为空，请检查!");
        }
        Map<String, Object> dataMap = (Map<String, Object>) paramJson.get("data");
        if (objectLibType.equals("role")) {
            return updateRolePub(dataMap, request);
        }
        if (objectLibType.equals("devc")) {
            return updateDevcPub(dataMap, request);
        }
        if (objectLibType.equals("metr")) {
            return updateMetrPub(dataMap, request);
        }
        if (objectLibType.equals("meth")) {
            return updateMethPub(dataMap, request);
        }
        if (objectLibType.equals("envr")) {
            return updateEnvrPub(dataMap, request);
        }
        return result;
    }

    // 下载对象库
    public Result downloadObjectLib(JSONObject paramJson, HttpServletResponse response) throws IOException {
        Result result = new Result(500, "下载失败", null);
        String objectLibType = (String) paramJson.get("objectLibType");
        if (StrUtil.isEmpty(objectLibType)) {
            result.setMsg("objectLibType为空");
            return result;
        }
        Map<String, Object> dataMap = (Map<String, Object>) paramJson.get("data");
        if (objectLibType.equals("role")) {
            return downloadRole(dataMap, response);
        }
        if (objectLibType.equals("devc")) {
            return downloadDevc(dataMap, response);
        }
        if (objectLibType.equals("metr")) {
            return downloadMetr(dataMap, response);
        }
        if (objectLibType.equals("meth")) {
            return downloadMeth(dataMap, response);
        }
        if (objectLibType.equals("envr")) {
            return downloadEnvr(dataMap, response);
        }
        return result;
    }

    // **************************角色库**************************

    // 查询objRole，条件查询、分页、排序
    public Result selectRole(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        List<ObjRole> roleList = objectLibMapper.selectRoleMaxVersion(paramMap);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("count", objectLibMapper.selectRoleCount(paramMap));
        resultMap.put("list", roleList);
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(resultMap);
        return result;
    }

    // 查询所有角色
    public List<ObjRole> selectRoleAll() {
        return objectLibMapper.selectRoleAll();
    }

    public Result insertRole(MultipartFile files, HttpServletRequest request) {
        Result result = new Result(500, "添加失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        try {
            // 读取MultipartFile的内容
            byte[] fileContent = files.getBytes();
            // 将文件内容转换为Java实体
            ObjectMapper objectMapper = new ObjectMapper();
            ObjRole objRole = objectMapper.readValue(fileContent, ObjRole.class);

            String ipAddress = request.getRemoteAddr();//获取创建人的ip地址
            objRole.setCreationIp(ipAddress);
            objRole.setId(IdUtil.getSnowflakeNextIdStr());
            objRole.setCreatedBy(user.getUserid());
            if (objectLibMapper.insertRole(objRole) > 0) {
                result.setCode(200);
                result.setMsg("添加成功");
            }
            return result;
        } catch (IOException e) {
            e.printStackTrace();
            result.setMsg("添加失败：" + e.getMessage());
        }
        return result;
    }

    // 删除objRole
    public Result deleteRole(Map<String, Object> paramMap) throws Exception {
        Result result = new Result(500, "删除失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        List<String> idList = (List<String>) paramMap.get("ids");
        if (idList == null) {
            result.setMsg("id不能为空");
            return result;
        }
        // 删除minio中的文件
        List<String> roleStorPathList = objectLibMapper.selectRoleStorPathById(idList);
        if (roleStorPathList == null) {
            result.setMsg("文件路径为空");
            return result;
        }
        // 将存储文件路径的List，转换成去掉开头的存储桶名称的List
        List<String> objectNameList = new ArrayList<>();
        for (String path : roleStorPathList) {
            // 查找第一个斜杠的索引位置
            int firstIndex = path.indexOf('/');
            // 去掉第一个斜杠及之前的所有字符
            String objectName = path.substring(firstIndex + 1);
            objectNameList.add(objectName);
        }
        minIOUtils.removeFiles(BucketLibType.ROLE_BUCKET.toString(), objectNameList);
        // 删除数据库中角色表、下载次数表的数据
        if (objectLibMapper.deleteDownCnt(idList) > 0 && objectLibMapper.deleteRole(idList) > 0) {
            result.setCode(200);
            result.setMsg("删除成功");
        }
        return result;
    }

    // 修改objRole
    public Result updateRole(ObjRole objRole, HttpServletRequest request) {
        Result result = new Result(500, "修改失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (objRole == null) {
            result.setMsg("role不能为空");
            return result;
        }
        if (objRole.getId() == null || objRole.getName() == null || objRole.getDesc() == null) {
            result.setMsg("id、名称、描述不能为空");
            return result;
        }
        String ipAddress = request.getRemoteAddr();
        objRole.setLastEditIp(ipAddress);
        objRole.setLastEditBy(user.getUserid());
        Log log = new Log();
        log.setLogId(IdUtil.getSnowflakeNextIdStr());
        log.setLoggedBy(user.getUserid());
        log.setLogIp(ipAddress);
        log.setLogType("修改");
        log.setLogLibId(objRole.getId());
        log.setLogLibType(ResLibType.OBJECT_ROLE.toString());
        log.setLogContent("修改角色名称为：" + objRole.getName() + "，修改角色描述为：" + objRole.getDesc());
        if (objectLibMapper.updateRole(objRole) > 0 && logMapper.insertLog(log) > 0) {
            result.setCode(200);
            result.setMsg("修改成功");
        }
        return result;
    }

    // 修改启用/禁用
    public Result updateRolePub(Map<String, Object> paramMap, HttpServletRequest request) {
        Result result = new Result(500, "修改失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (paramMap == null) {
            result.setMsg("参数不能为空");
            return result;
        }
        if (paramMap.get("id") == null) {
            result.setMsg("id不能为空");
            return result;
        }
        if (paramMap.get("isPub") == null) {
            result.setMsg("isPub不能为空");
            return result;
        }
        paramMap.put("lastEditBy", user.getUserid());
        paramMap.put("lastEditIp", request.getRemoteAddr());
        if (objectLibMapper.updateRolePub(paramMap) > 0) {
            result.setCode(200);
            result.setMsg("修改成功");
        }
        return result;
    }

    // 通过minio下载角色到本地，下载次数加一
    public Result downloadRole(Map<String, Object> paramMap, HttpServletResponse response) throws IOException {
        Result result = new Result(500, "下载失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        try {
            // 创建临时文件，用于存储压缩文件
            File tempFile = File.createTempFile("download", ".zip");
            // 创建Zip输出流
            ZipOutputStream zipOut = new ZipOutputStream(new FileOutputStream(tempFile));
            List<String> roleStorPathList = objectLibMapper.selectRoleStorPathById((List<String>) paramMap.get("ids"));
            // 循环获取roleStorPathList中的roleStorPath，根据roleStorPath获取角色文件名，根据文件名下载到本地download文件夹
            for (String roleStorPath : roleStorPathList) {
                // 查找第一个斜杠的索引位置
                int firstIndex = roleStorPath.indexOf('/');
                // 去掉第一个斜杠及之前的所有字符
                String objectName = roleStorPath.substring(firstIndex + 1);
                // 获取文件流
                InputStream inputStream = minIOUtils.getObject(BucketLibType.ROLE_BUCKET.toString(), objectName);
                BufferedInputStream bis = new BufferedInputStream(inputStream);
                // 创建Zip实体并添加到Zip输出流中
                ZipEntry zipEntry = new ZipEntry(objectName);
                zipOut.putNextEntry(zipEntry);
                // 将Minio文件写入Zip输出流
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = bis.read(buffer)) != -1) {
                    zipOut.write(buffer, 0, bytesRead);
                }
                // 关闭当前Zip实体的输入流
                zipOut.closeEntry();
                bis.close();
            }
            // 关闭Zip输出流
            zipOut.finish();
            zipOut.close();
            // 设置响应头，告诉浏览器下载的是一个压缩文件
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"download.zip\"");
            // 将临时文件的内容写入响应输出流
            InputStream fileInputStream = new FileInputStream(tempFile);
            OutputStream responseOutputStream = response.getOutputStream();
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                responseOutputStream.write(buffer, 0, bytesRead);
            }
            responseOutputStream.flush();
            // 删除临时文件
            if (!tempFile.delete()) {
                return result;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 根据id，将相应的角色下载次数加一
        List<String> idList = (List<String>) paramMap.get("ids");
        for (String id : idList) {
            if (objectLibMapper.downCntPlusOne(id) <= 0) {
                result.setMsg("下载次数更新失败");
                return result;
            }
        }
        result.setCode(200);
        result.setMsg("下载成功");
        return result;
    }

    // **************************设备库**************************
    // 查询objDevc，条件查询、分页、排序
    public Result selectDevc(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        List<ObjDevc> devcList = objectLibMapper.selectDevcMaxVersion(paramMap);

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("count", objectLibMapper.selectDevcCount(paramMap));
        resultMap.put("list", devcList);
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(resultMap);
        return result;
    }

    // 查询所有设备
    public List<ObjDevc> selectDevcAll() {
        return objectLibMapper.selectDevcAll();
    }

    // 删除objDevc
    public Result deleteDevc(Map<String, Object> paramMap) throws Exception {
        Result result = new Result(500, "删除失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        List<String> idList = (List<String>) paramMap.get("ids");
        if (idList == null) {
            result.setMsg("id不能为空");
            return result;
        }
        // 删除minio中的文件
        List<String> devcStorPathList = objectLibMapper.selectDevcStorPathById(idList);
        if (devcStorPathList == null) {
            result.setMsg("文件路径为空");
            return result;
        }
        // 将存储文件路径的List，转换成去掉开头的存储桶名称的List
        List<String> objectNameList = new ArrayList<>();
        for (String path : devcStorPathList) {
            // 查找第一个斜杠的索引位置
            int firstIndex = path.indexOf('/');
            // 去掉第一个斜杠及之前的所有字符
            String objectName = path.substring(firstIndex + 1);
            objectNameList.add(objectName);
        }
        minIOUtils.removeFiles(BucketLibType.DEVICE_BUCKET.toString(), objectNameList);
        // 删除数据库中设备表、下载次数表的数据
        if (objectLibMapper.deleteDownCnt(idList) > 0 && objectLibMapper.deleteDevc(idList) > 0) {
            result.setCode(200);
            result.setMsg("删除成功");
        }
        return result;
    }

    // 修改objDevc
    public Result updateDevc(ObjDevc objDevc, HttpServletRequest request) {
        Result result = new Result(500, "修改失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (objDevc == null) {
            result.setMsg("devc不能为空");
            return result;
        }
        if (objDevc.getId() == null || objDevc.getName() == null || objDevc.getDesc() == null) {
            result.setMsg("id、名称、描述不能为空");
            return result;
        }
        String ipAddress = request.getRemoteAddr();
        objDevc.setLastEditIp(ipAddress);
        objDevc.setLastEditBy(user.getUserid());
        Log log = new Log();
        log.setLogId(IdUtil.getSnowflakeNextIdStr());
        log.setLoggedBy(user.getUserid());
        log.setLogIp(ipAddress);
        log.setLogType("修改");
        log.setLogLibId(objDevc.getId());
        log.setLogLibType(ResLibType.OBJECT_DEVICE.toString());
        log.setLogContent("修改设备名称为：" + objDevc.getName() + "，修改设备描述为：" + objDevc.getDesc());
        if (objectLibMapper.updateDevc(objDevc) > 0 && logMapper.insertLog(log) > 0) {
            result.setCode(200);
            result.setMsg("修改成功");
        }
        return result;
    }

    // 修改启用/禁用
    public Result updateDevcPub(Map<String, Object> paramMap, HttpServletRequest request) {
        Result result = new Result(500, "修改失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (paramMap == null) {
            result.setMsg("param不能为空");
            return result;
        }
        if (paramMap.get("id") == null) {
            result.setMsg("id不能为空");
            return result;
        }
        if (paramMap.get("isPub") == null) {
            result.setMsg("isPub不能为空");
            return result;
        }
        paramMap.put("lastEditBy", user.getUserid());
        paramMap.put("lastEditIp", request.getRemoteAddr());
        if (objectLibMapper.updateDevcPub(paramMap) > 0) {
            result.setCode(200);
            result.setMsg("修改成功");
        }
        return result;
    }

    // 通过minio下载设备到本地，下载次数加一
    public Result downloadDevc(Map<String, Object> paramMap, HttpServletResponse response) throws IOException {
        Result result = new Result(500, "下载失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        try {
            // 创建临时文件，用于存储压缩文件
            File tempFile = File.createTempFile("download", ".zip");
            // 创建Zip输出流
            ZipOutputStream zipOut = new ZipOutputStream(new FileOutputStream(tempFile));
            List<String> devcStorPathList = objectLibMapper.selectDevcStorPathById((List<String>) paramMap.get("ids"));
            // 循环获取devcStorPathList中的devcStorPath，根据devcStorPath获取设备文件名，根据文件名下载到本地download文件夹
            for (String devcStorPath : devcStorPathList) {
                // 查找第一个斜杠的索引位置
                int firstIndex = devcStorPath.indexOf('/');
                // 去掉第一个斜杠及之前的所有字符
                String objectName = devcStorPath.substring(firstIndex + 1);
                // 获取文件流
                InputStream inputStream = minIOUtils.getObject(BucketLibType.DEVICE_BUCKET.toString(), objectName);
                BufferedInputStream bis = new BufferedInputStream(inputStream);
                // 创建Zip实体并添加到Zip输出流中
                ZipEntry zipEntry = new ZipEntry(objectName);
                zipOut.putNextEntry(zipEntry);
                // 将Minio文件写入Zip输出流
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = bis.read(buffer)) != -1) {
                    zipOut.write(buffer, 0, bytesRead);
                }
                // 关闭当前Zip实体的输入流
                zipOut.closeEntry();
                bis.close();
            }
            // 关闭Zip输出流
            zipOut.finish();
            zipOut.close();
            // 设置响应头，告诉浏览器下载的是一个压缩文件
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"download.zip\"");
            // 将临时文件的内容写入响应输出流
            InputStream fileInputStream = new FileInputStream(tempFile);
            OutputStream responseOutputStream = response.getOutputStream();
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                responseOutputStream.write(buffer, 0, bytesRead);
            }
            responseOutputStream.flush();
            // 删除临时文件
            if (!tempFile.delete()) {
                return result;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 根据id，将相应的设备下载次数加一
        List<String> idList = (List<String>) paramMap.get("ids");
        for (String id : idList) {
            if (objectLibMapper.downCntPlusOne(id) < 0) {
                result.setMsg("下载次数更新失败");
                return result;
            }
        }
        result.setCode(200);
        result.setMsg("下载成功");
        return result;
    }

    // **************************物料库**************************
    // 查询objMetr，条件查询、分页、排序
    public Result selectMetr(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        List<ObjMetr> metrList = objectLibMapper.selectMetrMaxVersion(paramMap);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("count", objectLibMapper.selectMetrCount(paramMap));
        resultMap.put("list", metrList);
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(resultMap);
        return result;
    }

    // 查询所有物料
    public List<ObjMetr> selectMetrAll() {
        return objectLibMapper.selectMetrAll();
    }

    // 删除objMetr
    public Result deleteMetr(Map<String, Object> paramMap) throws Exception {
        Result result = new Result(500, "删除失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        List<String> idList = (List<String>) paramMap.get("ids");
        if (idList == null) {
            result.setMsg("id不能为空");
            return result;
        }
        // 删除minio中的文件
        List<String> metrStorPathList = objectLibMapper.selectMetrStorPathById(idList);
        if (metrStorPathList == null) {
            result.setMsg("文件路径为空");
            return result;
        }
        // 将存储文件路径的List，转换成去掉开头的存储桶名称的List
        List<String> objectNameList = new ArrayList<>();
        for (String path : metrStorPathList) {
            // 查找第一个斜杠的索引位置
            int firstIndex = path.indexOf('/');
            // 去掉第一个斜杠及之前的所有字符
            String objectName = path.substring(firstIndex + 1);
            objectNameList.add(objectName);
        }
        minIOUtils.removeFiles(BucketLibType.MATERIAL_BUCKET.toString(), objectNameList);
        // 删除数据库中物料表、下载次数表的数据
        if (objectLibMapper.deleteDownCnt(idList) > 0 && objectLibMapper.deleteMetr(idList) > 0) {
            result.setCode(200);
            result.setMsg("删除成功");
        }
        return result;
    }

    // 修改objMetr
    public Result updateMetr(ObjMetr objMetr, HttpServletRequest request) {
        Result result = new Result(500, "修改失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (objMetr == null) {
            result.setMsg("metr不能为空");
            return result;
        }
        if (objMetr.getId() == null || objMetr.getName() == null || objMetr.getDesc() == null) {
            result.setMsg("id、名称、描述不能为空");
            return result;
        }
        String ipAddress = request.getRemoteAddr();
        objMetr.setLastEditIp(ipAddress);
        objMetr.setLastEditBy(user.getUserid());
        Log log = new Log();
        log.setLogId(IdUtil.getSnowflakeNextIdStr());
        log.setLoggedBy(user.getUserid());
        log.setLogIp(ipAddress);
        log.setLogType("修改");
        log.setLogLibId(objMetr.getId());
        log.setLogLibType(ResLibType.OBJECT_MATERIAL.toString());
        log.setLogContent("修改物料名称为：" + objMetr.getName() + "，修改物料描述为：" + objMetr.getDesc());
        if (objectLibMapper.updateMetr(objMetr) > 0 && logMapper.insertLog(log) > 0) {
            result.setCode(200);
            result.setMsg("修改成功");
        }
        return result;
    }

    // 修改启用/禁用
    public Result updateMetrPub(Map<String, Object> paramMap, HttpServletRequest request) {
        Result result = new Result(500, "修改失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (paramMap == null) {
            result.setMsg("param不能为空");
            return result;
        }
        if (paramMap.get("id") == null) {
            result.setMsg("id不能为空");
            return result;
        }
        if (paramMap.get("isPub") == null) {
            result.setMsg("isPub不能为空");
            return result;
        }
        paramMap.put("lastEditBy", user.getUserid());
        paramMap.put("lastEditIp",request.getRemoteAddr());
        if (objectLibMapper.updateMetrPub(paramMap) > 0) {
            result.setCode(200);
            result.setMsg("修改成功");
        }
        return result;
    }

    // 通过minio下载物料到本地，下载次数加一
    public Result downloadMetr(Map<String, Object> paramMap, HttpServletResponse response) throws IOException {
        Result result = new Result(500, "下载失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        try {
            // 创建临时文件，用于存储压缩文件
            File tempFile = File.createTempFile("download", ".zip");
            // 创建Zip输出流
            ZipOutputStream zipOut = new ZipOutputStream(new FileOutputStream(tempFile));
            List<String> metrStorPathList = objectLibMapper.selectMetrStorPathById((List<String>) paramMap.get("ids"));
            // 循环获取metrStorPathList中的metrStorPath，根据metrStorPath获取物料文件名，根据文件名下载到本地download文件夹
            for (String metrStorPath : metrStorPathList) {
                // 查找第一个斜杠的索引位置
                int firstIndex = metrStorPath.indexOf('/');
                // 去掉第一个斜杠及之前的所有字符
                String objectName = metrStorPath.substring(firstIndex + 1);
                // 获取文件流
                InputStream inputStream = minIOUtils.getObject(BucketLibType.MATERIAL_BUCKET.toString(), objectName);
                BufferedInputStream bis = new BufferedInputStream(inputStream);
                // 创建Zip实体并添加到Zip输出流中
                ZipEntry zipEntry = new ZipEntry(objectName);
                zipOut.putNextEntry(zipEntry);
                // 将Minio文件写入Zip输出流
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = bis.read(buffer)) != -1) {
                    zipOut.write(buffer, 0, bytesRead);
                }
                // 关闭当前Zip实体的输入流
                zipOut.closeEntry();
                bis.close();
            }
            // 关闭Zip输出流
            zipOut.finish();
            zipOut.close();
            // 设置响应头，告诉浏览器下载的是一个压缩文件
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"download.zip\"");
            // 将临时文件的内容写入响应输出流
            InputStream fileInputStream = new FileInputStream(tempFile);
            OutputStream responseOutputStream = response.getOutputStream();
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                responseOutputStream.write(buffer, 0, bytesRead);
            }
            responseOutputStream.flush();
            // 删除临时文件
            if (!tempFile.delete()) {
                return result;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 根据id，将相应的物料下载次数加一
        List<String> idList = (List<String>) paramMap.get("ids");
        for (String id : idList) {
            if (objectLibMapper.downCntPlusOne(id) < 0) {
                result.setMsg("下载次数更新失败");
                return result;
            }
        }
        result.setCode(200);
        result.setMsg("下载成功");
        return result;
    }

    // **************************方法库**************************
    // 查询objMeth，条件查询、分页、排序
    public Result selectMeth(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        List<ObjMeth> methList = objectLibMapper.selectMethMaxVersion(paramMap);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("count", objectLibMapper.selectMethCount(paramMap));
        resultMap.put("list", methList);
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(resultMap);
        return result;
    }

    // 查询所有方法
    public List<ObjMeth> selectMethAll() {
        return objectLibMapper.selectMethAll();
    }

    // 删除objMeth
    public Result deleteMeth(Map<String, Object> paramMap) throws Exception {
        Result result = new Result(500, "删除失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        List<String> idList = (List<String>) paramMap.get("ids");
        if (idList == null) {
            result.setMsg("id不能为空");
            return result;
        }
        // 删除minio中的文件
        List<String> methStorPathList = objectLibMapper.selectMethStorPathById(idList);
        if (methStorPathList == null) {
            result.setMsg("文件路径为空");
            return result;
        }
        // 将存储文件路径的List，转换成去掉开头的存储桶名称的List
        List<String> objectNameList = new ArrayList<>();
        for (String path : methStorPathList) {
            // 查找第一个斜杠的索引位置
            int firstIndex = path.indexOf('/');
            // 去掉第一个斜杠及之前的所有字符
            String objectName = path.substring(firstIndex + 1);
            objectNameList.add(objectName);
        }
        minIOUtils.removeFiles(BucketLibType.METHOD_BUCKET.toString(), objectNameList);
        // 删除数据库中方法表、下载次数表的数据
        if (objectLibMapper.deleteDownCnt(idList) > 0 && objectLibMapper.deleteMeth(idList) > 0) {
            result.setCode(200);
            result.setMsg("删除成功");
        }
        return result;
    }

    // 修改objMeth
    public Result updateMeth(ObjMeth objMeth, HttpServletRequest request) {
        Result result = new Result(500, "修改失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (objMeth == null) {
            result.setMsg("meth不能为空");
            return result;
        }
        if (objMeth.getId() == null || objMeth.getName() == null || objMeth.getDesc() == null) {
            result.setMsg("id、名称、描述不能为空");
            return result;
        }
        String ipAddress = request.getRemoteAddr();
        objMeth.setLastEditIp(ipAddress);
        objMeth.setLastEditBy(user.getUserid());
        Log log = new Log();
        log.setLogId(IdUtil.getSnowflakeNextIdStr());
        log.setLoggedBy(user.getUserid());
        log.setLogIp(ipAddress);
        log.setLogType("修改");
        log.setLogLibId(objMeth.getId());
        log.setLogLibType(ResLibType.OBJECT_METHOD.toString());
        log.setLogContent("修改方法名称为：" + objMeth.getName() + "，修改方法描述为：" + objMeth.getDesc());
        if (objectLibMapper.updateMeth(objMeth) > 0 && logMapper.insertLog(log) > 0) {
            result.setCode(200);
            result.setMsg("修改成功");
        }
        return result;
    }

    // 修改启用/禁用
    public Result updateMethPub(Map<String, Object> paramMap, HttpServletRequest request) {
        Result result = new Result(500, "修改失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (paramMap == null) {
            result.setMsg("param不能为空");
            return result;
        }
        if (paramMap.get("id") == null) {
            result.setMsg("id不能为空");
            return result;
        }
        if (paramMap.get("isPub") == null) {
            result.setMsg("isPub不能为空");
            return result;
        }
        paramMap.put("lastEditBy", user.getUserid());
        paramMap.put("lastEditIp", request.getRemoteAddr());
        if (objectLibMapper.updateMethPub(paramMap) > 0) {
            result.setCode(200);
            result.setMsg("修改成功");
        }
        return result;
    }

    // 通过minio下载方法到本地，下载次数加一
    public Result downloadMeth(Map<String, Object> paramMap, HttpServletResponse response) {
        Result result = new Result(500, "下载失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        try {
            // 创建临时文件，用于存储压缩文件
            File tempFile = File.createTempFile("download", ".zip");
            // 创建Zip输出流
            ZipOutputStream zipOut = new ZipOutputStream(new FileOutputStream(tempFile));
            List<String> methStorPathList = objectLibMapper.selectMethStorPathById((List<String>) paramMap.get("ids"));
            // 循环获取methStorPathList中的methStorPath，根据methStorPath获取方法文件名，根据文件名下载到本地download文件夹
            for (String methStorPath : methStorPathList) {
                // 查找第一个斜杠的索引位置
                int firstIndex = methStorPath.indexOf('/');
                // 去掉第一个斜杠及之前的所有字符
                String objectName = methStorPath.substring(firstIndex + 1);
                // 获取文件流
                InputStream inputStream = minIOUtils.getObject(BucketLibType.METHOD_BUCKET.toString(), objectName);
                BufferedInputStream bis = new BufferedInputStream(inputStream);
                // 创建Zip实体并添加到Zip输出流中
                ZipEntry zipEntry = new ZipEntry(objectName);
                zipOut.putNextEntry(zipEntry);
                // 将Minio文件写入Zip输出流
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = bis.read(buffer)) != -1) {
                    zipOut.write(buffer, 0, bytesRead);
                }
                // 关闭当前Zip实体的输入流
                zipOut.closeEntry();
                bis.close();
            }
            // 关闭Zip输出流
            zipOut.finish();
            zipOut.close();
            // 设置响应头，告诉浏览器下载的是一个压缩文件
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"download.zip\"");
            // 将临时文件的内容写入响应输出流
            InputStream fileInputStream = new FileInputStream(tempFile);
            OutputStream responseOutputStream = response.getOutputStream();
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                responseOutputStream.write(buffer, 0, bytesRead);
            }
            responseOutputStream.flush();
            // 删除临时文件
            if (!tempFile.delete()) {
                return result;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 根据id，将相应的方法下载次数加一
        List<String> idList = (List<String>) paramMap.get("ids");
        for (String id : idList) {
            if (objectLibMapper.downCntPlusOne(id) < 0) {
                result.setMsg("下载次数更新失败");
                return result;
            }
        }
        result.setCode(200);
        result.setMsg("下载成功");
        return result;
    }

    // **************************环境库**************************
    // 查询objEnvr，条件查询、分页、排序
    public Result selectEnvr(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        List<ObjEnvr> envrList = objectLibMapper.selectEnvrMaxVersion(paramMap);
        List<JSONObject> envrList2 = new ArrayList<>();
        for (ObjEnvr objEnvr : envrList) {
            JSONObject objEnvrJson = (JSONObject) JSON.toJSON(objEnvr);
            Map<String, Object> paramMap2 = new HashMap<>();
            paramMap2.put("envrCode", objEnvr.getCode());
            paramMap2.put("isAsc", false);
            paramMap2.put("sortBy", "creation_date");
            List<ObjEnvr> versionList = objectLibMapper.selectEnvr(paramMap2);
            objEnvrJson.put("versionList", versionList);
            envrList2.add(objEnvrJson);
        }
        int count = envrList2.size();
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("count", count);
        resultMap.put("envrList", envrList2);
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(resultMap);
        return result;
    }

    // 查询所有环境
    public List<ObjEnvr> selectEnvrAll() {
        return objectLibMapper.selectEnvrAll();
    }

    // 删除objEnvr
    public Result deleteEnvr(Map<String, Object> paramMap) throws Exception {
        Result result = new Result(500, "删除失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        List<String> idList = (List<String>) paramMap.get("ids");
        if (idList == null) {
            result.setMsg("id不能为空");
            return result;
        }
        // 删除minio中的文件
        List<String> envrStorPathList = objectLibMapper.selectEnvrStorPathById(idList);
        if (envrStorPathList == null) {
            result.setMsg("文件路径为空");
            return result;
        }
        // 将存储文件路径的List，转换成去掉开头的存储桶名称的List
        List<String> objectNameList = new ArrayList<>();
        for (String path : envrStorPathList) {
            // 查找第一个斜杠的索引位置
            int firstIndex = path.indexOf('/');
            // 去掉第一个斜杠及之前的所有字符
            String objectName = path.substring(firstIndex + 1);
            objectNameList.add(objectName);
        }
        minIOUtils.removeFiles(BucketLibType.ENVIRONMENT_BUCKET.toString(), objectNameList);
        // 删除数据库中环境表、下载次数表的数据
        if (objectLibMapper.deleteDownCnt(idList) > 0 && objectLibMapper.deleteEnvr(idList) > 0) {
            result.setCode(200);
            result.setMsg("删除成功");
        }
        return result;
    }

    // 修改objEnvr
    public Result updateEnvr(ObjEnvr objEnvr, HttpServletRequest request) {
        Result result = new Result(500, "修改失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (objEnvr == null) {
            result.setMsg("envr不能为空");
            return result;
        }
        if (objEnvr.getId() == null || objEnvr.getName() == null || objEnvr.getDesc() == null) {
            result.setMsg("id、名称、描述不能为空");
            return result;
        }
        String ipAddress = request.getRemoteAddr();
        objEnvr.setLastEditIp(ipAddress);
        objEnvr.setLastEditBy(user.getUserid());
        Log log = new Log();
        log.setLogId(IdUtil.getSnowflakeNextIdStr());
        log.setLoggedBy(user.getUserid());
        log.setLogIp(ipAddress);
        log.setLogType("修改");
        log.setLogLibId(objEnvr.getId());
        log.setLogLibType(ResLibType.OBEJCT_ENVIR.toString());
        log.setLogContent("修改环境名称为：" + objEnvr.getName() + "，修改环境描述为：" + objEnvr.getDesc());
        if (objectLibMapper.updateEnvr(objEnvr) > 0 && logMapper.insertLog(log) > 0) {
            result.setCode(200);
            result.setMsg("修改成功");
        }
        return result;
    }

    // 修改启用/禁用
    public Result updateEnvrPub(Map<String, Object> paramMap, HttpServletRequest request) {
        Result result = new Result(500, "修改失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (paramMap == null) {
            result.setMsg("param不能为空");
            return result;
        }
        if (paramMap.get("id") == null) {
            result.setMsg("id不能为空");
            return result;
        }
        if (paramMap.get("isPub") == null) {
            result.setMsg("isPub不能为空");
            return result;
        }
        paramMap.put("lastEditBy", user.getUserid());
        paramMap.put("lastEditIp", request.getRemoteAddr());
        if (objectLibMapper.updateEnvrPub(paramMap) > 0) {
            result.setCode(200);
            result.setMsg("修改成功");
        }
        return result;
    }

    // 通过minio下载环境到本地，下载次数加一
    public Result downloadEnvr(Map<String, Object> paramMap, HttpServletResponse response) {
        Result result = new Result(500, "下载失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        try {
            // 创建临时文件，用于存储压缩文件
            File tempFile = File.createTempFile("download", ".zip");
            // 创建Zip输出流
            ZipOutputStream zipOut = new ZipOutputStream(new FileOutputStream(tempFile));
            List<String> envrStorPathList = objectLibMapper.selectEnvrStorPathById((List<String>) paramMap.get("ids"));
            // 循环获取envrStorPathList中的envrStorPath，根据envrStorPath获取环境文件名，根据文件名下载到本地download文件夹
            for (String envrStorPath : envrStorPathList) {
                // 查找第一个斜杠的索引位置
                int firstIndex = envrStorPath.indexOf('/');
                // 去掉第一个斜杠及之前的所有字符
                String objectName = envrStorPath.substring(firstIndex + 1);
                // 获取文件流
                InputStream inputStream = minIOUtils.getObject(BucketLibType.ENVIRONMENT_BUCKET.toString(), objectName);
                BufferedInputStream bis = new BufferedInputStream(inputStream);
                // 创建Zip实体并添加到Zip输出流中
                ZipEntry zipEntry = new ZipEntry(objectName);
                zipOut.putNextEntry(zipEntry);
                // 将Minio文件写入Zip输出流
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = bis.read(buffer)) != -1) {
                    zipOut.write(buffer, 0, bytesRead);
                }
                // 关闭当前Zip实体的输入流
                zipOut.closeEntry();
                bis.close();
            }
            // 关闭Zip输出流
            zipOut.finish();
            zipOut.close();
            // 设置响应头，告诉浏览器下载的是一个压缩文件
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"download.zip\"");
            // 将临时文件的内容写入响应输出流
            InputStream fileInputStream = new FileInputStream(tempFile);
            OutputStream responseOutputStream = response.getOutputStream();
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                responseOutputStream.write(buffer, 0, bytesRead);
            }
            responseOutputStream.flush();
            // 删除临时文件
            if (!tempFile.delete()) {
                return result;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 根据id，将相应的环境下载次数加一
        List<String> idList = (List<String>) paramMap.get("ids");
        for (String id : idList) {
            if (objectLibMapper.downCntPlusOne(id) < 0) {
                result.setMsg("下载次数更新失败");
                return result;
            }
        }
        result.setCode(200);
        result.setMsg("下载成功");
        return result;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.TopologyMap || created at 2023/10/10 9:54
     * @author LQ
     * @Describe 根据角色ID获取当前业务角色的拓扑图
     * @params [roleId]
     */
    public TopologyMap getObjRoleTopologyMap(String roleId) throws Exception {
        TopologyMap topologyMap = new TopologyMap();
        try {
            topologyMap.setNodes(objectLibMapper.getObjRoleTopologyNodes(roleId));
            topologyMap.setEdges(objectLibMapper.getObjRoleTopologyEdges(roleId));
            return topologyMap;
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception(e.getMessage());
        }
    }

    /**
     * @return java.util.List<java.util.Map> || created at 2023/10/10 13:44
     * @author LQ
     * @Describe 根据对象-角色ID获取其页面-功能权限列表
     * @params [roleId]
     */
    public List<Map> getObjRolePagePermsById(String roleId) throws Exception {
        try {
            return objectLibMapper.getObjRolePermsById(roleId);
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception(e.getMessage());
        }
    }

    /**
     * @return java.io.InputStream || created at 2023/10/10 14:32
     * @author LQ
     * @Describe 根据需求获取文件流
     * @params [type, filePath]
     */
    public InputStream getFileInputStream(String type, String filePath) throws Exception {
        //初始化minioUtils对象
        init();
        String bucketName = "";
        if (type.equals("role")) {
            bucketName = "rolebucket";
        } else if (type.equals("devc")) {
            bucketName = "devicebucket";
        } else if (type.equals("metr")) {
            bucketName = "materialbucket";
        } else if (type.equals("meth")) {
            bucketName = "methodbucket";
        }
        return minIOUtils.getObject(bucketName, filePath);
    }

    /**
     * @return java.util.List<java.util.Map> || created at 2023/10/10 15:11
     * @author LQ
     * @Describe 获取单据的详情信息
     * @params [id]
     */
    public List<Map> getDocuItems(String id) throws Exception {
        try {
            return objectLibMapper.getDocuList(id);
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception(e.getMessage());
        }
    }
}
