package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.mom.base.source.dao.ConflictMapper;
import com.sunsheen.mom.common.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.service.ConflictService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ConflictServiceImpl implements ConflictService {

    @Resource
    private ConflictMapper conflictMapper;

    public List<Conflict> getConflictsList(Conflict conflict) {
        return conflictMapper.getConflictsList(conflict);
    }

    public List<Conflict> getConflictsList(String templibId) {
        return conflictMapper.getConflictsListByTemplibId(templibId);
    }

    @Transactional(rollbackFor = TransactionalException.class)
    public int inputLibByConflicts(List<Conflict> conflicts) {
        AtomicInteger i = new AtomicInteger(0);
        conflicts.forEach(conflict -> {
            //更新数据库记录
            i.addAndGet(conflictMapper.editConflict(conflict));
        });
        return i.get();
    }

    public boolean delConflictsByTemplibId(String templibId) {
        conflictMapper.delConflictsByTemplibId(templibId);
        return true;
    }
}
