package com.sunsheen.mom.base.source.service;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.CommentMapper;
import com.sunsheen.mom.base.source.dao.CompMapper;
import com.sunsheen.mom.base.source.dao.LogMapper;
import com.sunsheen.mom.base.source.dao.ObjectLibMapper;
import com.sunsheen.mom.base.source.dao.UserMapper;
import com.sunsheen.mom.base.source.pojo.entity.Comment;
import com.sunsheen.mom.base.source.pojo.entity.CompBusilogic;
import com.sunsheen.mom.base.source.pojo.entity.CompPage;
import com.sunsheen.mom.base.source.pojo.entity.CompPagelogic;
import com.sunsheen.mom.base.source.pojo.entity.CompServ;
import com.sunsheen.mom.base.source.pojo.entity.CompType;
import com.sunsheen.mom.base.source.pojo.entity.Log;
import com.sunsheen.mom.base.source.pojo.entity.TopologyMap;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.utils.MinIOUtils;
import com.sunsheen.mom.base.source.utils.Result;
import com.sunsheen.mom.base.source.utils.TokenUtil;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class CompService {
    @Resource
    private LogMapper logMapper;
    @Resource
    private CommentMapper commentMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private ObjectLibMapper objectLibMapper;
    @Resource
    private CompMapper compMapper;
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

    // *******一个匹配并更新树的节点及其子节点的递归方法，用来给每个树节点添加count字段*******
    private static Long updateNodeAndChildren(Tree<Object> node, List<Map<String, Object>> typeCountMapList) {
        String compTypeId = node.get("compTypeId").toString();
        Long totalChildCount = 0L;
        for (Map<String, Object> map : typeCountMapList) {
            CompType compType = (CompType) map.get("compType");
            if (compType != null && compType.getCompTypeId() != null) {
                String compTypeIdInCountList = compType.getCompTypeId();
                if (compTypeId.equals(compTypeIdInCountList)) {
                    BigDecimal count = (BigDecimal) map.get("count");
                    node.put("count", count.longValue());
                    return count.longValue();
                }
            }
        }
        List<Tree<Object>> children = (List<Tree<Object>>) node.get("children");
        if (children != null && !children.isEmpty()) {
            for (Tree<Object> child : children) {
                Long childCount = updateNodeAndChildren(child, typeCountMapList);
                totalChildCount += childCount;
            }
        }
        node.put("count", totalChildCount);
        return totalChildCount;
    }

    // *****************************页面组件*****************************
    // 获取全部页面组件
    public Result getCompPageAll() {
        Result result = new Result(500, "查询失败", null);
        List<Map> compPageList = compMapper.selectCompPageAllMaxVersion();
        if (compPageList != null && !compPageList.isEmpty()) {
            result.setCode(200);
            result.setData(compPageList);
            result.setMsg("查询成功");
        } else {
            result.setCode(200);
            result.setMsg("暂无数据");
        }
        return result;
    }

    // 查询目录树
    public Result selectCompPageTree(String condition) {
        Result result = new Result(500, "查询失败", null);
        Map<String, Object> resultMap = new HashMap<>();
        Integer count = compMapper.selectCompPageMaxVersionCount();
        resultMap.put("count", count);
        List<CompPage> compPageList = new ArrayList<>();
        if (StringUtils.isNotEmpty(condition)) {
            // 获取最大版本节点的ID
            String id = compMapper.getMaxVersionPageNodeId();
            String[] ids = id != null ? id.split(",") : null;
            // 基于所有的节点ID查询整条树的路径
            if (ids != null) {
                for (String nodeId : ids) {
                    compPageList.addAll(compMapper.selectCompPageTree(nodeId));
                    // 去除重复的节点
                    compPageList = new ArrayList<>(new LinkedHashSet<>(compPageList));
                }
            }
        } else {
            compPageList = compMapper.selectCompPageList();
        }
        // config可以配置属性字段名和排序等等
        TreeNodeConfig config = new TreeNodeConfig();
        config.setIdKey("page_id");
        config.setParentIdKey("parent_id");
        config.setWeightKey("page_name");
        config.setNameKey("page_name");
//        // 设置最大递归深度，默认无限制
//        config.setDeep(3);
        List<Tree<Object>> treeNodes = TreeUtil.build(compPageList, null, config, (object, tree) -> {
            tree.setId(object.getPageId());// 必填属性
            tree.setParentId(object.getParentId());// 必填属性
            tree.setName(object.getPageName());
            // 扩展属性 ...
            tree.putAll(BeanUtil.beanToMap(object));
        });
        if (treeNodes != null && !treeNodes.isEmpty()) {
            resultMap.put("treeNodes", treeNodes);
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(resultMap);
        } else {
            result.setCode(200);
            result.setMsg("查询为空");
        }
        return result;
    }


    // 根据类型查询页面组件
    public Result selectCompPageByType(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        if (!paramMap.containsKey("pageType") || paramMap.get("pageType") == null || paramMap.get("pageType").toString().isEmpty()) {
            result.setMsg("参数应包含pageType且不能为空");
            return result;
        }
        List<String> subCompTypeIdList = compMapper.selectSubCompTypeIdById(paramMap.get("pageType").toString());
        paramMap.put("pageType", subCompTypeIdList);
        paramMap.put("pageIndex", paramMap.get("pageIndex") == null ? null : (int) paramMap.get("pageSize") * ((int) paramMap.get("pageIndex") - 1));
        List<CompPage> compPageList = compMapper.selectCompPageMaxVersion(paramMap);
        if (compPageList != null && !compPageList.isEmpty()) {
            paramMap.remove("pageIndex");
            paramMap.remove("pageSize");
            List<CompPage> compPageListNoPage = compMapper.selectCompPageMaxVersion(paramMap);
            int count = compPageListNoPage.size();
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("count", count);
            resultMap.put("compPageList", compPageList);
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(resultMap);
        } else {
            result.setCode(200);
            result.setMsg("查询为空");
        }
        return result;
    }

    // 根据名称、编码搜索页面组件
    public Result selectCompPageByCondition(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        List<String> subCompTypeIdList = compMapper.selectSubCompTypeIdById(paramMap.getOrDefault("pageType", "").toString());
        if (subCompTypeIdList.isEmpty()) {
            paramMap.put("pageType", null);
        } else {
            paramMap.put("pageType", subCompTypeIdList);
        }
        paramMap.put("pageIndex", paramMap.get("pageIndex") == null ? null : (int) paramMap.get("pageSize") * ((int) paramMap.get("pageIndex") - 1));
        List<CompPage> compPageList = compMapper.selectCompPageByCondition(paramMap);
        if (compPageList != null && !compPageList.isEmpty()) {
            paramMap.remove("pageIndex");
            paramMap.remove("pageSize");
            List<CompPage> compPageListNoPage = compMapper.selectCompPageByCondition(paramMap);
            int count = compPageListNoPage.size();
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("count", count);
            resultMap.put("compPageList", compPageList);
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(resultMap);
        } else {
            result.setCode(200);
            result.setMsg("查询为空");
        }
        return result;
    }

    // 查询页面组件
    public Result selectCompPageByCode(String pageCode) {
        Result result = new Result(500, "查询失败", null);
        if (pageCode == null || pageCode.isEmpty()) {
            result.setMsg("pageCode不能为空");
            return result;
        }
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("isAsc", false);
        paramMap.put("sortBy", "creation_date");
        paramMap.put("pageCode", pageCode);
        // 查询最新版本的页面组件
        List<CompPage> compPageList = compMapper.selectCompPageMaxVersion(paramMap);
        if (compPageList != null && !compPageList.isEmpty()) {
            CompPage compPage = compPageList.get(0);
            JSONObject compPageJson = (JSONObject) JSON.toJSON(compPage);
            // 加入评论信息
            List<Comment> commentList = commentMapper.selectCommentByLibId(compPage.getPageId());
            List<JSONObject> commentJsonList = new ArrayList<>();
            for (Comment comment : commentList) {
                JSONObject commentJson = (JSONObject) JSON.toJSON(comment);
                User userComment = userMapper.findByUserID(comment.getCreatedBy());
                commentJson.put("commentedByInfo", userComment);
                commentJsonList.add(commentJson);
            }
            compPageJson.put("commentList", commentJsonList);
            // 查询该页面组件所有版本的信息
            List<CompPage> compPageList1 = compMapper.selectCompPageByCode(pageCode);
            List<JSONObject> compPageJsonList = new ArrayList<>();
            // 给每个版本的页面组件信息中都加入对应的评论信息
            for (CompPage compPage1 : compPageList1) {
                JSONObject compPageJson1 = (JSONObject) JSON.toJSON(compPage1);
                List<Comment> commentList1 = commentMapper.selectCommentByLibId(compPage1.getPageId());
                List<JSONObject> commentJsonList1 = new ArrayList<>();
                for (Comment comment1 : commentList1) {
                    JSONObject commentJson1 = (JSONObject) JSON.toJSON(comment1);
                    User userComment1 = userMapper.findByUserID(comment1.getCreatedBy());
                    commentJson1.put("commentedByInfo", userComment1);
                    commentJsonList1.add(commentJson1);
                }
                compPageJson1.put("commentList", commentJsonList1);
                compPageJsonList.add(compPageJson1);
            }
            compPageJson.put("versionList", compPageJsonList);
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(compPageJson);
        } else {
            result.setCode(200);
            result.setMsg("该页面组件不存在");
        }
        return result;
    }

    // 删除页面组件
    public Result deleteCompPage(JSONObject paramJson) {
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
        // 删除数据库中页面组件表、下载次数表的数据
        if (objectLibMapper.deleteDownCnt(idList) >= 0 && compMapper.deleteCompPage(idList) > 0) {
            // 删除minio中的文件
            List<String> storePathList = compMapper.selectPagePathById(idList);
            if (CollUtil.isEmpty(storePathList)) {
            	transactionManager.rollback(transactionStatus);
                result.setMsg("文件路径为空");
                return result;
            }
            try {
                minIOUtils.removeFiles(BucketLibType.PAGECOMP_BUCKET.toString(), storePathList);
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

    // 修改页面组件
    public Result updateCompPage(Map<String, Object> paramMap, HttpServletRequest request) {
        transactionDefinition = new DefaultTransactionDefinition();
        //创建新的事务
        transactionDefinition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transactionStatus = transactionManager.getTransaction(transactionDefinition);
        Result result = new Result(500, "修改失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (!paramMap.containsKey("pageId") || paramMap.get("pageId") == null) {
            result.setMsg("参数需要包含pageId且不能为空");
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
        log.setLogLibId(paramMap.get("pageId").toString());
        log.setLogLibType(ResLibType.PAGE_COMP.toString());
        if (paramMap.containsKey("pageName") && paramMap.get("pageName") != null && !paramMap.containsKey("pageDesc")) {
            log.setLogContent("修改页面组件名称为：" + paramMap.get("pageName"));
            int i = compMapper.updateCompPageName(paramMap);
            int j = logMapper.insertLog(log);
            if (i <= 0) {
                return result;
            }
            if (j <= 0) {
                result.setMsg("动态记录失败");
                return result;
            }
        } else if (paramMap.containsKey("pageDesc") && paramMap.get("pageDesc") != null && !paramMap.containsKey("pageName")) {
            log.setLogContent("修改页面组件描述为：" + paramMap.get("pageDesc"));
            int i = compMapper.updateCompPageDesc(paramMap);
            int j = logMapper.insertLog(log);
            if (i <= 0) {
                return result;
            }
            if (j <= 0) {
                result.setMsg("动态记录失败");
                return result;
            }
        } else if (paramMap.containsKey("pageDesc") && paramMap.get("pageDesc") != null && paramMap.containsKey("pageName") && paramMap.get("pageName") != null) {
            log.setLogContent("修改页面组件名称为：" + paramMap.get("pageName") + "，修改页面组件描述为：" + paramMap.get("pageDesc"));
            int i = compMapper.updateCompPageNameAndDesc(paramMap);
            int j = logMapper.insertLog(log);
            if (i <= 0) {
                return result;
            }
            if (j <= 0) {
                result.setMsg("动态记录失败");
                return result;
            }
        } else {
            return result;
        }
        try {
            //获取到编辑后的最新版本的信息
            String pageCode = compMapper.getPageCodeByPageId((String) paramMap.get("pageId"));
            CompPage compPage1 = compMapper.selectCompPageMaxVersionByCode(pageCode);
            minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
            minIOUtils.uploadFile(BucketLibType.PAGECOMP_BUCKET.toString(), compPage1.getPagePath(), new ByteArrayInputStream(JSONUtil.parse(compPage1).toString().getBytes()));
            transactionManager.commit(transactionStatus);
            result.setOk(true);
        } catch (Exception e) {
            e.printStackTrace();
            transactionManager.rollback(transactionStatus);
            result.setErr(e.getMessage());
        }
        return result;
    }

    // 查询页面组件拓扑图
    public Result getCompPageTopologyMap(String compPageId) {
        Result result = new Result(500, "查询失败", null);
        TopologyMap topologyMap = new TopologyMap();
        try {
            topologyMap.setNodes(compMapper.getCompPageTopologyNodes(compPageId));
            topologyMap.setEdges(compMapper.getCompPageTopologyEdges(compPageId));
            result.setData(topologyMap);
            result.setCode(200);
            result.setMsg("查询成功");
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg(e.getMessage());
        }
        return result;
    }

    // *****************************页面逻辑流构件*****************************
    // 获取全部页面逻辑流构件
    public Result getCompPagelogicAll() {
        Result result = new Result(500, "查询失败", null);
        List<Map<String, Object>> compPagelogicList = compMapper.selectCompPagelogicAllMaxVersion();
        if (compPagelogicList != null && !compPagelogicList.isEmpty()) {
            result.setCode(200);
            result.setData(compPagelogicList);
            result.setMsg("查询成功");
        } else {
            result.setCode(200);
            result.setMsg("暂无数据");
        }
        return result;
    }

    // 统计页面逻辑流构件各分类数量
    public List<Map<String, Object>> selectPagelogicTypeCount() {
        List<Map<String, Object>> typeCountMapList = new ArrayList<>();
        List<Map<String, Object>> typeCountMapList1 = compMapper.selectPagelogicTypeCount();
        for (Map<String, Object> typeCountMap1 : typeCountMapList1) {
            String pagelogictpId = (String) typeCountMap1.get("pagelogictp_id");
            CompType compType = compMapper.selectCompTypeById(pagelogictpId);
            Map<String, Object> typeCountMap = new HashMap<>();
            typeCountMap.put("compType", compType);
            typeCountMap.put("count", typeCountMap1.get("count"));
            typeCountMapList.add(typeCountMap);
        }
        return typeCountMapList;
    }

    // 查询页面逻辑流构件树
    public Result selectCompPagelogicTree() {
        Result result = new Result(500, "查询失败", null);
        List<CompType> compTypeList = new ArrayList<>();
        // 获取所有页面逻辑流构件节点的ID
        String id = compMapper.getCompTypeNodeIdByGridName("mom_br_tb_comp_pagelogic");
        String[] ids = id != null ? id.split(",") : null;
        // 基于所有页面逻辑流构件节点的ID查询整条树的路径
        if (ids != null) {
            for (String nodeId : ids) {
                compTypeList.addAll(compMapper.selectCompTypeTree(nodeId));
                // 去除重复的节点
                compTypeList = new ArrayList<>(new LinkedHashSet<>(compTypeList));
            }
        }
        // config可以配置属性字段名和排序等等
        TreeNodeConfig config = new TreeNodeConfig();
        config.setIdKey("comp_type_id");
        config.setParentIdKey("parent_id");
        config.setWeightKey("comp_type_name");
        config.setNameKey("comp_type_name");
        List<Tree<Object>> treeNodes = TreeUtil.build(compTypeList, "rootPagelogic", config, (object, tree) -> {
            tree.setId(object.getCompTypeId());// 必填属性
            tree.setParentId(object.getParentId());// 必填属性
            tree.setName(object.getCompTypeName());
            // 扩展属性 ...
            tree.putAll(BeanUtil.beanToMap(object));
        });
        if (treeNodes != null && !treeNodes.isEmpty()) {
            // 统计页面逻辑流构件各分类数量
            List<Map<String, Object>> typeCountMapList = selectPagelogicTypeCount();
            // 将count添加到对应的树节点中
            for (Tree<Object> treeNode : treeNodes) {
                updateNodeAndChildren(treeNode, typeCountMapList);
            }
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(treeNodes);
        } else {
            result.setCode(200);
            result.setMsg("查询为空");
        }
        return result;
    }

    // 根据类型查询页面逻辑流构件
    public Result selectCompPagelogicByType(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        if (!paramMap.containsKey("pagelogictpId") || paramMap.get("pagelogictpId") == null || paramMap.get("pagelogictpId").toString().isEmpty()) {
            result.setMsg("参数应包含pagelogictpId且不能为空");
            return result;
        }
        List<String> subCompTypeIdList = compMapper.selectSubCompTypeIdById(paramMap.get("pagelogictpId").toString());
        paramMap.put("pagelogictpId", subCompTypeIdList);
        paramMap.put("pageIndex", paramMap.get("pageIndex") == null ? null : (int) paramMap.get("pageSize") * ((int) paramMap.get("pageIndex") - 1));
        List<CompPagelogic> compPagelogicList = compMapper.selectCompPagelogicMaxVersion(paramMap);
        if (compPagelogicList != null && !compPagelogicList.isEmpty()) {
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(compPagelogicList);
        } else {
            result.setCode(200);
            result.setMsg("查询为空");
        }
        return result;
    }

    // 根据名称、编码搜索页面逻辑流构件
    public Result selectCompPagelogicByCondition(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        List<String> subCompTypeIdList = compMapper.selectSubCompTypeIdById(paramMap.get("pagelogictpId").toString());
        if (subCompTypeIdList.isEmpty()) {
            paramMap.put("pagelogictpId", null);
        } else {
            paramMap.put("pagelogictpId", subCompTypeIdList);
        }
        paramMap.put("pageIndex", paramMap.get("pageIndex") == null ? null : (int) paramMap.get("pageSize") * ((int) paramMap.get("pageIndex") - 1));
        List<CompPagelogic> compPagelogicList = compMapper.selectCompPagelogicByCondition(paramMap);
        if (compPagelogicList != null && !compPagelogicList.isEmpty()) {
            paramMap.remove("pageIndex");
            paramMap.remove("pageSize");
            List<CompPagelogic> compPagelogicListNoPage = compMapper.selectCompPagelogicByCondition(paramMap);
            int count = compPagelogicListNoPage.size();
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("count", count);
            resultMap.put("compPagelogicList", compPagelogicList);
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(resultMap);
        } else {
            result.setCode(200);
            result.setMsg("查询为空");
        }
        return result;
    }

    // 查询页面逻辑流构件详情
    public Result selectCompPagelogicByCode(String pagelogicCode) {
        Result result = new Result(500, "查询失败", null);
        if (pagelogicCode == null || pagelogicCode.isEmpty()) {
            result.setMsg("pagelogicCode不能为空");
            return result;
        }
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("isAsc", false);
        paramMap.put("sortBy", "creation_date");
        paramMap.put("pagelogicCode", pagelogicCode);
        // 查询最新版本的页面逻辑流构件
        List<CompPagelogic> compPagelogicList = compMapper.selectCompPagelogicMaxVersion(paramMap);
        if (compPagelogicList != null && !compPagelogicList.isEmpty()) {
            CompPagelogic compPagelogic = compPagelogicList.get(0);
            JSONObject compPagelogicJson = (JSONObject) JSON.toJSON(compPagelogic);
            // 加入评论信息
            List<Comment> commentList = commentMapper.selectCommentByLibId(compPagelogic.getPagelogicId());
            List<JSONObject> commentJsonList = new ArrayList<>();
            for (Comment comment : commentList) {
                JSONObject commentJson = (JSONObject) JSON.toJSON(comment);
                User userComment = userMapper.findByUserID(comment.getCreatedBy());
                commentJson.put("commentedByInfo", userComment);
                commentJsonList.add(commentJson);
            }
            compPagelogicJson.put("commentList", commentJsonList);
            // 查询该页面逻辑流构件所有版本的信息
            List<CompPagelogic> compPagelogicList1 = compMapper.selectCompPagelogicByCode(pagelogicCode);
            List<JSONObject> compPagelogicJsonList = new ArrayList<>();
            // 给每个版本的页面逻辑流构件信息中都加入对应的评论信息
            for (CompPagelogic compPagelogic1 : compPagelogicList1) {
                JSONObject compPagelogicJson1 = (JSONObject) JSON.toJSON(compPagelogic1);
                List<Comment> commentList1 = commentMapper.selectCommentByLibId(compPagelogic1.getPagelogicId());
                List<JSONObject> commentJsonList1 = new ArrayList<>();
                for (Comment comment1 : commentList1) {
                    JSONObject commentJson1 = (JSONObject) JSON.toJSON(comment1);
                    User userComment1 = userMapper.findByUserID(comment1.getCreatedBy());
                    commentJson1.put("commentedByInfo", userComment1);
                    commentJsonList1.add(commentJson1);
                }
                compPagelogicJson1.put("commentList", commentJsonList1);
                compPagelogicJsonList.add(compPagelogicJson1);
            }
            compPagelogicJson.put("versionList", compPagelogicJsonList);
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(compPagelogicJson);
        } else {
            result.setCode(200);
            result.setMsg("该页面逻辑流构件不存在");
        }
        return result;
    }

    // 新增页面逻辑流评论
    public Result insertCompPagelogicComment(JSONObject paramJson, HttpServletRequest request) {
        Result result = new Result(500, "评论失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (!paramJson.containsKey("libId") || paramJson.get("libId") == null || "".equals(paramJson.get("libId")) || !paramJson.containsKey("commContent") || paramJson.get("commContent") == null || "".equals(paramJson.get("commContent"))) {
            result.setMsg("参数需要包含libId与commContent且不能为空");
            return result;
        }
        Comment comment = new Comment();
        comment.setCommId(IdUtil.getSnowflakeNextIdStr());
        comment.setLibId(paramJson.getString("libId"));
        comment.setLibType(BucketLibType.PAGELOGICCOMP_BUCKET.toString());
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

    // 删除页面逻辑流构件
    public Result deleteCompPagelogic(JSONObject paramJson) {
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
        // 删除数据库中页面逻辑流构件表、下载次数表的数据
        if (objectLibMapper.deleteDownCnt(idList) > 0 && compMapper.deleteCompPagelogic(idList) > 0) {
            // 删除minio中的文件
            List<String> storePathList = compMapper.selectPagelogicPathById(idList);
            if (storePathList == null) {
                result.setMsg("文件路径为空");
                return result;
            }
//            // 将存储文件路径的List，转换成去掉开头的存储桶名称的List
//            List<String> objectNameList = new ArrayList<>();
//            for (String path : storePathList) {
//                // 查找第一个斜杠的索引位置
//                int firstIndex = path.indexOf('/');
//                // 去掉第一个斜杠及之前的所有字符
//                String objectName = path.substring(firstIndex + 1);
//                objectNameList.add(objectName);
//            }
            minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
            try {
                minIOUtils.removeFiles(BucketLibType.PAGELOGICCOMP_BUCKET.toString(), storePathList);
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

    // 修改页面逻辑流构件
    public Result updateCompPagelogic(Map<String, Object> paramMap, HttpServletRequest request) {
        transactionDefinition = new DefaultTransactionDefinition();
        //创建新的事务
        transactionDefinition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transactionStatus = transactionManager.getTransaction(transactionDefinition);
        Result result = new Result(500, "修改失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (!paramMap.containsKey("pagelogicId") || paramMap.get("pagelogicId") == null) {
            result.setMsg("参数需要包含pagelogicId且不能为空");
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
        log.setLogLibId(paramMap.get("pagelogicId").toString());
        log.setLogLibType(ResLibType.PAGE_LOGIC_COMP.toString());
        if (paramMap.containsKey("pagelogicName") && paramMap.get("pagelogicName") != null && !paramMap.containsKey("pagelogicDesc")) {
            log.setLogContent("修改页面逻辑流构件名称为：" + paramMap.get("pagelogicName"));
            int i = compMapper.updateCompPagelogicName(paramMap);
            int j = compMapper.updateCompPagelogicBusiName(paramMap);
            int k = logMapper.insertLog(log);
            if (i <= 0 && j <= 0) {
                return result;
            }
            if (k <= 0) {
                result.setMsg("动态记录失败");
                return result;
            }
        } else if (paramMap.containsKey("pagelogicDesc") && paramMap.get("pagelogicDesc") != null && !paramMap.containsKey("pagelogicName")) {
            log.setLogContent("修改页面逻辑流构件描述为：" + paramMap.get("pagelogicDesc"));
            int i = compMapper.updateCompPagelogicDesc(paramMap);
            int j = compMapper.updateCompPagelogicBusiDesc(paramMap);
            int k = logMapper.insertLog(log);
            if (i <= 0 && j <= 0) {
                return result;
            }
            if (k <= 0) {
                result.setMsg("动态记录失败");
                return result;
            }
        } else if (paramMap.containsKey("pagelogicName") && paramMap.get("pagelogicName") != null && paramMap.containsKey("pagelogicDesc") && paramMap.get("pagelogicDesc") != null) {
            log.setLogContent("修改页面逻辑流构件名称为：" + paramMap.get("pagelogicName") + "，修改页面逻辑流构件描述为：" + paramMap.get("pagelogicDesc"));
            int i = compMapper.updateCompPagelogicNameAndDesc(paramMap);
            int j = compMapper.updateCompPagelogicBusiNameAndDesc(paramMap);
            int k = logMapper.insertLog(log);
            if (i <= 0 && j <= 0) {
                return result;
            }
            if (k <= 0) {
                result.setMsg("动态记录失败");
                return result;
            }
        } else {
            result.setMsg("参数错误");
            return result;
        }
        // 上传文件
        try {
            //获取到编辑后的最新版本的信息
            String pagelogicCode = compMapper.getPagelogicCodeByPagelogicId((String) paramMap.get("pagelogicId"));
            CompPagelogic compPagelogic1 = compMapper.selectCompPagelogicMaxVersionByCode(pagelogicCode);
            minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
            minIOUtils.uploadFile(BucketLibType.PAGELOGICCOMP_BUCKET.toString(), compPagelogic1.getPagelogicPath(), new ByteArrayInputStream(JSONUtil.parse(compPagelogic1).toString().getBytes()));
            transactionManager.commit(transactionStatus);
            result.setOk(true);
        } catch (Exception e) {
            e.printStackTrace();
            transactionManager.rollback(transactionStatus);
            result.setErr(e.getMessage());
        }
        return result;
    }

    // 查询页面逻辑流构件拓扑图
    public Result getCompPagelogicTopologyMap(String compPagelogicId) {
        Result result = new Result(500, "查询失败", null);
        TopologyMap topologyMap = new TopologyMap();
        try {
            topologyMap.setNodes(compMapper.getCompPagelogicTopologyNodes(compPagelogicId));
            topologyMap.setEdges(compMapper.getCompPagelogicTopologyEdges(compPagelogicId));
            result.setData(topologyMap);
            result.setCode(200);
            result.setMsg("查询成功");
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg(e.getMessage());
        }
        return result;
    }


    // *****************************业务逻辑流构件*****************************
    // 统计业务逻辑流构件各分类数量
    public List<Map<String, Object>> selectBusilogicTypeCount() {
        List<Map<String, Object>> typeCountMapList = new ArrayList<>();
        List<Map<String, Object>> typeCountMapList1 = compMapper.selectBusilogicTypeCount();
        for (Map<String, Object> typeCountMap1 : typeCountMapList1) {
            String busilogictpId = (String) typeCountMap1.get("busilogictp_id");
            CompType compType = compMapper.selectCompTypeById(busilogictpId);
            Map<String, Object> typeCountMap = new HashMap<>();
            typeCountMap.put("compType", compType);
            typeCountMap.put("count", typeCountMap1.get("count"));
            typeCountMapList.add(typeCountMap);
        }
        return typeCountMapList;
    }

    // 查询业务逻辑流构件树
    public Result selectCompBusilogicTree() {
        Result result = new Result(500, "查询失败", null);
        List<CompType> compTypeList = new ArrayList<>();
        // 获取所有业务逻辑流构件节点的ID
        String id = compMapper.getCompTypeNodeIdByGridName("mom_br_tb_comp_busilogic");
        String[] ids = id != null ? id.split(",") : null;
        // 基于所有业务逻辑流构件节点的ID查询整条树的路径
        if (ids != null) {
            for (String nodeId : ids) {
                compTypeList.addAll(compMapper.selectCompTypeTree(nodeId));
                // 去除重复的节点
                compTypeList = new ArrayList<>(new LinkedHashSet<>(compTypeList));
            }
        }
        // config可以配置属性字段名和排序等等
        TreeNodeConfig config = new TreeNodeConfig();
        config.setIdKey("comp_type_id");
        config.setParentIdKey("parent_id");
        config.setWeightKey("comp_type_name");
        config.setNameKey("comp_type_name");
        List<Tree<Object>> treeNodes = TreeUtil.build(compTypeList, "rootBusilogic", config, (object, tree) -> {
            tree.setId(object.getCompTypeId());// 必填属性
            tree.setParentId(object.getParentId());// 必填属性
            tree.setName(object.getCompTypeName());
            // 扩展属性 ...
            tree.putAll(BeanUtil.beanToMap(object));
        });
        if (treeNodes != null && !treeNodes.isEmpty()) {
            // 统计业务逻辑流构件各分类数量
            List<Map<String, Object>> typeCountMapList = selectBusilogicTypeCount();
            // 将count添加到对应的树节点中
            for (Tree<Object> treeNode : treeNodes) {
                updateNodeAndChildren(treeNode, typeCountMapList);
            }
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(treeNodes);
        } else {
            result.setCode(200);
            result.setMsg("查询为空");
        }
        return result;
    }

    // 根据类型查询业务逻辑流构件
    public Result selectCompBusilogicByType(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        if (!paramMap.containsKey("busilogictpId") || paramMap.get("busilogictpId") == null || paramMap.get("busilogictpId").toString().isEmpty()) {
            result.setMsg("参数应包含busilogictpId且不能为空");
            return result;
        }
        List<String> subCompTypeIdList = compMapper.selectSubCompTypeIdById(paramMap.get("busilogictpId").toString());
        paramMap.put("busilogictpId", subCompTypeIdList);
        paramMap.put("pageIndex", paramMap.get("pageIndex") == null ? null : (int) paramMap.get("pageSize") * ((int) paramMap.get("pageIndex") - 1));
        List<CompBusilogic> compBusilogicList = compMapper.selectCompBusilogicMaxVersion(paramMap);
        if (compBusilogicList != null && !compBusilogicList.isEmpty()) {
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(compBusilogicList);
        } else {
            result.setCode(200);
            result.setMsg("查询为空");
        }
        return result;
    }

    // 根据名称、编码搜索业务逻辑流构件
    public Result selectCompBusilogicByCondition(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        List<String> subCompTypeIdList = compMapper.selectSubCompTypeIdById(paramMap.get("busilogictpId").toString());
        if (subCompTypeIdList.isEmpty()) {
            paramMap.put("busilogictpId", null);
        } else {
            paramMap.put("busilogictpId", subCompTypeIdList);
        }
        paramMap.put("pageIndex", paramMap.get("pageIndex") == null ? null : (int) paramMap.get("pageSize") * ((int) paramMap.get("pageIndex") - 1));
        List<CompBusilogic> compBusilogicList = compMapper.selectCompBusilogicByCondition(paramMap);
        if (compBusilogicList != null && !compBusilogicList.isEmpty()) {
            paramMap.remove("pageIndex");
            paramMap.remove("pageSize");
            List<CompBusilogic> compBusilogicListNoPage = compMapper.selectCompBusilogicByCondition(paramMap);
            int count = compBusilogicListNoPage.size();
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("count", count);
            resultMap.put("compBusilogicList", compBusilogicList);
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(resultMap);
        } else {
            result.setCode(200);
            result.setMsg("查询为空");
        }
        return result;
    }

    // 查询业务逻辑流构件详情
    public Result selectCompBusilogicByCode(String busilogicCode) {
        Result result = new Result(500, "查询失败", null);
        if (busilogicCode == null || busilogicCode.isEmpty()) {
            result.setMsg("busilogicCode不能为空");
            return result;
        }
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("isAsc", false);
        paramMap.put("sortBy", "creation_date");
        paramMap.put("busilogicCode", busilogicCode);
        // 查询最新版本的业务逻辑流
        List<CompBusilogic> compBusilogicList = compMapper.selectCompBusilogicMaxVersion(paramMap);
        if (compBusilogicList != null && !compBusilogicList.isEmpty()) {
            CompBusilogic compBusilogic = compBusilogicList.get(0);
            JSONObject compBusilogicJson = (JSONObject) JSON.toJSON(compBusilogic);
            // 加入评论信息
            List<Comment> commentList = commentMapper.selectCommentByLibId(compBusilogic.getBusilogicId());
            List<JSONObject> commentJsonList = new ArrayList<>();
            for (Comment comment : commentList) {
                JSONObject commentJson = (JSONObject) JSON.toJSON(comment);
                User userComment = userMapper.findByUserID(comment.getCreatedBy());
                commentJson.put("commentedByInfo", userComment);
                commentJsonList.add(commentJson);
            }
            compBusilogicJson.put("commentList", commentJsonList);
            // 查询该业务逻辑流构件所有版本的信息
            List<CompBusilogic> compBusilogicList1 = compMapper.selectCompBusilogicByCode(busilogicCode);
            List<JSONObject> compBusilogicJsonList = new ArrayList<>();
            // 给每个版本的业务逻辑流构件信息中都加入对应的评论信息
            for (CompBusilogic compBusilogic1 : compBusilogicList1) {
                JSONObject compBusilogicJson1 = (JSONObject) JSON.toJSON(compBusilogic1);
                List<Comment> commentList1 = commentMapper.selectCommentByLibId(compBusilogic1.getBusilogicId());
                List<JSONObject> commentJsonList1 = new ArrayList<>();
                for (Comment comment1 : commentList1) {
                    JSONObject commentJson1 = (JSONObject) JSON.toJSON(comment1);
                    User userComment1 = userMapper.findByUserID(comment1.getCreatedBy());
                    commentJson1.put("commentedByInfo", userComment1);
                    commentJsonList1.add(commentJson1);
                }
                compBusilogicJson1.put("commentList", commentJsonList1);
                compBusilogicJsonList.add(compBusilogicJson1);
            }
            compBusilogicJson.put("versionList", compBusilogicJsonList);
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(compBusilogicJson);
        } else {
            result.setCode(200);
            result.setMsg("该业务逻辑流构件不存在");
        }
        return result;
    }

    // 新增业务逻辑流评论
    public Result insertCompBusilogicComment(JSONObject paramJson, HttpServletRequest request) {
        Result result = new Result(500, "评论失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (!paramJson.containsKey("libId") || paramJson.get("libId") == null || "".equals(paramJson.get("libId")) || !paramJson.containsKey("commContent") || paramJson.get("commContent") == null || "".equals(paramJson.get("commContent"))) {
            result.setMsg("参数需要包含libId与commContent且不能为空");
            return result;
        }
        Comment comment = new Comment();
        comment.setCommId(IdUtil.getSnowflakeNextIdStr());
        comment.setLibId(paramJson.getString("libId"));
        comment.setLibType(BucketLibType.BUSILOGICCOMP_BUCKET.toString());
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

    // 删除业务逻辑流构件
    public Result deleteCompBusilogic(JSONObject paramJson) {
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
        // 删除数据库中业务逻辑流构件表、下载次数表的数据
        if (objectLibMapper.deleteDownCnt(idList) > 0 && compMapper.deleteCompBusilogic(idList) > 0) {
            // 删除minio中的文件
            List<String> storePathList = compMapper.selectBusilogicPathById(idList);
            if (storePathList == null) {
                result.setMsg("文件路径为空");
                return result;
            }
            minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
            try {
                minIOUtils.removeFiles(BucketLibType.BUSILOGICCOMP_BUCKET.toString(), storePathList);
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

    // 修改业务逻辑流构件
    public Result updateCompBusilogic(Map<String, Object> paramMap, HttpServletRequest request) {
        transactionDefinition = new DefaultTransactionDefinition();
        //创建新的事务
        transactionDefinition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transactionStatus = transactionManager.getTransaction(transactionDefinition);
        Result result = new Result(500, "修改失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (!paramMap.containsKey("busilogicId") || paramMap.get("busilogicId") == null) {
            result.setMsg("参数需要包含busilogicId且不能为空");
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
        log.setLogLibId(paramMap.get("busilogicId").toString());
        log.setLogLibType(ResLibType.BUSI_LOGIC_COMP.toString());
        if (paramMap.containsKey("busilogicName") && paramMap.get("busilogicName") != null && !paramMap.containsKey("busilogicDesc")) {
            log.setLogContent("修改业务逻辑流构件名称为：" + paramMap.get("busilogicName"));
            int i = compMapper.updateCompBusilogicName(paramMap);
            int j = compMapper.updateCompBusilogicBusiName(paramMap);
            int k = logMapper.insertLog(log);
            if (i <= 0 && j <= 0) {
                return result;
            }
            if (k <= 0) {
                result.setMsg("动态记录失败");
                return result;
            }
        } else if (paramMap.containsKey("busilogicDesc") && paramMap.get("busilogicDesc") != null && !paramMap.containsKey("busilogicName")) {
            log.setLogContent("修改业务逻辑流构件描述为：" + paramMap.get("busilogicDesc"));
            int i = compMapper.updateCompBusilogicDesc(paramMap);
            int j = compMapper.updateCompBusilogicBusiDesc(paramMap);
            int k = logMapper.insertLog(log);
            if (i <= 0 && j <= 0) {
                return result;
            }
            if (k <= 0) {
                result.setMsg("动态记录失败");
                return result;
            }
        } else if (paramMap.containsKey("busilogicName") && paramMap.get("busilogicName") != null && paramMap.containsKey("busilogicDesc") && paramMap.get("busilogicDesc") != null) {
            log.setLogContent("修改业务逻辑流构件名称为：" + paramMap.get("busilogicName") + "，修改业务逻辑流构件描述为：" + paramMap.get("busilogicDesc"));
            int i = compMapper.updateCompBusilogicNameAndDesc(paramMap);
            int j = compMapper.updateCompBusilogicBusiNameAndDesc(paramMap);
            int k = logMapper.insertLog(log);
            if (i <= 0 && j <= 0) {
                return result;
            }
            if (k <= 0) {
                result.setMsg("动态记录失败");
                return result;
            }
        }
        try {
            //获取到编辑后的最新版本的信息
            String busilogicCode = compMapper.getBusilogicCodeByBusilogicId((String) paramMap.get("busilogicId"));
            CompBusilogic compBusilogic1 = compMapper.selectCompBusilogicMaxVersionByCode(busilogicCode);
            minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
            minIOUtils.uploadFile(BucketLibType.BUSILOGICCOMP_BUCKET.toString(), compBusilogic1.getBusilogicPath(), new ByteArrayInputStream(JSONUtil.parse(compBusilogic1).toString().getBytes()));
            transactionManager.commit(transactionStatus);
            result.setOk(true);
        } catch (Exception e) {
            e.printStackTrace();
            transactionManager.rollback(transactionStatus);
            result.setErr(e.getMessage());
        }
        return result;
    }

    // 查询业务逻辑流构件拓扑图
    public Result getCompBusilogicTopologyMap(String compBusilogicId) {
        Result result = new Result(500, "查询失败", null);
        TopologyMap topologyMap = new TopologyMap();
        try {
            topologyMap.setNodes(compMapper.getCompBusilogicTopologyNodes(compBusilogicId));
            topologyMap.setEdges(compMapper.getCompBusilogicTopologyEdges(compBusilogicId));
            result.setData(topologyMap);
            result.setCode(200);
            result.setMsg("查询成功");
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg(e.getMessage());
        }
        return result;
    }

    // *****************************服务构件*****************************
    // 统计服务构件各分类数量
    public List<Map<String, Object>> selectServTypeCount() {
        List<Map<String, Object>> typeCountMapList = new ArrayList<>();
        List<Map<String, Object>> typeCountMapList1 = compMapper.selectServTypeCount();
        for (Map<String, Object> typeCountMap1 : typeCountMapList1) {
            String servtpId = (String) typeCountMap1.get("servtp_id");
            CompType compType = compMapper.selectCompTypeById(servtpId);
            Map<String, Object> typeCountMap = new HashMap<>();
            typeCountMap.put("compType", compType);
            typeCountMap.put("count", typeCountMap1.get("count"));
            typeCountMapList.add(typeCountMap);
        }
        return typeCountMapList;
    }

    // 查询服务构件树
    public Result selectCompServTree() {
        Result result = new Result(500, "查询失败", null);
        List<CompType> compTypeList = new ArrayList<>();
        // 获取所有服务构件节点的ID
        String id = compMapper.getCompTypeNodeIdByGridName("mom_br_tb_comp_serv");
        String[] ids = id != null ? id.split(",") : null;
        // 基于所有服务构件节点的ID查询整条树的路径
        if (ids != null) {
            for (String nodeId : ids) {
                compTypeList.addAll(compMapper.selectCompTypeTree(nodeId));
                // 去除重复的节点
                compTypeList = new ArrayList<>(new LinkedHashSet<>(compTypeList));
            }
        }
        // config可以配置属性字段名和排序等等
        TreeNodeConfig config = new TreeNodeConfig();
        config.setIdKey("comp_type_id");
        config.setParentIdKey("parent_id");
        config.setWeightKey("comp_type_name");
        config.setNameKey("comp_type_name");
//        // 设置最大递归深度，默认无限制
//        config.setDeep(3);
        List<Tree<Object>> treeNodes = TreeUtil.build(compTypeList, "rootServ", config, (object, tree) -> {
            tree.setId(object.getCompTypeId());// 必填属性
            tree.setParentId(object.getParentId());// 必填属性
            tree.setName(object.getCompTypeName());
            // 扩展属性 ...
            tree.putAll(BeanUtil.beanToMap(object));
        });
        if (treeNodes != null && !treeNodes.isEmpty()) {
            // 统计服务构件各分类数量
            List<Map<String, Object>> typeCountMapList = selectServTypeCount();
            // 将count添加到对应的树节点中
            for (Tree<Object> treeNode : treeNodes) {
                updateNodeAndChildren(treeNode, typeCountMapList);
            }
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(treeNodes);
        } else {
            result.setCode(200);
            result.setMsg("查询为空");
        }
        return result;
    }

    // 根据类型查询服务构件
    public Result selectCompServByType(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        if (!paramMap.containsKey("servtpId") || paramMap.get("servtpId") == null || paramMap.get("servtpId").toString().isEmpty()) {
            result.setMsg("参数应包含servtpId且不能为空");
            return result;
        }
        List<String> subCompTypeIdList = compMapper.selectSubCompTypeIdById(paramMap.get("servtpId").toString());
        paramMap.put("servtpId", subCompTypeIdList);
        paramMap.put("pageIndex", paramMap.get("pageIndex") == null ? null : (int) paramMap.get("pageSize") * ((int) paramMap.get("pageIndex") - 1));
        List<CompServ> compServList = compMapper.selectCompServMaxVersion(paramMap);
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

    // 根据名称、编码搜索服务构件
    public Result selectCompServByCondition(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        List<String> subCompTypeIdList = compMapper.selectSubCompTypeIdById(paramMap.get("servtpId").toString());
        if (subCompTypeIdList.isEmpty()) {
            paramMap.put("servtpId", null);
        } else {
            paramMap.put("servtpId", subCompTypeIdList);
        }
        paramMap.put("pageIndex", paramMap.get("pageIndex") == null ? null : (int) paramMap.get("pageSize") * ((int) paramMap.get("pageIndex") - 1));
        List<CompServ> compServList = compMapper.selectCompServByCondition(paramMap);
        if (compServList != null && !compServList.isEmpty()) {
            paramMap.remove("pageIndex");
            paramMap.remove("pageSize");
            List<CompServ> compServListNoPage = compMapper.selectCompServByCondition(paramMap);
            int count = compServListNoPage.size();
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("count", count);
            resultMap.put("compServList", compServList);
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(resultMap);
        } else {
            result.setCode(200);
            result.setMsg("查询为空");
        }
        return result;
    }

    // 查询服务构件详情
    public Result selectCompServByCode(String servCode) {
        Result result = new Result(500, "查询失败", null);
        if (servCode == null || servCode.isEmpty()) {
            result.setMsg("servCode不能为空");
            return result;
        }
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("isAsc", false);
        paramMap.put("sortBy", "creation_date");
        paramMap.put("servCode", servCode);
        // 查询最新版本的服务构件
        List<CompServ> compServList = compMapper.selectCompServMaxVersion(paramMap);
        if (compServList != null && !compServList.isEmpty()) {
            CompServ compServ = compServList.get(0);
            JSONObject compServJson = (JSONObject) JSON.toJSON(compServ);
            // 加入评论信息
            List<Comment> commentList = commentMapper.selectCommentByLibId(compServ.getServId());
            List<JSONObject> commentJsonList = new ArrayList<>();
            for (Comment comment : commentList) {
                JSONObject commentJson = (JSONObject) JSON.toJSON(comment);
                User userComment = userMapper.findByUserID(comment.getCreatedBy());
                commentJson.put("commentedByInfo", userComment);
                commentJsonList.add(commentJson);
            }
            compServJson.put("commentList", commentJsonList);
            // 查询该服务构件所有版本的信息
            List<CompServ> compServList1 = compMapper.selectCompServByCode(servCode);
            List<JSONObject> compServJsonList = new ArrayList<>();
            // 给每个版本的服务构件信息中都加入对应的评论信息
            for (CompServ compServ1 : compServList1) {
                JSONObject compServJson1 = (JSONObject) JSON.toJSON(compServ1);
                List<Comment> commentList1 = commentMapper.selectCommentByLibId(compServ1.getServId());
                List<JSONObject> commentJsonList1 = new ArrayList<>();
                for (Comment comment1 : commentList1) {
                    JSONObject commentJson1 = (JSONObject) JSON.toJSON(comment1);
                    User userComment1 = userMapper.findByUserID(comment1.getCreatedBy());
                    commentJson1.put("commentedByInfo", userComment1);
                    commentJsonList1.add(commentJson1);
                }
                compServJson1.put("commentList", commentJsonList1);
                compServJsonList.add(compServJson1);
            }
            compServJson.put("versionList", compServJsonList);
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(compServJson);
        } else {
            result.setCode(200);
            result.setMsg("该服务构件不存在");
        }
        return result;
    }

    // 新增服务构件评论
    public Result insertCompServComment(JSONObject paramJson, HttpServletRequest request) {
        Result result = new Result(500, "评论失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (!paramJson.containsKey("libId") || paramJson.get("libId") == null || "".equals(paramJson.get("libId")) || !paramJson.containsKey("commContent") || paramJson.get("commContent") == null || "".equals(paramJson.get("commContent"))) {
            result.setMsg("参数需要包含libId与commContent且不能为空");
            return result;
        }
        Comment comment = new Comment();
        comment.setCommId(IdUtil.getSnowflakeNextIdStr());
        comment.setLibId(paramJson.getString("libId"));
        comment.setLibType(BucketLibType.SERVCOMP_BUCKET.toString());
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

    // 删除服务构件
    public Result deleteCompServ(JSONObject paramJson) throws Exception {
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
        // 删除数据库中服务构件表、下载次数表的数据
        if (objectLibMapper.deleteDownCnt(idList) > 0 && compMapper.deleteCompServ(idList) > 0) {
            // 删除minio中的文件
            List<String> storePathList = compMapper.selectServPathById(idList);
            if (storePathList == null) {
                result.setMsg("文件路径为空");
                return result;
            }
            minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
            try {
                minIOUtils.removeFiles(BucketLibType.SERVCOMP_BUCKET.toString(), storePathList);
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

    // 修改服务构件
    public Result updateCompServ(Map<String, Object> paramMap, HttpServletRequest request) {
        transactionDefinition = new DefaultTransactionDefinition();
        //创建新的事务
        transactionDefinition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transactionStatus = transactionManager.getTransaction(transactionDefinition);
        Result result = new Result(500, "修改失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (!paramMap.containsKey("servId") || paramMap.get("servId") == null) {
            result.setMsg("参数需要包含servId且不能为空");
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
        log.setLogLibId(paramMap.get("servId").toString());
        log.setLogLibType(ResLibType.SERV_COMP.toString());
        if (paramMap.containsKey("servName") && paramMap.get("servName") != null && !paramMap.containsKey("servDesc")) {
            log.setLogContent("修改服务构件名称为：" + paramMap.get("servName"));
            int i = compMapper.updateCompServName(paramMap);
            int j = compMapper.updateCompServBusiName(paramMap);
            int k = logMapper.insertLog(log);
            if (i <= 0 && j <= 0) {
                return result;
            }
            if (k <= 0) {
                result.setMsg("动态记录失败");
                return result;
            }
        } else if (paramMap.containsKey("servDesc") && paramMap.get("servDesc") != null && !paramMap.containsKey("servName")) {
            log.setLogContent("修改服务构件描述为：" + paramMap.get("servDesc"));
            int i = compMapper.updateCompServDesc(paramMap);
            int j = compMapper.updateCompServBusiDesc(paramMap);
            int k = logMapper.insertLog(log);
            if (i <= 0 && j <= 0) {
                return result;
            }
            if (k <= 0) {
                result.setMsg("动态记录失败");
                return result;
            }
        } else if (paramMap.containsKey("servName") && paramMap.get("servName") != null && paramMap.containsKey("servDesc") && paramMap.get("servDesc") != null) {
            log.setLogContent("修改服务构件名称为：" + paramMap.get("servName") + "，修改服务构件描述为：" + paramMap.get("servDesc"));
            int i = compMapper.updateCompServNameAndDesc(paramMap);
            int j = compMapper.updateCompServBusiNameAndDesc(paramMap);
            int k = logMapper.insertLog(log);
            if (i <= 0 && j <= 0) {
                return result;
            }
            if (k <= 0) {
                result.setMsg("动态记录失败");
                return result;
            }
        }
        try {
            //获取到编辑后的最新版本的信息
            String servCode = compMapper.getServCodeByServId((String) paramMap.get("servId"));
            CompServ compServ1 = compMapper.selectCompServMaxVersionByCode(servCode);
            minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
            minIOUtils.uploadFile(BucketLibType.SERVCOMP_BUCKET.toString(), compServ1.getServPath(), new ByteArrayInputStream(JSONUtil.parse(compServ1).toString().getBytes()));
            transactionManager.commit(transactionStatus);
            result.setOk(true);
        } catch (Exception e) {
            e.printStackTrace();
            transactionManager.rollback(transactionStatus);
            result.setErr(e.getMessage());
        }
        return result;
    }

    // 查询服务构件拓扑图
    public Result getCompServTopologyMap(String compServId) {
        Result result = new Result(500, "查询失败", null);
        TopologyMap topologyMap = new TopologyMap();
        try {
            topologyMap.setNodes(compMapper.getCompServTopologyNodes(compServId));
            topologyMap.setEdges(compMapper.getCompServTopologyEdges(compServId));
            result.setData(topologyMap);
            result.setCode(200);
            result.setMsg("查询成功");
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg(e.getMessage());
        }
        return result;
    }

}
