<mxCell id="${connection.id}"
        style="${connection.style}"
        value="${connection.value!""}"
        parent="1"
        source="${connection.sourceId}"
        target="${connection.targetId}" edge="1">
    <mxGeometry relative="1" as="geometry">
        <#if connection.targetPointX?? && connection.targetPointY??>
            <mxPoint x="${connection.targetPointX}" y="${connection.targetPointY}" as="targetPoint" />
        </#if>
        <#if (connection.targetPointX?? && connection.targetPointX?trim != "") && (connection.targetPointY?? && connection.targetPointY?trim != "") && (connection.sourceId?? && connection.sourceId?trim == "") &&(connection.targetId?? && connection.targetId?trim != "")>
            <mxPoint x="${connection.targetPointX}" y="${connection.targetPointY}" as="sourcePoint" />
        </#if>
    </mxGeometry>
</mxCell>
