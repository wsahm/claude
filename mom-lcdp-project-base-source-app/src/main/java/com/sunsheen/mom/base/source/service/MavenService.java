package com.sunsheen.mom.base.source.service;


import com.sunsheen.mom.base.source.pojo.entity.Maven;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;

import java.util.List;

public interface MavenService {

	Restful add(Maven mavenDto);

	Restful all();

	Restful modify(Maven maven);

	Restful delete(String[] ids);

	Restful<List<Maven>> find(BaseLimitDto limitDto);
}
