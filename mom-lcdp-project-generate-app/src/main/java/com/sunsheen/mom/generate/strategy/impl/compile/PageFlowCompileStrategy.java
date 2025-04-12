package com.sunsheen.mom.generate.strategy.impl.compile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageFlowCompMetadata;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.strategy.CompileStrategy;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

/**
 * 页面逻辑流编译成oml的解析类
 */
@Service(Constants.SUFFIX_PFLO_INFO)
public class PageFlowCompileStrategy implements CompileStrategy<PageFlowMetadata> {

    private static final String PAGE_FLOW_RETURN_JSON = "returnJSON";
    private static final String PAGE_FLOW_NODES = "nodes";
    private static final String PAGE_FLOW_ARGUMENTS = "flowArgumentsData";
    private static final String PAGE_FLOW_ATTRS = "attrs";
    private static final String PAGE_FLOW_CODE = "code";
    private static final String PAGE_FLOW_ATTRS_TEXT = "text";
    private static final String PAGE_FLOW_ATTRS_TEXT_TEXT = "text";

    @Override
    public OmlMetadata.Reference compile(String path) {
        PageFlowMetadata pageFlowMetadata = getMetadata(path, PageFlowMetadata.class);
        OmlMetadata.Reference reference = new OmlMetadata.Reference();
        reference.setCode(pageFlowMetadata.getMeta().getCode());
        reference.setName(pageFlowMetadata.getMeta().getName());
        reference.setBelong(pageFlowMetadata.getReference().getBelong());
        reference.setOriginal(Optional.ofNullable(pageFlowMetadata.getSource().getOriginal()).orElse(OriginalEnums.create.name()));
//        List<PageFlowCompMetadata> pageFlowComp = Optional.ofNullable(pageFlowMetadata.getComponent()).orElse(new ArrayList<>());
//        for (PageFlowCompMetadata pl : pageFlowComp) {
//            List<String> sv = pl.getReference().getService();
//            if (sv != null) {
//                reference.addService(sv);
//            }
//        }
//        List<String> pageFlows = pageFlowMetadata.getSource().getPageFlows();
//        reference.setPageFlow(pageFlows);
        return reference;
    }

    @Override
    public PageFlowMetadata analyzeCompMetadata(String json) {
        List<PageFlowCompMetadata> pageFlowCompMetadata = analyzePageFlowCompMetadata(json);
        PageFlowMetadata pageFlowMetadata = new PageFlowMetadata();
//        pageFlowMetadata.setComponent(pageFlowCompMetadata);
        return pageFlowMetadata;
    }


    private List<PageFlowCompMetadata> analyzePageFlowCompMetadata(String json) {
        List<PageFlowCompMetadata> result = new ArrayList<>();
        if (JSONUtil.isTypeJSONObject(json)) {
            JSONObject jsonObject = JSONUtil.parseObj(json);
            Object returnJsonData = jsonObject.get(PAGE_FLOW_RETURN_JSON);
            if (returnJsonData == null) {
                return result;
            }
            JSONObject returnJsonObject = JSONUtil.parseObj(returnJsonData);
            Object nodes = returnJsonObject.get(PAGE_FLOW_NODES);
            if (nodes == null) {
                return result;
            }
            JSONObject nodesObj = JSONUtil.parseObj(nodes);
            Object argumentsObject = jsonObject.get(PAGE_FLOW_ARGUMENTS);
            JSONObject argumentJsonObject = argumentsObject != null ? JSONUtil.parseObj(argumentsObject) : null;

            for (Map.Entry<String, Object> entry : nodesObj.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                JSONObject node = JSONUtil.parseObj(value);
                String code = node.getStr(PAGE_FLOW_CODE);
                // 非系统构件才有code
                if (CharSequenceUtil.isEmpty(code)) {
                    continue;
                }
                PageFlowCompMetadata pageFlowCompMetadata = new PageFlowCompMetadata();
                result.add(pageFlowCompMetadata);
                PageFlowCompMetadata.Meta metadata = new PageFlowCompMetadata.Meta();
                PageFlowCompMetadata.Reference reference = new PageFlowCompMetadata.Reference();

                pageFlowCompMetadata.setMeta(metadata);
                pageFlowCompMetadata.setReference(reference);
                Object attrsObject = node.get(PAGE_FLOW_ATTRS);
                JSONObject attrsJsonObject = JSONUtil.parseObj(attrsObject);
                Object textObject = attrsJsonObject.get(PAGE_FLOW_ATTRS_TEXT);
                JSONObject textJsonObject = textObject != null ? JSONUtil.parseObj(textObject) : new JSONObject();
                String name = textJsonObject.getStr(PAGE_FLOW_ATTRS_TEXT_TEXT, "");
                metadata.setName(name);
                metadata.setCode(code);

                if (argumentJsonObject == null) {
                    continue;
                }
                Object argumentItemObject = argumentJsonObject.get(key);
                if (argumentItemObject instanceof JSONArray) {
                    JSONArray jsonArray = JSONUtil.parseArray(argumentItemObject);

                    jsonArray.forEach(item -> {
                        JSONObject itemJsonObject = JSONUtil.parseObj(item);
                        if (itemJsonObject.getStr("name", "").equals("url")) {
                            List<String> serviceList = Optional.ofNullable(reference.getService()).orElse(new ArrayList<>());
                            serviceList.add(itemJsonObject.getStr("value"));
                            reference.setService(serviceList);
                        }
                    });
                }
            }

            return result;
        }

        return result;

    }
}
