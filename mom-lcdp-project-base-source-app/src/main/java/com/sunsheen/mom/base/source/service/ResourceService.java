package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.common.pojo.Restful;

import java.util.List;

public interface ResourceService {

    Restful find(String id);

    Restful findChildren(String id, List<String> skip);

    Restful<DownloadVo> zipHpk(String id);

    Restful delete(String id);

	Restful<?> enable(String id, String enable);
}
