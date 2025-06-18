package com.sunsheen.mom.base.source.pojo.vo;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wanfulin
 * @date 2024.8.15
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageFlowComponentVo {

	private Resource resource;

	// 方法名
	private String methodName;

	// 返回值类型
	private String returnType = "void";

	// 参数数量
	private Integer parameterNum = 0;

	// 参数
	private List<Parameter> parameters = new ArrayList<>();

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	private static class Parameter {
		// 数据类型
		String dataType;

		// 参数名
		String parameterName;
	}

	/**
	 * 参数列表
	 */
	@Data
	private static class Arguments {
		private String value;

		private String type;

		private String explain;

		private String key;

		private String name;

		private String dataType;

		private String valueType;
	}

	public void handler(String parameterAndReturn) {
		if (StrUtil.isBlank(parameterAndReturn)) {return;}
		List<Arguments> arguments = JSON.parseArray(parameterAndReturn).toJavaList(Arguments.class);
		for (Arguments a : arguments) {
			if ("返回".equals(a.getType())) {
				returnType = a.getDataType();
			} else {
				parameters.add(new Parameter(a.getDataType(), a.getName()));
			}
		}
		parameterNum = parameters.size();
	}

	public void handlerBusinessFlowComponent(String parameterAndReturn) {
		List<Params> params = JSON.parseArray(parameterAndReturn, Params.class);
		List<Params> retList = params.stream().filter(p -> "ret".equals(p.getType())).toList();
		if (!retList.isEmpty()) {
			Params ret = retList.getFirst();
			returnType = ret.getDataType();
		}
		params = JSON.parseArray(parameterAndReturn, Params.class);
		List<Params> paramList = params.stream().filter(p -> "param".equals(p.getType())).toList();
		parameterNum = paramList.size();
		paramList.forEach(p -> parameters.add(new Parameter(p.getDataType(), p.getName())));
	}
}
