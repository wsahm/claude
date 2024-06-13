package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.dao.CompMapper;
import com.sunsheen.mom.base.source.dao.PageLogicMapper;
import com.sunsheen.mom.base.source.pojo.PageLogic;
import com.sunsheen.mom.base.source.pojo.dto.PageFlowComponentDTO;
import com.sunsheen.mom.base.source.pojo.entity.CompPage;
import com.sunsheen.mom.common.pojo.Restful;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/page-flow")
public class PageFlowController {
    private final CompMapper compMapper;
    private final PageLogicMapper pageLogicMapper;

    @GetMapping("/flow-list")
    public Restful<List<PageFlowComponentDTO>> getPageFlow() {
        List<CompPage> list = new ArrayList<>();
        List<CompPage> pages = compMapper.getAllCompPage();
        Set<String> flowSet = new HashSet<>();
        for (CompPage page : pages) {
            List<String> flowIds = page.getFlowIds();
            if (flowIds != null && !flowIds.isEmpty()) {
                list.add(page);
                flowSet.addAll(flowIds);
            }
        }
        Map<String, PageLogic> map = new HashMap<>();
        for (PageLogic logic : pageLogicMapper.getAllByIdIn(flowSet)) {
            map.put(logic.getLogiId(), logic);
        }

        List<PageFlowComponentDTO> data = new ArrayList<>();
        for (CompPage page : list) {
            String pageName = page.getPageName();
            for (String flowId : page.getFlowIds()) {
                PageLogic logic = map.get(flowId);
                String name = pageName + "-" + logic.getLogiName();
                data.add(new PageFlowComponentDTO(page.getPageId(), flowId, name, null));
            }
        }
        return Restful.okWithData(data);
    }
}
