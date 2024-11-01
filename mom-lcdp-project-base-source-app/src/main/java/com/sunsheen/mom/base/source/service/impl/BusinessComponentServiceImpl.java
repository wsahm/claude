package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.BusinessComponent;
import com.sunsheen.mom.base.source.pojo.entity.ComponentGroup;
import com.sunsheen.mom.base.source.pojo.entity.HotCount;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.repository.BusinessComponentRepository;
import com.sunsheen.mom.base.source.repository.ComponentGroupRepository;
import com.sunsheen.mom.base.source.repository.HotCountRepository;
import com.sunsheen.mom.base.source.service.BusinessComponentService;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.pojo.Restful;
import jakarta.annotation.Resource;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * @author wanfulin
 * @date 2024.10.30
 */
@Service
public class BusinessComponentServiceImpl implements BusinessComponentService {

	@Resource
	private ComponentGroupRepository componentGroupRepository;

	@Resource
	private BusinessComponentRepository businessComponentRepository;

	@Resource
	private ApplicationContext applicationContext;

	@Resource
	private HotCountRepository hotCountRepository;

	@Resource
	public StorageStrategy storageStrategy;

	Random random = new Random();

	@Override
	public Restful<ComponentTreeVo> tree() {
		ComponentTreeVo componentTreeVo = new ComponentTreeVo();
		componentTreeVo.setId("-1");
		componentTreeVo.setName("全部构件");
		componentTreeVo.setIsLeaf(false);
		componentTreeVo.setParentId(null);
		componentTreeVo.setChildren(convertComponent(componentGroupRepository.findByType(ResourceTypeEnums.businessComponent.name())));
		componentTreeVo.setNum(componentTreeVo.getChildren().size());
		componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
		return Restful.<ComponentTreeVo>builder().data(componentTreeVo).build();
	}

	private List<ComponentTreeVo> convertComponent(List<ComponentGroup> componentGroups) {
		return componentGroups.stream().map(c -> {
			ComponentTreeVo componentTreeVo1 = new ComponentTreeVo();
			componentTreeVo1.setName(c.getName());
			componentTreeVo1.setIsLeaf(false);
			componentTreeVo1.setId(c.getId());
			componentTreeVo1.setParentId(c.getId());
			componentTreeVo1.setChildren(findChildren(c.getName(), c.getId()));
			componentTreeVo1.setComponentCount(componentTreeVo1.getChildren().size());
			componentTreeVo1.setNum(componentTreeVo1.getComponentCount());
			return componentTreeVo1;
		}).toList();
	}

	private List<ComponentTreeVo> findChildren(String type, String id) {
		return businessComponentRepository.findByType(type).stream().map(b -> {
			ComponentTreeVo componentTreeVo1 = new ComponentTreeVo();
			componentTreeVo1.setName(b.getName());
			componentTreeVo1.setIsLeaf(true);
			componentTreeVo1.setId(b.getId());
			componentTreeVo1.setParentId(id);
			componentTreeVo1.setChildren(null);
			componentTreeVo1.setComponentCount(1);
			componentTreeVo1.setNum(1);
			return componentTreeVo1;
		}).toList();
	}

	@Override
	public Restful<List<BusinessComponent>> findAll(ComponentLimitDto limitDto) {
		int page = Math.max(limitDto.getPage() - 1, 0);
		int limit = limitDto.getLimit();
		String vagueName = limitDto.getName();
		Page<BusinessComponent> leaf;
		if (StrUtil.isNotEmpty(vagueName)) {
			leaf = businessComponentRepository.findByNameLike(vagueName, PageRequest.of(page, limit));
		} else {
			leaf = businessComponentRepository.findAll(PageRequest.of(page, limit));
		}
		leaf.forEach(l -> l.setVersion("1.00"));
		leaf.forEach(l -> l.setDownload(String.valueOf(random.nextInt(25) + 3)));
		return Restful.<List<BusinessComponent>>builder().count((int) leaf.getTotalElements()).data(leaf.getContent()).build();
	}

	@Override
	public Restful<DownloadVo> zipHpk(String id) {
		Optional<BusinessComponent> optionalBusinessComponent = businessComponentRepository.findById(id);
		if (optionalBusinessComponent.isEmpty()) {return Restful.<DownloadVo>builder().code(Restful.CODE_ERROR).msg("打包失败").msg("该构件不存在!").build();}
		BusinessComponent businessComponent = optionalBusinessComponent.get();
		String bucket = ResourceTypeEnums.businessComponent.name();
		if (StrUtil.isEmpty(bucket) || !applicationContext.containsBean("download" + bucket)) {
			return Restful.<DownloadVo>builder().code(Restful.CODE_ERROR).msg("打包失败").msg("[" + businessComponent.getName() + "]此数据不支持下载").build();
		}
		DownloadStrategy downloadStrategy = applicationContext.getBean("download" + bucket, DownloadStrategy.class);
		DownloadVo downloadVo = downloadStrategy.download(id);
		addHotCount(businessComponent);
		return Restful.<DownloadVo>builder().msg("打包成功").data(downloadVo).build();
	}

	@Override
	public Restful<?> delete(String id) {
		Optional<BusinessComponent> optionalBusinessComponent = businessComponentRepository.findById(id);
		if (optionalBusinessComponent.isEmpty()) {return Restful.builder().code(Restful.CODE_ERROR).msg("该构件不存在!").build();}
		BusinessComponent businessComponent = optionalBusinessComponent.get();
		storageStrategy.removeFile(ResourceTypeEnums.businessComponent.toString(), businessComponent.getCode());
		businessComponentRepository.deleteById(id);
		return Restful.ok("删除成功");
	}

	@Override
	public Restful<?> update(BusinessComponent businessComponent) {
		Optional<BusinessComponent> byId = businessComponentRepository.findById(businessComponent.getId());
		if (byId.isEmpty()) {return Restful.builder().code(Restful.CODE_ERROR).msg("该构件不存在!").build();}
		BusinessComponent b = byId.get();
		if (StrUtil.isNotBlank(businessComponent.getName())) {b.setName(businessComponent.getName());}
		if (StrUtil.isNotBlank(businessComponent.getComContext())) {b.setComContext(businessComponent.getComContext());}
		businessComponentRepository.save(b);
		return Restful.ok("更新成功");
	}

	@Override
	public Restful<BusinessComponent> find(String id) {
		Optional<BusinessComponent> byId = businessComponentRepository.findById(id);
		if (byId.isEmpty()) {return Restful.error("该构件不存在", null);}
		BusinessComponent businessComponent = byId.get();
		businessComponent.setVersion("1.00");
		businessComponent.setDownload(String.valueOf(random.nextInt(25) + 3));
		return Restful.<BusinessComponent>builder().data(businessComponent).msg("获取成功").build();
	}

	private void addHotCount(BusinessComponent resource) {
		HotCount hotCount = hotCountRepository.findByName(resource.getName());
		if (null == hotCount) {
			hotCount = new HotCount();
			hotCount.setId(StrUtil.getPrimaryKey());
			hotCount.setType(resource.getType());
			hotCount.setCreator("default");
			hotCount.setName(resource.getName());
			hotCount.setCount(1);
		} else {
			hotCount.setCount(hotCount.getCount() + 1);
		}
		hotCountRepository.save(hotCount);
	}

}
