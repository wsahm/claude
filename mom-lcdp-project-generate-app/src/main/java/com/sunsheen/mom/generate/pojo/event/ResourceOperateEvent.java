package com.sunsheen.mom.generate.pojo.event;

import com.sunsheen.mom.generate.pojo.dto.project.ResourceOperateDto;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.ApplicationEvent;

/**
 * 资源权限事件
 * @author ws
 */
@Getter
@Setter
public class ResourceOperateEvent extends ApplicationEvent {
    private ResourceOperateDto dto;
    /**
     * 找处理策略的凭证
     */
    private String strategy;
    private Object[] data;
    public ResourceOperateEvent(Object source, ResourceOperateDto dto, String strategy, Object... data) {
        super(source);
        this.dto = dto;
        this.strategy = strategy;
        this.data = data;
    }
}
