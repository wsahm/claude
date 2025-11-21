package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.Node;
import com.sunsheen.mom.design.pojo.dto.role.RoleRelationDto;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.*;
import com.sunsheen.mom.design.util.DrawioParser;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.poi.util.Units;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.*;
import java.util.List;

/**
 * 文档生成服务实现类
 * 使用POI直接生成Word文档，避免XML模板问题
 */
@Service
@Slf4j
public class GenerateDocServiceImpl implements GenerateDocService {
    @Resource
    private WordImageRepository wordImageRepository;
    @Resource
    private WordChapterRepository wordChapterRepository;
    @Resource
    private WordSectionContentRepository sectionContentRepository;
    @Resource
    private ERDiagramService erDiagramService;
    @Resource
    private PageDesignPictureService pageDesignPictureService;
    private static final String TEMP_FILE_PATH = System.getProperty("java.io.tmpdir") + "/doc-generate/";
    @Resource
    private PageDesignPictureRepository pageDesignPictureRepository;
    @Resource
    NavigationService navigationService;
    @Resource
    AnalysisDesignPictureService analysisDesignPictureService;
    @Resource
    private BusinessProcessPictureRepository businessProcessPictureRepository;
    @Resource
    private BusinessProcessDiagramRepository businessProcessDiagramRepository;
    @Resource
    private SceneRepository sceneRepository;
    @Resource
    private SystemInteractiveTimeDiagramRepository systemInteractiveTimeDiagramRepository;
    @Resource
    private SystemUseCaseConfirmRepository systemUseCaseConfirmRepository;
    @Resource
    private ProjectRepository projectRepository;
    @Resource
    private MajorRepository majorRepository;
    @Resource
    private FactoryRepository factoryRepository;
    @Resource
    private SceneUnitRepository sceneUnitRepository;
    @Resource
    private UseCaseDiagramRepository useCaseDiagramRepository;
    @Resource
    SystemInteractiveTimeDiagramRepository sitDiagramRepository;
    @Autowired
    private DrawioParser drawioParser;
    @Autowired
    private ERDiagramRepository eRDiagramRepository;
    @Autowired
    private SystemRoleModuleRelationRepository systemRoleModuleRelationRepository;
    @Autowired
    private RoleRepository roleRepository;


    /**
     * 功能模块数据类
     */
    @Data
    @AllArgsConstructor
    class FunctionModule {
        private String moduleCode;      // 模块代码，如"5.1"
        private String moduleName;      // 模块名称
        private String moduleDesc;      // 模块描述
        private String modulePictureName; // 模块图片名称
        private Boolean HasChildren = true;

        private String mainPictureBase64; // 总图-图片Base64编码
        private List<FunctionModule> modulePictureBase64List; // 子模块-图片Base64编码-集合

