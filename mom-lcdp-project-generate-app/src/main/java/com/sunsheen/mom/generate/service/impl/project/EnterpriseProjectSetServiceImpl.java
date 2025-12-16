package com.sunsheen.mom.generate.service.impl.project;

import com.sunsheen.mom.common.exception.BusinessException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.enterprise.EnterpriseProjectSetDto;
import com.sunsheen.mom.generate.pojo.entity.EnterpriseProjectSetEntity;
import com.sunsheen.mom.generate.pojo.vo.project.enterprise.EnterpriseProjectSetTreeVo;
import com.sunsheen.mom.generate.repository.EnterpriseProjectSetRepository;
import com.sunsheen.mom.generate.service.EnterpriseProjectSetService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 企业项目集服务实现类
 */
@Slf4j
@Service
public class EnterpriseProjectSetServiceImpl implements EnterpriseProjectSetService {

    private final EnterpriseProjectSetRepository enterpriseProjectSetRepository;

    public EnterpriseProjectSetServiceImpl(EnterpriseProjectSetRepository enterpriseProjectSetRepository) {
        this.enterpriseProjectSetRepository = enterpriseProjectSetRepository;
    }

    @Override
    public Restful create(EnterpriseProjectSetDto enterpriseProjectSetDto) {
        // 参数校验
        if (!StringUtils.hasText(enterpriseProjectSetDto.getName())) {
            throw new BusinessException("项目集名称不能为空");
        }

        // 如果parent不为空，检查父级是否存在且是一级项目集
        if (StringUtils.hasText(enterpriseProjectSetDto.getParent())) {
            EnterpriseProjectSetEntity parent = enterpriseProjectSetRepository.findById(enterpriseProjectSetDto.getParent())
                    .orElseThrow(() -> new BusinessException("指定的父级项目集不存在"));
            // 检查父级是否本身有父级（即是否是二级项目集）
            if (StringUtils.hasText(parent.getParent())) {
                throw new BusinessException("不能在二级项目集下创建新的项目集");
            }
        } else {
            // 如果parent为空，表示要创建一级项目集
            // 检查是否已存在同名的一级项目集
            List<EnterpriseProjectSetEntity> existList = enterpriseProjectSetRepository.findByParentAndName(null, enterpriseProjectSetDto.getName());
            if (!existList.isEmpty()) {
                throw new BusinessException("已存在同名的一级项目集");
            }
        }

        // 创建并保存项目集
        EnterpriseProjectSetEntity entity = new EnterpriseProjectSetEntity();
        BeanUtils.copyProperties(enterpriseProjectSetDto, entity);
        EnterpriseProjectSetEntity saved = enterpriseProjectSetRepository.save(entity);

        return Restful.okWithData(saved);
    }

    @Override
    public Restful update(EnterpriseProjectSetDto enterpriseProjectSetDto) {
        // 参数校验
        if (!StringUtils.hasText(enterpriseProjectSetDto.getId())) {
            throw new BusinessException("项目集ID不能为空");
        }

        if (!StringUtils.hasText(enterpriseProjectSetDto.getName())) {
            throw new BusinessException("项目集名称不能为空");
        }

        // 检查项目集是否存在
        EnterpriseProjectSetEntity exist = enterpriseProjectSetRepository.findById(enterpriseProjectSetDto.getId())
                .orElseThrow(() -> new BusinessException("项目集不存在"));

        // 检查更新后的名称是否会冲突
        if (!exist.getName().equals(enterpriseProjectSetDto.getName())) {
            List<EnterpriseProjectSetEntity> existList;
            if (StringUtils.hasText(exist.getParent())) {
                // 二级项目集，检查同一父级下是否有重名
                existList = enterpriseProjectSetRepository.findByParentAndName(exist.getParent(), enterpriseProjectSetDto.getName());
            } else {
                // 一级项目集，检查是否有一级项目集重名
                existList = enterpriseProjectSetRepository.findByParentAndName(null, enterpriseProjectSetDto.getName());
            }
            if (!existList.isEmpty()) {
                throw new BusinessException("该项目集名称已存在");
            }
        }

        // 更新项目集
        BeanUtils.copyProperties(enterpriseProjectSetDto, exist);
        EnterpriseProjectSetEntity saved = enterpriseProjectSetRepository.save(exist);

        return Restful.okWithData(saved);
    }

    @Override
    public Restful delete(String id) {
        // 参数校验
        if (!StringUtils.hasText(id)) {
            throw new BusinessException("项目集ID不能为空");
        }

        // 检查项目集是否存在
        EnterpriseProjectSetEntity exist = enterpriseProjectSetRepository.findById(id)
                .orElseThrow(() -> new BusinessException("项目集不存在"));

        // 检查是否有子项目集
        List<EnterpriseProjectSetEntity> children = enterpriseProjectSetRepository.findByParent(id);
        if (!children.isEmpty()) {
            throw new BusinessException("该项目集包含子项目集，无法删除");
        }

        // 删除项目集
        enterpriseProjectSetRepository.deleteById(id);

        return Restful.ok("删除成功");
    }

    @Override
    public Restful detail(String id) {
        if (!StringUtils.hasText(id)) {
            throw new BusinessException("项目集ID不能为空");
        }

        Optional<EnterpriseProjectSetEntity> entity = enterpriseProjectSetRepository.findById(id);
        return entity.map(e -> Restful.okWithData(e)).orElseThrow(() -> new BusinessException("项目集不存在"));
    }

    @Override
    public Restful list(String parent) {
        List<EnterpriseProjectSetEntity> list;
        if (StringUtils.hasText(parent)) {
            // 查询指定父级下的项目集
            list = enterpriseProjectSetRepository.findByParent(parent);
        } else {
            // 查询顶级项目集
            list = enterpriseProjectSetRepository.findByParentIsNull();
        }
        return Restful.okWithData(list);
    }

    @Override
    public Restful all() {
        List<EnterpriseProjectSetEntity> list = enterpriseProjectSetRepository.findAll();
        return Restful.okWithData(list);
    }

    @Override
    public Restful tree() {
        // 获取所有项目集
        List<EnterpriseProjectSetEntity> allProjectSets = enterpriseProjectSetRepository.findAll();

        // 构建树状结构
        List<EnterpriseProjectSetTreeVo> tree = buildTree(allProjectSets, null);

        return Restful.okWithData(tree);
    }

    /**
     * 构建树状结构
     *
     * @param allProjectSets 所有项目集
     * @param parentId       父级ID
     * @return 树状结构列表
     */
    private List<EnterpriseProjectSetTreeVo> buildTree(List<EnterpriseProjectSetEntity> allProjectSets, String parentId) {
        // 筛选出指定父级的项目集
        List<EnterpriseProjectSetEntity> filteredList = allProjectSets.stream()
                .filter(entity -> (parentId == null && entity.getParent() == null) ||
                        (parentId != null && parentId.equals(entity.getParent())))
                .collect(Collectors.toList());

        // 转换为树节点并递归构建子节点
        return filteredList.stream().map(entity -> {
            EnterpriseProjectSetTreeVo vo = new EnterpriseProjectSetTreeVo();
            BeanUtils.copyProperties(entity, vo);
            // 递归构建子节点
            vo.setChildren(buildTree(allProjectSets, entity.getId()));
            return vo;
        }).collect(Collectors.toList());
    }
}