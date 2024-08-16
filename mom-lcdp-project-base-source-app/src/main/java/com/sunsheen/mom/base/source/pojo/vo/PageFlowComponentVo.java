package com.sunsheen.mom.base.source.pojo.vo;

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
	private String returnType;

	// 参数数量
	private Integer parameterNum;

	// 数据类型
	private List<String> dataType;

	public void handler (String parameterAndReturn) {
		String par = parameterAndReturn;
		int nameIdx = par.indexOf('(');
		int returnIdx = par.indexOf(':');
		if (-1 == nameIdx) {
			dataType = new ArrayList<>();
			returnType = "void";
			parameterNum = 0;
			return;
		}
		methodName = par.substring(0, nameIdx);
		if (-1 == returnIdx) {
			dataType = new ArrayList<>();
			returnType = "void";
		} else {
			returnType = par.substring(returnIdx + 1);
			par = par.substring(nameIdx + 1, returnIdx - 1);
			dataType = Arrays.stream(par.split(",")).map(String::trim).toList();
		}
		parameterNum = dataType.size();
	}
}