        public FunctionModule(String moduleCode, String moduleName, String moduleDesc) {
            this.moduleCode = moduleCode;
            this.moduleName = moduleName;
            this.moduleDesc = moduleDesc;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String generateDoc(String templateName, Map<String, Object> dataModel, String targetPath) {
        // 直接调用POI生成
        return generateProjectDesignDoc(dataModel.get("projectId").toString(), targetPath);
    }

    @Override
    public String generateProjectDesignDoc(String projectId, String targetPath) {
        Assert.hasText(projectId, "项目ID不能为空");
        Assert.hasText(targetPath, "目标路径不能为空");

        log.info("开始生成项目设计文档，项目ID:{}, 目标路径:{}", projectId, targetPath);

        try {
            // 确保目标路径以.docx结尾
            String docxTargetPath = ensureDocxSuffix(targetPath);

            // 创建Word文档
            try (XWPFDocument document = new XWPFDocument()) {
                // 构建数据模型
                Map<String, Object> dataModel = buildProjectDesignDataModel(projectId);

                // 生成文档内容
                generateDocumentContent(document, dataModel);

                // 保存文档
                try (FileOutputStream out = new FileOutputStream(docxTargetPath)) {
                    document.write(out);
                }

                log.info("项目设计文档生成成功，路径:{}", docxTargetPath);
                return docxTargetPath;
            }
        } catch (Exception e) {
            log.error("项目设计文档生成失败，项目ID:{}", projectId, e);
            throw new RuntimeException("文档生成失败: " + e.getMessage(), e);
        } finally {
            cleanTempFiles();
        }
    }

    /**
     * 生成项目设计文档并返回 XWPFDocument 对象（供前端下载用）
     *
     * @param projectId 项目ID
     * @return XWPFDocument 对象
     */
    @Override
    public XWPFDocument generateProjectDesignDocForDownload(String projectId) {
        Assert.hasText(projectId, "项目ID不能为空");

        log.info("开始生成项目设计文档对象，项目ID:{}", projectId);

        try {
            // 创建Word文档
            XWPFDocument document = new XWPFDocument();

            // 构建数据模型
            Map<String, Object> dataModel = buildProjectDesignDataModel(projectId);

            // 生成文档内容
            generateDocumentContent(document, dataModel);

            log.info("项目设计文档对象生成成功，项目ID:{}", projectId);
            return document;
        } catch (Exception e) {
            log.error("项目设计文档对象生成失败，项目ID:{}", projectId, e);
            throw new RuntimeException("文档生成失败: " + e.getMessage(), e);
        } finally {
            cleanTempFiles();
        }
    }


    /**
     * 生成文档内容
     */
    private void generateDocumentContent(XWPFDocument document, Map<String, Object> dataModel) throws Exception {
        // 标题
        createFrontPageTitle(document, (String) dataModel.get("MainTitle")+"设计文档说明书");

        // 1. 引言章节
        createHeading1(document, "1. 引言");
        createHeading2(document, "1.1. 项目背景");
        createNormalParagraph(document, "描述该系统建设的背景，包括当前质量问题处理的痛点、业务需求来源（如热表厂零件检验流程中存在的效率低、信息不透明等问题），以及系统建设的必要性和预期目标。");

        createHeading2(document, "1.2. 文档目的");
        createNormalParagraph(document, "说明本文档的编写目的，即为\"质量问题处置系统\"的设计、开发、测试和交付提供统一的技术和功能规范，确保项目有序推进。");

        createHeading2(document, "1.3. 读者对象");
        createNormalParagraph(document, "明确本文档的目标读者，包括项目经理、开发人员、测试人员、运维人员及业务方代表，并说明各角色应关注的章节。");

        // 2. 业务需求分析章节
        createHeading1(document, "2. 业务需求分析");
        createHeading2(document, "2.1. 企业级业务背景");
        createNormalParagraph(document, "从集团企业的整体视角，阐述其对质量管理的统一战略要求，以及本系统在实现企业级质量数据贯通、标准流程落地中的定位和价值。");

        createHeading2(document, "2.2. 专业领域分析");
        createNormalParagraph(document, "聚焦\"零件专业\"的质量管理特点，分析其在航空制造等高端装备领域中的特殊性和重要性，明确本系统需满足的专业性要求（如特种工艺检验、严格的合规性）。");

        createHeading2(document, "2.3. 工厂业务上下文");
        createNormalParagraph(document, "以\"热表厂\"为具体实例，描述该工厂的组织结构、主要生产业务及其在质量管控方面的现状、核心业务流程和亟待解决的具体问题。");

        createHeading2(document, "2.4. 业务域分解");
        createNormalParagraph(document, "根据企业架构划分，将工厂业务分解到各个\"域\"。本系统核心服务于\"质量域\"，并与\"生产域\"存在紧密的业务关联与数据交互。");

        // 处理2.4章节图片
        if (dataModel.containsKey("image24")) {
            @SuppressWarnings("unchecked")
            List<BusinessProcessPicture> images24 = (List<BusinessProcessPicture>) dataModel.get("image24");
            images24.forEach(image->{
                BusinessProcessDiagram businessProcessDiagram = businessProcessDiagramRepository.findById(image.getBusinessProcessDiagramId()).get();
                createNormalParagraph(document, "业务流程-"+businessProcessDiagram.getName()+"：");

                // 处理Base64数据（移除可能的data URL前缀）
                String pureBase64 = extractPureBase64(image.getPictureBase64());
                // 解码Base64为字节数组
                byte[] imageData = Base64.getDecoder().decode(pureBase64);
                addImageToDocument(document, imageData, "图 "+businessProcessDiagram.getName());
            });
        }

        createHeading2(document, "2.5. 业务场景梳理");
        createNormalParagraph(document, "识别并定义核心业务场景。本系统一期将重点实现"+dataModel.get("scenes")+"等核心场景，每个场景对应一个端到端的业务流程。");

        createHeading2(document, "2.6. 场景单元功能映射");
        createNormalParagraph(document, "将每个\"业务场景\"进一步分解为原子化的\"场景单元\"，并明确其与系统功能的映射关系。例如，\""+dataModel.get("ModelScene")+"\"场景可分解为"+dataModel.get("ModelSceneUnits")+"等多个场景单元，每个单元对应系统中的一个或多个功能点/模块，是系统详细功能设计的主要输入。");

        // 3. 总体设计章节
        createHeading1(document, "3. 总体设计");
        createHeading2(document, "3.1. 系统架构");
        createNormalParagraph(document, "描述系统采用的总体技术架构（如微服务、单体架构）、前后端技术选型（如Vue+Spring Boot）、部署架构（如云原生、本地部署）等。");

        createHeading2(document, "3.2. 功能模块划分");
        createNormalParagraph(document, "列出系统的主要功能模块，如"+dataModel.get("UseCaseDiagrams")+"等，并简要说明各模块的职责。");

        createHeading2(document, "3.3. 非功能性需求");
        createNormalParagraph(document, "阐述系统的性能、安全性、可用性、可扩展性等非功能性需求，如响应时间、并发用户数、数据加密要求等。");

        // 4. 界面设计章节
        createHeading1(document, "4. 界面设计");
        if (dataModel.containsKey("pgTreeModules")) {
            @SuppressWarnings("unchecked")
            List<FunctionModule> pgTreeModules = (List<FunctionModule>) dataModel.get("pgTreeModules");

            for (FunctionModule module : pgTreeModules) {

                String moduleCode = module.getModuleCode();
                int count = moduleCode.split("\\.", -1).length - 1; //统计点出现的次数
                if (count == 1) {
                    // 生成二级模块标题（如：5.1. 工序检验任务执行模块）
                    createHeading2(document, module.getModuleCode() + ". " + module.getModuleName());
                } else if (count == 2) {
                    // 生成三级标题模块 如 5.1.5. 时序交互分析
                    createHeading3(document, module.getModuleCode() + ". " + module.getModuleName());
                } else if (count == 3) {
                    // 生成四级标题模块 如 5.4.1.1. 工序检验审批
                    createHeading4(document, module.getModuleCode() + ". " + module.getModuleName());

                    String mainPictureBase64 = module.getMainPictureBase64();
                    List<FunctionModule> modulePictureBase64List = module.getModulePictureBase64List();

                    if (mainPictureBase64 == null&&modulePictureBase64List==null){
                        createNormalParagraph(document, "无");
                    }else {
                        createNormalParagraph(document, module.getModuleDesc());
                    }

                    // 生成图片
                    if (mainPictureBase64 != null && !mainPictureBase64.isEmpty()) {
                        // 处理Base64数据（移除可能的data URL前缀）
                        String pureBase64 = extractPureBase64(mainPictureBase64);
                        // 解码Base64为字节数组
                        byte[] imageData = Base64.getDecoder().decode(pureBase64);
                        // 添加图片到文档
                        addImageToDocument(document, imageData, module.getModulePictureName());
                    }

                    // 添加子图
                    if (modulePictureBase64List != null) {
                        for (FunctionModule functionModule : modulePictureBase64List) {
                            // 处理Base64数据（移除可能的data URL前缀）
                            String pureBase64 = extractPureBase64(functionModule.getMainPictureBase64());
                            // 解码Base64为字节数组
                            byte[] imageData = Base64.getDecoder().decode(pureBase64);
                            // 添加图片到文档
                            addImageToDocument(document, imageData, functionModule.getModuleName());
                        }
                    }
                }
            }
        }
//        createHeading2(document, "4.1. 工序检验任务执行模块");
//
//        createHeading3(document, "4.1.1. 提检表单视图");
//        if (dataModel.containsKey("image411")) {
//
//            // 查询-提检表单视图-图片
//            String directory_id = "40288a889926e106019927edd8fb0005";
//            String pictureBase64 = "";
//            List<PageDesignPicture> pageDesignPictureList = pageDesignPictureService.queryByDirectoryId(directory_id);
//            if (pageDesignPictureList != null && !pageDesignPictureList.isEmpty()) {
//                pictureBase64 = pageDesignPictureList.getFirst().getPicture_base64();
//            }
//            if (!pictureBase64.isEmpty()) {
//
//                WordImage image411 = base64ToWordImage(pictureBase64);
////                WordImage image411 = (WordImage) dataModel.get("image411");
//
//                addImageToDocument(document, image411.getImageBlob(), "图 4.1.1 提检表单视图");
//            }
//        }
//
//        createHeading3(document, "4.1.2. 检验结果列表视图");
//        createNormalParagraph(document, "检验结果列表视图内容...");
//
//        createHeading2(document, "4.2. 故障处理模块");
//        createNormalParagraph(document, "描述故障处理模块的核心界面设计，包括故障上报表单、故障处理进度跟踪视图等，明确界面中的核心元素（如输入框、按钮、列表）及布局逻辑。");
//
//        createHeading2(document, "4.3. 开合格证模块");
//        createNormalParagraph(document, "说明开合格证模块的界面组成，包括合格证模板选择区、信息预览区、操作按钮区（如\"生成\"\"审核\"\"打印\"），确保界面流程与业务流程一致。");
//
//        createHeading2(document, "4.4. 零件工序生产模块");
//        createNormalParagraph(document, "阐述零件工序生产模块的界面设计，重点说明生产进度展示、工序状态标识、检验结果关联等核心功能的界面呈现方式。");


        // 5. 功能模块详细设计（优化后的动态生成逻辑）
        createHeading1(document, "5. 功能模块详细设计");
        if (dataModel.containsKey("functionModules")) {
            @SuppressWarnings("unchecked")
            List<FunctionModule> functionModules = (List<FunctionModule>) dataModel.get("functionModules");

            for (FunctionModule module : functionModules) {

                String moduleCode = module.getModuleCode();
                int count = moduleCode.split("\\.", -1).length - 1; //统计点出现的次数
                if (count == 1) {
                    // 生成二级模块标题（如：5.1. 工序检验任务执行模块）
                    createHeading2(document, module.getModuleCode() + ". " + module.getModuleName());
                } else if (count == 2) {
                    // 生成三级标题模块
                    createHeading3(document, module.getModuleCode() + ". " + module.getModuleName());
                    if (!module.getHasChildren()) createNormalParagraph(document, "无");

                    // 模块描述
                    createNormalParagraph(document, module.getModuleDesc());

                    // 添加主图片
                    String mainPictureBase64 = module.getMainPictureBase64();
                    if (mainPictureBase64 != null && !mainPictureBase64.isEmpty()) {
                        // 处理Base64数据（移除可能的data URL前缀）
                        String pureBase64 = extractPureBase64(mainPictureBase64);
                        // 解码Base64为字节数组
                        byte[] imageData = Base64.getDecoder().decode(pureBase64);
                        // 添加图片到文档
                        addImageToDocument(document, imageData, module.getModulePictureName());
                    }

                } else if (count == 3) {
                    // 生成四级标题模块
                    createHeading4(document, module.getModuleCode() + ". " + module.getModuleName());
                    if ((module.getMainPictureBase64()==null||module.getMainPictureBase64().isEmpty()) && (module.getModulePictureBase64List()==null || module.getModulePictureBase64List().isEmpty())) {
                        createNormalParagraph(document, "未绘图");
                    }

                    // 添加子图
                    List<FunctionModule> modulePictureBase64List = module.getModulePictureBase64List();
                    if (modulePictureBase64List != null) {
                        for (FunctionModule pictureBase64 : modulePictureBase64List) {
                            // 插入描述
                            if (pictureBase64.getModuleDesc()!=null){
                                createNormalParagraph(document, pictureBase64.getModuleDesc());
                            }

                            // 处理Base64数据（移除可能的data URL前缀）
                            String pureBase64 = extractPureBase64(pictureBase64.getMainPictureBase64());
                            // 解码Base64为字节数组
                            byte[] imageData = Base64.getDecoder().decode(pureBase64);
                            // 添加图片到文档
                            addImageToDocument(document, imageData, pictureBase64.getModulePictureName());
                        }
                    }

                }

                // 为每个模块生成固定的子章节（5.1.1 - 5.1.5）
//                generateModuleSubsections(document, module.getModuleCode(), module.getModuleName(), dataModel);
            }
        }

        // 6-9章节
        createHeading1(document, "6. 数据库设计");
        // 从数据库中获取ER图，并添加到文档中
        List<FunctionModule> erModules = (List<FunctionModule>) dataModel.get("erDiagram");
        if (erModules!=null){
            for (FunctionModule module : erModules){
                String moduleCode = module.getModuleCode();
                int count = moduleCode.split("\\.", -1).length - 1;
                if (count == 1){
                    createHeading2(document, module.getModuleCode() + ". " + module.getModuleName());

                    List<FunctionModule> modulePictureBase64List = module.getModulePictureBase64List();
                    if (modulePictureBase64List != null){
                        modulePictureBase64List.forEach(scene->{
                            createHeading3(document, scene.getModuleCode() + ". " + scene.getModuleName());
                            createNormalParagraph(document, scene.getModuleDesc());
                            String pureBase64 = extractPureBase64(scene.getMainPictureBase64());
                            // 解码Base64为字节数组
                            byte[] imageData = Base64.getDecoder().decode(pureBase64);

                            addImageToDocument(document,imageData,scene.getModulePictureName());
                        });
                    }
                }
            }
        }

        createHeading1(document, "7. 接口设计");
        createHeading2(document, "7.1. 内部接口");
        createNormalParagraph(document, "描述系统内部模块之间的接口调用关系，如服务间通信方式、API定义等。");

        createHeading1(document, "8. 安全设计");
        createHeading2(document, "8.1. 身份认证与授权");
        createNormalParagraph(document, "描述用户登录、角色权限控制、操作审计等功能的设计方案。");
        List<RoleRelationDto> roleRelationDtos = (List<RoleRelationDto>) dataModel.get("roleRelation");
        createRoleRelationTable(document,roleRelationDtos,"角色权限设计表");

        createHeading1(document, "9. 部署与运维设计");
        createHeading2(document, "9.1. 系统部署架构");
        createNormalParagraph(document, "描述生产环境、测试环境的服务器部署方案，包括负载均衡、高可用设计等。");
    }

    /**
     * 为每个模块生成固定的子章节（5.x.1 - 5.x.5）
     */
    private void generateModuleSubsections(XWPFDocument document, String moduleCode, String moduleName, Map<String, Object> dataModel) {
        // 5.x.1 流程设计
        createHeading3(document, moduleCode + ".1 流程设计");
        createNormalParagraph(document, "描述" + moduleName + "的业务流程设计，包括主要流程步骤、分支判断条件和异常处理机制。");

        // 5.x.2 功能设计
        createHeading3(document, moduleCode + ".2 功能设计");
        createNormalParagraph(document, "详细说明" + moduleName + "的功能点设计，包括功能划分、接口设计和数据流转。");

        // 5.x.3 时序交互设计
        createHeading3(document, moduleCode + ".3 时序交互设计");
        createNormalParagraph(document, "描述" + moduleName + "的时序交互设计，包括用户操作、系统响应和数据交互的时序关系。");

        // 5.x.4 页面逻辑设计（多图片）
        createHeading3(document, moduleCode + ".4 页面逻辑设计");
        createNormalParagraph(document, "描述" + moduleName + "的业务逻辑设计，包括核心业务流程、核心数据处理、核心算法实现等。");
        addImagesToSection(document, moduleCode + ".4"); // 新增图片插入逻辑

        // 5.x.5 业务逻辑设计（多图片）
        createHeading3(document, moduleCode + ".5 业务逻辑设计");
        createNormalParagraph(document, "描述" + moduleName + "的业务逻辑设计，包括核心业务流程、核心数据处理、核心算法实现等。");
        addImagesToSection(document, moduleCode + ".5"); // 新增图片插入逻辑
    }

    // 将 Base64 字符串转成 WordImage 对象
    public WordImage base64ToWordImage(String base64) {
        if (base64 == null || base64.isEmpty()) {
            return null;
        }

        if (base64.startsWith("data:image")) {
            // 去掉头部，只保留逗号后的部分
            base64 = base64.substring(base64.indexOf(",") + 1);
        }

        // Base64 解码成字节数组
        byte[] imageBytes = Base64.getDecoder().decode(base64);

        // 构造 WordImage 对象
        WordImage wordImage = new WordImage();
        wordImage.setImageBlob(imageBytes);
        return wordImage;
    }


    /**
     * 根据子章节代码查询图片并插入文档
     */
    private void addImagesToSection(XWPFDocument document, String sectionCode) {
        try {
            // 获取当前章节的所有图片（可能为0、1或多张）
            List<WordImage> images = wordImageRepository.findByChapterCode(sectionCode);

            if (images.isEmpty()) {
                log.warn("未找到章节[{}]的关联图片", sectionCode);
                return;
            }

            // 遍历所有图片并插入文档
            for (WordImage image : images) {
                addImageToDocument(document, image.getImageBlob(), "图 " + image.getImageName());
            }

        } catch (Exception e) {
            log.error("插入章节[{}]图片失败", sectionCode, e);
            createNormalParagraph(document, "【错误】图片加载失败: " + e.getMessage());
        }
    }

    /**
     * 生成固定的子章节（用于兼容旧数据格式）
     */
    private void generateFixedSubsections(XWPFDocument document, String parentChapterCode, String moduleName, Map<String, Object> dataModel) {
        // 从数据模型中获取新增的章节内容列表
        if (dataModel.containsKey("newSections")) {
            @SuppressWarnings("unchecked")
            List<WordSectionContent> newSections = (List<WordSectionContent>) dataModel.get("newSections");

            if (newSections != null && !newSections.isEmpty()) {
                for (WordSectionContent section : newSections) {
                    // 创建三级标题（格式：5.1.1 章节名称）
                    createHeading3(document, parentChapterCode + "." + section.getSectionOrder() + " " + section.getSectionName());

                    // 处理章节内容
                    if (section.getSectionContent() != null) {
                        // 按段落分割内容
                        String[] paragraphs = section.getSectionContent().split("\n");

                        for (String para : paragraphs) {
                            // 过滤空行并添加段落
                            if (!para.trim().isEmpty()) {
                                createNormalParagraph(document, para.trim());
                            }
                        }
                    }
                }
            } else {
                log.warn("模块[{}]未找到有效新增章节内容", moduleName);
            }
        } else {
            log.warn("数据模型中缺少newSections字段，无法生成固定子章节");
        }
    }

    /**
     * 创建首页大标题
     */
    private void createFrontPageTitle(XWPFDocument document, String title) {
        // 创建标题段落
        XWPFParagraph titleParagraph = document.createParagraph();
        titleParagraph.setAlignment(ParagraphAlignment.CENTER);
        titleParagraph.setSpacingAfter(800); // 设置段后间距

        // 创建标题文本
        XWPFRun titleRun = titleParagraph.createRun();
        titleRun.setText(title);
        titleRun.setBold(true);
        titleRun.setFontSize(28);
        titleRun.setFontFamily("黑体");
        titleRun.setColor("000000");
    }

    /**
     * 创建一级标题（大纲级别 0）
     */
    private void createHeading1(XWPFDocument document, String title) {
        createHeading(document, title, "Heading1", 20, 0);
    }

    /**
     * 创建二级标题（大纲级别 1）
     */
    private void createHeading2(XWPFDocument document, String title) {
        createHeading(document, title, "Heading2", 16, 1);
    }

    /**
     * 创建三级标题（大纲级别 2）
     */
    private void createHeading3(XWPFDocument document, String title) {
        createHeading(document, title, "Heading3", 14, 2);
    }

    /**
     * 创建四级标题
     */
    private void createHeading4(XWPFDocument document, String title) {
        createHeading(document, title, "Heading4", 12, 3);
    }

    /**
     * 通用创建标题方法
     *
     * @param document     Word 文档
     * @param title        标题内容
     * @param styleName    样式名
     * @param fontSize     字号
     * @param outlineLevel 大纲级别（0=一级，1=二级，2=三级）
     */
    private void createHeading(XWPFDocument document, String title, String styleName, int fontSize, int outlineLevel) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setStyle(styleName);

        // 设置大纲级别（使其出现在导航窗格和目录中）
        CTPPr pPr = paragraph.getCTP().isSetPPr() ? paragraph.getCTP().getPPr() : paragraph.getCTP().addNewPPr();
        CTDecimalNumber lvl = pPr.isSetOutlineLvl() ? pPr.getOutlineLvl() : pPr.addNewOutlineLvl();
        lvl.setVal(BigInteger.valueOf(outlineLevel));

        // 设置文本样式
        XWPFRun run = paragraph.createRun();
        run.setText(title);
        run.setBold(true);
        run.setFontSize(fontSize);
        run.setFontFamily("Microsoft YaHei");
    }

//    /**
//     * 创建一级标题
//     */
//    private void createHeading1(XWPFDocument document, String title) {
//        XWPFParagraph paragraph = document.createParagraph();
//        paragraph.setStyle("Heading1");
//        XWPFRun run = paragraph.createRun();
//        run.setText(title);
//        run.setBold(true);
//        run.setFontSize(20);
//        run.setFontFamily("Microsoft YaHei");
//    }
//
//    /**
//     * 创建二级标题
//     */
//    private void createHeading2(XWPFDocument document, String title) {
//        XWPFParagraph paragraph = document.createParagraph();
//        paragraph.setStyle("Heading2");
//        XWPFRun run = paragraph.createRun();
//        run.setText(title);
//        run.setBold(true);
//        run.setFontSize(16);
//        run.setFontFamily("Microsoft YaHei");
//    }
//
//    /**
//     * 创建三级标题
//     */
//    private void createHeading3(XWPFDocument document, String title) {
//        XWPFParagraph paragraph = document.createParagraph();
//        paragraph.setStyle("Heading3");
//        XWPFRun run = paragraph.createRun();
//        run.setText(title);
//        run.setBold(true);
//        run.setFontSize(14);
//        run.setFontFamily("Microsoft YaHei");
//    }

