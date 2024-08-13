package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Npm;
import com.sunsheen.mom.base.source.repository.NpmRepository;
import com.sunsheen.mom.base.source.service.NpmService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NpmServiceImpl implements NpmService {

    private final NpmRepository npmRepository;

    @Override
    public Restful add(Npm npm) {
        npm.setId(StrUtil.uuid().replace("-", ""));
        long dateTime = new Date().getTime();
        npm.setCreateTime(dateTime);
        npm.setUpdateTime(dateTime);
        npmRepository.save(npm);
        return Restful.builder().build();
    }

    @Override
    public Restful findAll() {
        List<Npm> npm = npmRepository.findAll();
        return Restful.builder().data(npm).build();
    }

    @Override
    public Restful modify(Npm npm) {
        long dateTime = new Date().getTime();
        npm.setUpdateTime(dateTime);
        npmRepository.save(npm);
        return Restful.builder().build();
    }

    @Override
    public Restful deleteById(String[] ids) {
        if (ids.length <= 0) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("数据为null").build();
        }
        for (String id : ids) {
            npmRepository.deleteById(id);
        }
        return Restful.builder().msg("删除成功").build();
    }

	@Override
	public Restful<List<Npm>> findAll(BaseLimitDto limitDto) {
        List<Npm> npms;
        if (StrUtil.isEmpty(limitDto.getName())) {
            npms = npmRepository.findAll();
        } else {
            npms = npmRepository.findByResolvedLike('%' + limitDto.getName() + '%');
        }
        return Restful.<List<Npm>>builder().data(npms).build();
	}
}
