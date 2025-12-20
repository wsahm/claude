package com.sunsheen.mom.generate.service.impl;


import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.IconDto;
import com.sunsheen.mom.generate.pojo.vo.FindFileKeyVo;
import com.sunsheen.mom.generate.pojo.vo.UploadFileVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.FileServerService;

import cn.hutool.core.util.StrUtil;


@Service
public class FileServerServiceImpl implements FileServerService {

    private final Logger logger = LoggerFactory.getLogger(FileServerServiceImpl.class);

    private final GlobalProperties globalProperties;

    private final ServerProperties serverProperties;

    private final String rootPath;

    public FileServerServiceImpl(GlobalProperties GlobalProperties, ServerProperties serverProperties) {
        this.globalProperties = GlobalProperties;
        this.serverProperties = serverProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    public Restful upload(String bucket, MultipartFile file) {
        if (StrUtil.isEmpty(bucket)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("参数bucket为空").build();
        }
        if (Objects.isNull(file)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("上传文件为空").build();
        }
        String storePath = globalProperties.getFileServer().getStorePath(bucket);
        UploadFileVo uploadFileVo = saveFile(storePath, file);
        if (uploadFileVo == null) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("文件上传出错").build();
        }
        return Restful.builder().msg("上传文件成功").data(uploadFileVo).build();
    }

    public Restful getFileByFileKey(String bucket, String fileKey) {
        if (StrUtil.isEmpty(bucket)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("参数bucket为空").build();
        }
        if (StrUtil.isEmpty(fileKey)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("fileKey为空").build();
        }
        String storePath = globalProperties.getFileServer().getStorePath(bucket);
        File file = new File(storePath, fileKey);
        if (!file.isFile() || !file.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("[fileKey]没有此文件").build();
        }
        // 不能这样写，这样会造成windows下地址错误，如：http://192.168.5.31:8081/project-manager2/file/\default-project-icon\default.png
        // String fileUrl = Paths.find(globalProperties.getFileServer().getEndpointHostUrl(), bucket, fileKey).toString();
        String fileUrl = globalProperties.getFileServer().getEndpointHostUrl() + bucket + "/" + fileKey;
        FindFileKeyVo findFileKeyVo = new FindFileKeyVo();
        findFileKeyVo.setTimestamp(System.currentTimeMillis());
        findFileKeyVo.setFileUrl(fileUrl);
        findFileKeyVo.setFileKey(fileKey);
        return Restful.builder().data(findFileKeyVo).msg("获取文件Url成功").build();
    }

    @Override
    public Restful upload(String projectName, String bucket, MultipartFile file) {
        if (StrUtil.isEmpty(projectName)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("参数projectName为空").build();
        }
        if (StrUtil.isEmpty(bucket)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("参数bucket为空").build();
        }
        if (Objects.isNull(file)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("上传文件为空").build();
        }
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        String local = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, bucket).toString();
        UploadFileVo uploadFileVo = saveFile(local, file);
        if (uploadFileVo == null) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("文件上传出错").build();
        }
        return Restful.builder().msg("上传文件成功").data(uploadFileVo).build();
    }

    @Override
    public Restful<UploadFileVo> upload(String projectName, String bucket, File file) {
        if (StrUtil.isEmpty(projectName)) {
            return Restful.error("参数projectName为空");
        }
        if (StrUtil.isEmpty(bucket)) {
            return Restful.error("参数bucket为空");
        }
        if (Objects.isNull(file)) {
            return Restful.error("上传文件为空");
        }
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        String local = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, bucket).toString();
        UploadFileVo uploadFileVo = saveFile(local, file);
        if (uploadFileVo == null) {
            return Restful.error("文件上传出错");
        }
        return Restful.okWithData(uploadFileVo);
    }

    private UploadFileVo saveFile(String local, File file) {
        try {
            File folder = Paths.get(local).toFile();
            if (!folder.exists() || !folder.isDirectory()) {
                if (folder.mkdirs()) {
                    logger.info(folder + " folder created successfully");
                }
            }
            String suffix = getSuffix(file.getName());
            String randomName = UUID.randomUUID().toString().replaceAll("\\-", "");
            File localFile = new File(local, randomName.concat(suffix));
            // copy file的内容到localFile
            FileUtil.copy(file, localFile, true);
            UploadFileVo uploadFileVo = new UploadFileVo();
            uploadFileVo.setFileKey(localFile.getName());
            uploadFileVo.setFileSize(localFile.length());
            uploadFileVo.setTimestamp(System.currentTimeMillis());
            return uploadFileVo;
        } catch (Exception ex) {
            logger.error("上传文件出错", ex);
            return null;
        }
    }

    @Override
    public Restful getFileByFileKey(String projectName, String bucket, String fileKey) {
        if (StrUtil.isEmpty(projectName)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("projectName为空").build();
        }
        if (StrUtil.isEmpty(bucket)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("bucket为空").build();
        }
        if (StrUtil.isEmpty(fileKey)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("fileKey为空").build();
        }
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        String local = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, bucket).toString();
        File file = new File(local, fileKey);
        if (!file.isFile() || !file.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("没有[" + fileKey + "]此文件").build();
        }