    /**
     * 创建正文段落
     */
    private void createNormalParagraph(XWPFDocument document, String content) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setStyle("Normal");
        XWPFRun run = paragraph.createRun();
        run.setText(content);
        run.setFontSize(12);
        run.setFontFamily("Microsoft YaHei");
    }


    /**
     * 构建项目设计文档数据模型
     */
    private Map<String, Object> buildProjectDesignDataModel(String projectId) {
        Map<String, Object> dataModel = new HashMap<>(16);

        try {
            // 添加大标题数据
            dataModel.put("MainTitle",projectRepository.findByMomrcProjectId(projectId).getProjectName());

            // 添加场景列表信息
            List<Integer> majorIds = majorRepository.findByProjectId(projectId).stream().map(Major::getId).toList();
            List<String> majorIdStrings = majorIds.stream().map(String::valueOf).toList();
            List<String> factoriesId = factoryRepository.findByMajorIdIn(majorIdStrings).stream().map(Factory::getId).toList();
            List<Scene> byFactoryIdIn = sceneRepository.findByFactoryIdIn(factoriesId);
            List<String> sceneList = byFactoryIdIn.stream().map(Scene::getName).toList();
            String scenes = String.join("\"、\"", sceneList);
            scenes = "\""+scenes+"\"";
            dataModel.put("scenes",scenes);

            // 添加示例场景-场景单元
            Scene foundScene = null;
            for (Scene scene : byFactoryIdIn) {
                List<SceneUnit> sceneUnits = sceneUnitRepository.findBySceneId(scene.getId());
                if (!sceneUnits.isEmpty()) {
                    foundScene = scene;
                    break;
                }
            }
            if (foundScene !=null){
                dataModel.put("ModelScene",foundScene.getName());
                List<String> sceneUnitList = sceneUnitRepository.findBySceneId(foundScene.getId()).stream().map(SceneUnit::getName).toList();
                String sceneUnits = String.join("\"、\"", sceneUnitList);
                sceneUnits = "\""+sceneUnits+"\"";
                dataModel.put("ModelSceneUnits",sceneUnits);
            }

            // 添加所有功能模块
            List<String> sceneIds = byFactoryIdIn.stream().map(Scene::getId).toList();
            List<String> list = useCaseDiagramRepository.findBySceneIdIn(sceneIds).stream().map(UseCaseDiagram::getName).toList();
            String usecaseDiagramString = String.join("\"、\"", list);
            usecaseDiagramString = "\""+usecaseDiagramString+"\"";
            dataModel.put("UseCaseDiagrams",usecaseDiagramString);

            // 查询2.4章节图片,支持多图
            List<BusinessProcessPicture> businessProcessPictureList = businessProcessPictureRepository.findByProjectId(projectId);
            if (businessProcessPictureList!=null) dataModel.put("image24", businessProcessPictureList);

//            // 查询4.1.1章节图片（支持多图但最多取第一张）
//            List<WordImage> image411List = wordImageRepository.findByChapterCode("4.1.1");
//            if (image411List.isEmpty()) {
//                throw new RuntimeException("未找到4.1.1章节对应的图片");
//            } else if (image411List.size() > 1) {
//                log.warn("4.1.1章节存在多张图片，仅使用第一张");
//            }
//            dataModel.put("image411", image411List.get(0));

            // 添加界面设计（动态生成4.n章节）
            List<FunctionModule> pgTreeModules = getPgTreeModules(projectId);
            dataModel.put("pgTreeModules", pgTreeModules);

            // 查询5.1章节新增内容
            List<WordSectionContent> newSections = sectionContentRepository
                    .findByParentChapterCodeOrderBySectionOrder("5.1");
            if (newSections.isEmpty()) {
                log.warn("未查询到5.1章节下的新增内容，项目ID:{}", projectId);
            }
            dataModel.put("newSections", newSections);

            // 添加功能模块数据（动态生成5.1-5.4章节）
            List<FunctionModule> functionModules = getFunctionModules(projectId);
            dataModel.put("functionModules", functionModules);

            // 添加ER图数据
            List<FunctionModule> erDataList = generateERData(factoriesId, byFactoryIdIn);
            dataModel.put("erDiagram", erDataList);

            // 添加角色权限设计数据
            List<RoleRelationDto>  roleRelationDtos = generateRoleRelation(projectId);
            dataModel.put("roleRelation",roleRelationDtos);

            // 补充基础数据
            dataModel.put("generateTime", LocalDateTime.now());
            dataModel.put("projectId", projectId);

            log.debug("数据模型构建完成，包含功能模块{}个，/4.1.1({}), 新增章节{}个",
                    functionModules.size(),
                    businessProcessPictureList.size(),
                    newSections.size());
            return dataModel;
        } catch (Exception e) {
            log.error("构建数据模型失败，项目ID:{}", projectId, e);
            throw new RuntimeException("构建数据模型失败: " + e.getMessage(), e);
        }
    }

