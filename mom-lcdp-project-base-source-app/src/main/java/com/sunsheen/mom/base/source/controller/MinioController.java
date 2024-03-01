package com.sunsheen.mom.base.source.controller;


import cn.hutool.core.io.IoUtil;
import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.utils.MinIOUtils;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import io.minio.CloseableIterator;
import io.minio.SnowballObject;
import io.minio.admin.Status;
import io.minio.messages.Bucket;
import io.minio.messages.Event;
import io.minio.messages.NotificationRecords;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.sunsheen.mom.base.source.utils.Result;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.time.ZonedDateTime;
import java.util.*;

/**
 * @author Administrator
 */
@RestController
@CrossOrigin
@RequestMapping(path = "/minio")
public class MinioController {
    @Autowired
    private MinIoClientConfig clientConfig;
    private RedisTemplate redisTemplate;
    private MinIOUtils minIOUtils;
    Result result;


    /**
    *
    * @author LQ
    * @Describe 初始化MinIOUtils和客户端
    * @params []
    * @return void || created at 2023/7/4 11:16
    *
    */
//    @PostConstruct
//    public void init(){
//        minIOUtils = new MinIOUtils(this.clientConfig.getEndpoint(), this.clientConfig.getAccessKey(), this.clientConfig.getSecretKey());
//    }

