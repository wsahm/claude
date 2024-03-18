package com.sunsheen.mom.base.source.controller;


import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.ResCnt;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.service.*;
import com.sunsheen.mom.base.source.utils.MessagePackUtil;
import com.sunsheen.mom.base.source.utils.MinIOUtils;
import com.sunsheen.mom.base.source.utils.Result;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Administrator
 */
@RestController
@CrossOrigin
@RequestMapping(path = "/api/home")
public class HomeController {

    @Autowired
    private HotResService hotResService;
    @Autowired
    private ResCntService resCntService;
    @Autowired
    private ToDoListService toDoListService;
    @Autowired
    private ConflictService conflictService;
    @Autowired
    private SceneService sceneService;
    @Autowired
    private SceneUnitService sceneUnitService;
    private Result result;

    private final static int PAGE_NUM = 1;
    private final static int PAGE_SIZE = 5;


    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/8/3 11:22
     * @author LQ
     * @Describe 获取资源统计数据
     * @params [从token中获取的userId]
     */
    @GetMapping("/rescnt")
    @UserLoginToken
    public Result getResCnt() {
        String userId = TokenUtil.getTokenUserId();
        result = new Result();
        try {
            result = new Result();
            ResCnt resCnt = resCntService.getResCnt();
            return result.setOk(resCnt);
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr("查询数据有误");
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/8/3 11:22
     * @author LQ
     * @Describe 获取资源统计数据
     * @params [从token中获取的userId]
     */
    @GetMapping("/todo")
    @UserLoginToken
    public Result getToDoList(@RequestParam int pageNum, @RequestParam int pageSize, @RequestParam(required = false) String status) {
        String userId = TokenUtil.getTokenUserId();
        result = new Result();
        try {
            return result.setOk(toDoListService.getToDoList(userId, pageNum, pageSize, status));
//            return result.setOk(toDoListService.getToDoList(userId));
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr("查询数据有误");
        }

    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/8/3 11:22
     * @author LQ
     * @Describe 获取资源统计数据
     * @params [从token中获取的userId]
     */
    @GetMapping("/done")
    @UserLoginToken
    public Result getDoneList(@RequestParam int pageNum, @RequestParam int pageSize) {
        String userId = TokenUtil.getTokenUserId();
        result = new Result();
        try {
            return result.setOk(toDoListService.getDoneList(userId, pageNum, pageSize));
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr("查询数据有误");
        }

    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/8/3 11:22
     * @author LQ
     * @Describe 获取热门数据
     * @params []
     */
    @GetMapping("/hot")
    @UserLoginToken
    public Result getHotResList(@RequestParam(required = false) Integer pageNum, Integer pageSize) {
        result = new Result();
        try {
            if (pageNum == null) {
                pageNum = PAGE_NUM;
            }
            if (pageSize == null) {
                pageSize = PAGE_SIZE;
            }
            return result.setOk(hotResService.getHotResList(pageNum, pageSize));
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr("查询数据有误");

        }
    }

    @GetMapping("/test")
    @UserLoginToken
    public Result test() {
        result = new Result();
        try {
//            User user=new User();
//            user.setUserid(UUID.randomUUID().toString());
//            user.setUsername("测试");
//            user.setAccount("test");
//            user.setPassword("100200");
//            user.setOrgpassword("100200");
//            user.setCreateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").format(new Date()));
//            MinIOUtils minIOUtils=new MinIOUtils("http://172.16.14.79:9000","sunsheen","Jufeng2010");
//            MessagePackUtil<User> messagePackUtil=new MessagePackUtil<>();
//            byte[] bytes=messagePackUtil.convertPojoToBytesAsMsp(user);
//            minIOUtils.uploadFile("tempbucket",user.getUserid(),new ByteArrayInputStream(bytes));
//            Map<String, String> fileMap=analysisResService.decompressZipRes("tempbucket","20101.02.Scenexxx061.hpk");
            return result.setOk(true);
        } catch (Exception e) {
            e.printStackTrace();
            if (e.getMessage().contentEquals("bucket name does not")) {
                return result.setErr("存储桶有误，请检查");
            } else if (e.getMessage().contains("The specified key does not exist.")) {
                return result.setErr("必要的文件确实请检查或路径有误");
            } else {
                return result.setErr(e.getMessage());
            }
        }
    }

    @GetMapping("/getPojo")
    @UserLoginToken
    public Result getPojo() {
        result = new Result();
        try {
            MinIOUtils minIOUtils = new MinIOUtils("http://172.16.14.79:9000", "sunsheen", "Jufeng2010");
            MessagePackUtil<User> messagePackUtil = new MessagePackUtil<>();
            User user = messagePackUtil.getPojoByMspFile(minIOUtils.getObject("tempbucket", "fd48537f-18ff-4f13-86a0-a02b2644179f"), User.class);
            return result.setOk(user);
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr("查询数据有误");
        }
    }

    @DeleteMapping("/lib/clear")
    @UserLoginToken
    public Result clearLibByTemplibId(@RequestBody Conflict param) {
        result = new Result();
        try {
            List<Conflict> conflicts = conflictService.getConflictsList(param.getTemplibId());
            List<String> sceneCodes = new ArrayList<>(), sceneUnitCodes = new ArrayList<>(), pagelogicCodes = new ArrayList<>();
            for (Conflict conflict : conflicts) {
                ResLibType resLibType = ResLibType.getByValue(conflict.getResType());
                switch (resLibType) {
                    case SCENE:
                        String code = conflict.getResFilename().split(FileSuffixEnum.SCENE.toString())[0];
                        sceneCodes.add(code);
                        break;
                    case SCENE_UNIT:
                        code = conflict.getResFilename().split(FileSuffixEnum.SCENE_UNIT.toString())[0];
                        sceneUnitCodes.add(code);
                        break;
                    case PAGE_LOGIC_COMP:
                        code = conflict.getResFilename().split(FileSuffixEnum.COMPONENT_PAGELOGIC.toString())[0];
                        pagelogicCodes.add(code);
                    default:
                        break;
                }
            }
            if (pagelogicCodes.size() > 0) {
//                Result pagelogicResult = compService.deleteCompPagelogicByCodes(pagelogicCodes);
//                //存储对象已成果删除
//                if (!pagelogicResult.getData().equals(true)) {
//                    return pagelogicResult;
//                }
            }
            if (sceneUnitCodes.size() > 0) {
                Result sceneunitResult = sceneUnitService.delSceneUnits(sceneUnitCodes);
                if (!sceneunitResult.getData().equals(true)) {
                    return sceneunitResult;
                }
            }
            if (sceneCodes.size() > 0) {
                Result sceneBusinessResult = sceneService.detSceneBusiness(sceneCodes);
                if (!sceneBusinessResult.getData().equals(true)) {
                    return sceneBusinessResult;
                }
            }
            if (!conflictService.delConflictsByTemplibId(param.getTemplibId())) {
                return result.setErr("解析的冲突信息未删除或删除条数为0");
            }
            if (!toDoListService.delToDoListById(param.getTemplibId())) {
                return result.setErr("临时库信息删除失败");
            }
            return result.setOk(true);
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }
    }
}