    private List<RoleRelationDto> generateRoleRelation(String projectId) {
        List<Integer> roleList = roleRepository.findByProjectId(projectId).stream().map(Role::getId).toList();
        List<Long> roleListToLong = roleList.stream().map(Long::valueOf).toList();
        List<SystemRoleModuleRelation> systemRoleModuleRelations = systemRoleModuleRelationRepository.findByRoleIdIn(roleListToLong);

        List<RoleRelationDto> roleRelationDtos = new ArrayList<>();
        systemRoleModuleRelations.forEach(systemRoleModuleRelation -> {
            RoleRelationDto roleRelationDto = new RoleRelationDto();
            Role role = roleRepository.findById((int) systemRoleModuleRelation.getRoleId()).orElse(null);
            UseCaseDiagram useCaseDiagram = useCaseDiagramRepository.findById(systemRoleModuleRelation.getModuleId()).orElse(null);
            SystemUseCaseConfirm systemUseCaseConfirm = systemUseCaseConfirmRepository.findByItemId(systemRoleModuleRelation.getFunctionId());
            if(role != null && useCaseDiagram != null && systemUseCaseConfirm != null){
                roleRelationDto.setName(role.getName());
                roleRelationDto.setModule(useCaseDiagram.getName());
                roleRelationDto.setFunction(systemUseCaseConfirm.getName());
                roleRelationDtos.add(roleRelationDto);
            }
        });
        return roleRelationDtos;
    }

