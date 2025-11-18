package com.sunsheen.mom.design.util;

import com.sunsheen.mom.design.repository.SceneRepository;
import com.sunsheen.mom.design.repository.SceneSourceRepository;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class SpringContextHolder implements ApplicationContextAware {

    private static ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext ctx) throws BeansException {
        applicationContext = ctx;
    }

    public static <T> T getBean(Class<T> clazz) {
        return applicationContext.getBean(clazz);
    }

    public static freemarker.template.Configuration getFreemarkerConfig() {
        return getBean(freemarker.template.Configuration.class);
    }

    public static SceneRepository getSceneRepository() {
        return getBean(SceneRepository.class);
    }
}
