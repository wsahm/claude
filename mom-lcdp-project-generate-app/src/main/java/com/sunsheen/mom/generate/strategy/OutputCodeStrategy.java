/**
 *
 */
package com.sunsheen.mom.generate.strategy;

import java.io.File;
import java.util.List;
import java.util.Map;

import org.springframework.util.MultiValueMap;

/**
 * @author zhengfan
 * @date 2024年4月17日 出码
 */
public interface OutputCodeStrategy {

	/**
	 * 处理某些文件
	 * 
	 * @param componentsMap
	 * @param componentsTree
	 * @param projectName
	 */
	default void dealPageInfo(List<Map<String, Object>> componentsMap, List<Map<String, Object>> componentsTree,
			String projectName) {
	}

	void recompile(String projectName, File file, MultiValueMap<String, String> pagePathMap);
	
//	default List<Map<String, Object>> convertedComponentsTree(List<PageComponentsTreeMetadata> sourceTree) {
//		if (CollUtil.isEmpty(sourceTree)) {
//			return new ArrayList<>();
//		}
//		List<Map<String, Object>> componetsTree = new ArrayList<>();
//		for (PageComponentsTreeMetadata componentsTreeMetadata : sourceTree) {
//			componetsTree.add(BeanUtil.beanToMap(componentsTreeMetadata));
//		}
//		return componetsTree;
//	}

}
