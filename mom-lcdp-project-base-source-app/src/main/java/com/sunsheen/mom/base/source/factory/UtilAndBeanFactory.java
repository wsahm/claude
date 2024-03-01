package com.sunsheen.mom.base.source.factory;

import com.sunsheen.mom.base.source.pojo.entity.Email;
import com.sunsheen.mom.base.source.pojo.entity.NotificationMessage;
import com.sunsheen.mom.base.source.pojo.entity.Scene;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.utils.*;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;

@Component
public class UtilAndBeanFactory {
    /**
    * 
    * @author LQ
    * @Describe 创建User实体对象
    * @params []
    * @return com.sunsheen.cn.mombr.entity.User || created at 2023/7/13 14:42 
    *
    */
    public  User getUserInstance(){
        return new User();
    }
    /**
    *
    * @author LQ
    * @Describe 创建Email实体对象
    * @params
    * @return  || created at 2023/7/13 14:42
    *
    */
    public Email getEmailInstance(){
        return new Email();
    }
    /**
     *
     * @author LQ
     * @Describe 创建NotificationMessage实体对象
     * @params
     * @return  || created at 2023/7/13 14:42
     *
     */
    public NotificationMessage getNotificationMessageInstance(){
        return new NotificationMessage();
    }
    /**
     *
     * @author LQ
     * @Describe 创建Scene实体对象
     * @params
     * @return  || created at 2023/7/13 14:42
     *
     */
    public Scene getSceneInstance(){
        return new Scene();
    }
    /**
     *
     * @author LQ
     * @Describe 创建Result工具对象
     * @params
     * @return  || created at 2023/7/13 14:42
     *
     */
    public Result getResultInstance(){
        return new Result();
    }
    /**
     *
     * @author LQ
     * @Describe 创建FileUtil工具对象
     * @params
     * @return  || created at 2023/7/13 14:42
     *
     */
    public FileUtil getFileUtilInstance(){
        return new FileUtil();
    }
    /**
     *
     * @author LQ
     * @Describe 创建GitTool工具对象
     * @params
     * @return  || created at 2023/7/13 14:42
     *
     */
    @SneakyThrows
    public GitTool getGitToolInstance (String localPath){
        return new GitTool(localPath);
    }
    /**
     *
     * @author LQ
     * @Describe 创建MailUtils工具对象
     * @params
     * @return  || created at 2023/7/13 14:42
     *
     */
    public MailUtils gtMailUtilsInstance(){
        return new MailUtils();
    }
    /**
     *
     * @author LQ
     * @Describe 创建MD5工具对象
     * @params
     * @return  || created at 2023/7/13 14:42
     *
     */
    public MD5 gtMD5Instance(){
        return new MD5();
    }
    /**
     *
     * @author LQ
     * @Describe 创建MD5Util工具对象
     * @params
     * @return  || created at 2023/7/13 14:42
     *
     */
    public MD5Util gtMD5UtilInstance(){
        return new MD5Util();
    }
    /**
     *
     * @author LQ
     * @Describe 创建MinIOUtils工具对象，需要通过setter方法来初始化accessKey、secretKey、endPoint
     * @params
     * @return  || created at 2023/7/13 14:42
     *
     */
    public MinIOUtils gtMinIOUtilsInstance(){
        return new MinIOUtils();
    }
    /**
     *
     * @author LQ
     * @Describe 创建MinIOUtils工具对象，需要通过setter方法来初始化accessKey、secretKey、endPoint
     * @params
     * @return  || created at 2023/7/13 14:42
     *
     */
    public MinIOUtils gtMinIOUtilsInstance(String endPoint,String accessKey,String secretKey){
        return new MinIOUtils(endPoint,accessKey,secretKey);
    }
    /**
     *
     * @author LQ
     * @Describe 创建TreeUtils工具对象
     * @params
     * @return  || created at 2023/7/13 14:42
     *
     */
//    public TreeUtils gtTreeUtilsInstance(){
//        return new TreeUtils();
//    }
    /**
     *
     * @author LQ
     * @Describe 创建UuidUtil工具对象
     * @params
     * @return  || created at 2023/7/13 14:42
     *
     */
    public UuidUtil gtUuidUtilInstance(){
        return new UuidUtil();
    }
}
