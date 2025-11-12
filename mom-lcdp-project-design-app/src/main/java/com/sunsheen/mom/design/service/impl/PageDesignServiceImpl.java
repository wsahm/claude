package com.sunsheen.mom.design.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.DesignDataDto;
import com.sunsheen.mom.common.utils.RecommendUtils;
import com.sunsheen.mom.design.api.MomDevelopmentApi;
import com.sunsheen.mom.design.util.DevelopmentPlatformDataBuilder;
import com.sunsheen.mom.design.pojo.dto.*;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.repository.PageDesignPLRepository;
import com.sunsheen.mom.design.repository.PageDesignSARepository;
import com.sunsheen.mom.design.repository.PageDesignViewRepository;
import com.sunsheen.mom.design.repository.RecommendRepository;
import com.sunsheen.mom.design.service.PageDesignService;
import jakarta.annotation.Resource;
import org.apache.commons.text.similarity.FuzzyScore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

@Service
public class PageDesignServiceImpl implements PageDesignService {
    @Resource
    MomDevelopmentApi momDevelopmentApi;
    @Resource
    RecommendRepository recommendRepository;
    @Resource
    private PageDesignViewRepository pageDesignViewRepository;
    @Resource
    private PageDesignPLRepository pageDesignPLRepository;
    @Resource
    private PageDesignSARepository pageDesignSARepository;
    @Resource
    private DevelopmentPlatformDataBuilder developmentPlatformDataBuilder;
    @Resource
    private ObjectMapper objectMapper;
    @Resource
    private freemarker.template.Configuration freemarkerConfig;

    @Override
    public Restful getRecommandList(String projectId, String name, String type) {
        Recommend recommend = recommendRepository.findByProjectId(projectId);
        if (recommend == null) recommend = recommendRepository.findByProjectId(String.valueOf(2054341586));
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

        // 根据type提取对应节点
        List<MomDevTreeNode> result = new ArrayList<>();
        if (type != null && !type.isEmpty()) {
            for (MomDevTreeNode node : data) {
                String projectName = node.getCode();
                result.addAll(extractNodesByType(node, type.toUpperCase(),projectName,name));
            }
        }

        result = result.stream().sorted(Comparator.comparing(MomDevTreeNode::getScore).reversed()).toList();

        return Restful.builder().data(result).build();
    }

    /**
     * 根据类型提取节点
     * @param node 树节点
     * @param type 节点类型 PG/PL/SA
     * @return 匹配的节点列表
     */
    private List<MomDevTreeNode> extractNodesByType(MomDevTreeNode node, String type,String prjectName,String inputName) {
        List<MomDevTreeNode> result = new ArrayList<>();

        if (node == null) return result;

        // 检查当前节点是否匹配类型
        if (isNodeTypeMatch(node, type)) {
            node.setProjectName(prjectName);
            double score = RecommendUtils.calculateSimilarity(inputName, node.getName(), new FuzzyScore(Locale.getDefault()));
            if (score > 0){
                node.setScore(score);
                result.add(node);
            }
        }

        // 递归检查子节点
        if (node.getChildren() != null) {
            for (MomDevTreeNode child : node.getChildren()) {
                result.addAll(extractNodesByType(child, type,prjectName,inputName));
            }
        }

        return result;
    }

    /**
     * 判断节点类型是否匹配
     * @param node 节点
     * @param type 类型 PG/PL/SA
     * @return 是否匹配
     */
    private boolean isNodeTypeMatch(MomDevTreeNode node, String type) {
        if (node.getCode() == null) return false;

        switch (type) {
            case "PG":
                return node.getCode().startsWith("PG.");
            case "PL":
                return node.getCode().startsWith("PL.");
            case "SA":
                return node.getCode().startsWith("SA.");
            default:
                return false;
        }
    }

    /**
     * 根据名称过滤节点
     * @param nodes 节点列表
     * @param name 过滤名称
     * @return 过滤后的节点列表
     */
    private List<MomDevTreeNode> filterNodesByName(List<MomDevTreeNode> nodes, String name) {
        List<MomDevTreeNode> filteredNodes = new ArrayList<>();

        for (MomDevTreeNode node : nodes) {
            if (containsAnyCharInSubtree(node, name)) {
                filteredNodes.add(node);
            }
        }

        return filteredNodes;
    }


