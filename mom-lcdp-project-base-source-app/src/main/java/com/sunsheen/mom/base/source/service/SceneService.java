package com.sunsheen.mom.base.source.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.*;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.entity.*;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.utils.MinIOUtils;
import com.sunsheen.mom.base.source.utils.Result;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import java.io.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@Transactional(rollbackFor = TransactionalException.class)
public class SceneService {
    @Resource
    private SceneUnitService sceneUnitService;
    @Resource
    private DataModelMapper dataModelMapper;
    @Resource
    private DownloadCntMapper downloadCntMapper;
    @Resource
    private SceneUnitMapper sceneUnitMapper;
    @Resource
    private FuncServMapper funcServMapper;
    @Resource
    private LogMapper logMapper;
    @Resource
    private CommentMapper commentMapper;
    @Resource
    private ObjectLibMapper objectLibMapper;
    @Resource
    private SceneMapper sceneMapper;
    @Resource
    private RedisTemplate redisTemplate;
    @Resource
    private ObjectMapper objectMapper;
    @Resource
    private MinIoClientConfig clientConfig;
    private MinIOUtils minIOUtils;
    @Resource
    private DataSourceTransactionManager transactionManager;
    private DefaultTransactionDefinition transactionDefinition;
    private TransactionStatus transactionStatus;

    /**
     * @return com.sunsheen.cn.mombr.entity.Scene || created at 2023/7/5 16:11
     * @author LQ
     * @Describe 根据场景ID获取场景信息
     * @params [sceneId]
     */
    public Scene getSceneInfoById(String sceneId) {
        return sceneMapper.getSceneInfoById(sceneId);
    }

