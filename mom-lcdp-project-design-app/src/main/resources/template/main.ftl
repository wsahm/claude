<mxfile host="${document.host}"
        agent="${document.agent}"
        modified="${document.modified}"
        etag="${document.etag}"
        version="${document.version}"
        type="${document.type}">
    <diagram name="${document.diagramName}" id="${document.diagramId}">
        <mxGraphModel dx="1434" dy="844" grid="1" gridSize="10" guides="1"
                      tooltips="1" connect="1" arrows="1" fold="1" page="1"
                      pageScale="1" pageWidth="827" pageHeight="1169" math="0" shadow="0">
            <root>
                <mxCell id="0" />
                <mxCell id="1" parent="0" />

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
            </root>
        </mxGraphModel>
    </diagram>
</mxfile>
