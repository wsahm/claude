package com.sunsheen.mom.design.pojo.entity.drawio;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 元素之间的连接关系
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Connection {
    private String id;
    private String sourceId;
    private String targetId;
    private String value;
    private Integer targetPointX;
    private Integer targetPointY;
    private String style = "rounded=0;orthogonalLoop=1;jettySize=auto;html=1;entryX=0;entryY=0.5;entryDx=0;entryDy=0;exitX=1;exitY=0.5;exitDx=0;exitDy=0;";

    public Connection(String id, String sourceId, String targetId) {
        this.id = id;
        this.sourceId = sourceId;
        this.targetId = targetId;
    }
}
