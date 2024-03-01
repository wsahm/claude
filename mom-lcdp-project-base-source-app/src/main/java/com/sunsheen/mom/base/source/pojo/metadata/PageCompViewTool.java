package com.sunsheen.mom.base.source.pojo.metadata;

import lombok.Data;

import java.util.Objects;

@Data
public class PageCompViewTool {
    private String id;
    private String code;
    private String parentId;
    private String name;
    private String componentName;
    private String props;
    private boolean hidden;
    private String title;
    private boolean isLocked;
    private boolean condition;
    private String conditionGroup;
    private String children;

    @Override
    public boolean equals(Object obj) {
        //比对类型是否一致
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        //比对必要的属性值是否一致
        PageCompViewTool pageCompViewTool = (PageCompViewTool) obj;
        return  Objects.equals(componentName, pageCompViewTool.componentName)
                && Objects.equals(name, pageCompViewTool.name)
                && Objects.equals(props, pageCompViewTool.props)
                && Objects.equals(hidden, pageCompViewTool.hidden)
                && Objects.equals(title, pageCompViewTool.title)
                && Objects.equals(isLocked, pageCompViewTool.isLocked)
                && Objects.equals(condition, pageCompViewTool.condition)
                && Objects.equals(conditionGroup, pageCompViewTool.conditionGroup)
                && Objects.equals(children, pageCompViewTool.children);
    }
}
