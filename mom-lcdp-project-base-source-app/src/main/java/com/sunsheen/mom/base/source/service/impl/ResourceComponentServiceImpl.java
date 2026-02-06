package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import com.sunsheen.jfids.das.spring.common.utils.DateUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.api.MomProjectGenerateApi;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import cn.hutool.core.util.ZipUtil;
import com.sunsheen.mom.base.source.pojo.dto.MomResourceComponentExcelDTO;
import com.sunsheen.mom.base.source.pojo.dto.ResourceCompLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.ProjectReferenceRecord;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.ResourceComponent;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceComponentEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.query.CompTreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceCompVo;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.repository.ProjectReferenceRecordRepository;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceComponentRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.base.source.service.ResourceComponentService;
import com.sunsheen.mom.base.source.service.ResourceService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.chromedriver.renderer.service.ChromeDriverImageService;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.dto.QueryRefParams;
import com.sunsheen.mom.common.pojo.dto.RefInfoDto;
import com.sunsheen.mom.common.utils.DocxUtils;

import jakarta.annotation.Resource;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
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
    @Resource
    private IamService iamService;
    @Resource
    private ResourceService resourceService;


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
    public Restful<ComponentTreeVo> tree(CompTreeQueryParams params) {
        ComponentTreeVo componentTreeVo = new ComponentTreeVo();
        componentTreeVo.setId("-1");
        componentTreeVo.setName("全部构件");
        componentTreeVo.setIsLeaf(false);
        componentTreeVo.setParentId(null);
        Map<String, ResourceComponent> map = resourceComponentRepository.findAllByType(params.getComponentType()).stream().collect(Collectors.toMap(ResourceComponent::getId, Function.identity()));
        componentTreeVo.setChildren(getChildren(resourceRepository.findAllByResourceType_code(ResourceTypeEnums.domain.name()), params, map));
        // 没有父级的则给到临时里面去
        if (!map.isEmpty()) {
            List<ComponentTreeVo> list = map.values().stream().map(it -> {
                ComponentTreeVo vo = new ComponentTreeVo();
                vo.setIsLeaf(true);
                vo.setNum(0);
                vo.setComponentCount(1);
                vo.setName(it.getName());
                vo.setChildren(new ArrayList<>());
                vo.setId(it.getResourceId());
                return vo;
            }).toList();
            Optional<ComponentTreeVo> first = componentTreeVo.getChildren().stream().filter(it -> it.getName().equals(BaseSourceConstants.OTHER_DOMAIN_NAME)).findFirst();
            first.ifPresent(treeVo -> {
                treeVo.getChildren().addAll(list);
                treeVo.setNum(treeVo.getChildren().size());
                treeVo.setComponentCount(treeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
            });
        }
        componentTreeVo.setNum(componentTreeVo.getChildren().size());
        componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
        return Restful.<ComponentTreeVo>builder().data(componentTreeVo).count(componentTreeVo.getComponentCount()).build();
    }

    @Override
    public Restful<?> findAll(String componentType) {
        return Restful.okWithData(resourceComponentRepository.findAllByType(componentType));
    }

    @Override
    public Restful<?> update(ResourceCompVo resourceVo) {
        ResourceComponent component = resourceComponentRepository.findByTypeAndResourceId(resourceVo.getComponentType(), resourceVo.getId());
        if (component == null) {
            return Restful.error("没有对应的构件");
        }
        component.setName(resourceVo.getName());
        component.setDescription(resourceVo.getDescription());
        resourceComponentRepository.save(component);
        return Restful.ok("更新成功");
    }

    @Override
    public Restful<?> findAll(ResourceCompLimitDto limitDto) {
        int page = Math.max(limitDto.getPage() - 1, 0);
        int limit = limitDto.getLimit();
        String vagueName = limitDto.getName();
        Specification<ResourceComponent> specification = (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> list = new ArrayList<>();
            list.add(criteriaBuilder.equal(root.get("type"), limitDto.getComponentType()));
            if (StrUtil.isNotEmpty(limitDto.getType())) {
                List<ResourceTypeEnums> needTypes = List.of(
                        ResourceTypeEnums.domain,
                        ResourceTypeEnums.businessComponent,
                        ResourceTypeEnums.subDomain
                );
                List<String> data = resourceService.getAllChildResourceTypeIds(limitDto.getType(), needTypes).getData();

                resourceRepository.findById(limitDto.getType()).ifPresent(it -> {
                    if (it.getCode().equals(BaseSourceConstants.OTHER_DOMAIN_CODE)) {
                        // ✅ 关联查询：ResourceComponent -> Resource -> Reference
                        Join<ResourceComponent, Resource> resourceJoin = root.join("resource", JoinType.LEFT);
                        Join<Resource, Reference> referenceJoin = resourceJoin.join("references", JoinType.LEFT);

                        // ✅ 条件1：resourceId 在 data 中
                        Predicate inDataPredicate = root.get("resourceId").in(data);

                        // ✅ 条件2：Reference.parent 为空
                        Predicate parentNullPredicate = criteriaBuilder.isNull(referenceJoin.get("parent"));

                        // ✅ 使用 OR 组合
                        list.add(criteriaBuilder.or(inDataPredicate, parentNullPredicate));
                    } else {
                        // 非 OTHER_DOMAIN_CODE
                        if (CollUtil.isNotEmpty(data)) {
                            list.add(root.get("resourceId").in(data));
                        }
                    }
                });
            }
            if (StrUtil.isNotEmpty(vagueName)) {
                list.add(criteriaBuilder.like(root.get("name"), "%" + vagueName + "%"));
            }
            if (StrUtil.isNotEmpty(limitDto.getId())) {
                list.add(criteriaBuilder.equal(root.join("resource", JoinType.LEFT).get("id"), limitDto.getId()));
            }
            return criteriaBuilder.and(list.toArray(new Predicate[0]));
        };
        Page<ResourceComponent> leaf = resourceComponentRepository.findAll(specification, PageRequest.of(page, limit));
        List<String> resourceIds = leaf.getContent().stream().map(ResourceComponent::getResourceId).toList();
        Map<String, com.sunsheen.mom.base.source.pojo.entity.Resource> resourceMap =
                resourceRepository.findByIdIn(resourceIds).stream().collect(Collectors.toMap(it -> it.getId(), Function.identity()));
        List<com.sunsheen.mom.base.source.pojo.entity.Resource> list = leaf.getContent().stream().map(it -> {
            com.sunsheen.mom.base.source.pojo.entity.Resource resource = resourceMap.get(it.getResourceId());
            resource.setName(it.getName());
            resource.setDescription(it.getDescription());
            return resource;
        }).toList();
        return Restful.builder()
                .count((int) leaf.getTotalElements()).data(list).build();
    }

    @Override
    public Restful<?> find(String compId, String componentType) {
        ResourceComponent component = resourceComponentRepository.findByTypeAndResourceId(componentType, compId);
        if (component == null) {
            return Restful.error("没有对应的构件");
        }
        Optional<com.sunsheen.mom.base.source.pojo.entity.Resource> optional = resourceRepository.findById(component.getResourceId());
        com.sunsheen.mom.base.source.pojo.entity.Resource resource = optional.get();
        if (null == resource.getCreator() || BaseSourceConstants.DEFAULT_USER.equals(resource.getCreator())) {
            resource.setCreator(BaseSourceConstants.DEFAULT_USER);
            return Restful.okWithData(resource);
        }
        IamAccountDto dto = iamService.getUserById(resource.getCreator());
        if (Objects.nonNull(dto)) {
            resource.setCreator(dto.getName());
        }
        resource.setName(component.getName());
        resource.setDescription(component.getDescription());
        return Restful.builder().data(resource).msg("获取成功").build();
    }

    private List<ComponentTreeVo> getChildren(List<com.sunsheen.mom.base.source.pojo.entity.Resource> resources, CompTreeQueryParams params, Map<String, ResourceComponent> map) {
        List<ComponentTreeVo> result = new ArrayList<>();
        if (resources == null || resources.isEmpty()) {
            return result;
        }
        List<Reference> list = referenceRepository.findByResource_resourceType_codeAndParentIn(ResourceTypeEnums.businessComponent.name(), resources);
        Map<String, List<Reference>> groupMap = list.stream().collect(Collectors.groupingBy(v -> v.getParent().getId()));

        List<ResourceComponent> components = new ArrayList<>();
        if (resources.stream().anyMatch(it -> it.getResourceType().getCode().equals(ResourceTypeEnums.businessComponent.name()))) {
            components.addAll(resourceComponentRepository.findAllByTypeAndResourceIdIn(params.getComponentType(),
                    resources.stream().map(com.sunsheen.mom.base.source.pojo.entity.Resource::getId).distinct().toList()));
        }
        for (com.sunsheen.mom.base.source.pojo.entity.Resource resource : resources) {
            if (!resource.getResourceType().getCode().equals(ResourceTypeEnums.businessComponent.name()) &&
                    !resource.getResourceType().getCode().equals(ResourceTypeEnums.domain.name()) &&
                    !resource.getResourceType().getCode().equals(ResourceTypeEnums.subDomain.name())) {
                continue;
            }
            ComponentTreeVo component = new ComponentTreeVo();
            component.setId(resource.getId());
            component.setName(resource.getName());
            if (Objects.nonNull(groupMap.get(resource.getId()))) {
                List<com.sunsheen.mom.base.source.pojo.entity.Resource> children = groupMap.get(resource.getId()).stream().map(Reference::getResource).toList();
                component.setChildren(getChildren(children, params, map));
            }else {
                component.setChildren(new ArrayList<>());
                if (!resource.getResourceType().getCode().equals(ResourceTypeEnums.businessComponent.name()) &&
                        !resource.getResourceType().getCode().equals(ResourceTypeEnums.domain.name()) &&
                        !resource.getResourceType().getCode().equals(ResourceTypeEnums.subDomain.name())) {
                    continue;
                }
            }
            component.setIsLeaf(resource.getResourceType().getCode().equals(ResourceTypeEnums.businessComponent.name()));
            component.setNum(component.getChildren().size());
            component.setComponentCount(component.getIsLeaf()?1:component.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
            // 叶子节点需要重新设置名称
            if (component.getIsLeaf()) {
                Optional<ResourceComponent> optional = components.stream().filter(it -> it.getResourceId().equals(resource.getId())).findFirst();
                if (optional.isEmpty()) {
                    continue;
                }
                ResourceComponent resourceComponent = optional.get();
                map.remove(resourceComponent.getId());
                component.setName(resourceComponent.getName());
            }
            result.add(component);
        }
        return result;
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
