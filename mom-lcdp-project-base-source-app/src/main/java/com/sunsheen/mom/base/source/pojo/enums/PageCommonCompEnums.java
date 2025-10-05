package com.sunsheen.mom.base.source.pojo.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PageCommonCompEnums {
    ApprovalNotes("ApprovalNotes", "注意事项"),
    HAvatar("HAvatar", "头像"),
    HCalendar("HCalendar", "日历"),
    HDialog("HDialog", "对话框"),
    HAreaChart("HAreaChart", "面积图"),
    HBarChart("HBarChart", "柱状图"),
    HCandleStickChart("HCandleStickChart", "K线图"),
    HEChart("HEChart", "通用图表"),
    HFunnelChart("HFunnelChart", "漏斗图"),
    HGaugeChart("HGaugeChart", "仪表盘"),
    HLineChart("HLineChart", "折线图"),
    HPieChart("HPieChart", "饼图"),
    HRadarChart("HRadarChart", "雷达图"),
    HScatterChart("HScatterChart", "散点图"),
    HStackBarChart("HStackBarChart", "堆叠柱状图"),
    HStackLineChart("HStackLineChart", "堆叠面积图"),
    ContainerLayout("ContainerLayout", "方位布局"),
    DemoCard("DemoCard", "示例卡片"),
    ElHTabPane("ElHTabPane", "标签页项"),
    ElHTabs("ElHTabs", "标签页"),
    HFormItem("ss:HFormItem", "表单项"),
    HBadge("HBadge", "徽章"),
    HBadgeButton("HBadgeButton", "按钮徽章"),
    HBaiduMap("HBaiduMap", "百度地图"),
    HBreadcrumb("HBreadcrumb", "面包屑"),
    HButton("HButton", "按钮"),
    HButtonGroup("HButtonGroup", "按钮组"),
    HCascader("HCascader", "级联选择器"),
    HCheckbox("HCheckbox", "多选框"),
    HCol("ss:HCol", "列容器"),
    HComboField("HComboField", "下拉选择器"),
    HCompreEditTable("HCompreEditTable", "复杂可编辑表格"),
    HConfirmButton("HConfirmButton", "确认按钮"),
    HContractInfo("HContractInfo", "合同信息"),
    HDateField("HDateField", "日期框"),
    HDivider("HDivider", "分割线"),
    HDropdown("HDropdown", "下拉菜单"),
    HEditTable("HEditTable", "可编辑表格"),
    HEmpty("HEmpty", "空状态"),
    HForm("ss:HForm", "表单"),
    HGaodeMap("HGaodeMap", "高德地图"),
    HIcon("HIcon", "图标"),
    HImage("HImage", "图片"),
    HInputSelect("HInputSelect", "带按钮输入框"),
    HLabel("HLabel", "标签"),
    HMenu("HMenu", "菜单"),
    HMultiple("HMultiple", "多选框组"),
    HNumberField("HNumberField", "数字输入框"),
    HOperButtonTable("HOperButtonTable", "操作列表格"),
    HPagination("HPagination", "分页条"),
    HProcessLog("HProcessLog", "流程图"),
    HProgress("HProgress", "进度条"),
    HQuantity("HQuantity", "数量单位选择框"),
    HRadio("HRadio", "单选框"),
    HRate("HRate", "评分"),
    HRow("ss:HRow", "行容器"),
    HShowFile("HShowFile", "文件预览"),
    HSingle("HSingle", "单选框组"),
    HSpace("HSpace", "间隔"),
    HStatCard("HStatCard", "统计卡片"),
    HStep("HStep", "步骤项"),
    HSteps("HSteps", "步骤条"),
    HSubTable("HSubTable", "明细表格"),
    HSwitch("HSwitch", "开关"),
    HSwitcher("HSwitcher", "文字开关"),
    HTabItem("HTabItem", "标签页项"),
    HTable("HTable", "表格"),
    HTabsLayout("HTabsLayout", "标签页"),
    HTag("HTag", "标签"),
    HText("HText", "文本"),
    HTextArea("HTextArea", "文本输入框"),
    HTextField("HTextField", "输入框"),
    HTextFieldSelect("HTextFieldSelect", "选择输入框"),
    HTextFieldUnit("HTextFieldUnit", "单位输入框"),
    HTiandiMap("HTiandiMap", "天地图"),
    HTimeField("HTimeField", "时间选择器"),
    HToolBarButton("HToolBarButton", "工具条"),
    HToolBarButton1("HToolBarButton1", "工具条2"),
    HTransfer("HTransfer", "穿梭框"),
    HTransTable("HTransTable", "横向列表"),
    HTree("ss:HTree", "树"),
    HUpAndDown("HUpAndDown", "上传下载组件"),
    HUpload("HUpload", "上传"),
    IframePanel("IframePanel", "子框架布局"),
    QuicklyForm("QuicklyForm", "表单查询")
    ;
    private String code;
    private String name;

    public static PageCommonCompEnums getByCode(String code) {
        for (PageCommonCompEnums item : PageCommonCompEnums.values()) {
            if (item.getCode().equals(code)) {
                return item;
            }
        }
        return null;
    }
}
