<mxCell id="${connection.id}"
        style="${connection.style}"
        parent="1"
        source="${connection.sourceId}"
        target="${connection.targetId}" edge="1">
    <mxGeometry relative="1" as="geometry">
        <#if connection.targetPointX?? && connection.targetPointY??>
            <mxPoint x="${connection.targetPointX}" y="${connection.targetPointY}" as="targetPoint" />
        </#if>
    </mxGeometry>
</mxCell>
