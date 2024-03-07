package com.sunsheen.mom.base.source.controller;


import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.pojo.entity.SceneUnit;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.service.SceneUnitService;
import com.sunsheen.mom.base.source.utils.MinIOUtils;
import com.sunsheen.mom.base.source.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.List;

/**
 * @author Administrator
 */
@RestController
@CrossOrigin
@RequestMapping(path = "/api/unit")
public class SceneUnitController {
    @Autowired
    private SceneUnitService sceneUnitService;
    @Autowired
    private MinIoClientConfig clientConfig;
    private MinIOUtils minIOUtils;
    Result result;


    @RequestMapping("/init")
    public Result initSceneUnitMinio() {
        result = new Result();
        try {
            minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
            List<SceneUnit> sceneUnits = sceneUnitService.getSceneUnitsServ(new JSONObject(), 1, 9999);
            sceneUnits.forEach(sceneUnit -> {
                for (FileEndEnum endEnum : FileEndEnum.values()) {
                    try {
                        minIOUtils.uploadFile(BucketLibType.SCENEUNIT_BUCKET.toString(), sceneUnit.getUnitStorPath().replace(FileEndEnum.INFO.toString(), endEnum.toString()), new ByteArrayInputStream((endEnum.equals(FileEndEnum.INFO) ? JSONUtil.parse(sceneUnit).toString() : "{}").getBytes()));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
            return result.setOk(true);
        } catch (Exception e) {
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/7 14:01
     * @author LQ
     * @Describe 获取场景单元的左侧树
     * @params []
     */
    @GetMapping("/tree")
    @UserLoginToken
    public Result getSceneUnitTree(@RequestParam String condition, @RequestParam(required = true) String typeId) {
        result = new Result();
        if (StrUtil.isEmpty(typeId)) {
            return result.setErr("请求参数【域类型ID】为空,请检查");
        }
        try {
            return result.setOk(sceneUnitService.getSceneUnitTree(condition, typeId));
        } catch (Exception e) {
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/7 17:43
     * @author LQ
     * @Describe 获取场景单元列表
     * @params [condition]
     */
    @PostMapping("/list")
    @UserLoginToken
    public Result getSceneUnitList(@RequestBody JSONObject param, @RequestParam(required = true) int pageIndex, int pageSize) {
        result = new Result();
        try {
            return result.setOk(sceneUnitService.getSceneUnitsServ(param, pageIndex, pageSize));
        } catch (Exception e) {
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/7 17:43
     * @author LQ
     * @Describe 获取场景单元拓扑图
     * @params [unitId]
     */
    @GetMapping("/topo")
    @UserLoginToken
    public Result getUnitTepology(@RequestParam String unitId) {
        result = new Result();
        if (StrUtil.isEmpty(unitId)) {
            return result.setErr("请求参数【场景单元ID】为空,请检查");
        }
        try {
            return result.setOk(sceneUnitService.getUnitTopologyMap(unitId));
        } catch (Exception e) {
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/7 17:43
     * @author LQ
     * @Describe 获取场景单元的详情信息
     * @params [unitId]
     */
    @GetMapping("/info")
    @UserLoginToken
    public Result getUnitInfoById(@RequestParam String unitId) {
        result = new Result();
        if (StrUtil.isEmpty(unitId)) {
            return result.setErr("请求参数【场景单元ID】为空,请检查");
        }
        try {
            return result.setOk(sceneUnitService.getUnitInfoById(unitId));
        } catch (Exception e) {
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/7 17:43
     * @author LQ
     * @Describe 根据类型和ID获取对应库的信息
     * @params [unitId]
     */
    @GetMapping("/topo-info")
    @UserLoginToken
    public Result getLibInfoByTypeAndId(@RequestParam String type, String id) {
        result = new Result();
        if (StrUtil.isEmpty(type)) {
            return result.setErr("请求参数【库类型】为空,请检查");
        }
        if (StrUtil.isEmpty(id)) {
            return result.setErr("请求参数【库ID】为空,请检查");
        }
        try {
            return result.setOk(sceneUnitService.getLibInfoByTypeAndId(type, id));
        } catch (Exception e) {
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/7 17:43
     * @author LQ
     * @Describe 根据场景单元ID获取所关联的对象列表
     * @params [unitId]
     */
    @GetMapping("/objs")
    @UserLoginToken
    public Result getObjectListByUnitId(@RequestParam String unitId) {
        result = new Result();
        if (StrUtil.isEmpty(unitId)) {
            return result.setErr("请求参数【场景单元ID】为空,请检查");
        }
        try {
            return result.setOk(sceneUnitService.getObjectListByUnitId(unitId));
        } catch (Exception e) {
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/7 17:43
     * @author LQ
     * @Describe 根据页面ID获取页面的组件列表
     * @params [unitId]
     */
    @GetMapping("/comps")
    @UserLoginToken
    public Result getCompPagesByPageId(@RequestParam String pageId) {
        result = new Result();
        if (StrUtil.isEmpty(pageId)) {
            return result.setErr("请求参数【主页面ID】为空,请检查");
        }
        try {
            return result.setOk(sceneUnitService.getCompPagesByPageId(pageId));
        } catch (Exception e) {
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/7 17:43
     * @author LQ
     * @Describe 根据场景单元信息获取页面逻辑流
     * @params [unitId]
     */
    @GetMapping("/logics")
    @UserLoginToken
    public Result getPageLogicListByUnitId(@RequestParam String unitId) {
        result = new Result();
        if (StrUtil.isEmpty(unitId)) {
            return result.setErr("请求参数【场景单元ID】为空,请检查");
        }
        try {
            return result.setOk(sceneUnitService.getPageLogicListByUnitId(unitId));
        } catch (Exception e) {
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/7 17:43
     * @author LQ
     * @Describe 根据场景单元code获取场景单元所有版本
     * @params [unitId]
     */
    @GetMapping("/versions")
    @UserLoginToken
    public Result getUnitVersionsByUnitCode(@RequestParam String unitCode) {
        result = new Result();
        if (StrUtil.isEmpty(unitCode)) {
            return result.setErr("请求参数【场景单元CODE】为空,请检查");
        }
        try {
            return result.setOk(sceneUnitService.getUnitVersionsByUnitCode(unitCode));
        } catch (Exception e) {
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/7 17:55
     * @author LQ
     * @Describe 场景单元删除
     * @params [ids]
     */
    @DeleteMapping("/del")
    @UserLoginToken
    public Result deleteSceneUnits(@RequestBody JSONObject param) {
        if (param.isEmpty()) {
            return result.setErr("待删除的场景单元ID为空,请检查");
        }
        result = new Result();
        try {
            return sceneUnitService.delSceneUnits(Arrays.asList(param.getString("codes").split(",")));
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/8 9:57
     * @author LQ
     * @Describe 启用或者禁用场景单元
     * @params [sceneUnit]
     */
    @RequestMapping(value = "/ispub", method = RequestMethod.PATCH)
    @UserLoginToken
    public Result enOrDisable(@RequestBody SceneUnit sceneUnit) {
        result = new Result();
        if (sceneUnit == null) {
            return result.setErr("请求参数为空，请检查！");
        } else if (StrUtil.isEmpty(sceneUnit.getUnitId())) {
            return result.setErr("请求参数【场景单元ID】为空，请检查！");
        } else if (StrUtil.isEmpty(sceneUnit.getIsPub())) {
            return result.setErr("待变更的信息【启用/禁用】为空，请检查！");
        }
        try {
            return result.setOk(sceneUnitService.enOrDisable(sceneUnit));
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }

    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/8 9:57
     * @author LQ
     * @Describe 编辑名称或者描述
     * @params [sceneUnit]
     */
    @RequestMapping(value = "/edit", method = RequestMethod.PATCH)
    @UserLoginToken
    public Result editNameOrDesc(@RequestBody SceneUnit sceneUnit) {
        result = new Result();
        if (sceneUnit == null) {
            return result.setErr("请求参数为空，请检查！");
        } else if (StrUtil.isEmpty(sceneUnit.getUnitId())) {
            return result.setErr("请求参数【场景单元ID】为空，请检查！");
        } else if (StrUtil.isEmpty(sceneUnit.getUnitName()) && StrUtil.isEmpty(sceneUnit.getUnitDesc())) {
            return result.setErr("待变更的信息【场景单元名称和描述】都为空，请检查！");
        }
        try {
            return result.setOk(sceneUnitService.editUnitNameOrDescByUnitId(sceneUnit));
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }

    }
}