    /**
    * 
    * @author LQ
    * @Describe 获取所有的存储桶
    * @params [request, response]
    * @return java.lang.Object || created at 2023/7/4 11:15 
    *
    */
    @RequestMapping(value = "/getAllBuckets", method = RequestMethod.GET)
    public Object getAllBuckets(HttpServletRequest request, HttpServletResponse response) {
        result = new Result();
        try {
            List<Bucket> buckets = this.minIOUtils.getAllBuckets();
            List<Map> bucketList = new ArrayList<>();
            for (Bucket bucket : buckets) {
                Map tmap = new HashMap();
                tmap.put("name", bucket.name());
                tmap.put("creationtime", bucket.creationDate());
                System.out.println(bucket.name() + "======" + bucket.creationDate());
                bucketList.add(tmap);
            }
            this.minIOUtils.getBucket(this.clientConfig.getBucketName());
            result.setOk(bucketList);
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
    * 
    * @author LQ
    * @Describe 添加Minio的用户
    * @params [user, response]
    * @return java.lang.Object || created at 2023/7/4 11:15 
    *
    */
    @RequestMapping(value = "/addUser", method = RequestMethod.POST)
    public Object addUser(@RequestBody User user, HttpServletResponse response) {
        result = new Result();
        try {
            minIOUtils.addUser(user.getAccount(),"enabled",user.getOrgpassword(),"readwrite",user.getMemberOf());
            result.setOk(new HashMap());
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
    * 
    * @author LQ
    * @Describe 删除Minio的用户
    * @params [accessKey, response]
    * @return java.lang.Object || created at 2023/7/4 11:15 
    *
    */
    @RequestMapping(value = "/delUser", method = RequestMethod.DELETE)
    public Object delUser(@RequestParam String accessKey, HttpServletResponse response) {
        result = new Result();
        try {
            minIOUtils.delUser(accessKey);
            result.setOk(new HashMap());
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
    * 
    * @author LQ
    * @Describe 获取用户列表
    * @params [response]
    * @return java.lang.Object || created at 2023/7/4 11:14 
    *
    */
    @RequestMapping(value = "/userList", method = RequestMethod.GET)
    public Object userList(HttpServletResponse response) {
        result = new Result();
        try {

            result.setOk(minIOUtils.userList());
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
   /**
     *
     * @author LQ
     * @Describe 获取文件列表（根据前置条件）
     * @params [objectName, response]
     * @return java.lang.Object || created at 2023/7/4 11:14
     *
     */
    @RequestMapping(value = "/getFileStatusInfo", method = RequestMethod.GET)
    public Object getFileStatusInfo(@RequestParam String objectName ,HttpServletResponse response) {
        result = new Result();
        try {

            result.setOk(minIOUtils.getFileStatusInfo(clientConfig.getBucketName(),objectName));
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
    * 获取文件内容
    * @author LQ
    * @Describe 获取Minio工作空间中文件的内容
    * @params [objectName, response]
    * @return java.lang.Object || created at 2023/7/4 17:43
    *
    */
    @RequestMapping(value = "/getObject", method = RequestMethod.GET)
    public Object getObjectInfo(@RequestParam String bucketName,String objectName ,HttpServletResponse response) {
        result = new Result();
        try {
            //根据文件流获取文件内容
            String content=IoUtil.read(minIOUtils.getObject(bucketName,objectName), Charset.forName("utf-8"));
            result.setOk(content);
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
    *
    * @author LQ
    * @Describe 获取Redis临时工作空间中的内容
    * @params [bucketName, objectName, response]
    * @return java.lang.Object || created at 2023/7/5 10:42
    *
    */
    @RequestMapping(value = "/getTempObject", method = RequestMethod.GET)
    public Object getTempObject(@RequestParam String bucketName,String objectName ,HttpServletResponse response) {
        result = new Result();
        User user= TokenUtil.getTokenUser();
        if(user==null){
            result.setErr("用户为空，请检查token是否存在");
            return result;
        }
        try {
            //获取redis中存储的文件
            String content=redisTemplate.opsForValue().get(user.getUserid()+objectName).toString();
            result.setOk(content);
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
    * 
    * @author LQ
    * @Describe 保存对象数据到redis
    * @params [bucketName, objectName, content, response]
    * @return java.lang.Object || created at 2023/7/5 10:11 
    *
    */
    @UserLoginToken
    @RequestMapping(value = "/saveObject", method = RequestMethod.PUT)
    public Object saveObject(@RequestParam String bucketName,String objectName ,String content,HttpServletResponse response) {
        result = new Result();
        User user= TokenUtil.getTokenUser();
        if(user==null){
            result.setErr("用户为空，请检查token是否存在");
            return result;
        }
        try {
            //设置了key 未设置过期时间，则永不过期
            redisTemplate.opsForValue().set(user.getUserid()+objectName,content);
            result.setOk(redisTemplate.opsForValue().get(user.getUserid()+objectName));
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
    *
    * @author LQ
    * @Describe 获取Redis中的内容提交对象到Minio工作空间
    * @params [bucketName, objectName, content, response]
    * @return java.lang.Object || created at 2023/7/5 10:31
    *
    */
    @UserLoginToken
    @RequestMapping(value = "/submitObject", method = RequestMethod.PUT)
    public Object submitObject(@RequestParam String bucketName,String objectName ,String content,HttpServletResponse response) {
        result = new Result();
        User user= TokenUtil.getTokenUser();
        if(user==null){
            result.setErr("用户为空，请检查token是否存在");
            return result;
        }
        try {
            //获取存储再redis中的对象
            byte[] bytes=redisTemplate.opsForValue().get(user.getUserid()+objectName).toString().getBytes();
            InputStream inputStream = new ByteArrayInputStream(bytes);
            //把修改后的内容输入流写入到文件中
            minIOUtils.uploadFile(bucketName,objectName,inputStream);
            result.setOk(true);
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
    * 
    * @author LQ
    * @Describe 修改文件内容后保存并提交到资源工作空间
    * @params [bucketName, objectName, response]
    * @return java.lang.Object || created at 2023/7/4 17:55 
    *
    */
    @UserLoginToken
    @RequestMapping(value = "/saveAndSubObject", method = RequestMethod.PUT)
    public Object saveAndSubObject(@RequestParam String bucketName,String objectName ,String content,HttpServletResponse response) {
        result = new Result();
        User user=TokenUtil.getTokenUser();
        if(user==null){
            result.setErr("用户为空，请检查token是否存在");
            return result;
        }
        try {
            //存储数据到redis中
            redisTemplate.opsForValue().set(user.getUserid()+objectName,content);
            //将修改内容String转字节后再转成输入流
            byte[] bytes = content.getBytes();
            InputStream inputStream = new ByteArrayInputStream(bytes);
            //把修改后的内容输入流写入到文件中
           minIOUtils.uploadFile(bucketName,objectName,inputStream);
           result.setOk(true);
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
    * 
    * @author LQ
    * @Describe 根据文件名称获取文件信息
    * @params [bucketName, prefix, response]
    * @return java.lang.Object || created at 2023/7/4 11:11 
    *
    */
    @RequestMapping(value = "/getObjectByName", method = RequestMethod.GET)
    public Object getObjectByName(@RequestParam String bucketName,@RequestParam String prefix ,HttpServletResponse response) {
        result = new Result();
        try {

            result.setOk(minIOUtils.listObjects(bucketName,prefix,true));
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
    * 
    * @author LQ
    * @Describe 拷贝文件，从源存储桶拷入目标存储桶
    * @params [sBucketName, tBucketName, prefix, response]
    * @return java.lang.Object || created at 2023/7/4 11:10 
    *
    */
    @RequestMapping(value = "/copyFile", method = RequestMethod.PUT)
    public Object copyFile(@RequestParam String sBucketName,String tBucketName, String prefix ,HttpServletResponse response) {
        result = new Result();
        try {
            result.setOk(minIOUtils.iterableCopyOfMinIoPath(sBucketName,tBucketName,prefix));
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
    * 
    * @author LQ
    * @Describe 创建minio的文件目录
    * @params [bucketName, path, response]
    * @return java.lang.Object || created at 2023/7/4 11:10 
    *
    */
    @RequestMapping(value = "/createDir", method = RequestMethod.POST)
    public Object createDir(@RequestParam String bucketName,String path,HttpServletResponse response) {
        result = new Result();
        try {
            result.setOk(minIOUtils.createDir(bucketName,path));
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
     * 根据分组名称获取分组的信息
     * @param groupName
     * @param response
     * @return
     */
    @RequestMapping(value = "/groupInfo", method = RequestMethod.GET)
    public Object groupInfo(@RequestParam String groupName, HttpServletResponse response) {
        result = new Result();
        try {
            result.setOk(minIOUtils.getGroupInfo(groupName));
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
     * 获取分组的列表信息
     * @param response
     * @return
     */
    @RequestMapping(value = "/groupList", method = RequestMethod.GET)
    public Object groupList(HttpServletResponse response) {
        result = new Result();
        try {
            result.setOk(minIOUtils.listGroup());
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 新增、修改、删除授权的分组信息
     * @param groupName
     * @param status
     * @param users
     * @param response
     * @return
     */
    @RequestMapping(value = "/addOrUpdateGroup", method = RequestMethod.PATCH)
    public Object addOrUpdateGroup(@RequestParam String groupName,String status, String users,boolean isRemove,HttpServletResponse response) {
        result = new Result();
        try {
            List<String> members=Arrays.asList(users.split(","));
            minIOUtils.addUpdateGroup(groupName, Status.fromString(status),members,isRemove);
            result.setOk(true);
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
     * 删除分组
     * @param groupName
     * @param response
     * @return
     */
    @RequestMapping(value = "/removeGroup", method = RequestMethod.DELETE)
    public Object removeGroup(@RequestParam String groupName, HttpServletResponse response) {
        result = new Result();
        try {
            minIOUtils.removeGroup(groupName);
            result.setOk(true);
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取策略的列表
     * @param response
     * @return
     */
    @RequestMapping(value = "/listPolicies", method = RequestMethod.GET)
    public Object listCannedPolicies(HttpServletResponse response) {
        result = new Result();
        try {
            result.setOk(minIOUtils.listCannedPolicies());
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
    * 
    * @author LQ
    * @Describe 设置策略
    * @params [userOrGroupName, isGroup, policy, response]
    * @return java.lang.Object || created at 2023/7/4 16:45
    *
    */
    @RequestMapping(value = "/setPolicy", method = RequestMethod.PATCH)
    public Object setPolicy(@RequestParam String userOrGroupName,boolean isGroup, String policy,HttpServletResponse response) {
        result = new Result();
        try {
            minIOUtils.setPolicy(userOrGroupName,isGroup,policy);
            result.setOk(true);
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
    * 
    * @author LQ
    * @Describe 设置存储桶的消息提醒机制
    * @params [bucketName, response]
    * @return java.lang.Object || created at 2023/7/7 17:50 
    *
    */
    @RequestMapping(value = "/setBucketNotication", method = RequestMethod.PATCH)
    public Object setBucketNotication(@RequestParam String bucketName,HttpServletResponse response) {
        result = new Result();
        try {
            minIOUtils.setBucketNotification(bucketName);
            result.setOk(true);
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
    * 
    * @author LQ
    * @Describe 启动存储桶的监听事件
    * @params [bucketName, response]
    * @return java.lang.Object || created at 2023/7/7 18:22 
    *
    */
    @RequestMapping(value = "/listenBucketNotification", method = RequestMethod.POST)
    public Object listenBucketNotification(@RequestParam String bucketName,HttpServletResponse response) {
        result = new Result();
        try {

            CloseableIterator<io.minio.Result<NotificationRecords>> results= minIOUtils.listenBucketNotification(bucketName);
            results.forEachRemaining(r->{
                try {
                    NotificationRecords records=r.get();
                    for (Event event : records.events()) {
//                        WebSocketServer.broadCastInfo("Event " + event.eventType() + " occurred at " + event.eventTime()
//                                + " for " + event.bucketName() + "/" + event.objectName());
                        System.out.println("Event " + event.eventType() + " occurred at " + event.eventTime()
                                + " for " + event.bucketName() + "/" + event.objectName());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            result.setOk(true);
        } catch (Exception e) {
            result.setErr(e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    /**
    *
    * @author LQ
    * @Describe Minio的对象文件下载
    * @params [fileName, response]
    * @return void || created at 2023/7/4 11:17
    *
    */
    @RequestMapping(value = "/download")
    @SneakyThrows(Exception.class)
    public void download(@RequestParam("fileName") String fileName, HttpServletResponse response) {
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));
        try {
            InputStream in = minIOUtils.getObject(clientConfig.getBucketName(), fileName);
            if(in==null){
                PrintWriter writer=response.getWriter();
                writer.write("对象不存在，请检查");
                writer.flush();
            }
            IOUtils.copy(in, response.getOutputStream());
            in.close();
        }catch (Exception e){
            PrintWriter writer=response.getWriter();
            writer.write(e.getMessage());
            writer.flush();
            e.printStackTrace();
        }
    }
    /**
    * 
    * @author LQ
    * @Describe Minio的对象文件上传
    * @params [files, response]
    * @return void || created at 2023/7/4 11:17 
    *
    */
    @RequestMapping(value = "/upload")
    @SneakyThrows(Exception.class)
    public void upload(@RequestBody MultipartFile files, HttpServletResponse response) {
        minIOUtils.uploadFile(clientConfig.getBucketName(),files.getOriginalFilename(),files.getInputStream());
    }
    /**
     *
     * @author LQ
     * @Describe 批量上传文件
     * @params [files, bucketName, response]
     * @return void || created at 2023/7/6 16:08
     *
     */
    @RequestMapping(value = "/uploadObjs")
    @SneakyThrows(Exception.class)
    public void uploadSnowballObjects(@RequestBody MultipartFile[] files, String bucketName,HttpServletResponse response) {
        result=new Result();
        PrintWriter writer=response.getWriter();
        User user=TokenUtil.getTokenUser();
        if(user==null){
            result.setErr("用户为空，请检查Token");
            writer.print(result.toString());
            writer.flush();
        }
        //将上传的文件转换未SnowballObject,并放入List
        List<SnowballObject> snowballObjectList=new ArrayList<>();
        for(MultipartFile file:files){
            SnowballObject snowballObject=new SnowballObject(file.getOriginalFilename(),file.getInputStream(),file.getSize(), ZonedDateTime.now());
            snowballObjectList.add(snowballObject);
        }
        //转换完成的对象数据集组装Iterator遍历参数
        Iterable<SnowballObject> snowballObjects= snowballObjectList;
        //批量上传文件
        minIOUtils.uploadSnowballObjects(bucketName,snowballObjects,false);
    }
}
