package com.sunsheen.mom.base.source.service;

import com.sunsheen.jfids.das.spring.iam.client.model.User;
import com.sunsheen.mom.base.source.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.base.source.pojo.dto.ResourceUploadDto;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.common.pojo.Restful;

public interface ResourceReviewService {

    Restful find(ResourceLimitDto resourceLimitDto);

    Restful upload(ResourceUploadDto resourceUploadDto, User user);

    Restful approve(String id, String state, User user);

    Restful<DownloadVo> zipHpk(String id);

    Restful delete(String id);
}
