package com.sunsheen.mom.version.common.pojo;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建gogs仓库的po类
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GogsCreateReposPo {

    /**
     * 仓库的名字
     */
    private String name;

    /**
     * 仓库的描述
     */
    private String description;
    
    private String orgName;

    /**
     * 仓库是否为私有
     */
    @JSONField(name = "private")
    private boolean isPrivate;

    public GogsCreateReposPo(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
