package com.sunsheen.mom.base.source.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.entity.Email;
import com.sunsheen.mom.base.source.component.MailComponent;

import jakarta.servlet.http.HttpServletResponse;


@RestController
@CrossOrigin
@RequestMapping(path = "/mail")
public class MailController {
    @Autowired
    private MailComponent mailComponent;


    @RequestMapping("/send")
    @UserLoginToken(required = false)
    public Result sendMailTest() {
        Email email = new Email();
        String[] tos = new String[]{"1170393439@qq.com"};
        email.setTos(tos);
        email.setSubject("测试一下邮件的主题");
        email.setContent("测试一下邮件的内容");
        System.out.println(email);
        return mailComponent.sendCommonEmail(email);
    }

    @UserLoginToken(required = false)
    @RequestMapping(value = "/sendAndFile", method = RequestMethod.POST)
    public Result sendMailAndFile(@RequestBody MultipartFile file, HttpServletResponse response) {
        Email email = new Email();
        String[] tos = new String[]{"1170393439@qq.com"};
        email.setTos(tos);
        email.setSubject("测试一下邮件的主题");
        email.setContent("测试一下邮件的内容");
        System.out.println(email);
        return mailComponent.enclosureEmail(email, file);
    }
}
