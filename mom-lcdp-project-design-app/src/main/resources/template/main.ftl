<mxGraphModel dx="3600" dy="3000" grid="1" gridSize="10" guides="1"
              tooltips="1" connect="1" arrows="1" fold="1" page="1"
              pageScale="1" pageWidth="3600" pageHeight="3000" math="0" shadow="0">
    <root>
        <mxCell id="0" />
        <mxCell id="1" parent="0" />

        <#list document.rectangles as rectangle>
            <#include "rectangle.ftl">
        </#list>

        <!-- 连接线 -->
        <#list document.connections as connection>
            <#include "connection.ftl" />
        </#list>

        <!-- 角色 -->
        <#list document.actors as actor>
            <#include "actor.ftl" />
        </#list>

        <!-- 用例 -->
        <#list document.useCases as useCase>
            <#include "useCase.ftl" />
        </#list>

        <!-- 泳道 -->
        <#list document.swimmingLanes as swimmingLane>
            <#include "swimmingLane.ftl" />
        </#list>

        <!-- 泳道内元素 -->
        <#list document.swimmingLaneElements as swimmingLaneElement>
            <#include "swimmingLaneElement.ftl" />
        </#list>

        <!-- 泳道标题 -->
        <#list document.swimmingLaneTitles as swimmingLaneTitle>
            <#include "swimmingLaneTitle.ftl" />
        </#list>

        <!-- 文本 -->
        <#list document.texts as text>
            <#include "text.ftl" />
        </#list>
    </root>
</mxGraphModel>