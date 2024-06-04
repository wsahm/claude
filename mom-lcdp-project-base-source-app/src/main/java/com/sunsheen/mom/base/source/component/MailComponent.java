package com.sunsheen.mom.base.source.component;

import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.entity.Email;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.messaging.MessagingException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Date;

@Component
public class MailComponent {

    @Value("${spring.mail.username}")
    private String from;//="2670650695@qq.com";

    @Autowired
    private JavaMailSender mailSender;

    private Result result;

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/7/18 18:05
     * @author LQ
     * @Describe 普通的纯文本邮件发送
     * @params [email]
     */
    public Result sendCommonEmail(Email email) {
        result = new Result();
        //创建简单邮件消息
        SimpleMailMessage message = new SimpleMailMessage();
        System.out.println(from);
        //发送人
        message.setFrom(from);
        //接受人
        message.setTo(email.getTos());
        //邮件标题
        message.setSubject(email.getSubject());
        //邮件内容
        message.setText(email.getContent());
        //
        message.setSentDate(new Date());
        //
        message.setCc();
        System.out.println(message);
        try {
            mailSender.send(message);
            result.setOk("发送普通邮件成功");
            return result;
        } catch (MailException e) {
            e.printStackTrace();
            result.setErr("普通邮件方失败");
            return result;
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/7/14 16:07
     * @author LQ
     * @Describe 发送内容为html
     * @params [email]
     */
    public Result sendEmailUseHtml(Email email) throws Exception {
        result = new Result();
        //创建一个MIME消息
        MimeMessage message = mailSender.createMimeMessage();
        try {

            MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(message, true);
            //发送人
            mimeMessageHelper.setFrom(from);
            //接收人
            mimeMessageHelper.setTo(email.getTos());
            //邮件主题
            mimeMessageHelper.setSubject(email.getSubject());
            //邮件内容 true代表内容是html
            mimeMessageHelper.setText(email.getContent(), true);
            mailSender.send(message);
            result.setOk("发送普通邮件成功");
            return result;
        } catch (MessagingException e) {
            e.printStackTrace();
            result.setErr("普通邮件方失败");
            return result;
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/7/14 16:07
     * @author LQ
     * @Describe 带附件发送邮件，附件对象类型为MultFile
     * @params [email, multipartFile]
     */
    public Result enclosureEmail(Email email, MultipartFile multipartFile) {
        result = new Result();
        //创建一个MINE消息
        MimeMessage message = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            //发送人
            helper.setFrom(from);
            //接收人
            helper.setTo(email.getTos());
            //邮件主题
            helper.setSubject(email.getSubject());
            //邮件内容   true 表示带有附件或html
            helper.setText(email.getContent(), true);
            File file = multipartFileToFile(multipartFile);
            FileSystemResource fileSystemResource = new FileSystemResource(file);
            //添加附件
            helper.addAttachment(file.getName(), fileSystemResource);
            mailSender.send(message);
            result.setOk("发送普通邮件成功");
            return result;
        } catch (MessagingException e) {
            e.printStackTrace();
            result.setErr("普通邮件方失败");
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            result.setErr(e.getMessage());
            return result;
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/7/14 16:07
     * @author LQ
     * @Describe 带附件发送邮件，附件对象类型为File
     * @params [email, file]
     */
    public Result enclosureEmail(Email email, File file) {
        result = new Result();
        //创建一个MINE消息
        MimeMessage message = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            //发送人
            helper.setFrom(from);
            //接收人
            helper.setTo(email.getTos());
            //邮件主题
            helper.setSubject(email.getSubject());
            //邮件内容   true 表示带有附件或html
            helper.setText(email.getContent(), true);
            FileSystemResource fileSystemResource = new FileSystemResource(file);
            //添加附件
            helper.addAttachment(file.getName(), fileSystemResource);
            mailSender.send(message);
            result.setOk("发送普通邮件成功");
            return result;
        } catch (MessagingException e) {
            e.printStackTrace();
            result.setErr("普通邮件方失败");
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            result.setErr(e.getMessage());
            return result;
        }
    }

    /**
     * @return java.io.File || created at 2023/7/14 16:06
     * @author LQ
     * @Describe 把MultFile对象转换为File对象
     * @params [multiFile]
     */
    public static File multipartFileToFile(MultipartFile multiFile) {
        // 获取文件名
        String fileName = multiFile.getOriginalFilename();
        // 获取文件后缀
        String sufix = fileName.substring(fileName.lastIndexOf("."));
        // 若需要防止生成的临时文件重复,可以在文件名后添加随机码

        try {
            File file = File.createTempFile(fileName, sufix);
            multiFile.transferTo(file);
            return file;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
