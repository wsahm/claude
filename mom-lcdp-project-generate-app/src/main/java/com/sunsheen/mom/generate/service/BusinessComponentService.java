package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.BusinessComponentDto;

import java.util.Map;

public interface BusinessComponentService {
    /**
     * 业务构件清单
     * @return
     */
    Restful find();

    /**
     * 上传业务构件
     * @param dto
     * @return
     */
    Restful upload(BusinessComponentDto dto);

    /**
     * 下载业务构件
     */
    Restful download(String projectName, String pageCode, String id, Map<String, Object> replaceParams);

    /**
     * 获取业务组件树
     * @return
     */
    Restful getTree();
}
