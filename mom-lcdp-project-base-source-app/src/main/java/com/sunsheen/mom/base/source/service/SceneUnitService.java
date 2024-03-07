package com.sunsheen.mom.base.source.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import cn.hutool.core.lang.tree.TreeUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.*;
import com.sunsheen.mom.base.source.pojo.PageLogic;
import com.sunsheen.mom.base.source.pojo.entity.*;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.utils.MinIOUtils;
import com.sunsheen.mom.base.source.utils.Result;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

@Service
public class SceneUnitService {
    @Resource
    private SceneUnitMapper sceneUnitMapper;
    @Resource
    private ObjectLibMapper objectLibMapper;
    @Resource
    private CompMapper compMapper;
    @Resource
    private PageMapper pageMapper;
    @Resource
    private PageLogicMapper pageLogicMapper;
    @Resource
    private BusiLogicMapper busiLogicMapper;
    @Resource
    private MinIoClientConfig clientConfig;
    private MinIOUtils minIOUtils;
    private Result result;
    /*************场景单元*************/
    private final static String SCENE_UNIT = "sceneunit";
    /*************对象*************/
    private final static String OBJECT_ROLE = "object_role";
    private final static String OBJECT_DEVICE = "object_devc";
    private final static String OBJECT_MATERIAL = "object_matr";
    private final static String OBJECT_METHOD = "object_meth";
    /*************构件*************/
    private final static String COMPONENT_PAGE = "component_page";
    private final static String COMPONENT_PAGELOGIC = "component_logi";
    private final static String COMPONENT_BUSILOGIC = "component_busi";
    private final static String COMPONENT_SERVICE = "component_serv";
    /*************页面*************/
    private final static String PAGE = "page";
    /*************页面逻辑流*************/
    private final static String PAGE_LOGIC = "pagelogic";
    /*************业务逻辑流*************/
    private final static String BUSI_LOGIC = "busilogic";


    private MinIOUtils getMinIOUtils() {
        return new MinIOUtils(this.clientConfig.getEndpoint(), this.clientConfig.getAccessKey(), this.clientConfig.getSecretKey());
    }

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.SceneUnit> || created at 2023/8/30 10:23
     * @author LQ
     * @Describe 获取场景单元列表
     * @params [type, typeId]
     */
    public List<SceneUnit> getSceneUnitsServ(JSONObject param, int pageInex, int pageSize) throws Exception {
        try {
            List<SceneUnit> sceneUnits = sceneUnitMapper.getSceneUnits(param);
            return CollUtil.page(pageInex - 1, pageSize, sceneUnits);
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("查询出错，请联系管理员");
        }
    }