//        String fileUrl = Paths.get(globalProperties.getFileServer().getEndpointHostUrl(), projectName, bucket, fileKey).toString();
        String fileUrl  = globalProperties.getFileServer().getEndpointHostUrl() + projectName + "/" + bucket + "/" + fileKey;
        FindFileKeyVo findFileKeyVo = new FindFileKeyVo();
        findFileKeyVo.setTimestamp(System.currentTimeMillis());
        findFileKeyVo.setFileUrl(fileUrl);
        findFileKeyVo.setFileKey(fileKey);
        return Restful.builder().data(findFileKeyVo).msg("获取文件Url成功").build();
    }

    @Override
    public Restful delProjectFileContent(String projectName, String bucket, String fileKey) {
        if (StrUtil.isEmpty(projectName)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("projectName为空").build();
        }
        if (StrUtil.isEmpty(bucket)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("bucket为空").build();
        }
        if (StrUtil.isEmpty(fileKey)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("fileKey为空").build();
        }
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        String local = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, bucket).toString();
        File file = new File(local, fileKey);
        if (!file.isFile() || !file.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("没有[" + fileKey + "]此文件").build();
        }
        FileUtil.del(file);
        return Restful.builder().msg("文件[" + fileKey + "]删除成功").build();
    }

    @Override
    public Restful findBucketFileInfo(String projectName, String bucket) {
        if (StrUtil.isEmpty(projectName)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("projectName为空").build();
        }
        if (StrUtil.isEmpty(bucket)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("bucket为空").build();
        }
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        File localBucket = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, bucket).toFile();
        if (!localBucket.isDirectory() || !localBucket.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("没有[" + bucket + "]此文件桶").build();
        }
        List<FindFileKeyVo> findFileKeyVos = new ArrayList<>();
        File[] files = FileUtil.ls(localBucket.toPath());
        for (File file : files) {
            String name = file.getName();
            String fileUrl = globalProperties.getFileServer().getEndpointHostUrl() + projectName + "/" + bucket + "/" + name;
            FindFileKeyVo findFileKeyVo = new FindFileKeyVo();
            findFileKeyVo.setTimestamp(System.currentTimeMillis());
            findFileKeyVo.setFileUrl(fileUrl);
            findFileKeyVos.add(findFileKeyVo);
            findFileKeyVo.setFileKey(name);
        }
        return Restful.builder().count(findFileKeyVos.size()).data(findFileKeyVos).build();
    }

    @Override
    public Restful<File> getProjectFileContent(String projectName, String bucket, String fileKey) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        String local = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, bucket).toString();
        File file = new File(local, fileKey);
        return Restful.<File>builder().data(file).build();
    }

    @Override
    public Restful<List<IconDto>> getDefaultFiles() {
        String baseUrl = globalProperties.getFileServer().getEndpointHostUrl();
        String iconLibraryPath = globalProperties.getFileServer().getStorePath(ProjectConstants.ICON_DEFAULT);
        File folder = new File(iconLibraryPath);
        String[] iconNames = folder.list();
        if (iconNames == null || iconNames.length == 0) {
            return Restful.<List<IconDto>>builder().code(Restful.CODE_ERROR).msg("不存在默认图标库").build();
        }
        List<IconDto> result = new ArrayList<>();
        //Map<String, Object> result = new HashMap<>();
        List<String> urlList = new ArrayList<>();
        for (String iconName : iconNames) {

            String url = baseUrl.concat(ProjectConstants.ICON_DEFAULT).concat("/").concat(iconName);
            IconDto iconDto = new IconDto(ProjectConstants.ICON_DEFAULT + "/" + iconName, url);
            // 默认图标名
            if (iconName.contains(ProjectConstants.DEFAULT_ICON_NAME)) {
                iconDto.setDefaultIcon(true);
            }
            result.add(iconDto);
        }
        return Restful.<List<IconDto>>builder().code(Restful.CODE_OK).data(result).msg("获取默认图标库成功").build();
    }

    /**
     * 保存文件
     *
     * @param local 前缀路径
     * @param file  文件本体
     * @return
     */
    private UploadFileVo saveFile(String local, MultipartFile file) {
        try {
            File folder = Paths.get(local).toFile();
            if (!folder.exists() || !folder.isDirectory()) {
                if (folder.mkdirs()) {
                    logger.info(folder + " folder created successfully");
                }
            }
            String suffix = getSuffix(file.getOriginalFilename());
            String randomName = UUID.randomUUID().toString().replaceAll("\\-", "");
            File localFile = new File(local, randomName.concat(suffix));
            file.transferTo(localFile);
            UploadFileVo uploadFileVo = new UploadFileVo();
            uploadFileVo.setFileKey(localFile.getName());
            uploadFileVo.setFileSize(localFile.length());
            uploadFileVo.setTimestamp(System.currentTimeMillis());
            return uploadFileVo;
        } catch (IOException ex) {
            logger.error("上传文件出错", ex);
            return null;
        }
    }

    /**
     * 获取前缀
     *
     * @param fileName 文件名
     * @return
     */
    private String getSuffix(String fileName) {
        String suffix = "";
        if (StringUtils.hasText(fileName)) {
            int index = fileName.lastIndexOf(".");
            suffix = fileName.substring(index);
        }
        return suffix;
    }

}
