package com.sunsheen.mom.base.source.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.factory.UtilAndBeanFactory;
import com.sunsheen.mom.base.source.pojo.entity.FileUser;
import com.sunsheen.mom.base.source.service.FileUserService;
import com.sunsheen.mom.base.source.utils.Result;

@RestController
@CrossOrigin
@RequestMapping(path = "/fileuser")
public class FileUserController {
    @Autowired
    private FileUserService fileUserService;
    @Autowired
    private UtilAndBeanFactory factory;
    private Result result;

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/7/13 17:28
     * @author LQ
     * @Describe 根据是否已读获取变更提醒的消息
     * @params []
     */
    @RequestMapping("/add")
    @UserLoginToken(required = false)
    public Result getMsgsByIsRead(@RequestBody FileUser fileUser) {
        result = factory.getResultInstance();
        try {
            result.setOk(fileUserService.addFileUser(fileUser));
        } catch (Exception e) {
            result.setErr(e.getMessage());
        }
        return result;
    }

}