    /**
     * @return boolean || created at 2023/7/5 17:08
     * @author LQ
     * @Describe 批量新增场景，同步到对象存储中和数据库中
     * @params [sceneIds, user, buckName, targetFilePath] 用逗号隔开的场景ID,当前登录的用户,存储桶的名字,存储到目录的文件全路径（从存储桶下一级到文件）
     */
    public boolean addScenes(String sceneIds, User user, String bucketName, String targetFilePath) throws Exception {
        //默认未用户的账号创建的存储私有桶
        bucketName = StrUtil.isEmpty(bucketName) ? user.getAccount() : bucketName;
        MinIOUtils minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), user.getAccount(), user.getOrgpassword());
        if (!minIOUtils.bucketExists(bucketName)) {
            minIOUtils.createBucket(bucketName);
            //设置存储桶是否开启一个文件有多个版本
            minIOUtils.setBucketVersioning(bucketName);
        }
        List<Scene> scenes = new ArrayList<>();
        for (String sceneId : sceneIds.split(",")) {
            String sceneStr = redisTemplate.opsForValue().get(user.getUserid() + sceneId).toString();
            //把文件内容存入Minio的工作空间
            minIOUtils.uploadFile(bucketName, targetFilePath, new ByteArrayInputStream(sceneStr.getBytes()));
            Scene scene = objectMapper.readValue(sceneStr, Scene.class);
            scenes.add(scene);
        }
        //将读取出来的所选场景存入数据库中
        try {
            return sceneMapper.addScenes(scenes) > 0;
        } catch (Exception e) {
            throw new TransactionalException(e.getMessage());
        }
    }

    public void initMinioFile() throws Exception {
        minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
        List<Scene> scenes = sceneMapper.getSceneDatas(new HashMap());
        for (Scene scene : scenes) {
            //将domain的信息转化为字节输入流上传到minio中（同步手动维护的数据库信息）
//            minIOUtils.createDir(BucketLibType.DOMAIN_BUCKET.toString(),domain.getDomnCode());
            for (FileEndEnum endEnum : FileEndEnum.values()) {
                if (endEnum.toString().equals(FileEndEnum.INFO.toString())) {
                    minIOUtils.uploadFile(BucketLibType.SCENE_BUCKET.toString(), scene.getScenCode() + "/" + scene.getScenCode() + FileSuffixEnum.SCENE + endEnum.toString(), new ByteArrayInputStream(JSONUtil.parse(scene).toString().getBytes()));
                } else {
                    minIOUtils.uploadFile(BucketLibType.SCENE_BUCKET.toString(), scene.getScenCode() + "/" + scene.getScenCode() + FileSuffixEnum.SCENE + endEnum.toString(), new ByteArrayInputStream("{}".getBytes()));
                }
            }

        }

    }

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.Scene> || created at 2023/8/22 15:55
     * @author LQ
     * @Describe 根据场景属性查询场景的列表
     * @params [scene]
     */
    public List<Scene> getSceneDatas(Map params, int pageNum, int pageSize) {
        String subDominIds = sceneMapper.getSubDomainIds(params);
        params.put("subDomnIds", subDominIds);

        List<Scene> scenes = sceneMapper.getSceneDatas(params);

        return CollUtil.page(pageNum - 1, pageSize, scenes);
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/9/1 9:46
     * @author LQ
     * @Describe 删除场景下的引用关系文件
     * @params [codes]
     */
    public Result detSceneBusiness(List<String> codes) {
        Result result = new Result();
        if (minIOUtils == null)
            minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
        List<String> exceps = new ArrayList<>();
        try {
            for (String code : codes) {
                String obj = "";
                try {
//                    obj = code + "/" + SceneSubFold.SCENE_PAGE_LOGIC_BUSINESS_FILE;
                    //如果存在则删除
                    if (minIOUtils.isObjectExist(BucketLibType.SCENE_BUCKET.toString(), obj)) {
                        minIOUtils.removeFile(BucketLibType.SCENE_BUCKET.toString(), obj);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    exceps.add("对象【" + obj + "】删除失败");
                }
            }
            if (exceps.size() > 0) {
                return result.setErr(exceps.toString());
            } else {
                return result.setOk(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr("删除场景下的关联关系文件异常，请联系管理员");
        }
    }

    /**
     * @return result || created at 2023/9/27 11:31
     * @author WZY
     * @describe 查询场景目录树
     * @params paramMap
     */
    public Result selectSceneTree(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        List<TreeData> domainSceneList = new ArrayList<>();
        // 获取满足条件的最大版本节点的ID
        if (!paramMap.isEmpty() && paramMap.get("condition") != null && !"".equals(paramMap.get("condition"))) {
            String id = sceneMapper.getMaxVersionSceneNodeId(paramMap);
            String[] ids = id != null ? id.split(",") : null;
            // 基于所有的节点ID查询整条树的路径
            if (ids != null) {
                for (String nodeId : ids) {
                    domainSceneList.addAll(sceneMapper.getSceneTree(nodeId));
                    // 去除重复的节点
                    domainSceneList = new ArrayList<>(new LinkedHashSet<>(domainSceneList));
                }
            }
        } else {
            domainSceneList = sceneMapper.getSceneTreeByType(paramMap.get("typeCode").toString());
        }
        // config可以配置属性字段名和排序等等
        TreeNodeConfig config = new TreeNodeConfig();
        config.setIdKey("id");
        config.setParentIdKey("pid");
        config.setWeightKey("name");
        config.setNameKey("name");
        List<Tree<Object>> treeNodes = TreeUtil.build(domainSceneList, paramMap.get("typeCode").toString(), config, (object, tree) -> {
            // 扩展属性 ...
            tree.putAll(BeanUtil.beanToMap(object));
        });

        return result.setOk(treeNodes);
    }

    /**
     * @return result || created at 2023/9/27 15:47
     * @author WZY
     * @describe 查询业务域分类树
     * @params
     */
    public Result selectDomainTypeTree() {
        Result result = new Result(500, "查询失败", null);
        List<DomainType> domainTypeList = new ArrayList<>();
        // 获取所有业务域类型的ID
        String id = sceneMapper.getDomainTypeId();
        String[] ids = id != null ? id.split(",") : null;
        // 基于所有的节点ID查询整条树的路径
        if (ids != null) {
            for (String nodeId : ids) {
                domainTypeList.addAll(sceneMapper.selectDomainTypeTree(nodeId));
                // 去除重复的节点
                domainTypeList = new ArrayList<>(new LinkedHashSet<>(domainTypeList));
            }
        }
        // config可以配置属性字段名和排序等等
        TreeNodeConfig config = new TreeNodeConfig();
        config.setIdKey("code");
        config.setParentIdKey("pcode");
        config.setWeightKey("text");
        config.setNameKey("text");
        List<Tree<Object>> treeNodes = TreeUtil.build(domainTypeList, null, config, (object, tree) -> {
            // 扩展属性 ...
            tree.putAll(BeanUtil.beanToMap(object));
        });
        if (treeNodes != null && !treeNodes.isEmpty()) {
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(treeNodes);
        }
        return result;
    }

    /**
     * @return result || created at 2023/9/27 16:36
     * @author WZY
     * @describe 删除场景
     * @params paramJson
     */
    public Result deleteScene(JSONObject paramJson) {
        transactionDefinition = new DefaultTransactionDefinition();
        //创建新的事务
        transactionDefinition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transactionStatus = transactionManager.getTransaction(transactionDefinition);
        Result result = new Result(500, "删除失败", null);
        List<String> idList = (List<String>) paramJson.get("ids");
        if (idList == null) {
            result.setMsg("id不能为空");
            return result;
        }
        // 删除数据库中场景表、下载次数表、动态表、评论表、场景流程表、场景单元关联表的数据
        if (logMapper.deleteLogByLibId(idList) >= 0 && commentMapper.deleteCommentByLibId(idList) >= 0 &&
                objectLibMapper.deleteDownCnt(idList) > 0 && sceneMapper.deleteScene(idList) > 0) {
            // 删除minio中的文件
            List<String> storePathList = sceneMapper.selectScenStorPathById(idList);
            if (storePathList == null) {
                result.setMsg("文件路径为空");
                return result;
            }
            // 将存储文件路径的List，转换成去掉开头的存储桶名称的List
            List<String> objectNameList = new ArrayList<>();
            for (String path : storePathList) {
                // 查找第一个斜杠的索引位置
                int firstIndex = path.indexOf('/');
                // 去掉第一个斜杠及之前的所有字符
                String objectName = path.substring(firstIndex + 1);
                objectNameList.add(objectName);
            }
            minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
            try {
                minIOUtils.removeFiles(BucketLibType.SCENE_BUCKET.toString(), objectNameList);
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

    /**
     * @return result || created at 2023/9/28 10:00
     * @author WZY
     * @describe 下载场景
     * @params paramJson, response
     */
    public Result downloadScene(JSONObject paramJson, HttpServletResponse response) {
        Result result = new Result(500, "下载失败", null);
        try {
            // 创建临时文件，用于存储压缩文件
            File tempFile = File.createTempFile("download", ".zip");
            // 创建Zip输出流
            ZipOutputStream zipOut = new ZipOutputStream(new FileOutputStream(tempFile));
            List<String> scenStorPathList = sceneMapper.selectScenStorPathById((List<String>) paramJson.get("ids"));
            // 循环获取scenStorPathList中的scenStorPath，根据scenStorPath获取场景文件名，根据文件名下载到本地download文件夹
            for (String scenStorPath : scenStorPathList) {
                // 获取文件流
                InputStream inputStream = minIOUtils.getObject(BucketLibType.SCENE_BUCKET.toString(), scenStorPath);
                BufferedInputStream bis = new BufferedInputStream(inputStream);
                // 创建Zip实体并添加到Zip输出流中
                ZipEntry zipEntry = new ZipEntry(scenStorPath);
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
            result.setErr(e.getMessage());
            return result;
        }
        // 根据id，将相应的场景下载次数加一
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

    /**
     * @return result || created at 2023/9/28 10:23
     * @author WZY
     * @describe 修改场景状态
     * @params paramMap, request
     */
    public Result updateSceneStatus(Map<String, Object> paramMap, HttpServletRequest request) {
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
        if (sceneMapper.updateScenePub(paramMap) > 0) {
            result.setCode(200);
            result.setMsg("修改成功");
        }
        return result;
    }

    /**
     * @return result || created at 2023/9/28 16:32
     * @author WZY
     * @describe 编辑场景
     * @params paramMap, request
     */
    public Result updateScene(Map<String, Object> paramMap, HttpServletRequest request) {
        transactionDefinition = new DefaultTransactionDefinition();
        // 创建新的事务
        transactionDefinition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transactionStatus = transactionManager.getTransaction(transactionDefinition);
        Result result = new Result(500, "修改失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (!paramMap.containsKey("id") || paramMap.get("id") == null) {
            result.setMsg("参数需要包含id且id不能为空");
            return result;
        }
        String ipAddress = request.getRemoteAddr();
        paramMap.put("lastEditIp", ipAddress);
        paramMap.put("lastEditBy", user.getUserid());
        // 新增日志（动态）信息
        Log log = new Log();
        log.setLogId(IdUtil.getSnowflakeNextIdStr());
        log.setLoggedBy(user.getUserid());
        log.setLogIp(ipAddress);
        log.setLogType("修改");
        log.setLogLibId(paramMap.get("id").toString());
        log.setLogLibType(ResLibType.SCENE.toString());
        if (paramMap.containsKey("name") && paramMap.get("name") != null && !paramMap.containsKey("desc")) {
            log.setLogContent("修改场景名称为：" + paramMap.get("name"));
            int i = sceneMapper.updateSceneName(paramMap);
            int j = logMapper.insertLog(log);
            if (i <= 0) {
                return result;
            }
            if (j <= 0) {
                result.setMsg("动态记录失败");
                return result;
            }
        } else if (paramMap.containsKey("desc") && paramMap.get("desc") != null && !paramMap.containsKey("name")) {
            log.setLogContent("修改场景描述为：" + paramMap.get("desc"));
            int i = sceneMapper.updateSceneDesc(paramMap);
            int j = logMapper.insertLog(log);
            if (i <= 0) {
                return result;
            }
            if (j <= 0) {
                result.setMsg("动态记录失败");
                return result;
            }
        } else if (paramMap.containsKey("name") && paramMap.get("name") != null && paramMap.containsKey("desc") && paramMap.get("desc") != null) {
            log.setLogContent("修改场景名称为：" + paramMap.get("name") + "，修改场景描述为：" + paramMap.get("desc"));
            int i = sceneMapper.updateSceneNameAndDesc(paramMap);
            int j = logMapper.insertLog(log);
            if (i <= 0) {
                return result;
            }
            if (j <= 0) {
                result.setMsg("动态记录失败");
                return result;
            }
        } else {
            result.setMsg("参数错误");
            return result;
        }
        try {
            // 获取到编辑后的最新版本的信息
            String scenCode = sceneMapper.getSceneCodeBySceneId((String) paramMap.get("id"));
            Scene scene1 = sceneMapper.getMaxVersionSceneByCode(scenCode);
            minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
            minIOUtils.uploadFile(BucketLibType.SCENE_BUCKET.toString(), scene1.getScenStorPath(), new ByteArrayInputStream(JSONUtil.parse(scene1).toString().getBytes()));
            transactionManager.commit(transactionStatus);
            result.setOk(true);
        } catch (Exception e) {
            e.printStackTrace();
            transactionManager.rollback(transactionStatus);
            result.setErr(e.getMessage());
        }
        return result;
    }

    /**
     * @return result || created at 2023/10/7 11:04
     * @author WZY
     * @describe 根据条件查询场景
     * @params paramMap
     */
    public Result getSceneListByCondition(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        if (paramMap.containsKey("type")) {
            if (paramMap.get("type") != null && "scene".equals(paramMap.get("type"))) {
                List<String> subSceneIdList = sceneMapper.getSubSceneIdList(paramMap.get("id").toString());
                paramMap.put("subSceneIds", subSceneIdList);
            } else if (paramMap.get("type") != null && "domain".equals(paramMap.get("type"))) {
                List<String> subDomainIdList = sceneMapper.getSubDomainIdList(paramMap.get("id").toString());
                paramMap.put("subDomainIds", subDomainIdList);
            } else if (paramMap.get("id") != null && "".equals(paramMap.get("id")) && paramMap.get("type") != null && !"".equals(paramMap.get("type"))) {
                paramMap.put("domnType", paramMap.get("type").toString());
            } else {
                result.setMsg("参数错误");
                return result;
            }
        }
        paramMap.put("pageIndex", paramMap.get("pageIndex") == null ? null : (int) paramMap.get("pageSize") * ((int) paramMap.get("pageIndex") - 1));
        List<Scene> sceneList = sceneMapper.getSceneListByCondition(paramMap);
        if (!sceneList.isEmpty()) {
            List<JSONObject> sceneJsonList = new ArrayList<>();
            // 先将sceneList转换为JSONObject，然后添加场景流程数据与引用库的统计信息
            for (Scene scene : sceneList) {
                JSONObject sceneJson = (JSONObject) JSON.toJSON(scene);
                // 添加场景流程数据
                String sceneCode = scene.getScenCode();
                List<SceneFlow> sceneFlowList = sceneMapper.getSceneFlowBySceneCode(sceneCode);
                if (!sceneFlowList.isEmpty()) {
                    List<JSONObject> sceneFlowJsonList = new ArrayList<>();
                    for (SceneFlow sceneFlow : sceneFlowList) {
                        JSONObject sceneFlowJson = (JSONObject) JSON.toJSON(sceneFlow);
                        String nodeType = sceneFlow.getNodeType();
                        ResLibType resLibType = ResLibType.getByValue(nodeType);
                        if (resLibType != null) {
                            switch (resLibType) {
                                case SCENE:
                                    Scene scene1 = sceneMapper.getSceneInfoById(sceneFlow.getRelId());
                                    sceneFlowJson.put("nodeInfo", scene1);
                                    break;
                                case SCENE_UNIT:
                                    SceneUnit sceneUnit = sceneUnitMapper.getUnitInfoById(sceneFlow.getRelId());
                                    sceneFlowJson.put("nodeInfo", sceneUnit);
                                    break;
                                case SERVICE:
                                    FuncServ service = funcServMapper.selectFuncServById(sceneFlow.getRelId());
                                    sceneFlowJson.put("nodeInfo", service);
                                    break;
                            }
                        } else {
                            sceneFlowJson.put("nodeInfo", "未知节点类型");
                        }
                        sceneFlowJsonList.add(sceneFlowJson);
                    }
                    sceneJson.put("sceneFlow", sceneFlowJsonList);
                } else {
                    sceneJson.put("sceneFlow", new ArrayList<>());
                }
                // 添加引用库的统计信息
                String sceneId = scene.getScenId();
                List<String> unitIdList = sceneMapper.getUnitIdBySceneId(sceneId);
                if (!unitIdList.isEmpty()) {
                    Map<String, Object> libTypeCountMap = new HashMap<>();
                    Long objectCount = 0L;
                    Long serviceCount = 0L;
                    Long dataModelCount = 0L;
                    List<Map<String, Object>> libTypeCount = sceneMapper.getLibTypeCount(unitIdList);
                    for (Map<String, Object> map : libTypeCount) {
                        if (map.get("lib_type").equals(ResLibType.OBJECT_ROLE.toString()) || map.get("lib_type").equals(ResLibType.OBJECT_DEVICE.toString())
                                || map.get("lib_type").equals(ResLibType.OBJECT_MATERIAL.toString()) || map.get("lib_type").equals(ResLibType.OBJECT_METHOD.toString())
                                || map.get("lib_type").equals(ResLibType.OBEJCT_ENVIR.toString())) {
                            Long count = (Long) map.get("count");
                            objectCount += count;
                        } else if (map.get("lib_type").equals(ResLibType.SERVICE.toString())) {
                            Long count = (Long) map.get("count");
                            serviceCount += count;
                        } else if (map.get("lib_type").equals(ResLibType.DATA_MODEL.toString())) {
                            Long count = (Long) map.get("count");
                            dataModelCount += count;
                        }
                    }
                    libTypeCountMap.put("objectCount", objectCount);
                    libTypeCountMap.put("serviceCount", serviceCount);
                    libTypeCountMap.put("dataModelCount", dataModelCount);
                    sceneJson.put("libTypeCount", libTypeCountMap);
                } else {
                    sceneJson.put("libTypeCount", new HashMap<>());
                }
                // 添加主业务对象
                String scenMobjId = scene.getScenMobj();
                ObjMetr objMetr = objectLibMapper.selectMetrById(scenMobjId);
                if (objMetr != null) {
                    sceneJson.put("scenMobj", objMetr);
                } else {
                    ObjDevc objDevc = objectLibMapper.selectDevcById(scenMobjId);
                    sceneJson.put("scenMobj", objDevc);
                }
                sceneJsonList.add(sceneJson);
            }
            // 添加场景总数
            paramMap.remove("pageIndex");
            paramMap.remove("pageSize");
            List<Scene> sceneListNoPage = sceneMapper.getSceneListByCondition(paramMap);
            int sceneCount = sceneListNoPage.size();
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("sceneCount", sceneCount);
            resultMap.put("sceneList", sceneJsonList);
            result.setData(resultMap);
            result.setCode(200);
            result.setMsg("查询成功");
        } else {
            result.setCode(200);
            result.setMsg("查询为空");
        }
        return result;
    }

    /**
     * @return result || created at 2023/10/7 16:36
     * @author WZY
     * @describe 根据场景ID获取场景概述信息
     * @params sceneId
     */
    public Result getSceneOverviewById(String sceneId) {
        Result result = new Result(500, "查询失败", null);
        Scene scene = sceneMapper.getSceneInfoById(sceneId);
        if (scene == null) {
            result.setCode(200);
            result.setMsg("该场景不存在");
            return result;
        }
        JSONObject sceneJson = (JSONObject) JSON.toJSON(scene);
        String sceneCode = scene.getScenCode();
        List<SceneFlow> sceneFlowList = sceneMapper.getSceneFlowBySceneCode(sceneCode);
        if (!sceneFlowList.isEmpty()) {
            List<JSONObject> sceneFlowJsonList = new ArrayList<>();
            for (SceneFlow sceneFlow : sceneFlowList) {
                JSONObject sceneFlowJson = (JSONObject) JSON.toJSON(sceneFlow);
                String nodeType = sceneFlow.getNodeType();
                ResLibType resLibType = ResLibType.getByValue(nodeType);
                if (resLibType != null) {
                    switch (resLibType) {
                        case SCENE:
                            Scene scene1 = sceneMapper.getSceneInfoById(sceneFlow.getRelId());
                            sceneFlowJson.put("nodeInfo", scene1);
                            break;
                        case SCENE_UNIT:
                            SceneUnit sceneUnit = sceneUnitMapper.getUnitInfoById(sceneFlow.getRelId());
                            sceneFlowJson.put("nodeInfo", sceneUnit);
                            break;
                        case SERVICE:
                            FuncServ service = funcServMapper.selectFuncServById(sceneFlow.getRelId());
                            sceneFlowJson.put("nodeInfo", service);
                            break;
                    }
                } else {
                    sceneFlowJson.put("nodeInfo", "未知节点类型");
                }
                sceneFlowJsonList.add(sceneFlowJson);
            }
            sceneJson.put("sceneFlow", sceneFlowJsonList);
        } else {
            sceneJson.put("sceneFlow", new ArrayList<>());
        }
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("libType", ResLibType.SCENE.toString());
        paramMap.put("libId", sceneId);
        Integer downCnt = downloadCntMapper.selectDownCnt(paramMap);
        sceneJson.put("downCnt", downCnt);
        // 添加主业务对象
        String scenMobjId = scene.getScenMobj();
        ObjMetr objMetr = objectLibMapper.selectMetrById(scenMobjId);
        if (objMetr != null) {
            sceneJson.put("scenMobj", objMetr);
        } else {
            ObjDevc objDevc = objectLibMapper.selectDevcById(scenMobjId);
            sceneJson.put("scenMobj", objDevc);
        }
        result.setData(sceneJson);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }

    /**
     * @return result || created at 2023/10/8 9:23
     * @author WZY
     * @describe 根据场景ID获取场景关联的库
     * @params sceneId, libType
     */
    public Result getSceneLibById(String sceneId, String libType) {
        Result result = new Result(500, "查询失败", null);
        List<String> unitIdList = sceneMapper.getUnitIdBySceneId(sceneId);
        if (!unitIdList.isEmpty()) {
            List<Object> resultList = new ArrayList<>();
            boolean hasLibId = false;
            for (String unitId : unitIdList) {
                Map<String, Object> paramMap = new HashMap<>();
                paramMap.put("libType", libType);
                paramMap.put("unitId", unitId);
                List<String> libIdList = sceneMapper.getLibIdByTypeAndUnitId(paramMap);
                if (!libIdList.isEmpty()) {
                    hasLibId = true;
                    for (String libId : libIdList) {
                        ResLibType resLibType = ResLibType.getByValue(libType);
                        switch (resLibType) {
                            case SERVICE:
                                FuncServ funcServ = funcServMapper.selectFuncServById(libId);
                                if (funcServ != null) {
                                    resultList.add(funcServ);
                                }
                                break;
                            case OBJECT_ROLE:
                                ObjRole objRole = objectLibMapper.selectRoleById(libId);
                                if (objRole != null) {
                                    resultList.add(objRole);
                                }
                                break;
                            case OBJECT_DEVICE:
                                ObjDevc objDevc = objectLibMapper.selectDevcById(libId);
                                if (objDevc != null) {
                                    resultList.add(objDevc);
                                }
                                break;
                            case OBJECT_MATERIAL:
                                ObjMetr objMetr = objectLibMapper.selectMetrById(libId);
                                if (objMetr != null) {
                                    resultList.add(objMetr);
                                }
                                break;
                            case OBJECT_METHOD:
                                ObjMeth objMeth = objectLibMapper.selectMethById(libId);
                                if (objMeth != null) {
                                    resultList.add(objMeth);
                                }
                                break;
                            case OBEJCT_ENVIR:
                                ObjEnvr objEnvr = objectLibMapper.selectEnvrById(libId);
                                if (objEnvr != null) {
                                    resultList.add(objEnvr);
                                }
                                break;
                            case DATA_MODEL:
                                DataModelMain dataModelMain = dataModelMapper.getDataModelInfo(libId);
                                if (dataModelMain != null) {
                                    resultList.add(dataModelMain);
                                }
                                break;
                        }
                    }
                }
            }
            if (!hasLibId) {
                result.setCode(200);
                result.setMsg("没有库与(该场景关联的场景单元)关联");
            }
            result.setData(resultList);
            result.setCode(200);
            result.setMsg("查询成功");
        } else {
            result.setCode(200);
            result.setMsg("没有场景单元与该场景关联");
        }
        return result;
    }

    /**
     * @return result || created at 2023/10/8 11:11
     * @author WZY
     * @describe 根据场景ID获取场景版本信息
     * @params sceneId
     */
    public Result getSceneVersionById(String sceneId) {
        Result result = new Result(500, "查询失败", null);
        String sceneCode = sceneMapper.getSceneCodeBySceneId(sceneId);
        List<Scene> sceneList = sceneMapper.getSceneBySceneCode(sceneCode);
        if (!sceneList.isEmpty()) {
            result.setData(sceneList);
            result.setCode(200);
            result.setMsg("查询成功");
        }
        return result;
    }

    /**
     * @return result || created at 2023/10/9 16:35
     * @author WZY
     * @describe 获取场景拓扑图
     * @params sceneId
     */
    public Result getSceneTopologyMapById(String sceneId) throws Exception {
        Result result = new Result(500, "查询失败", null);
        TopologyMap topologyMap1 = new TopologyMap();
        List<Node> nodes1 = new ArrayList<>();
        List<Edge> edges1 = new ArrayList<>();
        // 添加场景本身节点
        Scene scene = sceneMapper.getSceneById(sceneId);
        if (scene == null) {
            result.setMsg("场景不存在");
            return result;
        }
        Node nodeScene = new Node();
        nodeScene.setId(sceneId);
        nodeScene.setLabel(scene.getScenName());
        nodeScene.setType("scene");
        nodes1.add(nodeScene);
        // 是否关联场景单元
        List<String> unitIdList = sceneMapper.getUnitIdBySceneId(sceneId);
        if (!unitIdList.isEmpty()) {
            // 添加关联的场景单元的节点与连线
            for (String unitId : unitIdList) {
                TopologyMap topologyMap = sceneUnitService.getUnitTopologyMap(unitId);
                List<Node> nodes = topologyMap.getNodes();
                nodes1.addAll(nodes);
                List<Edge> edges = topologyMap.getEdges();
                edges1.addAll(edges);
            }
            // 添加场景到场景单元的连线
            for (String unitId : unitIdList) {
                Edge edgeScene = new Edge();
                edgeScene.setSource(sceneId);
                edgeScene.setTarget(unitId);
                edgeScene.setType("scene_unit");
                edges1.add(edgeScene);
            }
        }
        topologyMap1.setNodes(nodes1);
        topologyMap1.setEdges(edges1);
        result.setData(topologyMap1);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }

}
