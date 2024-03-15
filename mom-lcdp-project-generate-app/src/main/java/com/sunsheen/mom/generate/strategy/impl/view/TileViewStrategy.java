package com.sunsheen.mom.generate.strategy.impl.view;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.view.TileViewDto;
import com.sunsheen.mom.generate.pojo.dto.view.ViewDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;

import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONUtil;

import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import javax.swing.plaf.FileChooserUI;

@Service(ProjectConstants.TILE_VIEW)
public class TileViewStrategy implements ViewStrategy<TileViewDto> {


    @Override
    public TileViewDto view(String rootPath,String projectName, String nodeCode) {
        OmlMetadata oml = OmlUtil.readOml(rootPath, projectName);
        Map<String, OmlMetadata.Reference> ref = oml.getReference();
        TileViewDto tileViewDto = new TileViewDto();
        for (String key : ref.keySet()) {
            ViewDto view = new ViewDto();
            OmlMetadata.Reference omlRef = ref.get(key);
            view.setCode(omlRef.getCode());
            view.setName(omlRef.getName());
            if (key.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
                tileViewDto.addScene(view);
            } else if (key.startsWith(ProjectConstants.SCENE_UNIT_CODE_PREFIX_DY)) {
                tileViewDto.addSceneUnit(view);
            } else if (key.startsWith(ProjectConstants.PAGE_CODE_PREFIX_PG)) {
                tileViewDto.addPage(view);
            } else if (key.startsWith(ProjectConstants.PAGE_FLOW_CODE_PREFIX_PL)) {
                tileViewDto.addPageFlow(view);
            }
        }
        // 增加system
        // 不存在添加
        File systemFile = FileUtil.touch(Paths.get(rootPath, projectName, ProjectConstants.BIZ_SYSTEM_PARENT_FOLDER, ProjectConstants.SYSTEM_JSON).toFile());
        List<BaseMetadata.Meta> systemList = com.sunsheen.mom.generate.utils.FileUtil.readJsonToList(systemFile, BaseMetadata.Meta.class);
        for (BaseMetadata.Meta meta:systemList) {
        	ViewDto viewDto = new ViewDto();
        	viewDto.setCode(meta.getCode());
        	viewDto.setName(meta.getName());
        	tileViewDto.addSystemPage(viewDto);
        }
        return tileViewDto;
    }
}
