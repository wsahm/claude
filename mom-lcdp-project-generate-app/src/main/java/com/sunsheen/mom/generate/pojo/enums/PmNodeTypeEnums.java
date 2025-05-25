/**
 *
 */
package com.sunsheen.mom.generate.pojo.enums;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;

/**
 * @author zhengfan
 * @date 2025年5月25日
 */
@Getter
public enum PmNodeTypeEnums {

	START("start-node", "start", "开始节点"), END("end-node", "end", "结束节点"), TASK("status-node", "task", "任务节点");

	private String sceneFlowNodeType;

	private String pmNodeType;

	private String defaultNodeName;

	private PmNodeTypeEnums(String sceneFlowNodeType, String pmNodeType, String defaultNodeName) {
		this.sceneFlowNodeType = sceneFlowNodeType;
		this.pmNodeType = pmNodeType;
		this.defaultNodeName = defaultNodeName;
	}

	public static List<PmNodeTypeEnums> findAllEnums() {
		List<PmNodeTypeEnums> data = new ArrayList<>();
		data.add(START);
		data.add(END);
		data.add(TASK);
		return data;
	}

	public static boolean exist(String nodeType) {
		List<PmNodeTypeEnums> data = findAllEnums();
		for (PmNodeTypeEnums item : data) {
			if (item.getSceneFlowNodeType().equals(nodeType)) {
				return true;
			}
		}

		return false;
	}

	public static PmNodeTypeEnums findEnumByFlowNodeType(String nodeType) {
		List<PmNodeTypeEnums> data = findAllEnums();
		for (PmNodeTypeEnums item : data) {
			if (item.getSceneFlowNodeType().equals(nodeType)) {
				return item;
			}
		}

		return null;
	}

}