    private List<FunctionModule> generateERData(List<String> factoriesId,List<Scene> scenes) {
        String TitleNumberStr = "6.";
        List<FunctionModule> modules = new ArrayList<>();
        List<String> businessAreaNames = scenes.stream().map(Scene::getBusinessAreaName).filter(Objects::nonNull).distinct().toList();
        for (int i = 0; i < businessAreaNames.size(); i++){
            String businessAreaName = businessAreaNames.get(i);
            FunctionModule functionModule = new FunctionModule(TitleNumberStr + (i + 1), businessAreaName, null);

            List<Scene> sceneList = sceneRepository.findByBusinessAreaNameAndFactoryIdIn(businessAreaName, factoriesId);
            List<FunctionModule> erFunctionModules = getERFunctionModules(sceneList,i);
            functionModule.setModulePictureBase64List(erFunctionModules);

            modules.add(functionModule);
        }
        return modules;
    }

    private List<FunctionModule> getERFunctionModules(List<Scene> scenes,int cnt) {
        String TitleNumberStr = "6."+(cnt+1)+".";
        List<FunctionModule> modules = new ArrayList<>();
        for (int i = 0; i < scenes.size(); i++)  {
            Scene scene = scenes.get(i);
            ERDiagram erDiagram = eRDiagramRepository.findBySceneId(scene.getId()).orElse(null);
            if (erDiagram != null){
                FunctionModule functionModule = new FunctionModule(TitleNumberStr+(i+1),scene.getName(),null);
                functionModule.setModulePictureName("数据库设计图 "+scene.getName());
                functionModule.setMainPictureBase64(erDiagram.getPicture_base64());

                // 生成描述
                List<String> erDiagramTablesName = erDiagramService.getERDiagramTablesName(erDiagram.getId());
                String description = String.join("表\"、\"", erDiagramTablesName);
                description = "\""+description+"表\"";
                functionModule.setModuleDesc("描述场景的数据库设计方案（如数据实体"+description+"关联业务关系），可使用数据库设计图辅助说明");

                modules.add(functionModule);
            }
        }
        return modules;
    }

