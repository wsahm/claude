package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.mom.base.source.pojo.entity.Industry;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.IndustryTreeVo;
import com.sunsheen.mom.base.source.repository.IndustryRepository;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.IndustryService;
import com.sunsheen.mom.base.source.service.ReferenceService;
import com.sunsheen.mom.base.source.service.ResourceService;
import com.sunsheen.mom.base.source.utils.DataUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class IndustryServiceImpl implements IndustryService {
    @Resource
    private IndustryRepository industryRepository;
    @Resource
    private ResourceRepository resourceRepository;
    @Resource
    private ReferenceRepository referenceRepository;

    @Override
    public List<Industry> getByParentId(String parentId) {
        return industryRepository.findByParent_Id(parentId);
    }

    @Override
    public List<IndustryTreeVo> tree() {
        List<Industry> list = industryRepository.findAll();
        List<Industry> primaryMenu = list.stream().filter(i -> Objects.isNull(i.getParent())).toList();
        return tree(primaryMenu, list);
    }

    @Override
    public List<IndustryTreeVo> treeByType(String type) {
        List<Industry> list = industryRepository.findAll();
        List<Industry> primaryMenu = list.stream().filter(i -> Objects.isNull(i.getParent())).toList();
        return treeByType(primaryMenu, list, type);
    }

    @Override
    public List<Industry> getAll() {
        return industryRepository.findAll();
    }

    private List<IndustryTreeVo> treeByType(List<Industry> list, List<Industry> db, String type) {
        List<IndustryTreeVo> tree = new ArrayList<>();
        if (list.isEmpty()) {
            return tree;
        }
        for (Industry industry : list) {
            IndustryTreeVo vo = new IndustryTreeVo();
            vo.setValue(industry.getId());
            vo.setLabel(industry.getIndustryName());
            List<Industry> children = db.stream().filter(item -> {
                if (Objects.isNull(item.getParent())) {
                    return false;
                }
                return Objects.equals(item.getParent().getId(), industry.getId());
            }).toList();
            vo.setChildren(treeByType(children, db, type));
            if (vo.getChildren().isEmpty()) {
                ResourceTypeEnums typeEnums = ResourceTypeEnums.findByName(type);
                if (typeEnums == null) {
                    continue;
                }
                TreeQueryParams params = new TreeQueryParams();
                params.setIndustryId(industry.getId());
                List<ComponentTreeVo> domainTree = DataUtil.getDomainTree(resourceRepository, referenceRepository, typeEnums, params);
                ComponentTreeVo componentTreeVo = new ComponentTreeVo();
                componentTreeVo.setId("-1");
                componentTreeVo.setName("全部构件");
                componentTreeVo.setIsLeaf(false);
                componentTreeVo.setParentId(null);
                componentTreeVo.setChildren(domainTree);
                componentTreeVo.setNum(componentTreeVo.getChildren().size());
                componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
                vo.setMenus(componentTreeVo);
            }
            tree.add(vo);
        }
        return tree;
    }

    private List<IndustryTreeVo> tree(List<Industry> list, List<Industry> db) {
        List<IndustryTreeVo> tree = new ArrayList<>();
        if (list.isEmpty()) {
            return tree;
        }
        for (Industry industry : list) {
            IndustryTreeVo vo = new IndustryTreeVo();
            vo.setValue(industry.getId());
            vo.setLabel(industry.getIndustryName());
            List<Industry> children = db.stream().filter(item -> {
                if (Objects.isNull(item.getParent())) {
                    return false;
                }
                return Objects.equals(item.getParent().getId(), industry.getId());
            }).toList();
            vo.setChildren(tree(children, db));
            tree.add(vo);
        }
        return tree;
    }
}
