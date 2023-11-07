package com.sunsheen.mom.generate.strategy.impl.view;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.dto.view.TileViewDto;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service(ProjectConstants.TILE_VIEW)
public class TileViewStrategy implements ViewStrategy<TileViewDto> {


    @Override
    public TileViewDto view(String path) {
        OmlMetadata oml = getOmlText(path);
        Map<String, OmlMetadata.Reference> ref = oml.getReference();
        TileViewDto tileViewDto = new TileViewDto();
        for (String key : ref.keySet()) {
            TileViewDto.View view = new TileViewDto.View();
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
        return tileViewDto;
    }
}