    /**
     * 过滤第二层节点
     */
    private List<MomDevTreeNode> filterSecondLevelNodes(List<MomDevTreeNode> nodes, String name) {
        if (nodes == null || name == null) return nodes;

        List<MomDevTreeNode> filteredNodes = new ArrayList<>();

        for (MomDevTreeNode node : nodes) {
            // 检查第二层节点及其子节点是否包含name中的任何字
            if (containsAnyCharInSubtree(node, name)) {
                // 如果包含，保留该节点
                filteredNodes.add(node);
            }
            // 如果不包含，则跳过（相当于移除）
        }

        return filteredNodes;
    }

    /**
     * 递归 检查节点及其子节点中是否包含指定字符串中的任何字
     */
    private boolean containsAnyCharInSubtree(MomDevTreeNode node, String searchStr) {
        if (node == null || searchStr == null) return false;

        // 检查当前节点名称是否包含searchStr中的任何字
        if (containsAnyChar(node.getName(), searchStr)) {
            return true;
        }

        // 递归检查子节点
        if (node.getChildren() != null) {
            for (MomDevTreeNode child : node.getChildren()) {
                if (containsAnyCharInSubtree(child, searchStr)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * 检查字符串是否包含目标字符串中的任何字
     */
    private boolean containsAnyChar(String text, String target) {
        if (text == null || target == null) return false;

        for (int i = 0; i < target.length(); i++) {
            if (text.contains(String.valueOf(target.charAt(i)))) {
                return true;
            }
        }

        return false;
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
    public PageDesignView getView(String UseCaseDiagramId) {
        return pageDesignViewRepository.findByUseCaseDiagramId(UseCaseDiagramId);
    }

    @Override
    public Restful saveView(PageDesignView pageDesignView) {
        PageDesignView save;
        PageDesignView byItemId = pageDesignViewRepository.findByUseCaseDiagramId(pageDesignView.getUseCaseDiagramId());
        if (byItemId != null){
            pageDesignView.setId(byItemId.getId());
            String content = generateMetadata(pageDesignView);
            pageDesignView.setContent(content);
            save = pageDesignViewRepository.save(pageDesignView);
        }else {
            pageDesignView.setContent(generateMetadata(pageDesignView));
            save =pageDesignViewRepository.save(pageDesignView);
        }
        return Restful.builder().data(save).msg("保存成功").build();
    }

    @Override
    public Restful getPL(String id) {
        PageDesignPL pageDesignPL = pageDesignPLRepository.findById(id).orElse(null);
        if (pageDesignPL!=null&&pageDesignPL.getContent() == null) return Restful.builder().data(null).build();
        return Restful.builder().data(pageDesignPL).build();
    }

    @Override
    public Restful savePL(PageDesignPL pageDesignPL) {
        PageDesignPL save;
        PageDesignPL byItemId = pageDesignPLRepository.findByItemId(pageDesignPL.getItemId());
        if (byItemId != null){
            pageDesignPL.setId(byItemId.getId());
            if (pageDesignPL.getContent()!=null) pageDesignPL.setContent(generateMetadata(pageDesignPL));
            save = pageDesignPLRepository.save(pageDesignPL);
        }else {
            if (pageDesignPL.getContent()!=null) pageDesignPL.setContent(generateMetadata(pageDesignPL));
            save =pageDesignPLRepository.save(pageDesignPL);
        }
        return Restful.builder().data(save).msg("保存成功").build();

    }

    @Override
    public Restful getSA(String id) {
        PageDesignSA pageDesignSA = pageDesignSARepository.findById(id).orElse(null);
        if (pageDesignSA!=null&&pageDesignSA.getContent() == null) return Restful.builder().data(null).build();
        return Restful.builder().data(pageDesignSA).build();
    }

    @Override
    public Restful saveSA(PageDesignSA pageDesignSA) {
        PageDesignSA save;
        PageDesignSA byItemId = pageDesignSARepository.findByItemId(pageDesignSA.getItemId());
        if (byItemId != null){
            pageDesignSA.setId(byItemId.getId());
            if (pageDesignSA.getContent()!=null) pageDesignSA.setContent(generateMetadata(pageDesignSA));
            save = pageDesignSARepository.save(pageDesignSA);
        }else {
            if (pageDesignSA.getContent()!=null) pageDesignSA.setContent(generateMetadata(pageDesignSA));
            save =pageDesignSARepository.save(pageDesignSA);
        }
        return Restful.builder().data(save).msg("保存成功").build();
    }

    @Override
    public byte[] createAndZipFiles(String projectId,String taskId) throws IOException {
        // 创建内存中的ZIP输出流
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // 构建结构文件
        List<DesignDataDto> designDataDtos = developmentPlatformDataBuilder.buildStructureData(projectId);

        // 去除结构文件中不需要的节点
        Iterator<DesignDataDto> iterator = designDataDtos.iterator();
        while (iterator.hasNext()){
            DesignDataDto next = iterator.next();
            if (next.getType().equals(Constants.SCENE_FLOW)) iterator.remove();
        }

        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            // 结构文件
            if (designDataDtos!=null){
                String structure = objectMapper.writeValueAsString(designDataDtos);
                ZipEntry pgEntry = new ZipEntry("structure" + ".json");
                zos.putNextEntry(pgEntry);
                zos.write(structure.getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
            }

            // 页面文件
            List<DesignDataOutputDto> designDataOutputDtos = developmentPlatformDataBuilder.buildDesignData(projectId);
            for (DesignDataOutputDto designDataOutputDto : designDataOutputDtos){
                if (designDataOutputDto != null) {
                    ZipEntry pgEntry = new ZipEntry(designDataOutputDto.getName());
                    zos.putNextEntry(pgEntry);
                    if (designDataOutputDto.getContent()!=null)zos.write(designDataOutputDto.getContent().getBytes(StandardCharsets.UTF_8));
                    zos.closeEntry();
                }
            }
        }
        byte[] byteArray = baos.toByteArray();
        saveMtcTaskFile(taskId,byteArray);
        return byteArray;
    }

    @Override
    public Restful deletePL(String id) {
        pageDesignPLRepository.deleteById(id);
        return Restful.builder().msg("删除成功").build();
    }

    @Override
    public Restful deleteSA(String id) {
        pageDesignSARepository.deleteById(id);
        return Restful.builder().msg("删除成功").build();
    }

    @Override
    public Restful editPLName(String id, String newName) {
        PageDesignPL pageDesignPL = pageDesignPLRepository.findById(id).orElse(null);
        pageDesignPL.setName(newName);
        pageDesignPLRepository.save(pageDesignPL);
        return Restful.builder().msg("修改成功").build();
    }

    @Override
    public Restful editSAName(String id, String newName) {
        PageDesignSA pageDesignSA = pageDesignSARepository.findById(id).orElse(null);
        pageDesignSA.setName(newName);
        pageDesignSARepository.save(pageDesignSA);
        return Restful.builder().msg("修改成功").build();
    }

    @Override
    public Restful addPL(String name, String useCaseDiagramId) {
        PageDesignPL pageDesignPL = new PageDesignPL();
        pageDesignPL.setName(name);
        pageDesignPL.setUseCaseDiagramId(useCaseDiagramId);
        pageDesignPLRepository.save(pageDesignPL);
        return Restful.builder().msg("保存成功").build();
    }

    @Override
    public Restful addSA(String name, String useCaseDiagramId) {
        PageDesignSA pageDesignSA = new PageDesignSA();
        pageDesignSA.setName(name);
        pageDesignSA.setUseCaseDiagramId(useCaseDiagramId);
        pageDesignSARepository.save(pageDesignSA);
        return Restful.builder().msg("保存成功").build();
    }

    public void saveMtcTaskFile(String taskId,byte[] zipData){
        //调用需求平台的文件上传接口:http://momrc.it.sunsheen.cn/momtc/api/v1/web/portalTaskInfo/upload，拿到name、type、url
        String uploadUrl = "http://momrc.it.sunsheen.cn/momtc/api/v1/web/portalTaskInfo/upload";
        RestTemplate restTemplate = new RestTemplate();
        // 构建 multipart/form-data 请求体
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(zipData) {
            @Override
            public String getFilename() {
                return "design-files.zip";
            }
        });
        body.add("taskId", taskId);  // 假设需要传递 taskId 参数
        HttpHeaders uploadHeaders = new HttpHeaders();
        uploadHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, uploadHeaders);
        // 发送 POST 请求
        ResponseEntity<Map> uploadResponse = restTemplate.postForEntity(uploadUrl, requestEntity, Map.class);
        if (uploadResponse.getStatusCode() == HttpStatus.OK) {
            Map<String, Object> responseData = uploadResponse.getBody();
            Map<String, Object> data = (Map<String, Object>)responseData.get("data");
            String name = (String) data.get("name");
            String type = (String) data.get("type");
            String url = (String) data.get("url");
            //删除附件：    username: root
            //    password: Jufeng@2010
            //    url: jdbc:mysql://192.168.8.68:3306/mtc_sc?useUnicode=true&characterEncoding=utf-8&useSSL=true&serverTimezone=UTC
            //    driver-class-name: com.mysql.cj.jdbc.Driver
            //mtc_task_file表
            //根据task_id去删除
            String jdbcUrl = "jdbc:mysql://192.168.10.4:3306/mtc_sc?useUnicode=true&characterEncoding=utf-8&useSSL=true&serverTimezone=UTC";
            String username = "root";
            String password = "123456";
            String driverClassName = "com.mysql.cj.jdbc.Driver";
            try {
                // 加载驱动
                Class.forName(driverClassName);
                // 建立连接并执行删除操作
                try (Connection connection = DriverManager.getConnection(jdbcUrl, username, password);
                     PreparedStatement preparedStatement = connection.prepareStatement("DELETE FROM mtc_task_file WHERE task_id = ?")) {
                    preparedStatement.setString(1, taskId);
                    int deletedRows = preparedStatement.executeUpdate();
                }
            } catch (Exception e) {
                // 记录异常但不中断主流程
                e.printStackTrace();
            }
            MtcTaskFile mtcTaskFile = new MtcTaskFile();
            mtcTaskFile.setFileName(name);
            mtcTaskFile.setFileUrl(url);
            mtcTaskFile.setTaskId(type);
            try {
                // 加载驱动
                Class.forName(driverClassName);
                // 建立连接并执行删除操作
                try (Connection connection = DriverManager.getConnection(jdbcUrl, username, password);
                     PreparedStatement preparedStatement = connection.prepareStatement("insert into mtc_task_file (task_id,file_name,file_url)" +
                             "value (?,?,?)")) {
                    preparedStatement.setString(1, taskId);
                    preparedStatement.setString(2,name);
                    preparedStatement.setString(3,url);
                    int deletedRows = preparedStatement.executeUpdate();
                }
            } catch (Exception e) {
                // 记录异常但不中断主流程
                e.printStackTrace();
            }
        }
    }

    /**
     * 根据PageDesignView生成元数据JSON字符串
     */
    public String generateMetadata(PageDesignView pageDesignView) {
        try {
            // 创建数据模型
            Map<String, Object> dataModel = new HashMap<>();
            dataModel.put("id", pageDesignView.getId());
            dataModel.put("name", pageDesignView.getName());
            dataModel.put("source", pageDesignView.getContent());

            // 获取模板并处理
            freemarker.template.Template template = freemarkerConfig.getTemplate("metadata.ftl");
            try (StringWriter writer = new StringWriter()) {
                template.process(dataModel, writer);
                return writer.toString();
            }
        } catch (Exception e) {
            throw new RuntimeException("生成元数据失败", e);
        }
    }

    /**
     * 根据PageDesignView生成元数据JSON字符串
     */
    public String generateMetadata(PageDesignPL pageDesignPL) {
        try {
            // 创建数据模型
            Map<String, Object> dataModel = new HashMap<>();
            dataModel.put("id", pageDesignPL.getId());
            dataModel.put("name", pageDesignPL.getName());
            dataModel.put("source", pageDesignPL.getContent());

            // 获取模板并处理
            freemarker.template.Template template = freemarkerConfig.getTemplate("metadata.ftl");
            try (StringWriter writer = new StringWriter()) {
                template.process(dataModel, writer);
                return writer.toString();
            }
        } catch (Exception e) {
            throw new RuntimeException("生成元数据失败", e);
        }
    }

    /**
     * 根据PageDesignView生成元数据JSON字符串
     */
    public String generateMetadata(PageDesignSA pageDesignSA) {
        try {
            // 创建数据模型
            Map<String, Object> dataModel = new HashMap<>();
            dataModel.put("id", pageDesignSA.getId());
            dataModel.put("name", pageDesignSA.getName());
            dataModel.put("source", pageDesignSA.getContent());

            // 获取模板并处理
            freemarker.template.Template template = freemarkerConfig.getTemplate("metadata.ftl");
            try (StringWriter writer = new StringWriter()) {
                template.process(dataModel, writer);
                return writer.toString();
            }
        } catch (Exception e) {
            throw new RuntimeException("生成元数据失败", e);
        }
    }
}