package com.sunsheen.mom.generate.pojo.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum MrcSceneTypeEnums {
    SPECIALIZED("specialized", "专业", ProjectConstants.FACTORY_SPECIALIZED_DIR, Constants.SUFFIX_PRO_INFO, "mrc-specialized"),
    FACTORY("factory", "工厂", ProjectConstants.FACTORY_DIR, Constants.SUFFIX_PRO_FAC_INFO, "mrc-factory"),
    REGION("region", "域", ProjectConstants.FACTORY_REGION_DIR, Constants.SUFFIX_PRO_FAC_REG_INFO, "mrc-region"),
    SCENE("scene", "场景", ProjectConstants.FACTORY_SCENE_DIR, Constants.SUFFIX_SCEN_INFO, "mrc-scene"),
    ;
    private final String type;
    private final String name;
    /**
     * 文件夹名称
     */
    private final String dirName;
    /**
     * 文件后缀
     */
    private final String fileSuffix;
    /**
     * 创建对于文件的策略bean的名称
     */
    private final String createStrategyBeanName;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static MrcSceneTypeEnums fromCode(String type) {
        return Arrays.stream(MrcSceneTypeEnums.values())
                .filter(e -> e.type.equalsIgnoreCase(type))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("无效的类型：" + type));
    }

    @JsonValue
    public String getType() {
        return type;
    }
}
