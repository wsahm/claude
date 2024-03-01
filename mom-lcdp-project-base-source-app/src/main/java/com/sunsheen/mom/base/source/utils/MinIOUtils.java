package com.sunsheen.mom.base.source.utils;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import io.minio.Result;
import com.google.common.collect.Lists;
import io.minio.*;
import io.minio.admin.GroupInfo;
import io.minio.admin.MinioAdminClient;
import io.minio.admin.UserInfo;
import io.minio.errors.*;
import io.minio.http.Method;
import io.minio.messages.*;
import io.minio.admin.Status;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.crypto.InvalidCipherTextException;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * MinIO工具类
 *
 * @author guoj
 * @date 2021/12/14 19:30
 */
@Slf4j
public class MinIOUtils {

    private static MinioClient minioClient;
    private static MinioAdminClient minioAdminClient;
    private String endpoint;
    private String accessKey;
    private String secretKey;


    private static final String SEPARATOR = "/";

    public MinIOUtils(String endpoint, String accessKey, String secretKey) {
        this.endpoint = endpoint;
        this.accessKey = accessKey;
        this.secretKey = secretKey;
        if (ObjectUtil.isEmpty(minioClient)) {
            minioClient = createMinioClient();
        }
        if (ObjectUtil.isEmpty(minioAdminClient)) {
            minioAdminClient = createMinioAdminClient();
        }
    }

