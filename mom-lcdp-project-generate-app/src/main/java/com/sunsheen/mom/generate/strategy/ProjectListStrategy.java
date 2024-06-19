package com.sunsheen.mom.generate.strategy;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;

import java.util.List;

public interface ProjectListStrategy<T> {

    Restful<List<T>> list(PageProjectDto pageProjectDto);
}
