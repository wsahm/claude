package com.sunsheen.mom.generate.strategy.impl.compile;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.BaseCompMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageCompMetadata;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.strategy.CompileStrategy;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

/**
 * 页面解析
 */
@Slf4j
@Service(Constants.SUFFIX_PAGE_INFO)
public class PageCompileStrategy implements CompileStrategy<PageMetadata> {

    private static final String COMPONENT_NAME = "componentName";
    private static final String COMPONENT_ID = "id";
    private static final String COMPONENT_PROPS = "props";
    private static final String COMPONENT_EVENTS = "__events";
    private static final String COMPONENT_EVENTS_DATA = "eventDataList";

    @Override
    public OmlMetadata.Reference compile(String path) {
        PageMetadata metadata = getMetadata(path, PageMetadata.class);
        if (metadata == null) {
            log.error("{}为空", path);
            return null;
        }
        OmlMetadata.Reference reference = new OmlMetadata.Reference();
        reference.setCode(metadata.getMeta().getCode());
        reference.setName(metadata.getMeta().getName());
        File file = new File(path);
        reference.setBelong(metadata.getReference().getBelong());
        reference.setBelong(file.getParentFile().getParentFile().getName());
        reference.setOriginal(Optional.ofNullable(metadata.getSource().getOriginal()).orElse(OriginalEnums.create.name()));
//        List<PageCompMetadata> pageComp = Optional.ofNullable(pageMetadata.getComponent()).orElse(new ArrayList<>());
//        for (PageCompMetadata p : pageComp) {
//            List<String> pf = p.getReference().getPageFlow();
//            if (pf != null) {
//                reference.addPageFlow(pf);
//            }
//            List<String> sv = p.getReference().getService();
//            if (sv != null) {
//                reference.addService(sv);
//            }
//        }
        return reference;
    }


    @Override
    public PageMetadata analyzeCompMetadata(String json) {
        List<PageCompMetadata> pageCompMetadata = analyzePageCompMetadata(json);
        PageMetadata pageMetadata = new PageMetadata();
//        pageMetadata.setComponent(pageCompMetadata);
        return pageMetadata;
    }

    private List<PageCompMetadata> analyzePageCompMetadata(String json) {
        List<PageCompMetadata> result = new ArrayList<>();
        if (JSONUtil.isTypeJSONObject(json)) {
            JSONObject jsonObject = JSONUtil.parseObj(json);
            // 当前没有，可以直接往下走
            if (!jsonObject.containsKey(COMPONENT_NAME)) {
                for (Map.Entry<String, Object> entry : jsonObject.entrySet()) {
                    Object value = entry.getValue();
                    if (value == null || value instanceof String) {
                        continue;
                    }
                    result.addAll(analyzePageCompMetadata(JSONUtil.toJsonStr(value)));
                }
                return result;
            }
            // 组装
            PageCompMetadata pageCompMetadata = analyzeCompMetadata(jsonObject);
            result.add(pageCompMetadata);
            // 遍历其他字段
            for (Map.Entry<String, Object> entry : jsonObject.entrySet()) {
                Object value = entry.getValue();
                if (value == null || value instanceof String) {
                    continue;
                }
                result.addAll(analyzePageCompMetadata(JSONUtil.toJsonStr(value)));
            }
            return result;
        }
        if (JSONUtil.isTypeJSONArray(json)) {
            JSONArray jsonArray = JSONUtil.parseArray(json);
            jsonArray.forEach(item -> {
                if (item instanceof JSONObject) {
                    result.addAll(analyzePageCompMetadata(JSONUtil.toJsonStr(item)));
                }
            });
        }
        return result;
    }

    private PageCompMetadata analyzeCompMetadata(JSONObject jsonObject) {
        PageCompMetadata pageCompMetadata = new PageCompMetadata();
        BaseCompMetadata.Meta meta = new BaseCompMetadata.Meta();
        PageCompMetadata.Reference reference = new PageCompMetadata.Reference();
        pageCompMetadata.setMeta(meta);
        pageCompMetadata.setReference(reference);
        String componentName = jsonObject.getStr(COMPONENT_NAME);
        String id = jsonObject.getStr(COMPONENT_ID);
        Object conponetProps = jsonObject.get(COMPONENT_PROPS);
        meta.setCode(id);
        meta.setName(componentName);
        if (conponetProps != null) {
            JSONObject props = JSONUtil.parseObj(conponetProps);
            if (props.containsKey(COMPONENT_EVENTS)) {
                JSONObject conponentEvents = JSONUtil.parseObj(props.get(COMPONENT_EVENTS));
                JSONArray eventDataArray = conponentEvents.get(COMPONENT_EVENTS_DATA, JSONArray.class);
                eventDataArray.forEach(item -> {
                    JSONObject itemObject = JSONUtil.parseObj(item);
                    List<String> pageFlowList = Optional.ofNullable(reference.getPageFlow()).orElse(new ArrayList<>());
                    pageFlowList.add(itemObject.getStr("code"));
                    reference.setPageFlow(pageFlowList);
                });
            }
        }
        return pageCompMetadata;
    }
}
