package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.sunsheen.jfids.das.spring.common.pojo.Entity;
import com.sunsheen.mom.base.source.api.IamApi;
import com.sunsheen.mom.base.source.pojo.dto.IamAccountDto;
import com.sunsheen.mom.base.source.service.IamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IamServiceImpl implements IamService {

    private final IamApi iamApi;

    public IamAccountDto getUserById(String id) {
        ResponseEntity<Entity> responseEntity = iamApi.findUserById(id);
        Entity entity = responseEntity.getBody();
        IamAccountDto iamAccountDto = BeanUtil.copyProperties(entity.getData(), IamAccountDto.class);
        return iamAccountDto;
    }

}
