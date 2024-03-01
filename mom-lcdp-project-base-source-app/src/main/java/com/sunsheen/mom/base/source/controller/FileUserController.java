package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.annotation.PassToken;
import com.sunsheen.mom.base.source.factory.UtilAndBeanFactory;
import com.sunsheen.mom.base.source.pojo.entity.FileUser;
import com.sunsheen.mom.base.source.service.FileUserService;
import com.sunsheen.mom.base.source.utils.Result;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@CrossOrigin
@RequestMapping(path = "/fileuser")
public class FileUserController {
    @Resource
    private FileUserService fileUserService;
    @Resource
    private UtilAndBeanFactory factory;
    private Result result;
    /**
    *
    * @author LQ
    * @Describe 根据是否已读获取变更提醒的消息
    * @params []
    * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/7/13 17:28
    *
    */
    @RequestMapping("/add")
    @PassToken
    public Result getMsgsByIsRead(@RequestBody FileUser fileUser){
        result=factory.getResultInstance();
        try {
            result.setOk(fileUserService.addFileUser(fileUser));
        }catch (Exception e){
            result.setErr(e.getMessage());
        }
        return result;
    }

}
