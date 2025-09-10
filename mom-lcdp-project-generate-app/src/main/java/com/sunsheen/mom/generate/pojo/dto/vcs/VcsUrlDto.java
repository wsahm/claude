package com.sunsheen.mom.generate.pojo.dto.vcs;

import cn.hutool.core.util.StrUtil;
import lombok.Data;

@Data
public class VcsUrlDto {
    private String front;
    private String backend;

    public void setFront(String url, String orgName, String frontName, String branchName) {
        url = url.endsWith("/")?url:url+"/";
        if (StrUtil.isBlank(orgName)) {
            this.front = url + frontName;
            return;
        }
        this.front = url + orgName + "/" + frontName + "/src/" + branchName;
    }
    public void setBackend(String url, String orgName, String backendName, String branchName) {
        url = url.endsWith("/")?url:url+"/";
        if (StrUtil.isBlank(orgName)) {
            this.backend = url + backendName;
            return;
        }
        this.backend = url + orgName + "/" + backendName + "/src/" + branchName;
    }
}
