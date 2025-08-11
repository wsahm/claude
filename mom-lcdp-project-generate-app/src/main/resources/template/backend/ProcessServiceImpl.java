package com.sunsheen.mom.${package-name}.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.sunsheen.mom.${package-name}.api.PmApi;
import com.sunsheen.mom.${package-name}.pojo.dto.InvokeDataComponentDto;
import com.sunsheen.mom.${package-name}.pojo.dto.LaunchProcessDto;
import com.sunsheen.mom.${package-name}.pojo.dto.PmInstanceDto;
import com.sunsheen.mom.${package-name}.pojo.dto.PmResponse;
import com.sunsheen.mom.${package-name}.pojo.query.QueryTableData;
import com.sunsheen.mom.${package-name}.pojo.vo.TableDataVo;
import com.sunsheen.mom.${package-name}.service.ProcessService;
import com.sunsheen.hearken.dev.dao.jform.config.MultiTransactional;
import com.sunsheen.jfids.das.spring.common.exception.DasException;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.jfids.system.bizass.port.IDataPort;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class ProcessServiceImpl implements ProcessService {
    @Resource
    private PmApi pmApi;
    @Resource(name = "SaveDataComponent")
    private IDataPort savaData;
    @Resource(name = "QueryDataForListComponent")
    private IDataPort queryDataForList;
    @Resource(name = "QueryDataForMapComponent")
    private IDataPort queryDataForMap;

    private static final String PROCESS_PARAMS_MASTER_ID_NAME = "masterId";

    @Override
    @MultiTransactional
    public void launchProcess(LaunchProcessDto dto) {
        Map<String, Object> variables = new HashMap<>(dto.getVariables());
        // 先保存
        for (LaunchProcessDto.TableData table : dto.getTables()) {
            handlerTableData(table, true, "", "", variables, true);
        }
        // 启动流程
        PmInstanceDto pmInstanceDto = new PmInstanceDto();
        pmInstanceDto.setId(dto.getProcessId());
        pmInstanceDto.setKey(dto.getProcessKey());
        pmInstanceDto.setSkip(dto.getSkip());
        pmInstanceDto.setVariables(variables);
        String processId = startProcess(pmInstanceDto);
        // 更新主表数据
        String tableName = getTableName(dto.getTables().getLast().getDataId());
        if (variables.containsKey(PROCESS_PARAMS_MASTER_ID_NAME)) {
            Map result = (Map) getById(tableName, variables.get(PROCESS_PARAMS_MASTER_ID_NAME).toString());
            result.put("process_id", processId);
            InvokeDataComponentDto invokeDataComponentDto = new InvokeDataComponentDto(tableName + ".update", result);
            savaData.run(BeanUtil.copyProperties(invokeDataComponentDto, Map.class));
        }

    }

    private String startProcess(PmInstanceDto dto) {
        ResponseEntity<PmResponse> response = pmApi.start(dto);
        if (!response.getBody().isSuccess()) {
            throw new DasException(response.getBody().getMsg());
        }
        Map data = BeanUtil.toBean(response.getBody(), Map.class);
        return data.get("data").toString();
    }

    @Override
    public Object getTaskByProcessId(String processId) {
        ResponseEntity<PmResponse> response = pmApi.getTaskByProcessId(processId);
        if (!response.getBody().isSuccess()) {
            throw new DasException(response.getBody().getMsg());
        }
        if (!(response.getBody().getData() instanceof List<?> list)) {
            return response.getBody().getData();
        }
        List<Map> result = new ArrayList<>();
        for (Object item : list) {
            Map map = BeanUtil.copyProperties(item, Map.class);
            String id = map.get("id").toString();
            Map<Object, Object> variables = handlerParams(getTaskVariableByTaskId(id));
            map.put("variables", variables);
            result.add(map);
        }
        return result;
    }

    private Map<Object, Object> handlerParams(Object variables) {
        if (!(variables instanceof List<?> list)) {
            return new HashMap<>();
        }
        Map<Object, Object> result = new HashMap<>();
        for (Object item : list) {
            Map map = BeanUtil.copyProperties(item, Map.class);
            result.put(map.get("name"), map.get("value"));
        }
        return result;
    }

    @Override
    public Object getTaskVariableByTaskId(String taskId) {
        ResponseEntity<?> response = pmApi.getTaskVariableByTaskId(taskId);
        return response.getBody();
    }

    @Override
    @MultiTransactional
    public void saveData(LaunchProcessDto dto) {
        for (LaunchProcessDto.TableData table : dto.getTables()) {
            handlerTableData(table, false, dto.getProcessId(), "", new HashMap<>(), true);
        }
    }

    @Override
    public TableDataVo getTreeData(String dataId) {
        List<Map> list = getAll(dataId);
        TableDataVo vo = new TableDataVo();
        List<TableDataVo.TableDataItem> startedProcessData = new ArrayList<>();
        List<TableDataVo.TableDataItem> noProcessData = new ArrayList<>();
        for (Map bean : list) {
            TableDataVo.TableDataItem dataItem = new TableDataVo.TableDataItem();
            dataItem.setId(bean.get("id").toString());
            dataItem.setName(bean.get("process_name").toString());
            dataItem.setCreateTime((Date) bean.get("create_time"));
            if (bean.get("is_process_started").equals(true)) {
                startedProcessData.add(dataItem);
                continue;
            }
            noProcessData.add(dataItem);
        }
        vo.setStartedProcessData(startedProcessData);
        vo.setNoProcessData(noProcessData);
        return vo;
    }

    @Override
    public Object getAllDataByDataId(QueryTableData params) {
        Map<String, Object> result = new HashMap<>();
        params.getTree().forEach((key, value) -> {
            if (value instanceof Map) {
                Object data = handlerQueryTree((Map<String, Object>) value, params.getId(), result, true);
                result.putAll(Map.of(key, data));
            }
        });

        return result;
    }

    @Override
    @MultiTransactional
    public void updateData(LaunchProcessDto.TableData dto) {
        if (Objects.isNull(dto.getData()) || !(dto.getData() instanceof Map data)) {
            throw new DasException("数据不能为空");
        }
        if (Objects.isNull(data.get("id"))) {
            throw new DasException("主表id不能为空");
        }
        Map<String, Object> bean = (Map<String, Object>) getById(dto.getDataId(), data.get("id").toString());
        if (Objects.isNull(bean.get("is_process_started")) || bean.get("is_process_started").equals(1)) {
            throw new DasException("流程已启动，不能修改数据");
        }
        // 修改主表数据
        InvokeDataComponentDto componentDto = new InvokeDataComponentDto();
        // 对首字母转大写
        String handlerDataId = getTableName(dto.getDataId());
        componentDto.setDataId(handlerDataId + ".update");
        data.put("update_time", new Date());
        data.put("create_time", bean.get("create_time"));
        data.put("is_process_started", bean.get("is_process_started"));
        if (Objects.isNull(data.get("process_name")) || StrUtil.isBlank(data.get("process_name").toString())) {
            if (StrUtil.isNotBlank(dto.getName())) {
                String day = getNewDay();
                data.put("process_name", dto.getName() + "_" + day + "_" + (getProcessNameNum(dto.getName(), dto.getDataId()) + 1));
            }else {
                data.put("process_name", bean.get("process_name"));
            }
        }
        componentDto.setData(data);
        Object run = savaData.run(BeanUtil.copyProperties(componentDto, Map.class));
        if (Objects.isNull(run)) {
            throw new DasException("数据修改失败");
        }
        for (LaunchProcessDto.TableData child : dto.getChildren()) {
            if (!(child.getData() instanceof List<?> list)) {
                continue;
            }
            // 删除从表的数据
            InvokeDataComponentDto deleteComponentDto = new InvokeDataComponentDto();
            deleteComponentDto.setDataId(getTableName(child.getDataId()) + ".deleteByTableId");
            deleteComponentDto.setData(Map.of("id", data.get("id")));
            savaData.run(BeanUtil.copyProperties(deleteComponentDto, Map.class));
            // 插入新的从表数据
            List<Map> formData = (List<Map>) list;
            for (Map item : formData) {
                item.put("mastertable_id", data.get("id"));
                saveData(child.getDataId(), item, child, false, "", new HashMap<>(), false);
            }
        }

    }

    @Override
    @MultiTransactional
    public void updateMasterDataAndLaunchProcess(LaunchProcessDto dto) {
        Map<String, Object> variables = new HashMap<>(dto.getVariables());
        variables.put(PROCESS_PARAMS_MASTER_ID_NAME, dto.getTables().stream().map(item -> {
            if (!(item.getData() instanceof Map data)) {
                return "";
            }
            return data.get("id").toString();
        }).filter(StrUtil::isNotBlank).findFirst().orElse(""));
        // 启动流程
        PmInstanceDto pmInstanceDto = new PmInstanceDto();
        pmInstanceDto.setId(dto.getProcessId());
        pmInstanceDto.setKey(dto.getProcessKey());
        pmInstanceDto.setSkip(dto.getSkip());
        pmInstanceDto.setVariables(variables);
        String processId = startProcess(pmInstanceDto);
        // 更新主表数据
        for (LaunchProcessDto.TableData table : dto.getTables()) {
            if (Objects.isNull(table.getData()) || !(table.getData() instanceof Map masterData)) {
                continue;
            }
            if (Objects.isNull(masterData.get("id"))) {
                continue;
            }
            Map<String, Object> bean = (Map<String, Object>) getById(table.getDataId(), masterData.get("id").toString());
            // 修改主表数据
            InvokeDataComponentDto componentDto = new InvokeDataComponentDto();
            // 对首字母转大写
            String handlerDataId = getTableName(table.getDataId());
            componentDto.setDataId(handlerDataId + ".update");
            masterData.put("update_time", new Date());
            masterData.put("process_id", processId);
            masterData.put("is_process_started", 1);
            masterData.put("create_time", bean.get("create_time"));
            if (Objects.isNull(masterData.get("process_name")) || StrUtil.isBlank(masterData.get("process_name").toString())) {
                if (StrUtil.isNotBlank(table.getName())) {
                    String day = getNewDay();
                    masterData.put("process_name", table.getName() + "_" + day + "_" + (getProcessNameNum(table.getName(), table.getDataId()) + 1));
                }else {
                    masterData.put("process_name", bean.get("process_name"));
                }
            }
            componentDto.setData(masterData);
            savaData.run(BeanUtil.copyProperties(componentDto, Map.class));
        }
    }

    private Object handlerQueryTree(Map<String, Object> tree, String dataId, Map<String, Object> result, boolean isMasterTable) {
        if (Objects.isNull(tree)) {
            return new Object();
        }
        AtomicReference<Object> obj = new AtomicReference<>(new Object());
        tree.forEach((key, value) -> {
            // 如果是key则需要查询数据
            if ("tableName".equals(key)) {
                String tableName = value.toString();
                obj.set(isMasterTable ? getById(tableName, dataId):getByMasterId(tableName, dataId));
                return;
            }
            Object data = handlerQueryTree((Map<String, Object>) value, dataId, result, false);
            result.putAll(Map.of(key, data));
        });
        return obj.get();
    }

    private Object getByMasterId(String tableName, String masterId) {
        String handlerDataId = getTableName(tableName);
        Map<String, Object> params = new HashMap<>();
        params.put("dataId", handlerDataId + ".selectByTableId");
        params.put("id", masterId);
        return queryDataForList.run(params);
    }

    private Object getById(String tableName, String id) {
        String handlerDataId = getTableName(tableName);
        Map<String, Object> params = new HashMap<>();
        params.put("dataId", handlerDataId + ".selectById");
        params.put("id", id);
        return queryDataForMap.run(params);
    }

    /**
     * 处理表单数据
     *
     * @param table
     * @param isProcessStarted
     * @param processId
     * @param variables
     */
    public void handlerTableData(LaunchProcessDto.TableData table, boolean isProcessStarted, String processId,
                                 String parentId, Map<String, Object> variables, boolean isMasterTable) {
        String dataId = table.getDataId();
        if (!isMasterTable) {
            if (!(table.getData() instanceof List)) {
                return;
            }
            List<Map> list = (List<Map>) table.getData();
            for (Map data : list) {
                data.put("mastertable_id", parentId);
                saveData(dataId, data, table, isProcessStarted, processId, variables, isMasterTable);
            }
            return;
        }
        if (!(table.getData() instanceof Map data)) {
            return;
        }
        data.put("create_time", new Date());
        data.put("update_time", new Date());
        data.put("is_process_started", isProcessStarted?1:0);
        data.put("process_id", processId);
        String day = getNewDay();
        data.put("process_name", table.getName() + "_" + day + "_" + (getProcessNameNum(table.getName(), table.getDataId()) + 1));
        saveData(dataId, data, table, isProcessStarted, processId, variables, isMasterTable);
    }

    private void saveData(String dataId, Object data, LaunchProcessDto.TableData table, boolean isProcessStarted,
                          String processId, Map<String, Object> variables, boolean isMasterTable) {
        InvokeDataComponentDto componentDto = new InvokeDataComponentDto();
        // 对首字母转大写
        String handlerDataId = getTableName(dataId);
        componentDto.setDataId(handlerDataId + ".insert");
        componentDto.setData(data);
        Object run = savaData.run(BeanUtil.copyProperties(componentDto, Map.class));
        if (Objects.isNull(run)) {
            throw new DasException("数据保存失败");
        }
        Map result = getAll(dataId).getLast();
        String id = result.get("id").toString();
        if (isMasterTable) {
            variables.put(PROCESS_PARAMS_MASTER_ID_NAME, id);
        }
        if (Objects.nonNull(table.getChildren())) {
            for (LaunchProcessDto.TableData children : table.getChildren()) {
                handlerTableData(children, isProcessStarted, processId, id, variables, false);
            }
        }
    }

    private static String getTableName(String dataId) {
        return dataId.substring(0, 1).toUpperCase() + dataId.substring(1);
    }

    private static String getNewDay() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDateTime arrivalDate = LocalDateTime.now();
        return arrivalDate.format(formatter);
    }

    /**
     * 统计主表中今天该表单保存了几次
     * @param processName
     * @param dataId
     * @return
     */
    private Long getProcessNameNum(String processName, String dataId) {
        List<Map> list = getAll(dataId);
        String day = getNewDay();

        return list.stream().filter(item -> {
            String name = item.get("process_name").toString();
            return name.startsWith(processName + "_" + day);
        }).count();
    }

    /**
     * 获取表的全部数据
     * @param dataId
     * @return
     */
    private List<Map> getAll(String dataId) {
        String handlerDataId = getTableName(dataId);
        InvokeDataComponentDto componentDto = new InvokeDataComponentDto(handlerDataId + ".select");
        Object result = queryDataForList.run(BeanUtil.copyProperties(componentDto, Map.class));
        if (!(result instanceof List<?> list)) {
            return new ArrayList<>();
        }
        return list.stream().map(item -> BeanUtil.toBean(item, Map.class)).toList();
    }
}
