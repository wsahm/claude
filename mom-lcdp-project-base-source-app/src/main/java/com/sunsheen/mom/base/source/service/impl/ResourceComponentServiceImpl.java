package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import com.deepoove.poi.data.Pictures;
import com.sunsheen.jfids.das.spring.common.utils.DateUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.base.source.api.MomProjectGenerateApi;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import cn.hutool.core.util.ZipUtil;
import com.sunsheen.mom.base.source.pojo.dto.MomResourceComponentExcelDTO;
import com.sunsheen.mom.base.source.pojo.entity.ProjectReferenceRecord;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.ResourceComponent;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceComponentEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.repository.ProjectReferenceRecordRepository;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceComponentRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.ResourceComponentService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.chromedriver.renderer.service.ChromeDriverImageService;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.QueryRefParams;
import com.sunsheen.mom.common.pojo.dto.RefInfoDto;
import com.sunsheen.mom.common.utils.DocxUtils;

import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ResourceComponentServiceImpl implements ResourceComponentService {
    @Resource
    private ResourceComponentRepository resourceComponentRepository;
    @Resource
    private BaseSourceProperties baseSourceProperties;
    @Resource
    private ResourceRepository resourceRepository;
    @Resource
    public StorageStrategy storageStrategy;
    @Resource
    private ReferenceRepository referenceRepository;
    @Resource
    private ProjectReferenceRecordRepository projectReferenceRecordRepository;
    @Resource
    private MomProjectGenerateApi momProjectGenerateApi;
    @Resource
    private ChromeDriverImageService chromeDriverImageService;
    @Value("${mom.project-generate.web-url:}")
    private String webUrl;


    @Override
    public Restful<?> updateComponentDescriptions(List<MomResourceComponentExcelDTO> excelDataList) {
        if (excelDataList == null || excelDataList.isEmpty()) {
            return Restful.error("Excel数据为空");
        }

        // 提取所有componentName
        List<String> componentNames = excelDataList.stream()
                .map(MomResourceComponentExcelDTO::getComponentName)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (componentNames.isEmpty()) {
            return Restful.error("Excel中没有有效的构件名称");
        }

        // 批量查ResourceComponent
        List<ResourceComponent> components = resourceComponentRepository.findAllByNameIn(componentNames);
        Map<String, ResourceComponent> componentMap = components.stream()
                .collect(Collectors.toMap(ResourceComponent::getName, component -> component));

        // 遍历Excel数据
        List<ResourceComponent> componentsToUpdate = new ArrayList<>();
        for (MomResourceComponentExcelDTO excelData : excelDataList) {
            if (excelData.getComponentName() != null) {
                ResourceComponent component = componentMap.get(excelData.getComponentName());
                if (component != null) {
                    // 将description更新为componentName
                    component.setDescription(excelData.getInstruction());
                    componentsToUpdate.add(component);
                }
            }
        }

        // 更新
        if (!componentsToUpdate.isEmpty()) {
            resourceComponentRepository.saveAll(componentsToUpdate);
        }

        return Restful.ok("成功更新了 " + componentsToUpdate.size() + " 个resourceComponent的描述信息");
    }
    /**
     * 内部上下文类，用于传递数据库查询结果
     */
    @Data
    @AllArgsConstructor
    private static class ReportContext {
        List<ResourceComponent> components;
        Map<String, ResourceComponent> nameToComponentMap; // 优化：用于Excel导入时的快速查找
        Map<String, com.sunsheen.mom.base.source.pojo.entity.Resource> resourceMap;
        Map<String, List<Reference>> refMap;
        Map<String, List<ProjectReferenceRecord>> recordMap;
        List<RefInfoDto> refData;
    }

    /**
     * 定义一个函数式接口，用于处理具体的任务提交逻辑
     */
    @FunctionalInterface
    private interface TaskSubmitter {
        void submit(ThreadPoolExecutor executor, List<Map<String, Object>> resultList, ReportContext ctx);
    }


    @Override
    public Restful<File> exportComponentReportByExcel(MultipartFile file) throws IOException {
        // 1. 解析Excel
        ExcelReader reader = ExcelUtil.getReader(file.getInputStream(), "指标4.1.1-200个(改名)");
        List<List<Object>> rows = reader.read();

        // 2. 调用通用导出逻辑，传入Excel特定的处理逻辑
        return executeExport((executor, resultList, ctx) -> {
            for (int i = 1; i < rows.size(); i++) {
                List<Object> row = rows.get(i);
                if (row.size() < 2) continue;
                int finalI = i;
                executor.execute(() -> {
                    try {
                        String componentName = (String) row.get(1);
                        // 优化：使用Map查找代替Stream遍历，提升性能
                        ResourceComponent component = ctx.nameToComponentMap.get(componentName);
                        if (component == null) {
                            // Excel特有的：找不到构件时添加空数据
                            resultList.add(Map.of(
                                    "code", "", "name", componentName,
                                    "desc", "", "record", "", "index", finalI,
                                    "page", List.of(), "flow", List.of(), "service", List.of()
                            ));
                            return;
                        }
                        // 通用处理
                        Map<String, Object> compData = getCompData(component, ctx.refMap, ctx.recordMap, ctx.refData, ctx.resourceMap);
                        compData.put("index", finalI);
                        resultList.add(compData);
                    } catch (Exception e) {
                        log.error("处理Excel行数据失败: {}", row, e);
                    }
                });
            }
        });
    }

    @Override
    public Restful<File> exportComponentReport() {
        // 调用通用导出逻辑，传入全量遍历逻辑
        return executeExport((executor, resultList, ctx) -> {
            for (int i = 0; i < ctx.components.size(); i++) {
                ResourceComponent component = ctx.components.get(i);
                int finalI = i;
                executor.execute(() -> {
                    try {
                        Map<String, Object> compData = getCompData(component, ctx.refMap, ctx.recordMap, ctx.refData, ctx.resourceMap);
                        compData.put("index", finalI);
                        resultList.add(compData);
                    } catch (Exception e) {
                        log.error("处理构件数据失败: {}", component.getName(), e);
                    }
                });
            }
        });
    }


    /**
     * 通用导出执行器
     */
    private Restful<File> executeExport(TaskSubmitter taskSubmitter) {
        // 1. 基础环境准备
        String tmpPath = Paths.get(baseSourceProperties.getTmpPath(), IdUtil.getSnowflakeNextIdStr()).toString();
        FileUtil.mkdir(tmpPath);

        Map<String, Object> finalData = new HashMap<>();
        finalData.put("year", DateUtil.year(new Date()));
        finalData.put("month", DateUtil.month(new Date()) + 1);

        // 2. 准备上下文数据 (一次性查询DB)
        ReportContext context = prepareContext();

        // 3. 线程池准备
        ThreadPoolExecutor executor = new ThreadPoolExecutor(3, 5, 1000, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(), Thread.ofVirtual().factory());
        List<Map<String, Object>> compList = new CopyOnWriteArrayList<>();
        try {
            // 4. 执行具体的任务提交逻辑 (回调)
            taskSubmitter.submit(executor, compList, context);

            // 5. 等待结束
            executor.shutdown();
            // 建议使用 Long.MAX_VALUE 防止等待时间不足，原代码 Integer.MAX_VALUE 也足够长
            boolean finished = executor.awaitTermination(Long.MAX_VALUE, TimeUnit.SECONDS);
            if (!finished) {
                log.warn("线程池等待超时，部分数据可能未生成");
            }
        } catch (InterruptedException e) {
            log.error("导出任务被中断", e);
            Thread.currentThread().interrupt();
            throw new DasException("导出任务中断", e);
        } catch (Exception e) {
            log.error("获取构件使用说明数据失败", e);
            throw new DasException(e);
        }
        compList.sort(Comparator.comparingInt(item -> (int) item.get("index")));
        // 6. 生成报告
        finalData.put("compList", compList);
        File out = Paths.get(tmpPath, "构件使用说明.docx").toFile();
        return generate(out, tmpPath, finalData);
    }

    /**
     * 集中获取所有数据库依赖数据
     */
    private ReportContext prepareContext() {
        // 遍历所有ResourceComponent
        List<ResourceComponent> components = resourceComponentRepository.findAll();

        // 构造名称映射，优化查找性能 (Excel导入时非常有用)
        Map<String, ResourceComponent> nameMap = components.stream()
                .collect(Collectors.toMap(ResourceComponent::getName, c -> c, (v1, v2) -> v1));

        // 找到资源
        List<String> resourceId = components.stream().map(ResourceComponent::getResourceId).distinct().toList();
        List<com.sunsheen.mom.base.source.pojo.entity.Resource> resources = resourceRepository.findByIdIn(resourceId);
        Map<String, com.sunsheen.mom.base.source.pojo.entity.Resource> resourceMap = resources.stream()
                .collect(Collectors.toMap(com.sunsheen.mom.base.source.pojo.entity.Resource::getId, resource -> resource));

        // 找子资源
        List<Reference> refs = referenceRepository.findAllByParentIn(resources);
        Map<String, List<Reference>> refMap = refs.stream().collect(Collectors.groupingBy(item -> item.getParent().getId()));

        // 找使用追溯记录
        List<ProjectReferenceRecord> records = projectReferenceRecordRepository.findAllByResourceIn(resources);
        Map<String, List<ProjectReferenceRecord>> recordMap = records.stream().collect(Collectors.groupingBy(item -> item.getResource().getId()));

        List<RefInfoDto> refData = getRefData(recordMap);

        return new ReportContext(components, nameMap, resourceMap, refMap, recordMap, refData);
    }

    private Map<String, Object> getCompData(ResourceComponent component, Map<String, List<Reference>> refMap,
                                            Map<String, List<ProjectReferenceRecord>> recordMap, List<RefInfoDto> refData,
                                            Map<String, com.sunsheen.mom.base.source.pojo.entity.Resource> resourceMap) {
        Map<String, Object> compData = new HashMap<>();
        compData.put("name", component.getName());
        compData.put("desc", component.getDescription());
        compData.put("record", "");
        compData.put("code", "");
        compData.put("page", null);
        compData.put("flow", null);
        compData.put("service", null);
        com.sunsheen.mom.base.source.pojo.entity.Resource resource = resourceMap.get(component.getResourceId());
        if (Objects.isNull(resource)) {
            return compData;
        }
        File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
        if (!file.exists()) {
            return compData;
        }
        String context = FileUtil.readString(file);
        // 子资源
        List<Reference> refList = refMap.getOrDefault(component.getResourceId(), new ArrayList<>());
        compData.put("code", resource.getCode());
        //找到资源使用追溯取第一条作为构件的上传路径
        List<ProjectReferenceRecord> list = recordMap.getOrDefault(resource.getId(), new ArrayList<>());
        AtomicReference<String> projectName = new AtomicReference<>("");
        if (!list.isEmpty()) {
            ProjectReferenceRecord record = list.getFirst();
            refData.stream().filter(item -> Objects.equals(item.getProjectName(), record.getProjectName())
                            && Objects.equals(item.getCode(), record.getRefCode()))
                    .findFirst().ifPresent(refInfoDto -> {
                        compData.put("record", refInfoDto.getProjectAsName() + "->" + refInfoDto.getCodeName());
                        projectName.set(record.getProjectName());
                    });
        }
        // 如果是页面渲染构件需要将对应的页面截图写出来
        if (component.getType().equals(ResourceComponentEnums.businessComponentType.getValue())) {
            Map<String, Object> page = new HashMap<>();
            File icon = storageStrategy.getFile(BucketEnums.ICON.toString(), resource.getIcon());
            if (FileUtil.exist(icon)) {
                page.put("img", DocxUtils.getAutoFitImage(icon.getAbsolutePath()));
            }
            // 找资源子资源的页面
            handlerChildData(refList, page, ResourceTypeEnums.page.name(), "row_pages", List.of(), projectName.get());
            compData.put("page", page);
        }
        // 如果是页面逻辑构件需要将对应的逻辑流找出来
        if (component.getType().equals(ResourceComponentEnums.pageFlowSystemComponentType.getValue())) {
            Map<String, Object> flow = new HashMap<>();
            List<String> codes = findCode(Constants.PAGE_FLOW_CODE_PREFIX_PL + ".", 4, context);
            handlerChildData(refList, flow, ResourceTypeEnums.pageFlowSystemComponent.name(), "row_flows", codes, projectName.get());
            compData.put("flow", flow);
        }
        // 如果是服务构件需要将对应的服务装配找出来
        if (component.getType().equals(ResourceComponentEnums.serviceAssembleType.getValue())) {
            Map<String, Object> service = new HashMap<>();
            handlerChildData(refList, service, ResourceTypeEnums.assemble.name(), "row_services", List.of(), projectName.get());
            compData.put("service", service);
        }
        return compData;
    }

    private Restful<File> generate(File out, String tmpPath, Map<String, Object> data) {
        try {
            ClassPathResource resource = new ClassPathResource(BaseSourceConstants.COMP_REORT_TEMPLATE);
            File input = FileUtil.writeFromStream(resource.getInputStream(), Paths.get(tmpPath, "template.docx").toFile());
            DocxUtils.generate(input.getAbsolutePath(), out.getAbsolutePath(), data);
            return Restful.okWithData(out);
        } catch (IOException e) {
            log.error("生成报告失败", e);
            return Restful.error("生成报告失败，原因：" + e.getMessage());
        }
    }

    private List<RefInfoDto> getRefData(Map<String, List<ProjectReferenceRecord>> recordMap) {
        List<QueryRefParams> queryRefParams = recordMap.values().stream().map(list -> {
            if (list.isEmpty()) {
                return null;
            }
            // 取第一条记录
            ProjectReferenceRecord record = list.getFirst();
            String projectName = record.getProjectName();
            String refCode = record.getRefCode();
            return new QueryRefParams(projectName, refCode);
        }).filter(Objects::nonNull).toList();
        // 工程管理中拿到这些数据的信息
        Restful<List<RefInfoDto>> restful = momProjectGenerateApi.getCodeInfo(queryRefParams);
        if (!restful.isSuccess()) {
            throw new DasException(restful.getMsg());
        }
        return restful.getData();
    }

    /**
     * 找内容中的code
     * @param startKey
     * @param length
     * @param context
     * @return
     */
    private List<String> findCode(String startKey, int length, String context) {
        List<String> resultList = new ArrayList<>();
        if (context == null || startKey == null || length <= 0) {
            return resultList;
        }
        try {
            // 如果你的“随机字符”仅限数字和字母（推荐）：
            String regex = Pattern.quote(startKey) + "[a-zA-Z0-9]{" + length + "}";
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(context);
            while (matcher.find()) {
                resultList.add(matcher.group());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return resultList.stream().distinct().toList();
    }

    private void handlerChildData(List<Reference> refList, Map<String, Object> compData, String type, String key, List<String> codes, String projectName) {
        List<Reference> list = refList.stream().filter(item ->
                item.getResource().getResourceType().getCode().equals(type)).toList();
        List<Map<String, Object>> flows = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            Reference reference = list.get(i);
            com.sunsheen.mom.base.source.pojo.entity.Resource flow = reference.getResource();
            if (!codes.isEmpty() && !codes.contains(flow.getCode())) {
                continue;
            }
            Map<String, Object> flowData = new HashMap<>();
            flowData.put("index", i + 1);
            flowData.put("name", flow.getName());
            flowData.put("desc", flow.getDescription());
            // 如果是页面逻辑流则需要写其逻辑图
            if (flow.getResourceType().getCode().equals(ResourceTypeEnums.pageFlowSystemComponent.name())) {
                byte[] img = chromeDriverImageService.generateImage(1500, 700, webUrl + "/hearken_lowcode/system/pflow/editor/index.vue?showOnly=true&code=" + flow.getCode() + "&project=" + projectName, "dnd-flow");
                flowData.put("flow_img", DocxUtils.getAutoFitImage(img));
            }
            // 如果是服务装配则需要写其节点图
            if (flow.getResourceType().getCode().equals(ResourceTypeEnums.assemble.name())) {
                byte[] img = chromeDriverImageService.generateImage(1500, 700, webUrl + "/hearken-service-font-vue/temple?code=" + flow.getCode() + "&project=" + projectName);
                flowData.put("ass_img", DocxUtils.getAutoFitImage(img));
            }
            flows.add(flowData);
        }
        compData.put(key, flows);
    }

    @Override
    public File downloadAllResourcesAsZip() {
        List<ResourceComponent> components = resourceComponentRepository.findAll();
        List<String> list = components.stream().map(ResourceComponent::getResourceId).toList();
        List<com.sunsheen.mom.base.source.pojo.entity.Resource> resources = resourceRepository.findByIdIn(list);
        Map<String, com.sunsheen.mom.base.source.pojo.entity.Resource> resourceMap = resources
                .stream().collect(Collectors.toMap(com.sunsheen.mom.base.source.pojo.entity.Resource::getId, Function.identity()));
        //找子资源
        List<Reference> refs = referenceRepository.findAllByParentIn(resources);
        Map<String, List<Reference>> refMap = refs.stream().collect(Collectors.groupingBy(item -> item.getParent().getId()));
        // 创建临时目录
        File tmpFile = Paths.get(baseSourceProperties.getTmpPath(), IdUtil.getSnowflakeNextIdStr()).toFile();
        for (ResourceComponent component : components) {
            com.sunsheen.mom.base.source.pojo.entity.Resource resource = resourceMap.get(component.getResourceId());
            if (Objects.isNull(resource)) {
                continue;
            }
            // 创建存放该构件的目录
            File file = Paths.get(tmpFile.getAbsolutePath(), component.getName()).toFile();
            FileUtil.mkdir(file);
            // 如果构件是页面渲染构件
            if (component.getType().equals(ResourceComponentEnums.businessComponentType.getValue())) {
                // 打包资源本身
                File resourceFile = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
                if (resourceFile.exists()) {
                    FileUtil.copyFile(resourceFile, file);
                }
                copyChildResource(refMap, resource.getId(), ResourceTypeEnums.page.name(), file);
            }
            // 如果构件是页面逻辑构件
            if (component.getType().equals(ResourceComponentEnums.pageFlowSystemComponentType.getValue())) {
                copyChildResource(refMap, resource.getId(), ResourceTypeEnums.pageFlowSystemComponent.name(), file);
            }
            // 如果构件是服务构件
            if (component.getType().equals(ResourceComponentEnums.serviceAssembleType.getValue())) {
                copyChildResource(refMap, resource.getId(), ResourceTypeEnums.assemble.name(), file);
            }
        }
        // 打包
        String zipFile = Paths.get(baseSourceProperties.getTmpPath(), IdUtil.getSnowflakeNextIdStr(), "构件元数据.zip").toString();
        FileUtil.mkdir(Paths.get(zipFile).getParent());
        return ZipUtil.zip(tmpFile.getAbsolutePath(), zipFile);
    }

    private void copyChildResource(Map<String, List<Reference>> refMap, String resourceId, String type, File parentFile) {
        List<Reference> list = refMap.getOrDefault(resourceId, new ArrayList<>());
        for (Reference reference : list) {
            com.sunsheen.mom.base.source.pojo.entity.Resource resource = reference.getResource();
            if (!resource.getResourceType().getCode().equals(type)) {
                continue;
            }
            File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
            if (!file.exists()) {
                continue;
            }
            FileUtil.copyFile(file, parentFile);
        }
    }
}