    /**
     * 获取第4章节内容
     */
    private List<FunctionModule> getPgTreeModules(String projectId) {
        String TitleNumberStr = "4.";
        List<FunctionModule> modules = new ArrayList<>();

        // 获取页面设计树
        List<Node> nodeList = navigationService.getPgTree(projectId);

        for (int i = 0; i < nodeList.size(); i++) {
            Node pgTreeNode = nodeList.get(i);
            String name2 = pgTreeNode.getName();
            modules.add(new FunctionModule(TitleNumberStr + (i + 1), name2, ""));
            List<Node> childrenList = pgTreeNode.getChildren();
            for (int j = 0; j < childrenList.size(); j++) {
                Node node3 = childrenList.get(j);
                String id3 = node3.getId();
                String name3 = node3.getName(); // 4.1.1. 槽液预警
                FunctionModule functionModule3 = new FunctionModule(TitleNumberStr + (i + 1) + "." + (j + 1), name3, "");
                modules.add(functionModule3);

                // 查询图片
                List<Node> children4 = node3.getChildren();
                for (int k = 0; k < children4.size(); k++) {
                    Node node4 = children4.get(k);
                    String name4 = node4.getName(); // 4.1.1.1 视图 ，4.1.1.2 页面逻辑 ，4.1.1.3 业务逻辑
                    FunctionModule functionModule4 = new FunctionModule(TitleNumberStr + (i + 1) + "." + (j + 1) + "." + (k + 1), name4, "");
                    if ("视图".equals(name4)) {
                        // 视图只有一张图片
                        List<PageDesignPicture> stList = pageDesignPictureService.queryByDirectoryId(id3);
                        if (stList != null && !stList.isEmpty()) {
                            String pictureBase64 = stList.getFirst().getPicture_base64();
                            functionModule4.setMainPictureBase64(pictureBase64);
                            functionModule4.setModulePictureName(name4+" "+name3);
                            functionModule4.setModuleDesc("描述"+name3+"页面的视觉布局、组件构成、交互元素及其初始状态。");
                        }
                    } else if ("页面逻辑".equals(name4) || "业务逻辑".equals(name4)) {
                        // 多张图片-绑定的下一层id
                        List<Node> children5 = node4.getChildren();
                        for (int m = 0; m < children5.size(); m++) {
                            Node node5 = children5.get(m);
                            String id5 = node5.getId();
                            List<PageDesignPicture> stList = pageDesignPictureService.queryByDirectoryId(id5);
                            if (stList != null && !stList.isEmpty()) {
                                List<FunctionModule> functionModuleList = new ArrayList<>();
                                for (PageDesignPicture pageDesignPicture : stList) {
                                    FunctionModule functionModule = new FunctionModule(null,name4 + " "+ node5.getName(),null);
                                    functionModule.setMainPictureBase64(pageDesignPicture.getPicture_base64());
                                    functionModuleList.add(functionModule);
                                }
                                functionModule4.setModulePictureBase64List(functionModuleList);
                                functionModule4.setModulePictureName(name3+name4);
                                if ("页面逻辑".equals(name4))  functionModule4.setModuleDesc("描述"+name3+"页面操作触发的前端行为，包括页面跳转、数据校验、状态变更，与后端的数据交互，确保页面操作与系统业务逻辑一致。");
                                if ("业务逻辑".equals(name4))  functionModule4.setModuleDesc("描述"+name3+"后端数据处理流程、数据流转等，确保系统业务逻辑实现。");
                            }
                        }
                    }
                    modules.add(functionModule4);
                }
            }
        }
        return modules;
    }

    /**
     * 获取第5章节内容
     */
    private List<FunctionModule> getFunctionModules(String projectId) {
        String TitleNumberStr = "5.";
        List<FunctionModule> modules = new ArrayList<>();

        // 获取业务场景树
        List<Node> nodeList = navigationService.getSceneTree(projectId);

        for (int i = 0; i < nodeList.size(); i++) {
            Node pgTreeNode = nodeList.get(i);
            String scene_id = pgTreeNode.getId();   // 业务场景id
            String name2 = pgTreeNode.getName();  // 业务场景名称
            modules.add(new FunctionModule(TitleNumberStr + (i + 1), name2, ""));
            List<Node> childrenList = pgTreeNode.getChildren();
            for (int j = 0; j < childrenList.size(); j++) {
                // 构建文本
                Node node3 = childrenList.get(j);
                String name3 = node3.getName();
                FunctionModule functionModule = new FunctionModule(TitleNumberStr + (i + 1) + "." + (j + 1), name3, "");

                List<FunctionModule> functionModule4List = new ArrayList<>();

                // 查询图片
                String mainPictureBase64 = "";
                functionModule.setMainPictureBase64(mainPictureBase64);// 总图-图片Base64编码
                List<FunctionModule> modulePictureBase64List = new ArrayList<>(); // 子图集合
                if ("功能分析".equals(name3)) {
                    // 1个总图 查询用场景ID去查询
                    String type = "function";
                    // 查询总图
                    mainPictureBase64 = queryMainPictureBase64(scene_id, type, mainPictureBase64);
                    functionModule.setMainPictureBase64(mainPictureBase64);
                    functionModule.setModulePictureBase64List(modulePictureBase64List);
                    functionModule.setModulePictureName("功能图 "+sceneRepository.findById(scene_id).get().getName());
                }
                if ("数据流分析".equals(name3)) {
                    // 1个总图 查询用场景ID去查询
                    String type = "dataflow";
                    // 查询总图
                    mainPictureBase64 = queryMainPictureBase64(scene_id, type, mainPictureBase64);
                    functionModule.setMainPictureBase64(mainPictureBase64);
                    functionModule.setModulePictureBase64List(modulePictureBase64List);
                    functionModule.setModulePictureName("数据流图 "+sceneRepository.findById(scene_id).get().getName());
                }
                if (functionModule.getMainPictureBase64().isEmpty()) functionModule.setHasChildren(false);

                if ("用例分析".equals(name3)) {
                    List<Node> node4List = node3.getChildren();
                    if (node4List != null && !node4List.isEmpty()) functionModule.setHasChildren(true);
                    for (int k = 0; k < node4List.size(); k++) {
                        Node node4 = node4List.get(k);
                        String name4 = node4.getName();
                        FunctionModule functionModule4 = new FunctionModule(TitleNumberStr + (i + 1) + "." + (j + 1) + "." + (k + 1), name4, "");

                        // 有多个子节点-对应多张图片，查询用子节点id去查询
                        String type = "usecase"; // 图片类型
                        List<FunctionModule> modulePictureBase64List4 = new ArrayList<>();
                        queryModulePictureBase64ListUseCase(node4, type, modulePictureBase64List4); // 查询子图集合

                        functionModule4.setModulePictureBase64List(modulePictureBase64List4);
                        functionModule4List.add(functionModule4);
                    }
                }


                if ("操作流分析".equals(name3)) {
                    List<Node> node4List = node3.getChildren();
                    if (node4List != null && !node4List.isEmpty()) functionModule.setHasChildren(true);
                    for (int k = 0; k < node4List.size(); k++) {
                        Node node4 = node4List.get(k);
                        String name4 = node4.getName();
                        List<FunctionModule> modulePictureBase64List4 = new ArrayList<>();
                        FunctionModule functionModule4 = new FunctionModule(TitleNumberStr + (i + 1) + "." + (j + 1) + "." + (k + 1), name4, "");

                        // 有多个子节点-对应多张图片，查询用子节点id去查询
                        String type = "flow"; // 图片类型
                        queryModulePictureBase64ListUseCase(node4, type, modulePictureBase64List4); // 查询子图集合

                        functionModule4.setModulePictureBase64List(modulePictureBase64List4);
                        functionModule4List.add(functionModule4);
                    }
                }

                if ("时序交互分析".equals(name3)) {
                    // 获取4级标题
                    List<Node> node4List = node3.getChildren();
                    if (node4List != null && !node4List.isEmpty()) functionModule.setHasChildren(true);
                    for (int k = 0; k < node4List.size(); k++) {
                        Node node4 = node4List.get(k);
                        String name4 = node4.getName();
                        FunctionModule functionModule4 = new FunctionModule(TitleNumberStr + (i + 1) + "." + (j + 1) + "." + (k + 1), name4, "");

                        // 查询图片
                        // 有多个子节点-对应多张图片，查询用子节点id去查询
                        List<FunctionModule> modulePictureBase64List4 = new ArrayList<>(); // 子图集合
                        String type = "timeInteractive";

                        // 查询子图
                        queryModulePictureBase64List(node4, type, modulePictureBase64List4); // 查询子图集合

                        // 添加到集合里面
                        functionModule4.setModulePictureBase64List(modulePictureBase64List4);
                        functionModule4List.add(functionModule4);
                    }
                }

                modules.add(functionModule);
                if (!functionModule4List.isEmpty()) modules.addAll(functionModule4List);
            }
        }
        return modules;
    }

