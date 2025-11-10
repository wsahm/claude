package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.entity.FactoryView;
import com.sunsheen.mom.design.pojo.vo.TjViewVo;
import org.springframework.transaction.annotation.Transactional;

public interface FactoryViewService {
    /**
     * 获取工厂视图内容
     * @param id
     * @return
     */
    Restful<TjViewVo> get(String id);

    /**
     * 新建工厂视图
     * @param parentId
     * @param name
     * @return
     */
    Restful create(String parentId, String name);


    /**
     * 删除工厂视图
     * @param id
     * @return
     */
    Restful delete(String id);

    /**
     * 工厂视图重命名
     * @param id
     * @param name
     * @return
     */
    Restful rename(String id, String name);

    /**
     * 通过工厂id查询工厂视图
     */
    Restful<TjViewVo> findByFactoryId(String factoryId);
}
