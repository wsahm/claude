package com.sunsheen.mom.generate.strategy.impl.code;

import cn.hutool.core.util.EnumUtil;
import cn.hutool.core.util.RandomUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.enums.code.ComponentEnums;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import org.springframework.stereotype.Service;

/**
 * 构件的物质编码
 */
@Service(ProjectConstants.COMPONENT_CODE_STRATEGY)
public class ComponentCodeStrategy implements MaterialCodeStrategy {

    private final static String ONE_CODE = Constants.COMPONENT_CODE_PREFIX_CP;

    @Override
    public String getCode(String... params) {
        if (params.length != 2) {
            throw new IllegalArgumentException("参数数量为2个,参数1表示组件类型,参数2表示是单个组件还是复合组件");
        }
        String type = params[0];
        boolean isAlone = Boolean.parseBoolean(params[1]);
        StringBuilder sb = new StringBuilder(oneCode()).append(".");
        sb.append(twoCode(type)).append(".");
        sb.append(threeCode(isAlone)).append(".");
        sb.append(fourCode());
        return sb.toString();
    }

    /**
     * 获取1级编码
     * <p>
     * 一级编码:CP
     */
    private String oneCode() {
        return ONE_CODE;
    }


    /**
     * 二级编码
     * <p>
     * 二级编码:页面组件=PGCP,页面逻辑流构件=PLCP,业务逻辑流构件=BLCP,服务构件=SVCP
     */
    private String twoCode(String type) {
        return EnumUtil.fromString(ComponentEnums.class, type).getValue();
    }

    /**
     * 三级编码
     * <p>
     * 二级编码:单个组件=SICP,组合组件=COCP
     */
    private String threeCode(boolean isAlone) {
        if (isAlone) {
            return ComponentEnums.alone.getValue();
        } else {
            return ComponentEnums.multiple.getValue();
        }
    }

    /**
     * 四级编码
     * <p>
     * 三级编码:四位随机字母
     */
    private String fourCode() {
        return RandomUtil.randomString(ProjectConstants.CAPITAL_LETTER_26, 4);
    }
}
