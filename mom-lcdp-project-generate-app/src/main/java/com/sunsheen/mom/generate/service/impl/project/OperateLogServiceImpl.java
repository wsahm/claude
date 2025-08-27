package com.sunsheen.mom.generate.service.impl.project;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.generate.pojo.dto.log.OperateLogLimitDto;
import com.sunsheen.mom.generate.pojo.entity.LogEntity;
import com.sunsheen.mom.generate.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.generate.repository.OperateLogRepository;
import com.sunsheen.mom.generate.service.OperateLogService;
import jakarta.annotation.Resource;
import jakarta.persistence.criteria.Predicate;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class OperateLogServiceImpl implements OperateLogService {
    @Resource
    private OperateLogRepository logRepository;
    @Override
    public void save(LogEntity log) {
        logRepository.save(log);
    }

    @Override
    public Page<LogEntity> list(OperateLogLimitDto params) {
        int page = Objects.isNull(params.getPage())?1:params.getPage();
        int limit = Objects.isNull(params.getLimit())?10:params.getLimit();
        String code = params.getCode();
        String sort = StrUtil.isNotBlank(params.getSort())?params.getSort():"createTime";
        String order = StrUtil.isNotBlank(params.getOrder())?params.getOrder():"desc";
        // 创建分页和排序
        PageRequest pageRequest = PageRequest.of(
                page < 1 ? 0 : page - 1,
                limit,
                Sort.by("desc".equals(order)?Sort.Direction.DESC:Sort.Direction.ASC, sort)
        );

        // 构建查询条件
        Specification<LogEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.isNotBlank(code)) {
                predicates.add(criteriaBuilder.equal(root.get("code"), code));
            }
            if (StringUtils.isNotBlank(params.getType())) {
                predicates.add(criteriaBuilder.equal(root.get("type"), params.getType()));
            }
            if (StringUtils.isNotBlank(params.getOperator())) {
                predicates.add(criteriaBuilder.equal(root.get("operator"), params.getOperator()));
            }
            if (StringUtils.isNotBlank(params.getResourceType())) {
                predicates.add(criteriaBuilder.equal(root.get("resourceType"), params.getResourceType()));
            }
            if (StringUtils.isNotBlank(params.getProjectName())){
                predicates.add(criteriaBuilder.equal(root.get("projectName"), params.getProjectName()));
            }
            if (StringUtils.isNotBlank(params.getIp())) {
                predicates.add(criteriaBuilder.equal(root.get("ip"), params.getIp()));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        // 执行查询
        return logRepository.findAll(spec, pageRequest);
    }
}