    // 查询总图
    private String queryMainPictureBase64(String scene_id, String type, String mainPictureBase64) {
        Restful restful = analysisDesignPictureService.queryByItermId(scene_id, type);
        Object data = restful.getData();
        if (data != null) {
            mainPictureBase64 = (String) data;
        }
        return mainPictureBase64;
    }

    // 查询子图集合
    private void queryModulePictureBase64List(Node node3, String type, List<FunctionModule> modulePictureBase64List) {
        List<Node> node4List = node3.getChildren();
        for (Node node : node4List) {
            String id = node.getId();
            Restful restful = analysisDesignPictureService.queryByItermId(id, type);
            Object data = restful.getData();
            if (data != null) {
                FunctionModule functionModule = new FunctionModule(null,node.getName(),null);
                functionModule.setMainPictureBase64((String) data);
                if (type.equals("timeInteractive")) {
                    functionModule.setModulePictureName("时序交互图 "+node.getName());

                    // 设置描述
                    SystemInteractiveTimeDiagram systemInteractiveTimeDiagram = sitDiagramRepository.findBySystemUseCaseId(node.getId());
                    if (systemInteractiveTimeDiagram!=null){
                        String content = systemInteractiveTimeDiagram.getContent();
                        functionModule.setModuleDesc(drawioParser.getInteractiveDescriptBySITD(content));
                    }
                }
                modulePictureBase64List.add(functionModule);
            }
        }
    }

    // 用例图查询子图集合
    private void queryModulePictureBase64ListUseCase(Node node4, String type, List<FunctionModule> modulePictureBase64List) {
        String id = node4.getId();
        Restful restful = analysisDesignPictureService.queryByItermId(id, type);
        Object data = restful.getData();
        if (data != null) {
            FunctionModule functionModule = new FunctionModule(null,node4.getName(),null);
            functionModule.setMainPictureBase64((String) data);
            if (type.equals("usecase")){
                functionModule.setModulePictureName("用例图 "+node4.getName());
            }else if (type.equals("flow")){
                functionModule.setModulePictureName("操作流程图 "+node4.getName());
            }
            modulePictureBase64List.add(functionModule);
        }
    }

    /**
     * 确保目标文件为.docx后缀
     */
    private String ensureDocxSuffix(String targetPath) {
        if (targetPath.toLowerCase().endsWith(".docx")) {
            return targetPath;
        }
        // 移除已有扩展名并添加.docx
        int lastDotIndex = targetPath.lastIndexOf('.');
        if (lastDotIndex > 0) {
            return targetPath.substring(0, lastDotIndex) + ".docx";
        }
        return targetPath + ".docx";
    }

    /**
     * 清理临时文件
     */
    private void cleanTempFiles() {
        try {
            File tempDir = new File(TEMP_FILE_PATH);
            if (tempDir.exists()) {
                FileUtils.deleteDirectory(tempDir);
                log.info("临时文件已清理，目录:{}", TEMP_FILE_PATH);
            }
        } catch (IOException e) {
            log.warn("清理临时文件失败", e);
        }
    }

    /**
     * 添加ER图到文档
     */
    private void addERDiagramToDocument(XWPFDocument document, Long erDiagramId, String caption) {
        try {
            // 从数据库获取ER图的Base64数据
            String base64Data = erDiagramService.getPictureBase64ById(erDiagramId);

            if (base64Data != null && !base64Data.trim().isEmpty()) {
                log.info("成功获取ER图数据，ID: {}", erDiagramId);

                // 处理Base64数据（移除可能的data URL前缀）
                String pureBase64 = extractPureBase64(base64Data);

                // 解码Base64为字节数组
                byte[] imageData = Base64.getDecoder().decode(pureBase64);

                // 添加图片到文档
                addImageToDocument(document, imageData, caption);

            } else {
                log.warn("未找到ER图数据，ID: {}", erDiagramId);
                createNormalParagraph(document, "【提示】ER图数据未找到，请检查数据库中的ER图记录。");
            }

        } catch (Exception e) {
            log.error("添加ER图到文档失败，ID: {}", erDiagramId, e);
            createNormalParagraph(document, "【错误】ER图加载失败: " + e.getMessage());
        }
    }

    /**
     * 从Base64数据中提取纯Base64内容（移除data URL前缀）
     */
    private String extractPureBase64(String base64Data) {
        if (base64Data.startsWith("data:")) {
            // 移除data URL前缀，如"data:image/png;base64,"
            int commaIndex = base64Data.indexOf(',');
            if (commaIndex > 0) {
                return base64Data.substring(commaIndex + 1);
            }
        }
        return base64Data;
    }

    /**
     * 图片添加方法
     */
    private void addImageToDocument(XWPFDocument document, byte[] imageData, String caption) {
        try {
            // 检测图片格式
            String imageFormat = detectImageFormat(imageData);
            int pictureType = getPictureType(imageFormat);

            // 获取图片原始尺寸
            Dimension originalSize = getImageDimensions(imageData, imageFormat);

            // 使用紧凑缩放
            Dimension compactSize = compactScale(originalSize);

            // 添加图片
            XWPFParagraph paragraph = document.createParagraph();
            paragraph.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun run = paragraph.createRun();

            String filename = "image_" + System.currentTimeMillis() + "." + imageFormat;

            run.addPicture(new ByteArrayInputStream(imageData),
                    pictureType,
                    filename,
                    Units.toEMU(compactSize.getWidth()),
                    Units.toEMU(compactSize.getHeight()));

            // 添加图片标题
            XWPFParagraph captionParagraph = document.createParagraph();
            captionParagraph.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun captionRun = captionParagraph.createRun();
            captionRun.setText(caption);
            captionRun.setFontSize(10);
            captionRun.setItalic(true);

        } catch (Exception e) {
            log.error("添加图片失败", e);
            // 错误处理...
        }
    }

