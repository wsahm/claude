package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.service.HomePageService;
import com.sunsheen.mom.design.util.FactoryDataParser;
import com.sunsheen.mom.design.util.SceneDataParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HomePageServiceImpl implements HomePageService {
    @Autowired
    private SceneDataParser sceneDataParser;
    @Autowired
    private FactoryDataParser factoryDataParser;

    @Override
    public Restful initializeHomePage(String projectName) {
//        sceneDataParser.parseData();
        factoryDataParser.parseData();
        return null;
    }
}
