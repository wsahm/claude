package com.sunsheen.mom.generate.listener;

import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.generate.pojo.dto.project.ResourceOperateDto;
import com.sunsheen.mom.generate.pojo.event.ResourceOperateEvent;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.ResourceAuthOperateStrategy;
import com.sunsheen.mom.generate.utils.BeanManager;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Objects;

/**
 * 资源权限监听
 * @author ws
 */
@Slf4j
@Component
public class ResourceOperateListener {
    @Resource
    private GlobalProperties globalProperties;
    /**
     * 权限操作
     * @param event 事件
     */
    @EventListener
    public void authListener(ResourceOperateEvent event) {
        if (!globalProperties.getIam().getPageAuthEnable() && !"project".equals(event.getStrategy())) {
            return;
        }
        ResourceAuthOperateStrategy strategy = BeanManager.getResourceAuthOperateStrategy(event.getStrategy());
        if (Objects.isNull(strategy)) {
            log.error("权限操作失败，未找到[{}]对应的权限操作策略", event.getStrategy());
            return;
        }
        try {
            Method method = strategy.getClass().getMethod(event.getDto().getOperate().getName(), ResourceOperateDto.class);
            method.invoke(strategy, event.getDto());
        } catch (InvocationTargetException e) {
            Throwable exception = e.getTargetException();
            log.error("权限操作失败", exception);
            throw new RuntimeException(exception.getMessage());
        }  catch (Exception e) {
            log.error("权限操作失败", e);
            throw new DasException(e.getMessage());
        }
    }
}
