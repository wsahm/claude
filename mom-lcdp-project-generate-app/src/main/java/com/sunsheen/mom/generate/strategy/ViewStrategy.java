package com.sunsheen.mom.generate.strategy;

import com.sunsheen.mom.generate.pojo.dto.view.ViewBaseDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 视图接口
 */
public interface ViewStrategy<T extends ViewBaseDto> {
	
	public static final String CREATE_TIME = "createTime";

    T view(String rootPath, String projectName, String nodeCode);

    default List<T> view(String nodeCode, Map<String, OmlMetadata.Reference> ref) {
        return new ArrayList<>();
    }
}