    public MinIOUtils() {

    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public void setAccessKey(String accessKey) {
        this.accessKey = accessKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    /**
     * 创建基于Java端的MinioClient
     */
    public MinioClient createMinioClient() {
        try {
            log.info("开始创建 MinioClient...");
            MinioClient minioClient = MinioClient.builder().endpoint(endpoint).credentials(accessKey, secretKey).build();
            log.info("创建完毕 MinioClient...");
            return minioClient;
        } catch (Exception e) {
            log.error("[Minio工具类]>>>> MinIO服务器异常：", e);
        }
        return null;
    }

    /**
     * 创建基于Java端的MinioClient
     */
    public MinioAdminClient createMinioAdminClient() {
        try {
            log.info("开始创建 MinioAdminClient...");
            MinioAdminClient minioAdminClient = MinioAdminClient.builder().endpoint(endpoint).credentials(accessKey, secretKey).build();
            log.info("创建完毕 MinioAdminClient...");
            return minioAdminClient;
        } catch (Exception e) {
            log.error("[Minio工具类]>>>> MinIO服务器异常：", e);
        }
        return null;
    }

    /**
     * 获取上传文件前缀路径
     *
     * @return
     */
    public String getBasisUrl(String bucketName) {
        return endpoint + SEPARATOR + bucketName + SEPARATOR;
    }

    /******************************  Operate Bucket Start  ******************************/

    /**
     * 启动SpringBoot容器的时候初始化Bucket
     * 如果没有Bucket则创建
     *
     * @throws Exception
     */
    public void createBucket(String bucketName) throws Exception {
        if (!bucketExists(bucketName)) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
        }
    }

    /**
     * @return void || created at 2023/7/6 9:18
     * @author LQ
     * @Describe 设置存储桶的版本关联是否开启
     * @params [bucketName]
     */
    public void setBucketVersioning(String bucketName) throws Exception {
        minioClient.setBucketVersioning(SetBucketVersioningArgs.builder().bucket(bucketName).config(new VersioningConfiguration(VersioningConfiguration.Status.ENABLED, null)).build());
    }

    /**
     * @return void || created at 2023/7/6 10:03
     * @author LQ
     * @Describe 设置存储痛的策略
     * @params [bucketName, policy]
     */
    public void setBucketPolicy(String bucketName, String policy) throws Exception {
        minioClient.setBucketPolicy(SetBucketPolicyArgs.builder().bucket(bucketName).config(policy).build());
    }

    /**
     * @return void || created at 2023/7/6 10:05
     * @author LQ
     * @Describe 删除存储痛的策略
     * @params [bucketName]
     */
    public void delBucketPolicy(String bucketName) throws Exception {
        minioClient.deleteBucketPolicy(DeleteBucketPolicyArgs.builder().bucket(bucketName).build());
    }

    /**
     * @return void || created at 2023/7/6 10:23
     * @author LQ
     * @Describe 设置存储桶的生命周期
     * @params [bucketName, ruleId, expireDays, deleteMarker] 存储桶名称、规则ID指定,过期时间,是否删除
     */
    public void setBucketLifecycle(String bucketName, String ruleId, int expireDays, boolean deleteMarker) throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, ErrorResponseException {
        List<LifecycleRule> rules = new LinkedList<>();
        rules.add(new LifecycleRule(io.minio.messages.Status.ENABLED, null, new Expiration((ZonedDateTime) null, expireDays, null), new RuleFilter("/"), ruleId, null, null, null));
        LifecycleConfiguration config = new LifecycleConfiguration(rules);
        minioClient.setBucketLifecycle(SetBucketLifecycleArgs.builder().bucket(bucketName).config(config).build());
    }

    /**
     * @return void || created at 2023/7/6 14:40
     * @author LQ
     * @Describe 删除存储桶的生命周期
     * @params [bucketName]
     */
    public void deleteBucketLifecycle(String bucketName) throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, ErrorResponseException {
        minioClient.deleteBucketLifecycle(DeleteBucketLifecycleArgs.builder().bucket(bucketName).build());
    }

    /**
     * 设置存储桶的按加密算法进行加密
     *
     * @return void || created at 2023/7/6 15:10
     * @author LQ
     * @Describe
     * @params [bucketName]
     */
    public void setBucketEncryption(String bucketName) throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, ErrorResponseException {
        SseConfigurationRule sseConfigurationRule = new SseConfigurationRule(SseAlgorithm.AES256, null);
        minioClient.setBucketEncryption(SetBucketEncryptionArgs.builder().bucket(bucketName).config(new SseConfiguration(sseConfigurationRule)).build());
    }

    /**
     * @return void || created at 2023/7/6 15:43
     * @author LQ
     * @Describe 删除存储桶的加密算法
     * @params [bucketName]
     */
    public void deleteBucketEncryption(String bucketName) throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, ErrorResponseException {
        minioClient.deleteBucketEncryption(DeleteBucketEncryptionArgs.builder().bucket(bucketName).build());
    }

    /**
     * @return io.minio.messages.Tags || created at 2023/7/7 9:06
     * @author LQ
     * @Describe 获取存储桶的标签信息
     * @params [bucketName]
     */
    public Tags getBucketTags(String bucketName) throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, ErrorResponseException {
        return minioClient.getBucketTags(GetBucketTagsArgs.builder().bucket(bucketName).build());
    }

    /**
     * @return void || created at 2023/7/7 14:28
     * @author LQ
     * @Describe 设置存储桶的标签信息
     * @params [bucketName, tags]
     */
    public void setBucketTags(String bucketName, HashMap<String, String> tags) throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, ErrorResponseException {
        minioClient.setBucketTags(SetBucketTagsArgs.builder().tags(Tags.newBucketTags(tags)).build());
    }

    /**
     * @return void || created at 2023/7/7 14:34
     * @author LQ
     * @Describe 删除存储桶的标签
     * @params [bucketName]
     */
    public void deleteBucketTags(String bucketName) throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, ErrorResponseException {
        minioClient.deleteBucketTags(DeleteBucketTagsArgs.builder().bucket(bucketName).build());
    }

    /**
     * 判断Bucket是否存在，true：存在，false：不存在
     *
     * @return
     * @throws Exception
     */
    public boolean bucketExists(String bucketName) throws Exception {
        return minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
    }


    /**
     * 获得Bucket的策略
     *
     * @param bucketName
     * @return
     * @throws Exception
     */
    public String getBucketPolicy(String bucketName) throws Exception {
        return minioClient.getBucketPolicy(GetBucketPolicyArgs.builder().bucket(bucketName).build());
    }


    /**
     * 获得所有Bucket列表
     *
     * @return
     * @throws Exception
     */
    public List<Bucket> getAllBuckets() throws Exception {
        return minioClient.listBuckets();
    }

    /**
     * 根据bucketName获取其相关信息
     *
     * @param bucketName
     * @return
     * @throws Exception
     */
    public Optional<Bucket> getBucket(String bucketName) throws Exception {
        Optional<Bucket> optionalBucket = getAllBuckets().stream().filter(b -> b.name().equals(bucketName)).findFirst();
        System.out.println(optionalBucket.get().creationDate());
        return optionalBucket;
    }

    /**
     * 根据bucketName删除Bucket，true：删除成功； false：删除失败，文件或已不存在
     *
     * @param bucketName
     * @throws Exception
     */
    public void removeBucket(String bucketName) throws Exception {
        minioClient.removeBucket(RemoveBucketArgs.builder().bucket(bucketName).build());
    }

    /**
     * @return void || created at 2023/7/7 15:08
     * @author LQ
     * @Describe 设置存储桶的监听事件(但主要是针对存储桶中的对象)
     * @params [bucketName]
     */
    public CloseableIterator<Result<NotificationRecords>> listenBucketNotification(String bucketName) throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, ErrorResponseException {
        String[] events = {EventType.OBJECT_CREATED_ANY.toString(), EventType.OBJECT_REMOVED_ANY.toString()};
        return minioClient.listenBucketNotification(ListenBucketNotificationArgs.builder().bucket(bucketName).prefix("").suffix("").events(events).build());
    }

    /**
     * @return void || created at 2023/7/7 17:35
     * @author LQ
     * @Describe 设置存储桶的通知方式
     * @params [bucketName]
     */
    public void setBucketNotification(String bucketName) throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, ErrorResponseException {
        List<EventType> eventList = new LinkedList<>();
        eventList.add(EventType.OBJECT_ACCESSED_ANY);//对象的入库事件
        eventList.add(EventType.OBJECT_CREATED_ANY);//对象的新增事件
        eventList.add(EventType.OBJECT_REMOVED_ANY);//对象的删除事件

        QueueConfiguration queueConfiguration = new QueueConfiguration();
        queueConfiguration.setQueue("arn:minio:sqs::minioRabbitMq:amqp");//队列配置设置为哪一种协议（前提条件是消息队列已搭建且已在console端/服务端已配置）
        queueConfiguration.setEvents(eventList);//监听事件列表
        queueConfiguration.setPrefixRule("images");//监听前缀为images文件
        queueConfiguration.setSuffixRule("pg");//监听后缀为pg的文件

        List<QueueConfiguration> queueConfigurationList = new LinkedList<>();
        queueConfigurationList.add(queueConfiguration);

        NotificationConfiguration config = new NotificationConfiguration();
        config.setQueueConfigurationList(queueConfigurationList);
        minioClient.setBucketNotification(SetBucketNotificationArgs.builder().bucket(bucketName).config(config).build());
    }

    /******************************  Operate Bucket End  ******************************/


    /******************************  Operate Files Start  ******************************/

    /**
     * 判断文件是否存在
     *
     * @param bucketName 存储桶
     * @param objectName 文件名
     * @return
     */
    public boolean isObjectExist(String bucketName, String objectName) {
        boolean exist = true;
        try {
            minioClient.statObject(StatObjectArgs.builder().bucket(bucketName).object(objectName).build());
        } catch (Exception e) {
//            log.error("[Minio工具类]>>>> 判断文件是否存在, 异常：", e);
            exist = false;
        }
        return exist;
    }

    /**
     * 判断文件夹是否存在
     *
     * @param bucketName 存储桶
     * @param objectName 文件夹名称
     * @return
     */
    public boolean isFolderExist(String bucketName, String objectName) {
        AtomicBoolean exist = new AtomicBoolean(false);
        try {
            Iterable<io.minio.Result<Item>> results = minioClient.listObjects(ListObjectsArgs.builder().bucket(bucketName).prefix(objectName).recursive(false).build());
            System.out.println(Lists.newArrayList(results).size());
            results.forEach(itemResult -> {

                Item item = null;
                try {
                    item = itemResult.get();
//                    System.out.println(item.objectName());
                    if (item.isDir() && (objectName + "/").equals(item.objectName())) {
                        exist.set(true);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[Minio工具类]>>>> 判断文件夹是否存在，异常：", e);
            exist.set(false);
        }
        return exist.get();
    }

    /**
     * 根据文件前置查询文件
     *
     * @param bucketName 存储桶
     * @param prefix     前缀
     * @param recursive  是否使用递归查询
     * @return MinioItem 列表
     * @throws Exception
     */
    public List<Item> getAllObjectsByPrefix(String bucketName, String prefix, boolean recursive) throws Exception {
        List<Item> list = new ArrayList<>();
        Iterable<io.minio.Result<Item>> objectsIterator = minioClient.listObjects(ListObjectsArgs.builder().bucket(bucketName).includeVersions(true).prefix(prefix).recursive(recursive).build());
        if (objectsIterator != null) {
            for (io.minio.Result<Item> o : objectsIterator) {
                Item item = o.get();
                list.add(item);
            }
        }
        return list;
    }

    /**
     * 获取文件流
     *
     * @param bucketName 存储桶
     * @param objectName 文件名
     * @return 二进制流
     */
    public InputStream getObject(String bucketName, String objectName) throws Exception {
//        System.out.println("---------"+bucketName);
        return minioClient.getObject(GetObjectArgs.builder().bucket(bucketName).object(objectName).build());
    }

    /**
     * 断点下载
     *
     * @param bucketName 存储桶
     * @param objectName 文件名称
     * @param offset     起始字节的位置
     * @param length     要读取的长度
     * @return 二进制流
     */
    public InputStream getObject(String bucketName, String objectName, long offset, long length) throws Exception {
        return minioClient.getObject(GetObjectArgs.builder().bucket(bucketName).object(objectName).offset(offset).length(length).build());
    }

    /**
     * 获取路径下文件列表
     *
     * @param bucketName 存储桶
     * @param prefix     文件名称(查找对象，为空查全部)
     * @param recursive  是否递归查找，false：模拟文件夹结构查找
     * @return Map<String, Map> 以文件名为key,文件的信息（包括版本）为值
     */
    public Map<String, Map> listObjects(String bucketName, String prefix, boolean recursive) throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, ErrorResponseException {
        //多线程的原子性（按序执行），非阻塞保证原子性
        AtomicReference<HashMap<String, Map>> tempMap = new AtomicReference<>(new HashMap());
        if ("".equals(bucketName) || bucketName.equals("ALL")) {
            minioClient.listBuckets().forEach(bucket -> {
                Iterable<io.minio.Result<Item>> result = minioClient.listObjects(ListObjectsArgs.builder().bucket(bucket.name()).prefix(prefix).recursive(recursive).includeVersions(true).build());

                result.forEach(itemResult -> {
                    try {

                        Item item = itemResult.get();
                        //将实体转换为Map对象，Item为内部封装没有set方法
                        Map entityMap = new HashMap();
                        entityMap.put("objectName", bucket.name() + "/" + item.objectName());//文件名称
                        entityMap.put("lastModified", item.lastModified());//最好修改时间
                        entityMap.put("size", item.size());//文件大小
                        entityMap.put("isLasted", item.isLatest());//是否为最好修改的版本
//                System.out.println(item.versionId().equals("null"));
                        entityMap.put("versionId", !item.versionId().equals("null") ? Arrays.asList(item.versionId().toString().split(",")) : new ArrayList<>());//当前版本的ID
                        entityMap.put("isDir", item.isDir());//是否为目录
                        //如果key已存在tempMap中，则融合版本
                        if (tempMap.get().containsKey(item.objectName())) {
                            List<String> versionIds = (tempMap.get().get(item.objectName()) != null || !"".equals(tempMap.get().get(item.objectName()))) ? new ArrayList((List) tempMap.get().get(item.objectName()).get("versionId")) : new ArrayList<>();
                            versionIds.add(item.versionId());
                            entityMap.put("versionId", versionIds);
                        }
                        tempMap.get().put(item.objectName(), entityMap);

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            });
        } else {
            Iterable<io.minio.Result<Item>> result = minioClient.listObjects(ListObjectsArgs.builder().bucket(bucketName).prefix(prefix).recursive(recursive).includeVersions(true).build());

            result.forEach(itemResult -> {
                try {

                    Item item = itemResult.get();
                    //将实体转换为Map对象，Item为内部封装没有set方法
                    Map entityMap = new HashMap();
                    entityMap.put("objectName", item.objectName());//文件名称
                    entityMap.put("lastModified", item.lastModified());//最好修改时间
                    entityMap.put("size", item.size());//文件大小
                    entityMap.put("isLasted", item.isLatest());//是否为最好修改的版本
//                System.out.println(item.versionId().equals("null"));
                    entityMap.put("versionId", !item.versionId().equals("null") ? Arrays.asList(item.versionId().toString().split(",")) : new ArrayList<>());//当前版本的ID
                    entityMap.put("isDir", item.isDir());//是否为目录
                    //如果key已存在tempMap中，则融合版本
                    if (tempMap.get().containsKey(item.objectName())) {
                        List<String> versionIds = (tempMap.get().get(item.objectName()) != null || !"".equals(tempMap.get().get(item.objectName()))) ? new ArrayList((List) tempMap.get().get(item.objectName()).get("versionId")) : new ArrayList<>();
                        versionIds.add(item.versionId());
                        entityMap.put("versionId", versionIds);
                    }
                    tempMap.get().put(item.objectName(), entityMap);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
        return tempMap.get();
    }

    /**
     * 获取路径下文件列表
     *
     * @param excludeBucketName 不查询的存储桶
     * @param prefix            文件路径前缀(查找对象，为空查全部)
     * @param recursive         是否递归查找，false：模拟文件夹结构查找
     * @param fileName          需要查询的文件名
     * @return Map<String, Map> 以文件名为key,文件的信息（包括版本）为值
     */
    public Map<String, Map> listAllBucketsObjects(String excludeBucketName, String prefix, String fileName, boolean recursive) throws Exception {
        //多线程的原子性（按序执行），非阻塞保证原子性
        AtomicReference<HashMap<String, Map>> tempMap = new AtomicReference<>(new HashMap());

        minioClient.listBuckets().forEach(bucket -> {
            if (bucket.name().indexOf(excludeBucketName) > 0) {
                return;//跳出本次循环
            }
            Iterable<io.minio.Result<Item>> result = minioClient.listObjects(ListObjectsArgs.builder().bucket(bucket.name()).prefix(prefix).startAfter(fileName).recursive(recursive).includeVersions(true).build());

            result.forEach(itemResult -> {
                try {
                    Item item = itemResult.get();
                    //将实体转换为Map对象，Item为内部封装没有set方法
                    Map entityMap = new HashMap();
                    entityMap.put("bucketName", bucket.name());//存储桶名称
                    entityMap.put("objectName", item.objectName());//文件名称
                    entityMap.put("lastModified", item.lastModified());//最好修改时间
                    entityMap.put("size", item.size());//文件大小
                    entityMap.put("isLasted", item.isLatest());//是否为最好修改的版本
//                System.out.println(item.versionId().equals("null"));
                    entityMap.put("versionId", !item.versionId().equals("null") ? Arrays.asList(item.versionId().toString().split(",")) : new ArrayList<>());//当前版本的ID
                    entityMap.put("isDir", item.isDir());//是否为目录
                    //如果key已存在tempMap中，则融合版本
                    if (tempMap.get().containsKey(item.objectName())) {
                        List<String> versionIds = (tempMap.get().get(item.objectName()) != null || !"".equals(tempMap.get().get(item.objectName()))) ? new ArrayList((List) tempMap.get().get(item.objectName()).get("versionId")) : new ArrayList<>();
                        versionIds.add(item.versionId());
                        entityMap.put("versionId", versionIds);
                    }
                    tempMap.get().put(item.objectName(), entityMap);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        });

        return tempMap.get();
    }

    /**
     * 获取路径下文件列表
     *
     * @param bucketName 存储桶
     * @param prefix     文件名称
     * @param recursive  是否递归查找，false：模拟文件夹结构查找
     * @return 二进制流
     */
    public Iterable<io.minio.Result<Item>> listObjectsBin(String bucketName, String prefix, boolean recursive) {
        return minioClient.listObjects(ListObjectsArgs.builder().bucket(bucketName).prefix(prefix).recursive(recursive).build());
    }

    /**
     * @return io.minio.messages.Tags || created at 2023/7/7 14:59
     * @author LQ
     * @Describe 获取对象的标签信息
     * @params [bucketName, objectName]
     */
    public Tags getObjectTags(String bucketName, String objectName) throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, ErrorResponseException {
        return minioClient.getObjectTags(GetObjectTagsArgs.builder().bucket(bucketName).object(objectName).build());
    }

    /**
     * @return void || created at 2023/7/7 14:29
     * @author LQ
     * @Describe 设置对象的标签信息
     * @params [bucketName, tags]
     */
    public void setObjectTags(String bucketName, HashMap<String, String> tags) throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, ErrorResponseException {
        minioClient.setObjectTags(SetObjectTagsArgs.builder().tags(Tags.newObjectTags(tags)).build());
    }

    /**
     * @return void || created at 2023/7/7 14:36
     * @author LQ
     * @Describe 删除对象的标签信息
     * @params [bucketName, objectName]
     */
    public void deleteObjectTags(String bucketName, String objectName) throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, ErrorResponseException {
        minioClient.deleteObjectTags(DeleteObjectTagsArgs.builder().bucket(bucketName).object(objectName).build());
    }

    /**
     * 使用MultipartFile进行文件上传
     *
     * @param bucketName  存储桶
     * @param file        文件名
     * @param objectName  对象名
     * @param contentType 类型
     * @return
     * @throws Exception
     */
    public ObjectWriteResponse uploadFile(String bucketName, MultipartFile file, String objectName, String contentType) throws Exception {
        InputStream inputStream = file.getInputStream();
        return minioClient.putObject(PutObjectArgs.builder().bucket(bucketName).object(objectName).contentType(contentType).stream(inputStream, inputStream.available(), -1).build());
    }

    /**
     * 上传本地文件
     *
     * @param bucketName 存储桶
     * @param objectName 对象名称
     * @param fileName   本地文件路径
     */
    public ObjectWriteResponse uploadFile(String bucketName, String objectName, String fileName) throws Exception {
        return minioClient.uploadObject(UploadObjectArgs.builder().bucket(bucketName).object(objectName).filename(fileName).build());
    }

    /**
     * 通过流上传文件
     *
     * @param bucketName  存储桶
     * @param objectName  文件对象
     * @param inputStream 文件流
     */
    public ObjectWriteResponse uploadFile(String bucketName, String objectName, InputStream inputStream) throws Exception {
        return minioClient.putObject(PutObjectArgs.builder().bucket(bucketName).object(objectName).stream(inputStream, inputStream.available(), -1).build());
    }

    /**
     * @return io.minio.ObjectWriteResponse || created at 2023/7/6 15:49
     * @author LQ
     * @Describe 批量上传文件
     * @params [bucketName, objects, isCompress] 存储桶,对象集合,是否压缩
     */
    public ObjectWriteResponse uploadSnowballObjects(String bucketName, Iterable<SnowballObject> objects, boolean isCompress) throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, ErrorResponseException {
        return minioClient.uploadSnowballObjects(UploadSnowballObjectsArgs.builder().bucket(bucketName).objects(objects).compression(isCompress).build());
    }

    /**
     * 创建文件夹或目录
     *
     * @param bucketName 存储桶
     * @param objectName 目录路径
     */
    public ObjectWriteResponse createDir(String bucketName, String objectName) throws Exception {
        return minioClient.putObject(PutObjectArgs.builder().bucket(bucketName).object(objectName).stream(new ByteArrayInputStream(new byte[]{}), 0, -1).build());
    }

    /**
     * 获取文件信息, 如果抛出异常则说明文件不存在
     *
     * @param bucketName 存储桶
     * @param objectName 文件名称
     */
    public String getFileStatusInfo(String bucketName, String objectName) throws Exception {
        return minioClient.statObject(StatObjectArgs.builder().bucket(bucketName).object(objectName).build()).toString();
    }

    /**
     * 获取文件信息, 如果抛出异常则说明文件不存在
     *
     * @param bucketName 存储桶
     * @param objectName 文件名称
     * @param versionId  文件版本ID
     */
    public String getFileStatusInfo(String bucketName, String objectName, String versionId) throws Exception {
        StatObjectArgs.Builder builder = StatObjectArgs.builder().bucket(bucketName).object(objectName);
        //版本ID未指定则默认查询最新版本的对象
        if (StrUtil.isNotEmpty(versionId)) {
            builder.versionId(versionId);
        }
        return minioClient.statObject(builder.build()).toString();
    }


    /**
     * 拷贝文件
     *
     * @param bucketName    存储桶
     * @param objectName    文件名
     * @param srcBucketName 目标存储桶
     * @param srcObjectName 目标文件名
     */
    public boolean copyFile(String bucketName, String objectName, String srcBucketName, String srcObjectName, boolean isDir) throws Exception {
        //如果为文件目录
        if (isDir) {
            //递归获取全文件
            Map<String, Map> objs = listObjects(bucketName, "", true);
            AtomicBoolean flag = new AtomicBoolean(true);
            for (String key : objs.keySet()) {
                Map tmp = objs.get(key);
                List<String> versions = (List<String>) tmp.get("versionId");
                if (versions.size() > 1) {
                    versions.forEach(objV -> {
                        try {
                            minioClient.copyObject(CopyObjectArgs.builder().source(CopySource.builder().bucket(bucketName).object(objectName).versionId(objV).build()).bucket(srcBucketName).object(srcObjectName + "/" + tmp.get("objectName").toString().split(objectName + "/")[1])//把原来的路径拼接成新的
                                    .build());
                        } catch (Exception e) {
                            flag.getAndSet(false);
                            e.printStackTrace();
                        }
                    });
                } else {
                    minioClient.copyObject(CopyObjectArgs.builder().source(CopySource.builder().bucket(bucketName).object(objectName).build()).bucket(srcBucketName).object(srcObjectName + "/" + tmp.get("objectName").toString().split(objectName + "/")[1])//把原来的路径拼接成新的
                            .build());
                }
            }
            return flag.get();
        } else {
            minioClient.copyObject(CopyObjectArgs.builder().source(CopySource.builder().bucket(bucketName).object(objectName).build()).bucket(srcBucketName).object(srcObjectName).build());
        }
        return true;
    }

    /**
     * 迭代复制指定路径下的所有文件/目录
     *
     * @param bucketName  源存储桶
     * @param tBucketName 目标存储桶
     * @param prefix      路径前缀
     */
    public boolean iterableCopyOfMinIoPath(String bucketName, String tBucketName, String prefix) {
        try {
            if (minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build())) {
                Iterable<io.minio.Result<Item>> itemLists = minioClient.listObjects(ListObjectsArgs.builder().bucket(bucketName).prefix(prefix).recursive(true).build());
                for (io.minio.Result<Item> result : itemLists) {
                    Item item = result.get();
                    //获取源
                    InputStream inputStream = minioClient.getObject(GetObjectArgs.builder().bucket(bucketName).object(item.objectName()).build());
                    //存入新的bucket
                    minioClient.putObject(PutObjectArgs.builder().bucket(tBucketName).object(item.objectName()).stream(inputStream, item.size(), -1).build());

                }
            } else {
                throw new Exception("源存储桶不存在，请检查！");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    /**
     * 删除文件
     *
     * @param bucketName 存储桶
     * @param objectName 文件名称
     */
    public void removeFile(String bucketName, String objectName) throws Exception {
//        VersioningConfiguration delVersion=new VersioningConfiguration(VersioningConfiguration.Status.SUSPENDED,true);
//        minioClient.setBucketVersioning(SetBucketVersioningArgs.builder().bucket(bucketName).config(delVersion).build());
        minioClient.removeObject(RemoveObjectArgs.builder().bucket(bucketName).object(objectName).build());
//        VersioningConfiguration enabledVersion=new VersioningConfiguration(VersioningConfiguration.Status.ENABLED,true);
//        minioClient.setBucketVersioning(SetBucketVersioningArgs.builder().bucket(bucketName).config(enabledVersion).build());

    }

    /**
     * 批量删除文件
     *
     * @param bucketName 存储桶
     * @param keys       需要删除的文件列表
     * @return
     */
    public void removeFiles(String bucketName, List<String> keys) throws Exception {
        List<DeleteObject> objects = new LinkedList<>();
        for (String s : keys) {
            objects.add(new DeleteObject(s));
            removeFile(bucketName, s);
        }
    }

    /**
     * 获取文件外链
     *
     * @param bucketName 存储桶
     * @param objectName 文件名
     * @param expires    过期时间 <=7 秒 （外链有效时间（单位：秒））
     * @return url
     * @throws Exception
     */
    public String getPresignedObjectUrl(String bucketName, String objectName, Integer expires) throws Exception {
        GetPresignedObjectUrlArgs args = GetPresignedObjectUrlArgs.builder().expiry(expires).bucket(bucketName).object(objectName).build();
        return minioClient.getPresignedObjectUrl(args);
    }

    /**
     * 获得文件外链
     *
     * @param bucketName
     * @param objectName
     * @return url
     * @throws Exception
     */
    public String getPresignedObjectUrl(String bucketName, String objectName) throws Exception {
        GetPresignedObjectUrlArgs args = GetPresignedObjectUrlArgs.builder().bucket(bucketName).object(objectName).method(Method.GET).build();
        return minioClient.getPresignedObjectUrl(args);
    }

    /**
     * 将URLDecoder编码转成UTF8
     *
     * @param str
     * @return
     * @throws UnsupportedEncodingException
     */
    public String getUtf8ByURLDecoder(String str) throws UnsupportedEncodingException {
        String url = str.replaceAll("%(?![0-9a-fA-F]{2})", "%25");
        return URLDecoder.decode(url, "UTF-8");
    }


    /******************************  Operate Files End  ******************************/

    /*
     * 描述：添加用户
     * accesssKey:登录账号
     * secretKey:密码
     * status:账号状态（一般未enbale/disable）
     * policyName:策略权限（只读、只写或读写等）
     * memberOf：属于哪些分组
     */
    public void addUser(String accessKey, String status, String secretKey, String policyName, List<String> memberOf) throws InvalidCipherTextException, NoSuchAlgorithmException, InvalidKeyException, IOException {
        //添加账号
        minioAdminClient.addUser(accessKey, UserInfo.Status.fromString(status), secretKey, policyName, memberOf);
        //设置策略
        minioAdminClient.setPolicy(accessKey, false, policyName);
        List<String> members = new ArrayList<>();
        //设置分组
        members.add(accessKey);
        for (String group : memberOf) {
            minioAdminClient.addUpdateGroup(group, Status.ENABLED, members, false);
        }
    }

    /*
     * 描述：获取当前所有用户列表信息
     */
    public Map<String, UserInfo> userList() throws InvalidCipherTextException, NoSuchAlgorithmException, InvalidKeyException, IOException {
        return minioAdminClient.listUsers();
    }

    /*
     * 描述：根据accessKey获取当前用户信息
     */
    public UserInfo userInfo(String accessKey) throws InvalidCipherTextException, NoSuchAlgorithmException, InvalidKeyException, IOException {
        return minioAdminClient.getUserInfo(accessKey);
    }

    /*
     * 描述：删除用户
     */
    public void delUser(String accessKey) throws InvalidCipherTextException, NoSuchAlgorithmException, InvalidKeyException, IOException {
        minioAdminClient.deleteUser(accessKey);
    }

    /*
     * 描述：获取策略的列表
     */
    public Map<String, String> listCannedPolicies() throws NoSuchAlgorithmException, InvalidKeyException, IOException {
        return minioAdminClient.listCannedPolicies();
    }

    /*
     * 描述：设置策略信息（权限：读、写、读写或管理员等）
     */
    public void setPolicy(String userOrGroupName, boolean isGroup, String policyName) throws NoSuchAlgorithmException, InvalidKeyException, IOException {
        minioAdminClient.setPolicy(userOrGroupName, isGroup, policyName);
    }

    /*
     * 描述：新增或修改、删除用户分组
     */
    public void addUpdateGroup(String group, Status status, List<String> members, boolean isRemove) throws NoSuchAlgorithmException, InvalidKeyException, IOException {
        minioAdminClient.addUpdateGroup(group, status, members, isRemove);
    }

    /*
     * 描述：根据分组名称获取分组信息
     */
    public GroupInfo getGroupInfo(String group) throws NoSuchAlgorithmException, InvalidKeyException, IOException {
        return minioAdminClient.getGroupInfo(group);
    }

    /*
     * 描述：获取所有的分组列表
     */
    public List<String> listGroup() throws NoSuchAlgorithmException, InvalidKeyException, IOException {
        return minioAdminClient.listGroups();
    }

    /*
     * 描述：移除/删除分组
     */
    public void removeGroup(String group) throws NoSuchAlgorithmException, InvalidKeyException, IOException {
        minioAdminClient.removeGroup(group);
    }

}