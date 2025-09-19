package com.sunsheen.mom.generate.listener;

import com.sunsheen.jfids.das.spring.common.Const;
import com.sunsheen.jfids.das.spring.common.utils.AppUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.jfids.das.spring.registry.client.api.RegistryApi;
import com.sunsheen.mom.generate.websocket.ServiceAssembleRunHandler;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Component;

import java.nio.file.Paths;

/**
 * 下线监听
 */
@Component
public class GenerateDestroyListener implements DisposableBean {
    private final Logger logger = LoggerFactory.getLogger(GenerateDestroyListener.class);
    @Resource
    private ServiceAssembleRunHandler serviceAssembleRunHandler;
    @Override
    public void destroy() throws Exception {
        serviceAssembleRunHandler.terminateAllProcesses();
    }
}
