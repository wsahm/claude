package com.sunsheen.mom.generate.service.impl.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.MaterialCodeService;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

@Service
public class MaterialCodeServiceImpl implements MaterialCodeService {

    private final ApplicationContext applicationContext;

    public MaterialCodeServiceImpl(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Override
    public Restful<String> getCode(String type, String... params) {
        MaterialCodeStrategy materialCodeStrategy = applicationContext.getBean(type, MaterialCodeStrategy.class);
        String code = materialCodeStrategy.getCode(params);
        return Restful.<String>builder().data(code).build();
    }
}
