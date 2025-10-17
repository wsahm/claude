package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.util.IdUtil;
import com.sunsheen.jfids.das.spring.common.utils.DateUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.api.MomProjectGenerateApi;
import com.sunsheen.mom.base.source.pojo.dto.ProjectReferenceRecordLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.ProjectReferenceRecord;
import com.sunsheen.mom.base.source.pojo.entity.ResourceKeyword;
import com.sunsheen.mom.base.source.pojo.vo.ProjectReferenceRecordVo;
import com.sunsheen.mom.base.source.repository.ProjectReferenceRecordRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.ProjectReferenceRecordService;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ProjectReferenceRecordDto;
import com.sunsheen.mom.common.pojo.dto.QueryRefInfoDto;
import com.sunsheen.mom.common.pojo.vo.QueryRefInfoVo;
import jakarta.annotation.Resource;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProjectReferenceRecordServiceImpl implements ProjectReferenceRecordService {
    @Resource
    private ProjectReferenceRecordRepository projectReferenceRecordRepository;
    @Resource
    private ResourceRepository resourceRepository;
    @Resource
    private MomProjectGenerateApi projectGenerateApi;

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public Restful<?> insert(ProjectReferenceRecordDto record) {
        // 查询出需要记录的资源
        List<com.sunsheen.mom.base.source.pojo.entity.Resource> resourceList = resourceRepository.findAll((root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> list = new ArrayList<>();
            for (ProjectReferenceRecordDto.RefItem refItem : record.getRefItems()) {
                Predicate code = criteriaBuilder.equal(root.get("code"), refItem.getResourceCode());
                Predicate version = criteriaBuilder.equal(root.get("version"), refItem.getResourceVersion());
                list.add(criteriaBuilder.and(code, version));
            }
            // 转数组
            return criteriaBuilder.or(list.toArray(new Predicate[0]));
        });
        Map<String, com.sunsheen.mom.base.source.pojo.entity.Resource> resourceMap = resourceList.stream().collect(Collectors.toMap((item) -> item.getCode() + "_" + item.getVersion(), Function.identity()));
        // 组装数据
        List<ProjectReferenceRecord> refs = record.getRefItems().stream().map(item -> {
            ProjectReferenceRecord ref = new ProjectReferenceRecord();
            ref.setId(IdUtil.getSnowflakeNextIdStr());
            ref.setProjectName(record.getProjectName());
            ref.setRefCode(item.getRefCode());
            ref.setCreateTime(DateUtil.nowDateTime());
            com.sunsheen.mom.base.source.pojo.entity.Resource resource = resourceMap.get(item.getResourceCode() + "_" + item.getResourceVersion());
            if (Objects.isNull(resource)) {
                return null;
            }
            ref.setResource(resource);
            return ref;
        }).filter(Objects::nonNull).toList();
        // 保存
        projectReferenceRecordRepository.saveAll(refs);

        return Restful.ok("插入成功");
    }

    @Override
    public Restful<?> find(String resourceId) {
        Optional<com.sunsheen.mom.base.source.pojo.entity.Resource> optional = resourceRepository.findById(resourceId);
        if (optional.isEmpty()) {
            return Restful.error("没有该资源！");
        }
        com.sunsheen.mom.base.source.pojo.entity.Resource resource = optional.get();
        List<ProjectReferenceRecord> resources = projectReferenceRecordRepository.findAll((root, criteriaQuery, criteriaBuilder) -> {
            return criteriaBuilder.equal(root.get("resource"), resource);
        });
        return Restful.builder().data(toVo(resources)).count(resources.size()).build();
    }

    private List<ProjectReferenceRecordVo> toVo(List<ProjectReferenceRecord> refs) {
        if (refs.isEmpty()) {
            return new ArrayList<>();
        }
        List<ProjectReferenceRecordVo> vos = new ArrayList<>();
        // 提取出全部的引用信息
        List<QueryRefInfoDto> queryRefInfoDtos = refs.stream().map(ref -> new QueryRefInfoDto(ref.getProjectName(), ref.getRefCode())).toList();
        Restful<List<QueryRefInfoVo>> queryRefRestful = projectGenerateApi.getMaterialTree(queryRefInfoDtos).getBody();
        if (Objects.isNull(queryRefRestful) || !queryRefRestful.isSuccess()) {
            throw new DasException("获取项目引用信息失败");
        }
        // 统计出构件被同一个code引用的次数
        Map<String, Long> refCountMap = refs.stream().collect(Collectors.groupingBy(ProjectReferenceRecord::getRefCode, Collectors.counting()));
        handlerTree(queryRefRestful.getData(), vos, refCountMap);
        return vos;
    }

    private Long handlerTree(List<QueryRefInfoVo> data, List<ProjectReferenceRecordVo> vos, Map<String, Long> refCountMap) {
        Long count = 0L;
        for (QueryRefInfoVo queryRefInfoVo : data) {
            ProjectReferenceRecordVo vo = new ProjectReferenceRecordVo();
            vo.setRefResourceName(queryRefInfoVo.getName());
            vo.setRefResourceCode(queryRefInfoVo.getCode());
            vo.setRefResourceNamePath(queryRefInfoVo.getNamePath());
            vo.setRefResourceCodePath(queryRefInfoVo.getCodePath());
            // 处理子节点
            vo.setChildren(new ArrayList<>());
            Long childCount = handlerTree(queryRefInfoVo.getChild(), vo.getChildren(), refCountMap);
            // 处理当前节点的数量
            vo.setCount(childCount + refCountMap.getOrDefault(queryRefInfoVo.getCode(), 0L));
            count += vo.getCount();
            vos.add(vo);
        }
        return count;
    }

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public Restful<?> delete(String projectName, String code) {
        projectReferenceRecordRepository.deleteByProjectNameAndRefCode(projectName, code);
        return Restful.ok("删除成功");
    }

    @Override
    public Restful<?> delete(String projectName, List<String> codes) {
        if (codes.isEmpty()) {
            return Restful.ok("删除成功");
        }
        projectReferenceRecordRepository.deleteByProjectNameAndRefCodes(projectName, codes);
        return Restful.ok("删除成功");
    }

    @Override
    public void deleteByResourceId(String resourceId) {
        projectReferenceRecordRepository.deleteByResource_Id(resourceId);
    }

    @Override
    public void deleteByResourceIds(List<String> resourceIds) {
        projectReferenceRecordRepository.delete((Specification<ProjectReferenceRecord>) (root, query, criteriaBuilder) -> {
            return root.get("resource").get("id").in(resourceIds);
        });
    }
}
