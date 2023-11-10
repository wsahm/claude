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
	public static List<PageCompMetadata> build(String json) {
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
					result.addAll(build(JSONUtil.toJsonStr(value)));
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

				result.addAll(build(JSONUtil.toJsonStr(value)));
			}

			return result;
		}
		if (JSONUtil.isTypeJSONArray(json)) {
			JSONArray jsonArray = JSONUtil.parseArray(json);
			jsonArray.forEach(item -> {
				if (item instanceof JSONObject) {
					result.addAll(build(JSONUtil.toJsonStr(item)));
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
}
