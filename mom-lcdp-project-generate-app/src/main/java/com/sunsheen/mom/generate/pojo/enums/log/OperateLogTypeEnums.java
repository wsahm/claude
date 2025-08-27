package com.sunsheen.mom.generate.pojo.enums.log;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OperateLogTypeEnums {
    CREATE(1, "创建"),
    UPDATE(2, "修改"),
    DELETE(3, "删除"),
    QUERY(4, "查询"),
    UPLOAD(5, "上传"),
    DOWNLOAD(6, "下载"),
    UPLOAD_TO_BASE(7, "上传到基础库"),
    DOWNLOAD_FROM_BASE(8, "从基础库下载"),
    COPY(9, "复制"),
    PUBLISH(10, "发布"),
    ;

    private Integer key;
    private String desc;
}
