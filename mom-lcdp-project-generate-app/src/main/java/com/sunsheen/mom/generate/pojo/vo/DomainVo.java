package com.sunsheen.mom.generate.pojo.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 域/子域的返回实体
 */
@Data
public class DomainVo {

    /**
     * 物质编码
     */
    private String code;

    /**
     * 中文名称
     */
    private String name;

    /**
     * 版本  初始版本1.0
     */
    private String version;

    /**
     * 子域
     */
    private List<DomainVo> children;

    /**
     * 描述信息
     */
    private String describe;

    /**
     * 创建人
     */
    private String creator;

    /**
     * 创建时间戳  采用13位的时间戳
     */
    private long createTime;

    /**
     * 修改时间戳  采用13位的时间戳
     */
    private long updateTime;

    public DomainVo() {
        children = new ArrayList<>();
    }

    public void addChild(DomainVo vo) {
        this.children.add(vo);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DomainVo)) return false;
        DomainVo domainVo = (DomainVo) o;
        return Objects.equals(code, domainVo.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}
