package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.dao.ConflictMapper;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ConflictService {

    @Resource
    private ConflictMapper conflictMapper;
    /**
    * 
    * @author LQ
    * @Describe 根据临时ID获取冲突信息列表
    * @params [conflict]
    * @return java.util.List<com.sunsheen.cn.mombr.entity.Conflict> || created at 2023/8/25 17:00
    *
    */
    public List<Conflict> getConflictsList(Conflict conflict) throws Exception {
        try {
            return conflictMapper.getConflictsList(conflict);
        }catch (Exception e){
            e.printStackTrace();
            throw new Exception(e.getMessage());
        }
    }
    /**
     *
     * @author LQ
     * @Describe 根据临时ID获取冲突信息列表
     * @params [conflict]
     * @return java.util.List<com.sunsheen.cn.mombr.entity.Conflict> || created at 2023/8/25 17:00
     *
     */
    public List<Conflict> getConflictsList(String templibId) throws Exception {
        try {
            return conflictMapper.getConflictsListByTemplibId(templibId);
        }catch (Exception e){
            e.printStackTrace();
            throw new Exception(e.getMessage());
        }
    }

    /**
     *
     * @author LQ
     * @Describe 根据临时ID获取冲突信息列表
     * @params [conflict]
     * @return java.util.List<com.sunsheen.cn.mombr.entity.Conflict> || created at 2023/8/25 17:00
     *
     */
    @Transactional(rollbackFor = TransactionalException.class)
    public int inputLibByConflicts(List<Conflict> conflicts) throws Exception {
        AtomicInteger i= new AtomicInteger();
        try {
            conflicts.forEach(conflict -> {
                //更新数据库记录
                conflictMapper.editConflict(conflict);
                i.getAndIncrement();
            });
            return i.get();
        }catch (Exception e){
            e.printStackTrace();
            throw new Exception(e.getMessage());
        }
    }
    /**
    * 
    * @author LQ
    * @Describe 根据临时库ID删除其解析出来的冲突信息
    * @params [templibId]
    * @return boolean || created at 2023/9/1 10:35
    *
    */
    public boolean delConflictsByTemplibId(String templibId) throws Exception {
        try {
            conflictMapper.delConflictsByTemplibId(templibId);
            return true;
        }catch (Exception e){
            e.printStackTrace();
            throw new Exception(e.getMessage());
        }
    }
}
