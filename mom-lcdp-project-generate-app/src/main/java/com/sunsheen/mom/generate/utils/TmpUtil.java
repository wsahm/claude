/**
 *
 */
package com.sunsheen.mom.generate.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.Optional;

import com.sunsheen.mom.generate.pojo.metadata.component.BaseCompMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageCompMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageFlowCompMetadata;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

/**
 * @author zhengfan
 * @date 2023年11月9日
 */
public class TmpUtil {
	private static final String COMPONENT_NAME = "componentName";
	private static final String COMPONENT_ID = "id";
	private static final String COMPONENT_PROPS = "props";
	private static final String COMPONENT_EVENTS = "__events";
	private static final String COMPONENT_EVENTS_DATA = "eventDataList";

	// TODO 之后优化代码
	public static List<PageCompMetadata> buildPageCompMetadatas(String json) {
		List<PageCompMetadata> result = new ArrayList<>();
		if (JSONUtil.isTypeJSONObject(json)) {
			JSONObject jsonObject = JSONUtil.parseObj(json);
			// 当前没有，可以直接往下走
			if (!jsonObject.containsKey(COMPONENT_NAME)) {
				for (Entry<String, Object> entry : jsonObject.entrySet()) {
					Object value = entry.getValue();

					if (value == null || value instanceof String) {
						continue;
					}
					result.addAll(buildPageCompMetadatas(JSONUtil.toJsonStr(value)));
				}
				return result;
			}
			// 组装
			PageCompMetadata pageCompMetadata = assembleSinglePageCompMetadata(jsonObject);
			result.add(pageCompMetadata);
			// 遍历其他字段
			for (Entry<String, Object> entry : jsonObject.entrySet()) {
				Object value = entry.getValue();
				if (value == null || value instanceof String) {
					continue;
				}

				result.addAll(buildPageCompMetadatas(JSONUtil.toJsonStr(value)));
			}

			return result;
		}
		if (JSONUtil.isTypeJSONArray(json)) {
			JSONArray jsonArray = JSONUtil.parseArray(json);
			jsonArray.forEach(item -> {
				if (item instanceof JSONObject) {
					result.addAll(buildPageCompMetadatas(JSONUtil.toJsonStr(item)));
				}
			});
		}
		return result;
	}

	private static PageCompMetadata assembleSinglePageCompMetadata(JSONObject jsonObject) {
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

					pageFlowList.add(itemObject.getStr("url"));
					reference.setPageFlow(pageFlowList);
				});
			}
		}

		return pageCompMetadata;
	}

	private static final String PAGE_FLOW_RETURN_JSON = "returnJson";
	private static final String PAGE_FLOW_NODES = "nodes";
	private static final String PAGE_FLOW_ARGUMENTS = "flowArgumentsData";
	private static final String PAGE_FLOW_ATTRS = "attrs";
	private static final String PAGE_FLOW_CODE = "code";
	private static final String PAGE_FLOW_ATTRS_TEXT = "text";
	private static final String PAGE_FLOW_ATTRS_TEXT_TEXT = "text";

	public static List<PageFlowCompMetadata> buildPageFlowCompMetadatas(String json) {
		List<PageFlowCompMetadata> result = new ArrayList<>();
		if (JSONUtil.isTypeJSONObject(json)) {
			JSONObject jsonObject = JSONUtil.parseObj(json);
			Object returnJsonData = jsonObject.get(PAGE_FLOW_RETURN_JSON);
			if (returnJsonData == null) {
				//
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

			for (Entry<String, Object> entry : nodesObj.entrySet()) {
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
							List<String> serviceList = Optional.ofNullable(reference.getService())
									.orElse(new ArrayList<>());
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
