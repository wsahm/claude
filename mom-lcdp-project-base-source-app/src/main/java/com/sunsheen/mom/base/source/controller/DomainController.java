package com.sunsheen.mom.base.source.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.pojo.DomnType;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.entity.Domain;
import com.sunsheen.mom.base.source.service.impl.DomainService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.SneakyThrows;

@RestController
@CrossOrigin
@RequestMapping(path = "/api/domain/")
public class DomainController {
    private Result result;

    @Autowired
    private DomainService domainService;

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
            domainService.initMinioFile();
            return result.setOk(true);
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/9/27 9:52
     * @author LQ
     * @Describe 获取业务域树
     * @params []
     */
    @UserLoginToken
    @GetMapping("/selectDomainTree")
    public Result selectDomainTree() {
        try {
            return domainService.selectDomainTree();
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/9/27 9:53
     * @author LQ
     * @Describe 根据业务域类型获取业务域列表
     * @params [domnStyp]
     */
    @UserLoginToken
    @GetMapping("/selectDomainByDomnStyp")
    public Result selectDomainByDomnStyp(@RequestParam("domnStyp") String domnStyp, @RequestParam(value = "condition", required = false)String condition) {
        try {
            return domainService.selectDomainByDomnStyp(domnStyp, condition);
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }

    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/9/27 9:53
     * @author LQ
     * @Describe 根据业务域名称获取业务域对象
     * @params [paramMap]
     */
    @UserLoginToken
    @PostMapping("/selectDomainByDomnName")
    public Result selectDomainByDomnName(@RequestBody Map<String, Object> paramMap) {
        try {
            return domainService.selectDomainByDomnName(paramMap);
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/9/27 9:53
     * @author LQ
     * @Describe 新增业务域
     * @params [domain, request]
     */
    @UserLoginToken
    @PostMapping("/add")
    public Result addDomain(@RequestBody Domain domain, HttpServletRequest request) {
        try {
            return domainService.addDoman(domain, request);
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/9/27 9:53
     * @author LQ
     * @Describe 修改业务域
     * @params [domain, request]
     */
    @UserLoginToken
    @PutMapping(value = "/edit")
    public Result updateDomain(@RequestBody Domain domain, HttpServletRequest request) {
        try {
            return domainService.updateDomain(domain, request);
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/9/27 9:54
     * @author LQ
     * @Describe 删除业务域信息
     * @params [paramJson]
     */
    @UserLoginToken
    @DeleteMapping("/del")
    public Result deleteDomain(@RequestBody Domain domain) {
        try {
            return domainService.deleteDomain(domain);
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/8/30 14:10
     * @author LQ
     * @Describe 获取域类型的下来列表（根据父级code）
     * @params [pcode]
     */
    @UserLoginToken
    @GetMapping("/type")
    public Result getDomnTypeCombApi(@RequestParam String pcode) {
        result = new Result();
        try {
            return result.setOk(domainService.getDomnTypeCombServ(pcode));
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/9/26 14:50
     * @author LQ
     * @Describe 获取业务域类型的树
     * @params []
     */
    @UserLoginToken
    @GetMapping("/type/tree")
    public Result getDomnTypeTree() {
        result = new Result();
        try {
            return result.setOk(domainService.getDomnTypeTree());
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/9/27 9:49
     * @author LQ
     * @Describe 新增业务域类型
     * @params [domnType]
     */
    @UserLoginToken
    @PostMapping(value = "/type/add")
    public Result addDomnType(@RequestBody DomnType domnType) {
        result = new Result();
        try {
            return result.setOk(domainService.addDomnType(domnType));
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/9/27 9:49
     * @author LQ
     * @Describe 修改业务域类型
     * @params [domnType]
     */
    @UserLoginToken
    @PutMapping(value = "/type/edit")
    public Result editDomnType(@RequestBody DomnType domnType) {
        result = new Result();
        try {
            if (domainService.editDomnType(domnType)) {
                return result.setOk(true);
            } else {
                return result.setErr("编辑失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/9/27 9:49
     * @author LQ
     * @Describe 删除业务域类型
     * @params [domnType]
     */
    @UserLoginToken
    @DeleteMapping(value = "/type/del")
    public Result delDomnType(@RequestParam("code") String code) {
        result = new Result();
        try {
            if (domainService.delDomnType(code)) {
                return result.setOk(true);
            } else {
                return result.setErr("删除失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return result.setErr(e.getMessage());
        }
    }
}
