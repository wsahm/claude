package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.annotation.PassToken;
import com.sunsheen.mom.base.source.pojo.entity.Email;
import com.sunsheen.mom.base.source.utils.MailUtils;
import com.sunsheen.mom.base.source.utils.Result;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@RestController
@CrossOrigin
@RequestMapping(path = "/mail")
public class MailController {
    @Autowired
    private MailUtils mailUtils;


    @RequestMapping("/send")
    @PassToken
    public Result sendMailTest() {
        Email email = new Email();
        String[] tos = new String[]{"1170393439@qq.com"};
        email.setTos(tos);
        email.setSubject("测试一下邮件的主题");
        email.setContent("测试一下邮件的内容");
        System.out.println(email);
        return mailUtils.sendCommonEmail(email);
    }

    @PassToken
    @RequestMapping(value = "/sendAndFile", method = RequestMethod.POST)
    public Result sendMailAndFile(@RequestBody MultipartFile file, HttpServletResponse response) {
        Email email = new Email();
        String[] tos = new String[]{"1170393439@qq.com"};
        email.setTos(tos);
        email.setSubject("测试一下邮件的主题");
        email.setContent("测试一下邮件的内容");
        System.out.println(email);
        return mailUtils.enclosureEmail(email, file);
    }
}
