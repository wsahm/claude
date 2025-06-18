package com.sunsheen.mom.tj.client.listener;

import com.sunsheen.mom.tj.client.service.TjSystemService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Component;
/**
 * 下线监听
 * @author ws
 */
@Slf4j
@Component
public class TjClientDestroyListener implements DisposableBean {
    @Resource
    private TjSystemService tjSystemService;

    @Override
    public void destroy() {
        // 关闭应用时登出
        tjSystemService.logout();
    }
}
