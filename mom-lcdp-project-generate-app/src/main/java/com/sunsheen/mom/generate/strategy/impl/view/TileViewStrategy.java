package com.sunsheen.mom.generate.strategy.impl.view;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.view.TileViewDto;
import com.sunsheen.mom.generate.pojo.dto.view.ViewDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;

@Service(ProjectConstants.TILE_VIEW)
public class TileViewStrategy implements ViewStrategy<TileViewDto> {


    @Override
    public TileViewDto view(String rootPath, String projectName, String nodeCode) {
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        OmlMetadata oml = OmlUtil.readOml(workPath, frontName);
        Map<String, OmlMetadata.Reference> ref = oml.getReference();
        TileViewDto tileViewDto = new TileViewDto();
        for (String key : ref.keySet()) {
            ViewDto view = new ViewDto();
            OmlMetadata.Reference omlRef = ref.get(key);
            view.setCode(omlRef.getCode());
            view.setName(omlRef.getName());
            if (key.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
                tileViewDto.addScene(view);
            } else if (key.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
                tileViewDto.addSceneUnit(view);
            } else if (key.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
                tileViewDto.addPage(view);
            } else if (key.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)) {
                tileViewDto.addPageFlow(view);
            }
        }
        File pmlFile = Paths.get(workPath, frontName, ProjectConstants.DOT_PML_RELATIVE_PATH).toFile();
        if (pmlFile.exists()) {
            String str = FileUtil.readString(pmlFile, StandardCharsets.UTF_8);
            List<ViewDto> list = JSON.parseObject(str, new TypeReference<>() {});
            tileViewDto.setHearkenServiceFront(list.stream().peek(v ->v.setCode(ProjectConstants.ASSEMBLE_PREFIX + v.getName())).toList());
        } else {
            tileViewDto.setHearkenServiceFront(new ArrayList<>());
        }
        // 增加system
        // 不存在添加
        File systemFile = FileUtil.touch(Paths.get(workPath, frontName, ProjectConstants.BIZ_SYSTEM_PARENT_FOLDER, ProjectConstants.SYSTEM_JSON).toFile());
        List<BaseMetadata.Meta> systemList = FileUtil.readJsonToList(systemFile, BaseMetadata.Meta.class);
        for (BaseMetadata.Meta meta : systemList) {
            ViewDto viewDto = new ViewDto();
            viewDto.setCode(meta.getCode());
            viewDto.setName(meta.getName());
            tileViewDto.addSystemPage(viewDto);
        }
        return tileViewDto;
    }
}
