/**
 *
 */
package com.sunsheen.mom.generate.pojo.enums;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhengfan
 * @date 2025年4月14日
 */
public enum ActivityEnums {
	资源管理,
	定义管理,
	数据收集,
	分派,
	详细调度,
	执行管理,
	跟踪,
	分析;

	public static List<ActivityEnums> findAllEnums() {
		List<ActivityEnums> res = new ArrayList<>();
		res.add(资源管理);
		res.add(定义管理);
		res.add(数据收集);
		res.add(分派);
		res.add(详细调度);
		res.add(执行管理);
		res.add(跟踪);
		res.add(分析);
		return res;
	}
}
