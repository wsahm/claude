package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.api.MomDevelopmentApi;
import com.sunsheen.mom.design.pojo.dto.CustomMultipartFile;
import com.sunsheen.mom.design.pojo.dto.MomDevTreeNode;
import com.sunsheen.mom.design.pojo.dto.PageDesignInfoDto;
import com.sunsheen.mom.design.pojo.dto.RecommendRequest;
import com.sunsheen.mom.design.pojo.entity.PageDesignPL;
import com.sunsheen.mom.design.pojo.entity.PageDesignSA;
import com.sunsheen.mom.design.pojo.entity.PageDesignView;
import com.sunsheen.mom.design.pojo.entity.Recommend;
import com.sunsheen.mom.design.repository.PageDesignPLRepository;
import com.sunsheen.mom.design.repository.PageDesignSARepository;
import com.sunsheen.mom.design.repository.PageDesignViewRepository;
import com.sunsheen.mom.design.repository.RecommendRepository;
import com.sunsheen.mom.design.service.PageDesignService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class PageDesignServiceImpl implements PageDesignService {
    @Resource
    MomDevelopmentApi momDevelopmentApi;
    @Resource
    RecommendRepository recommendRepository;
    @Autowired
    private PageDesignViewRepository pageDesignViewRepository;
    @Autowired
    private PageDesignPLRepository pageDesignPLRepository;
    @Autowired
    private PageDesignSARepository pageDesignSARepository;

    @Override
    public Restful getRecommandList() {
        Recommend recommend = recommendRepository.findById("1").orElse(null);
        String content = recommend.getContent();
        // 将字符串转换为 MultipartFile
        MultipartFile file = new CustomMultipartFile(
                "file",
                "data.json",
                "application/json",
                content.getBytes(StandardCharsets.UTF_8)
        );
        ResponseEntity<Restful<List<MomDevTreeNode>>> recommend1 = momDevelopmentApi.getRecommend(file);
        List<MomDevTreeNode> data = recommend1.getBody().getData();
        return Restful.builder().data(data).build();
    }

    @Override
    public Restful getContent(RecommendRequest recommendRequest) {
        try {
            // 确保 resourceCode 不为 null
            if (recommendRequest.getResourceCode() == null) {
                recommendRequest.setResourceCode(new ArrayList<>());
            }
            
            List<RecommendRequest> requestList = new ArrayList<>();
            requestList.add(recommendRequest);
            // 获取压缩包数据
            RecommendRequest[] requestArray = requestList.toArray(new RecommendRequest[0]);
            ResponseEntity<byte[]> aPackage = momDevelopmentApi.getPackage(requestArray);

            if (aPackage.getBody() != null) {
                // 创建临时文件
                File tempZipFile = File.createTempFile("package-", ".zip");

                // 将字节数组写入临时文件
                try (FileOutputStream fos = new FileOutputStream(tempZipFile)) {
                    fos.write(aPackage.getBody());
                }

                // 创建解压目标目录
                File extractDir = new File(tempZipFile.getParentFile(), "extracted-" + System.currentTimeMillis());
                extractDir.mkdirs();

                // 解压文件
                unzipFile(tempZipFile, extractDir);

                // 读取所有 .info 文件内容
                List<PageDesignInfoDto> jsonContents = readInfoFiles(extractDir);

                // 清理临时文件
                tempZipFile.delete();

                // 返回内容列表
                return Restful.builder().data(jsonContents).build();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Restful.builder().msg("处理压缩包失败: " + e.getMessage()).build();
        }
        return Restful.builder().msg("未获取到有效数据").build();
    }

    private void unzipFile(File zipFile, File destDir) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))) {
            ZipEntry zipEntry;
            while ((zipEntry = zis.getNextEntry()) != null) {
                File newFile = new File(destDir, zipEntry.getName());
                // 防止路径遍历漏洞
                if (!newFile.toPath().normalize().startsWith(destDir.toPath().normalize())) {
                    throw new IOException("Bad zip entry: " + zipEntry.getName());
                }
                if (zipEntry.isDirectory()) {
                    newFile.mkdirs();
                } else {
                    // 确保父目录存在
                    new File(newFile.getParent()).mkdirs();
                    // 写入文件
                    try (FileOutputStream fos = new FileOutputStream(newFile)) {
                        byte[] buffer = new byte[1024];
                        int len;
                        while ((len = zis.read(buffer)) > 0) {
                            fos.write(buffer, 0, len);
                        }
                    }
                }
                zis.closeEntry();
            }
        }
    }

    private List<PageDesignInfoDto> readInfoFiles(File extractDir) throws IOException {
        List<PageDesignInfoDto> jsonContents = new ArrayList<>();
        // 递归查找所有 .info 文件
        findAndReadInfoFiles(extractDir, jsonContents);
        return jsonContents;
    }

    private void findAndReadInfoFiles(File directory, List<PageDesignInfoDto> jsonContents) throws IOException {
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    findAndReadInfoFiles(file, jsonContents);
                } else if (file.getName().endsWith(".info")) {
                    String content = readFileContent(file);
                    String name = file.getName();

                    // 文件名截取
                    int firstDotIndex = name.indexOf(".");
                    if (firstDotIndex != -1) {
                        int secondDotIndex = name.indexOf(".", firstDotIndex + 1);
                        if (secondDotIndex != -1) {
                            name = name.substring(0, secondDotIndex);
                        }
                    }
                    jsonContents.add(new PageDesignInfoDto(name,content));
                }
            }
        }
    }

    private String readFileContent(File file) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line);
            }
        }
        return content.toString();
    }


    @Override
    public PageDesignView getView(String itemId) {
        return pageDesignViewRepository.findByItemId(itemId);
    }

    @Override
    public Restful saveView(PageDesignView pageDesignView) {
        pageDesignViewRepository.save(pageDesignView);
        return Restful.builder().msg("保存成功").build();
    }

    @Override
    public Restful getPL(String itemId) {
        PageDesignPL pageDesignPL = pageDesignPLRepository.findByItemId(itemId);
        return Restful.builder().data(pageDesignPL).build();
    }

    @Override
    public Restful savePL(PageDesignPL pageDesignPL) {
        pageDesignPLRepository.save(pageDesignPL);
        return Restful.builder().msg("保存成功").build();
    }

    @Override
    public Restful getSA(String itemId) {
        PageDesignSA pageDesignSA = pageDesignSARepository.findByItemId(itemId);
        return Restful.builder().data(pageDesignSA).build();
    }

    @Override
    public Restful saveSA(PageDesignSA pageDesignSA) {
        pageDesignSARepository.save(pageDesignSA);
        return Restful.builder().msg("保存成功").build();
    }

}
