package com.sunsheen.mom.base.source.pojo.vo;

import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Arrays;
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

	public void handler(String parameterAndReturn) {
		String par = parameterAndReturn;
		int nameIdx;
		if (StrUtil.isEmpty(parameterAndReturn) || -1 == (nameIdx = par.indexOf('('))) {
			return;
		}
		int returnIdx = par.indexOf(':');
		methodName = par.substring(0, nameIdx);
		if (-1 != returnIdx) {
			returnType = par.substring(returnIdx + 1);
			par = par.substring(nameIdx + 1, returnIdx - 1);
			List<String> tempPars = Arrays.stream(par.split(",")).map(String::trim).toList();
			for (String str : tempPars) {
				String[] split = str.split("-");
				if (split.length == 2) {
					parameters.add(new Parameter(split[0], split[1]));
				}
			}
		}
		parameterNum = parameters.size();
	}
}