    /**
     * 获取图片原始尺寸
     */
    private Dimension getImageDimensions(byte[] imageData, String imageFormat) {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(imageData)) {
            BufferedImage image = ImageIO.read(bis);
            if (image != null) {
                return new Dimension(image.getWidth(), image.getHeight());
            }
        } catch (IOException e) {
            log.warn("无法获取图片尺寸，使用默认尺寸", e);
        }

        // 如果无法获取图片尺寸，使用适合页面的默认尺寸
        return new Dimension(400, 300);
    }

    /**
     * 紧凑缩放
     */
    private Dimension compactScale(Dimension originalSize) {
        int originalWidth = originalSize.width;
        int originalHeight = originalSize.height;

        // 设置限制尺寸
        int maxWidth = 380;   // 约10cm
        int maxHeight = 450;  // 约12cm

        if (originalWidth <= maxWidth && originalHeight <= maxHeight) {
            // 如果图片已经很小，保持原尺寸或轻微缩小
            if (originalWidth > 300) {
                double scaleRatio = 0.85;
                return new Dimension(
                        (int) (originalWidth * scaleRatio),
                        (int) (originalHeight * scaleRatio)
                );
            }
            return originalSize;
        }

        // 计算缩放比例
        double widthRatio = (double) maxWidth / originalWidth;
        double heightRatio = (double) maxHeight / originalHeight;
        double scaleRatio = Math.min(widthRatio, heightRatio);

        // 手动调整缩放比例
        scaleRatio = scaleRatio * 1.1;

        int scaledWidth = (int) (originalWidth * scaleRatio);
        int scaledHeight = (int) (originalHeight * scaleRatio);

        return new Dimension(scaledWidth, scaledHeight);
    }

    /**
     * 检测图片格式
     */
    private String detectImageFormat(byte[] imageData) {
        if (imageData.length > 8) {
            // PNG: 89 50 4E 47 0D 0A 1A 0A
            if (imageData[0] == (byte) 0x89 && imageData[1] == (byte) 0x50 &&
                    imageData[2] == (byte) 0x4E && imageData[3] == (byte) 0x47) {
                return "png";
            }
            // JPEG: FF D8 FF
            if (imageData[0] == (byte) 0xFF && imageData[1] == (byte) 0xD8 &&
                    imageData[2] == (byte) 0xFF) {
                return "jpg";
            }
            // GIF: GIF8
            if (imageData[0] == 'G' && imageData[1] == 'I' && imageData[2] == 'F' &&
                    imageData[3] == '8') {
                return "gif";
            }
        }
        return "png"; // 默认格式
    }

    /**
     * 获取POI图片类型
     */
    private int getPictureType(String imageFormat) {
        switch (imageFormat.toLowerCase()) {
            case "jpg":
            case "jpeg":
                return XWPFDocument.PICTURE_TYPE_JPEG;
            case "png":
                return XWPFDocument.PICTURE_TYPE_PNG;
            case "gif":
                return XWPFDocument.PICTURE_TYPE_GIF;
            case "bmp":
                return XWPFDocument.PICTURE_TYPE_BMP;
            default:
                return XWPFDocument.PICTURE_TYPE_PNG;
        }
    }

    /**
     * 创建角色权限表格
     */
    private void createRoleRelationTable(XWPFDocument document, List<RoleRelationDto> roleRelations, String tableName) {
        if (roleRelations == null || roleRelations.isEmpty()) {
            createNormalParagraph(document, "未找到角色权限数据");
            return;
        }

        // 创建表格标题
        XWPFParagraph titleParagraph = document.createParagraph();
        titleParagraph.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun titleRun = titleParagraph.createRun();
        titleRun.setText(tableName);
        titleRun.setBold(true);
        titleRun.setFontSize(14);

        // 创建表格(4列: 序号, 角色, 模块, 功能)
        XWPFTable table = document.createTable(roleRelations.size() + 1, 4);

        // 设置表格总宽度
        CTTblWidth tblWidth = table.getCTTbl().addNewTblPr().addNewTblW();
        tblWidth.setW(BigInteger.valueOf(9000)); // 设置表格总宽度
        tblWidth.setType(STTblWidth.DXA);

        // 修复：确保 tblGrid 存在，如果不存在则创建
        CTTbl ctTbl = table.getCTTbl();
        CTTblGrid tblGrid = ctTbl.getTblGrid();
        if (tblGrid == null) {
            tblGrid = ctTbl.addNewTblGrid();
        }

        // 设置各列宽度
        addGridCol(tblGrid, 800);   // 序号列
        addGridCol(tblGrid, 2000);  // 角色列
        addGridCol(tblGrid, 2500);  // 模块列
        addGridCol(tblGrid, 2700);  // 功能列

        // 设置表头
        XWPFTableRow headerRow = table.getRow(0);
        headerRow.getCell(0).setText("序号");
        headerRow.getCell(1).setText("角色");
        headerRow.getCell(2).setText("模块");
        headerRow.getCell(3).setText("功能");

        // 设置表头样式
        for (int i = 0; i < 4; i++) {
            XWPFTableCell cell = headerRow.getCell(i);
            cell.getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
            XWPFRun run = cell.getParagraphs().get(0).createRun();
            run.setBold(true);

            // 设置单元格宽度
            setCellWidth(cell, getColumnWidth(i));
        }

        // 填充数据
        for (int i = 0; i < roleRelations.size(); i++) {
            RoleRelationDto dto = roleRelations.get(i);
            XWPFTableRow row = table.getRow(i + 1);

            // 序号
            row.getCell(0).setText(String.valueOf(i + 1));
            // 角色
            row.getCell(1).setText(dto.getName() != null ? dto.getName() : "");
            // 模块
            row.getCell(2).setText(dto.getModule() != null ? dto.getModule() : "");
            // 功能
            row.getCell(3).setText(dto.getFunction() != null ? dto.getFunction() : "");

            // 设置数据行单元格宽度和居中对齐
            for (int j = 0; j < 4; j++) {
                XWPFTableCell cell = row.getCell(j);
                setCellWidth(cell, getColumnWidth(j));
                cell.getParagraphs().get(0).setAlignment(ParagraphAlignment.CENTER);
            }
        }
    }

    /**
     * 添加网格列
     */
    private void addGridCol(CTTblGrid tblGrid, int width) {
        CTTblGridCol gridCol = tblGrid.addNewGridCol();
        gridCol.setW(BigInteger.valueOf(width));
    }

    /**
     * 获取指定列的宽度
     */
    private int getColumnWidth(int columnIndex) {
        switch (columnIndex) {
            case 0: return 800;   // 序号列
            case 1: return 2000;  // 角色列
            case 2: return 2500;  // 模块列
            case 3: return 2700;  // 功能列
            default: return 2000; // 默认宽度
        }
    }

    /**
     * 设置单元格宽度
     */
    private void setCellWidth(XWPFTableCell cell, int width) {
        CTTcPr tcpr = cell.getCTTc().getTcPr();
        if (tcpr == null) {
            tcpr = cell.getCTTc().addNewTcPr();
        }
        CTTblWidth cellWidth = tcpr.getTcW();
        if (cellWidth == null) {
            cellWidth = tcpr.addNewTcW();
        }
        cellWidth.setW(BigInteger.valueOf(width));
        cellWidth.setType(STTblWidth.DXA);
    }



}

