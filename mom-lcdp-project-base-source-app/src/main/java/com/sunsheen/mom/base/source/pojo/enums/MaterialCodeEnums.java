package com.sunsheen.mom.base.source.pojo.enums;

import lombok.Getter;

/**
 * @author wanfulin
 * @date 2024.8.7
 */
@Getter
public enum MaterialCodeEnums {

	YW("YW", "业务域"),
	ZY("ZY", "子域"),
	CJ("CJ", "场景"),
	DY("DY", "场景单元"),
	DX("DX", "对象"),
	PG("PG", "页面"),
	PL("PL", "页面逻辑流"),
	BL("BL", "业务逻辑流"),
	CP("CP", "构件"),
	S("S", "标准"),
	I("I", "行业"),
	P("P", "专业"),
	R("R", "人"),
	J("J", "机"),
	L("L", "物料"),
	F("F", "法"),
	H("H", "环"),
	V("V", "虚服务"),
	D("D", "数据对象"),
	PGCP("PGCP", "页面组件"),
	PLCP("PLCP", "页面逻辑流组件"),
	BLCP("BLCP", "业务逻辑流组件"),
	SVCP("SVCP", "服务构件"),
	ZERO("0", "占位"),
	FOUR_ZERO("0000", "占位"),
	XXXX("XXXX", "扩展"),
	HKHY("HKHY", "航空行业"),
	HTHY("HTHY", "航天行业"),
	QCZZ("QCZZ", "汽车制造"),
	CDSX("CDSX", "成都淞幸"),
	CDFJ("CDFJ", "成都飞机"),
	JHYX("JHYX", "计划运行管理"),
	SCYX("SCYX", "生产运行管理"),
	WLYX("WLYX", "物流运行管理"),
	ZYYX("ZYYX", "资源运行管理"),
	ZLYX("ZLYX", "质量运行管理"),
	ZYGL("ZYGL", "资源管理"),
	DYGL("DYGL", "定义管理"),
	FPXX("FPXX", "分派"),
	GZXX("GZXX", "跟踪"),
	SJSJ("SJSJ", "数据收集"),
	FXXX("FXXX", "分析"),
	XXDD("XXDD", "详细调度"),
	ZXGL("ZXGL", "执行管理"),
	AOXX("AOXX", "主业务对象"),
	AOPC("AOPC", "AO排程"),
	AOGX("AOGX", "AO工序排程"),
	WLXQ("WLXQ", "物料需求计划"),
	BZWL("BZWL", "编制物料需求计划"),
	PLYS("PLYS", "批量运算"),
	FHWL("FHWL", "返回物料需求计划"),
	AOJH("AOJH", "AO工序计划排程"),
	// 第一个冲突，JHYX计划员与JHYX计划运行管理
	JHY("JHYX", "计划员"),
	GYYX("GYYX", "工艺员"),
	ZZXX("ZZXX", "桌子"),
	BDXX("BDXX", "板凳"),
	GYZD("GYZD", "工艺指导"),
	SCTZ("SCTZ", "生产图纸"),
	BFWZ("BFWZ", "摆放位置"),
	GZWD("GZWD", "工作温度"),
	GERP("GERP", "获取ERP计划"),
	DTAO("DTAO", "AO计划"),
	SICP("SICP", "单个构件"),
	COCP("COCP", "组合构件");

	// 使用value而不使用enum自带的name是因为0000以数字开头，不能构造枚举
	private final String value;

	private final String content;

	/**
	 * 根据物质编码获取详细内容
	 * 第一个参数是被查询的code，第二个是上一个被查询的参数，用来区分相同的物质编码，例如JHYX
	 */
	public static String getDetails(String str, String last) {
		if (JHYX.name().equals(str) && R.name().equals(last)) {
			return JHY.getContent();
		}
		MaterialCodeEnums[] values = MaterialCodeEnums.values();
		for (MaterialCodeEnums e : values) {
			if (e.getValue().equals(str)) {
				return e.getContent();
			}
		}
		return "";
	}

	MaterialCodeEnums(String value, String content) {
		this.value = value;
		this.content = content;
	}

	@Override
	public String toString() {
		return "MaterialCodeEnums{" +
				"value='" + value + '\'' +
				", content='" + content + '\'' +
				'}';
	}
}
