package com.sunsheen.mom.base.source.service;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.CommentMapper;
import com.sunsheen.mom.base.source.dao.FuncServMapper;
import com.sunsheen.mom.base.source.dao.LogMapper;
import com.sunsheen.mom.base.source.dao.ObjectLibMapper;
import com.sunsheen.mom.base.source.pojo.entity.Comment;
import com.sunsheen.mom.base.source.pojo.entity.CompServ;
import com.sunsheen.mom.base.source.pojo.entity.FuncServ;
import com.sunsheen.mom.base.source.pojo.entity.Log;
import com.sunsheen.mom.base.source.pojo.entity.TopologyMap;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.utils.MinIOUtils;
import com.sunsheen.mom.base.source.utils.Result;
import com.sunsheen.mom.base.source.utils.TokenUtil;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class FuncServService {
    @Resource
    private LogMapper logMapper;
    @Resource
    private CommentMapper commentMapper;
    @Resource
    private ObjectLibMapper objectLibMapper;
    @Resource
    private FuncServMapper funcServMapper;
    @Resource
    private MinIoClientConfig clientConfig;
    private MinIOUtils minIOUtils;
    //数据源事务管理器
    @Resource
    private DataSourceTransactionManager transactionManager;
    //默认事务定义
    private DefaultTransactionDefinition transactionDefinition;
    //事务的状态设置
    private TransactionStatus transactionStatus;

    @PostConstruct
    public void init() {
        minIOUtils = MinIOUtils.getMinIoUtils(this.clientConfig.getEndpoint(), this.clientConfig.getAccessKey(), this.clientConfig.getSecretKey());
    }

    // 全部数量
    public Result selectFuncServCount() {
        Result result = new Result(500, "查询失败", null);
        Integer count = funcServMapper.selectFuncServCount();
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(count);
        return result;
    }

    // 服务各类型数量
    public Result selectFuncServTypeCount() {
        Result result = new Result(500, "查询失败", null);
        Map<String, Object> map = funcServMapper.selectFuncServTypeCount();
        if (map != null && !map.isEmpty()) {
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(map);
        } else {
            result.setCode(200);
            result.setMsg("查询为空");
        }
        return result;
    }

    // 查询服务目录树
    public Result selectFuncServTree() {
        Result result = new Result(500, "查询失败", null);
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("typeCode", "inside");
        List<FuncServ> funcServInList = funcServMapper.selectFuncServByCondition(paramMap);
        paramMap.put("typeCode", "outside");
        List<FuncServ> funcServOutList = funcServMapper.selectFuncServByCondition(paramMap);
        paramMap.put("typeCode", "hkdas");
        List<FuncServ> funcServHkdasList = funcServMapper.selectFuncServByCondition(paramMap);
        paramMap.put("typeCode", "none");
        List<FuncServ> funcServNoneList = funcServMapper.selectFuncServByCondition(paramMap);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("内部服务", funcServInList);
        resultMap.put("外部服务", funcServOutList);
        resultMap.put("HKDAS服务", funcServHkdasList);
        resultMap.put("无类型服务", funcServNoneList);
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(resultMap);
        return result;
    }

    // 搜索服务
    public Result selectFuncServByCondition(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        List<JSONObject> resultList = new ArrayList<>();
        paramMap.put("pageIndex", paramMap.get("pageIndex") == null ? null : (int)paramMap.get("pageSize") * ((int)paramMap.get("pageIndex") - 1));
        List<FuncServ> funcServList = funcServMapper.selectFuncServByCondition(paramMap);
        if (funcServList != null && !funcServList.isEmpty()) {
            for (FuncServ funcServ : funcServList) {
                String args = funcServ.getArgs();
                // 解析 JSON 字符串，获取每个 funcServ 中的 type 值
                List<Map<String, Object>> argsList = parseArgsJson(args);
                // 统计每个 type 值的数量(排除 type 为空的情况)
                Map<String, Integer> typeCountMap = new HashMap<>();
                for (Map<String, Object> arg : argsList) {
                    String type = (String) arg.get("type");
                    if (type != null && !type.isEmpty()) {
                        typeCountMap.put(type, typeCountMap.getOrDefault(type, 0) + 1);
                    }
                }
                // 将统计信息添加到 funcServ 对象中
                JSONObject funcServJson = (JSONObject) JSON.toJSON(funcServ);
                funcServJson.put("argsTypeCount", typeCountMap);
                resultList.add(funcServJson);
            }
            paramMap.remove("pageIndex");
            paramMap.remove("pageSize");
            List<FuncServ> funcServListNoPage = funcServMapper.selectFuncServByCondition(paramMap);
            int count = funcServListNoPage.size();
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("count", count);
            resultMap.put("funcServList", resultList);
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(resultMap);
        } else {
            result.setCode(200);
            result.setMsg("查询为空");
        }
        return result;
    }

    // 解析 args 字段的 JSON 字符串，获取每个 funcServ 中的 type 值
    private List<Map<String, Object>> parseArgsJson(String args) {
        List<Map<String, Object>> argsList = new ArrayList<>();
        JSONArray jsonArray = JSON.parseArray(args);
        if(null!=jsonArray) {
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                Map<String, Object> argMap = new HashMap<>();
                for (String key : jsonObject.keySet()) {
                    argMap.put(key, jsonObject.get(key));
                }
                argsList.add(argMap);
            }
        }
        return argsList;
    }

    // 查询服务详情
    public Result selectFuncServById(String id) {
        Result result = new Result(500, "查询失败", null);
        FuncServ funcServ = funcServMapper.selectFuncServById(id);
        if (funcServ != null) {
            List<FuncServ> funcServList = funcServMapper.selectFuncServByCode(funcServ.getCode());
            JSONObject funcServJson = (JSONObject) JSON.toJSON(funcServ);
            funcServJson.put("versionList", funcServList);
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(funcServJson);
        } else {
            result.setCode(200);
            result.setMsg("该服务不存在");
        }
        return result;
    }

    // 查询服务构件
    public Result selectCompServByFuncServId(String funcServId) {
        Result result = new Result(500, "查询失败", null);
        List<CompServ> compServList = funcServMapper.selectCompServByFuncServId(funcServId);
        if (compServList != null && !compServList.isEmpty()) {
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(compServList);
        } else {
            result.setCode(200);
            result.setMsg("查询为空");
        }
        return result;
    }

    // 查询服务拓扑图
    public Result selectFuncServTopologyMap(String funcServId) {
        Result result = new Result(500, "查询失败", null);
        TopologyMap topologyMap=new TopologyMap();
        try {
            topologyMap.setNodes(funcServMapper.getFuncServTopologyNodes(funcServId));
            topologyMap.setEdges(funcServMapper.getFuncServTopologyEdges(funcServId));
            result.setData(topologyMap);
            result.setCode(200);
            result.setMsg("查询成功");
        }catch (Exception e){
            e.printStackTrace();
            result.setMsg(e.getMessage());
        }
        return result;
    }

    // 新增服务评论
    public Result insertComment(JSONObject paramJson, HttpServletRequest request) {
        Result result = new Result(500, "评论失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (!paramJson.containsKey("libId") || paramJson.get("libId") == null || "".equals(paramJson.get("libId"))
                || !paramJson.containsKey("commContent") || paramJson.get("commContent") == null || "".equals(paramJson.get("commContent"))) {
            result.setMsg("参数需要包含libId与commContent且不能为空");
            return result;
        }
        Comment comment = new Comment();
        comment.setCommId(IdUtil.getSnowflakeNextIdStr());
        comment.setLibId(paramJson.getString("libId"));
        comment.setLibType(BucketLibType.SERVICE_BUCKET.toString());
        comment.setCommContent(paramJson.getString("commContent"));
        comment.setCreatedBy(user.getUserid());
        comment.setCreationIp(request.getRemoteAddr());
        if (commentMapper.insertComment(comment) > 0) {
            result.setCode(200);
            result.setMsg("评论成功");
            return result;
        }
        return result;
    }

    // 删除服务评论
    public Result deleteCommentById(JSONObject paramJson) {
        Result result = new Result(500, "删除失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        List<String> idList = (List<String>) paramJson.get("ids");
        if (idList == null) {
            result.setMsg("评论id不能为空");
            return result;
        }
        if (commentMapper.deleteCommentById(idList) > 0) {
            result.setCode(200);
            result.setMsg("删除成功");
            return result;
        }
        return result;
    }

    // 查询所有服务
    public List<FuncServ> selectFuncServAll() {
        return funcServMapper.selectFuncServAll();
    }

    // 删除funcServ
    public Result deleteFuncServ(JSONObject paramJson) {
        transactionDefinition=new DefaultTransactionDefinition();
        //创建新的事务
        transactionDefinition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transactionStatus=transactionManager.getTransaction(transactionDefinition);
        Result result = new Result(500, "删除失败", null);
        List<String> idList = (List<String>) paramJson.get("ids");
        if (idList == null) {
            result.setMsg("id不能为空");
            return result;
        }
        List<String> storePathList = funcServMapper.selectFuncServPathById(idList);
        // 删除数据库中服务表、下载次数表的数据
        if (objectLibMapper.deleteDownCnt(idList) >= 0 && funcServMapper.deleteFuncServ(idList) > 0) {
            try {
            	// 删除minio中的文件
            	if (CollUtil.isNotEmpty(storePathList)) {
            		minIOUtils.removeFiles(BucketLibType.SERVICE_BUCKET.toString(), storePathList);
            	}
                transactionManager.commit(transactionStatus);
                result.setCode(200);
                result.setMsg("删除成功");
            } catch (Exception e) {
                e.printStackTrace();
                transactionManager.rollback(transactionStatus);
                result.setErr(e.getMessage());
            }
        }
        return result;
    }

    // 修改funcServ
    public Result updateFuncServ(Map<String, Object> paramMap, HttpServletRequest request) {
        transactionDefinition=new DefaultTransactionDefinition();
        //创建新的事务
        transactionDefinition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transactionStatus=transactionManager.getTransaction(transactionDefinition);
        Result result = new Result(500, "修改失败", null);
        User user= TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (!paramMap.containsKey("id") || paramMap.get("id") == null) {
            result.setMsg("参数需要包含id且不能为空");
            return result;
        }
        String ipAddress = request.getRemoteAddr();
        paramMap.put("lastEditIp", ipAddress);
        paramMap.put("lastEditBy",user.getUserid());
        // 新增日志（动态）信息
        Log log = new Log();
        log.setLogId(IdUtil.getSnowflakeNextIdStr());
        log.setLoggedBy(user.getUserid());
        log.setLogIp(ipAddress);
        log.setLogType("修改");
        log.setLogLibId(paramMap.get("id").toString());
        log.setLogLibType(ResLibType.SERVICE.toString());
        if (paramMap.containsKey("name") && paramMap.get("name") != null && !paramMap.containsKey("desc")) {
            log.setLogContent("修改服务名称为：" + paramMap.get("name"));
            int i = funcServMapper.updateFuncServName(paramMap);
            int j = logMapper.insertLog(log);
            if (i <= 0 && j <= 0) {
                return result;
            }
        } else if (paramMap.containsKey("desc") && paramMap.get("desc") != null && !paramMap.containsKey("name")) {
            log.setLogContent("修改服务描述为：" + paramMap.get("desc"));
            int i = funcServMapper.updateFuncServDesc(paramMap);
            int j = logMapper.insertLog(log);
            if (i <= 0 && j <= 0) {
                return result;
            }
        } else if (paramMap.containsKey("name") && paramMap.get("name") != null && paramMap.containsKey("desc") && paramMap.get("desc") != null) {
            log.setLogContent("修改服务名称为：" + paramMap.get("name") + "，修改服务描述为：" + paramMap.get("desc"));
            int i = funcServMapper.updateFuncServNameAndDesc(paramMap);
            int j = logMapper.insertLog(log);
            if (i <= 0 && j <= 0) {
                return result;
            }
        } else {
            result.setMsg("参数错误");
            return result;
        }
        try {
            //获取到编辑后的最新版本的信息
            String funcServCode = funcServMapper.getFuncServCodeByFuncServId((String) paramMap.get("id"));
            FuncServ funcServ1 = funcServMapper.selectFuncServMaxVersionByCode(funcServCode);
            minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
            minIOUtils.uploadFile(BucketLibType.SERVICE_BUCKET.toString(), funcServ1.getStorePath(), new ByteArrayInputStream(JSONUtil.parse(funcServ1).toString().getBytes()));
            transactionManager.commit(transactionStatus);
            result.setOk(true);
        } catch (Exception e) {
            e.printStackTrace();
            transactionManager.rollback(transactionStatus);
            result.setErr(e.getMessage());
        }
        return result;
    }

    // 修改启用/禁用
    public Result updateFuncServPub(Map<String, Object> paramMap, HttpServletRequest request) {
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
        if (funcServMapper.updateFuncServPub(paramMap) > 0) {
            result.setCode(200);
            result.setMsg("修改成功");
        }
        return result;
    }

    // 通过minio下载服务到本地，下载次数加一
    public Result downloadFuncServ(JSONObject paramJson, HttpServletResponse response) {
        Result result = new Result(500, "下载失败", null);
        try {
            // 创建临时文件，用于存储压缩文件
            File tempFile = File.createTempFile("download", ".zip");
            // 创建Zip输出流
            ZipOutputStream zipOut = new ZipOutputStream(new FileOutputStream(tempFile));
            List<String> funcServStorPathList = funcServMapper.selectStorePathById((List<String>) paramJson.get("ids"));
            // 循环获取funcServStorPathList中的funcServStorPath，根据funcServStorPath获取服务文件名，根据文件名下载到本地download文件夹
            for (String funcServStorPath : funcServStorPathList) {
                // 查找第一个斜杠的索引位置
                int firstIndex = funcServStorPath.indexOf('/');
                // 去掉第一个斜杠及之前的所有字符
                String objectName = funcServStorPath.substring(firstIndex + 1);
                // 获取文件流
                InputStream inputStream = minIOUtils.getObject(BucketLibType.SERVICE_BUCKET.toString(), objectName);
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
        // 根据id，将相应的服务下载次数加一
        List<String> idList = (List<String>) paramJson.get("ids");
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

}