    /**
     * @return boolean || created at 2023/9/1 9:16
     * @author LQ
     * @Describe 根据物资编码删除场景单元
     * @params [codes]
     */
    public Result delSceneUnits(List<String> codes) throws Exception {
        result = new Result();
        List<String> exceps = new ArrayList<>();
        try {
            minIOUtils = getMinIOUtils();
            for (String code : codes) {
                String obj = "";
                try {
                    for (FileEndEnum endEnum : FileEndEnum.values()) {
                        obj = code + "/" + code + FileSuffixEnum.SCENE_UNIT.toString() + endEnum.toString();
                        if (minIOUtils.isObjectExist(BucketLibType.SCENEUNIT_BUCKET.toString(), obj)) {
                            minIOUtils.removeFile(BucketLibType.SCENEUNIT_BUCKET.toString(), obj);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    exceps.add("对象【" + obj + "】删除失败");
                }
            }
            if (exceps.size() > 0) {
                return result.setErr(exceps.toString());
            } else {
                sceneUnitMapper.delSceneUnits(codes);
                return result.setOk(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr("删除场景单元异常，请联系管理员");
        }
    }

    /**
     * @return java.util.List<cn.hutool.core.lang.tree.Tree < java.lang.Object>> || created at 2023/10/7 14:27
     * @author LQ
     * @Describe 获取场景单元树
     * @params [condition]
     */
    public List<Tree<Object>> getSceneUnitTree(String condition, String typeId) {

        List<TreeData> sceneUnitTreeList = new ArrayList<>();
        if (StringUtils.isNotEmpty(condition)) {
            // 获取所有满足查询条件的节点
            String id = sceneUnitMapper.getDatasByCondition(condition);
            String[] ids = id != null ? id.split(",") : null;
            // 基于所有的节点ID向上递归查询整条树的路径
            if (ids != null) {
                for (String nodeId : ids) {
                    sceneUnitTreeList.addAll(sceneUnitMapper.getSceneUnitTree(nodeId));
                    // 去除重复的节点
                    sceneUnitTreeList = new ArrayList<>(new LinkedHashSet<>(sceneUnitTreeList));
                }
            }
        } else {
            sceneUnitTreeList = sceneUnitMapper.getSceneUnitTreeByType(typeId);
        }
        // config可以配置属性字段名和排序等等
        TreeNodeConfig config = new TreeNodeConfig();
        config.setIdKey("id");
        config.setParentIdKey("pid");
        config.setWeightKey("text");
        config.setNameKey("code");
        List<Tree<Object>> treeNodes = TreeUtil.build(sceneUnitTreeList, typeId, config, (object, tree) -> {
            // 扩展属性 ...
            tree.putAll(BeanUtil.beanToMap(object));
        });
        return treeNodes;
    }

    /**
     * @return boolean || created at 2023/10/8 9:56
     * @author LQ
     * @Describe 启用或者禁用场景单元
     * @params [sceneUnit]
     */
    public boolean enOrDisable(SceneUnit sceneUnit) throws Exception {
        try {
            return sceneUnitMapper.enOrDisable(sceneUnit) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("启用/禁用时发生异常，请联系管理员");
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.TopologyMap || created at 2023/10/8 11:18
     * @author LQ
     * @Describe 获取场景单元的拓扑图
     * @params [unitId]
     */
    public TopologyMap getUnitTopologyMap(String unitId) throws Exception {
        TopologyMap topologyMap = new TopologyMap();
        try {
            topologyMap.setNodes(sceneUnitMapper.getUnitTopologyNodes(unitId));
            topologyMap.setEdges(sceneUnitMapper.getUnitTopologyEdges(unitId));
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("获取场景单元拓扑图时发生异常，请联系管理员");
        }
        return topologyMap;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.SceneUnit || created at 2023/10/8 13:43
     * @author LQ
     * @Describe 根据场景单元ID获取场景单元信息
     * @params [unitId]
     */
    public SceneUnit getUnitInfoById(String unitId) throws Exception {
        try {
            return sceneUnitMapper.getUnitInfoById(unitId);
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("获取场景单元信息时发生异常，请联系管理员");
        }
    }

    /**
     * @return java.lang.Object || created at 2023/10/8 14:09
     * @author LQ
     * @Describe 根据传回来的节点类型和ID获取对应的信息
     * @params [type, id]
     */
    public Object getLibInfoByTypeAndId(String type, String id) throws Exception {
        try {
            switch (type) {
                case SCENE_UNIT:
                    return sceneUnitMapper.getUnitInfoById(id);
                case OBJECT_ROLE:
                    return objectLibMapper.selectRoleById(id);
                case OBJECT_DEVICE:
                    return objectLibMapper.selectDevcById(id);
                case OBJECT_MATERIAL:
                    return objectLibMapper.selectMetrById(id);
                case OBJECT_METHOD:
                    return objectLibMapper.selectMethById(id);
                case COMPONENT_PAGE:
                    return compMapper.selectPageCompInfoById(id);
                case COMPONENT_PAGELOGIC:
                    return compMapper.selectPageLogicCompInfoById(id);
                case COMPONENT_BUSILOGIC:
                    return compMapper.selectBusiLogicCompInfoById(id);
                case COMPONENT_SERVICE:
                    return compMapper.selectServCompInfoById(id);
                case PAGE:
                    return pageMapper.selectPageInfoById(id);
                case PAGE_LOGIC:
                    return pageLogicMapper.selectPageLogicInfoById(id);
                case BUSI_LOGIC:
                    return busiLogicMapper.selectBusiLogicInfoById(id);
                default:
                    throw new Exception(String.format("无法匹配对应的类型【%s】，请检查", type));
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("获取节点信息异常，请联系管理员，原因：" + e.getCause());
        }

    }

    /**
     * @return java.util.List<java.util.Map> || created at 2023/10/8 15:32
     * @author LQ
     * @Describe 根据场景单元获取关联对象
     * @params [unitId]
     */
    public List<Map> getObjectListByUnitId(String unitId) throws Exception {
        try {
            return sceneUnitMapper.getObjectListByUnitId(unitId);
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("根据场景单元获取关联对象时发生异常，请联系管理员");
        }
    }

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.CompPage> || created at 2023/10/8 15:50
     * @author LQ
     * @Describe 根据页面ID获取组件
     * @params [pageId]
     */
    public List<CompPage> getCompPagesByPageId(String pageId) throws Exception {
        try {
            return compMapper.selectCompPageByPageId(pageId);
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("根据页面ID获取组件时发生异常，请联系管理员");
        }
    }

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.CompPage> || created at 2023/10/8 15:50
     * @author LQ
     * @Describe 根据场景单元信息获取页面逻辑流
     * @params [pageId]
     */
    public List<PageLogic> getPageLogicListByUnitId(String unitId) throws Exception {
        try {
            return pageLogicMapper.selectPageLogicListByUnitId(unitId);
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("根据场景单元信息获取页面逻辑流时发生异常，请联系管理员");
        }
    }

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.Version> || created at 2023/10/8 16:45
     * @author LQ
     * @Describe 根据场景单元code获取场景单元所有版本
     * @params [unitCode]
     */
    public List<Version> getUnitVersionsByUnitCode(String unitCode) throws Exception {
        try {
            return sceneUnitMapper.getUnitVersionsByUnitCode(unitCode);
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("根据场景单元code获取场景单元所有版本时发生异常，请联系管理员");
        }
    }

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.Version> || created at 2023/10/8 16:45
     * @author LQ
     * @Describe 根据场景单元code获取场景单元所有版本
     * @params [unitCode]
     */
    public boolean editUnitNameOrDescByUnitId(SceneUnit sceneUnit) throws Exception {
        try {
            return sceneUnitMapper.editUnitNameOrDescByUnitId(sceneUnit) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("根据场景单元code获取场景单元所有版本时发生异常，请联系管理员");
        }
    }
}
