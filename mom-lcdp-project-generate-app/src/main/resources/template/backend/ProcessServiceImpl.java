package com.sunsheen.mom.${package-name}.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.sunsheen.mom.${package-name}.api.PmApi;
import com.sunsheen.mom.${package-name}.pojo.dto.InvokeDataComponentDto;
import com.sunsheen.mom.${package-name}.pojo.dto.LaunchProcessDto;
import com.sunsheen.mom.${package-name}.pojo.dto.PmInstanceDto;
import com.sunsheen.mom.${package-name}.pojo.dto.PmResponse;
import com.sunsheen.mom.${package-name}.service.ProcessService;
import com.sunsheen.hearken.dev.dao.jform.config.MultiTransactional;
import com.sunsheen.jfids.das.spring.common.exception.DasException;
import com.sunsheen.jfids.system.bizass.port.IDataPort;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ProcessServiceImpl implements ProcessService {
    @Resource
    private PmApi pmApi;
    @Resource(name = "SaveDataComponent")
    private IDataPort savaData;


    @Override
    @MultiTransactional
    public void launchProcess(LaunchProcessDto dto) {
        InvokeDataComponentDto componentDto = new InvokeDataComponentDto();
        // 对首字母转大写
        String dataId = dto.getDataId();
        String handlerDataId = dataId.substring(0, 1).toUpperCase() + dataId.substring(1);
        componentDto.setDataId(handlerDataId);
        componentDto.setData(dto.getData());
        // 先保存数据
        Object run = savaData.run(BeanUtil.copyProperties(componentDto, Map.class));
        if (Objects.isNull(run)) {
            throw new DasException("数据保存失败");
        }
        // 保存后获取数据最后一条，拿到其id
        InvokeDataComponentDto selectComponent = new InvokeDataComponentDto();
        selectComponent.setDataId(handlerDataId.split("\\.")[0] + ".select");
        Object result = queryDataForList.run((BeanUtil.copyProperties(selectComponent, Map.class)));
        Map<String, Object> variables = Optional.ofNullable(dto.getVariables()).orElse(new HashMap<>());
        if (Objects.nonNull(result)) {
            List<Map<String, Object>> list = (List<Map<String, Object>>) result;
            Map<String, Object> last = list.getLast();
            variables.put("id", last.get("id"));
        }
        // 启动流程
        PmInstanceDto pmInstanceDto = new PmInstanceDto();
        pmInstanceDto.setId(dto.getProcessId());
        pmInstanceDto.setKey(dto.getProcessKey());
        pmInstanceDto.setSkip(dto.getSkip());
        pmInstanceDto.setVariables(variables);
        ResponseEntity<PmResponse> response = pmApi.start(pmInstanceDto);
        if (!response.getBody().isSuccess()) {
            throw new DasException(response.getBody().getMsg());
        }
        return variables.getOrDefault("id", "").toString();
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
}
