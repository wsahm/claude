package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.entity.FactoryView;
import com.sunsheen.mom.design.pojo.vo.TjViewVo;
import com.sunsheen.mom.design.repository.FactoryViewRepository;
import com.sunsheen.mom.design.service.FactoryViewService;
import com.sunsheen.mom.tj.client.pojo.dto.CreateScenarioResultDto;
import com.sunsheen.mom.tj.client.pojo.dto.PageDto;
import com.sunsheen.mom.tj.client.pojo.dto.QuerySpecialResultDto;
import com.sunsheen.mom.tj.client.pojo.dto.ScenarioDto;
import com.sunsheen.mom.tj.client.service.TjAppService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class FactoryViewServiceImpl implements FactoryViewService {
    @Resource
    private TjAppService tjAppService;

    @Value("${mom.tj.special:'mom'}")
    private String special;

    @Resource
    private FactoryViewRepository viewRepository;

    @Override
    public Restful<TjViewVo> get(String id) {
        Optional<FactoryView> optional = viewRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.error("未找到工厂视图");
        }
        FactoryView view = optional.get();
        // 调用宁夏应急获取场景信息和页面信息接口
        Restful<?> viewRestful = tjAppService.getScenarioById(view.getViewId());
        if (!viewRestful.isSuccess()) {
            return Restful.error(viewRestful.getMsg());
        }
        Restful<List<PageDto>> pageRestful = tjAppService.queryPage(view.getPageId());
        if (!pageRestful.isSuccess()) {
            return Restful.error(pageRestful.getMsg());
        }
        TjViewVo vo = TjViewVo.builder().scenario(viewRestful.getData()).page(pageRestful.getData()).build();
        return Restful.okWithData(vo);
    }

    @Override
    @Transactional
    public Restful create(String parentId, String name) {
        // 通过项目所属的专题code找到其id
        Restful<QuerySpecialResultDto> specialResult = tjAppService.querySpecialByCode(special);
        if (!specialResult.isSuccess()) {
            return specialResult;
        }
        // 调用宁夏应急创建场景接口
        ScenarioDto dto = ScenarioDto.builder().service_name(name)
                .app_id(specialResult.getData().getApp_id()).build();
        Restful<CreateScenarioResultDto> scenarioResult = tjAppService.createScenario(dto);
        if (!scenarioResult.isSuccess()) {
            return scenarioResult;
        }
        // 保存数据
        FactoryView view = new FactoryView();
        view.setName(name);
        view.setViewId(scenarioResult.getData().getScenarioId());
        view.setPageId(scenarioResult.getData().getPageId());
        view.setFactoryId(parentId);

        // 检查是否有重复 FactoryId
        FactoryView byFactoryId = viewRepository.findByFactoryId(parentId);
        if(byFactoryId!=null){
            view.setId(byFactoryId.getId());
            viewRepository.save(view);
            return Restful.ok("工厂视图文件新建[" + name + "]成功");
        }

        viewRepository.save(view);
        return Restful.ok("工厂视图文件新建[" + name + "]成功");
    }

    @Override
    public Restful delete(String id) {
        Optional<FactoryView> optional = viewRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.error("未找到工厂视图");
        }
        FactoryView view = optional.get();
        // 删除数据库数据
        viewRepository.delete(view);
        // 调用宁夏应急删除页面接口
        tjAppService.deleteScenarioById(view.getViewId());
        return Restful.ok("工厂视图文件删除[" + view.getName() + "]成功");
    }

    @Override
    public Restful rename(String id, String name) {
        Optional<FactoryView> optional = viewRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.error("未找到工厂视图");
        }
        FactoryView view = optional.get();
        // 修改数据库数据
        view.setName(name);
        viewRepository.save(view);
        // 宁夏应急修改场景名称
        tjAppService.renameScenario(view.getViewId(), name);
        return Restful.ok("工厂视图文件修改[" + view.getName() + "]成功");
    }

    @Override
    public Restful<TjViewVo> findByFactoryId(String factoryId) {
        FactoryView view= viewRepository.findByFactoryId(factoryId);

        // 调用宁夏应急获取场景信息和页面信息接口
        Restful<?> viewRestful = tjAppService.getScenarioById(view.getViewId());
        if (!viewRestful.isSuccess()) {
            return Restful.error(viewRestful.getMsg());
        }
        Restful<List<PageDto>> pageRestful = tjAppService.queryPage(view.getPageId());
        if (!pageRestful.isSuccess()) {
            return Restful.error(pageRestful.getMsg());
        }
        TjViewVo vo = TjViewVo.builder().scenario(viewRestful.getData()).page(pageRestful.getData()).build();
        return Restful.okWithData(vo);
    }
}
