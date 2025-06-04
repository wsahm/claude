package com.sunsheen.mom.generate.strategy.impl.code;

import cn.hutool.core.util.EnumUtil;
import cn.hutool.core.util.RandomUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.enums.code.ObjectEnums;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import org.springframework.stereotype.Service;

/**
 * 对象的物质编码(人,机,料,法,环,服务,数据对象)
 */
@Service("object")
public class ObjectCodeStrategy implements MaterialCodeStrategy {

    private final static String ONE_CODE = Constants.OBJECT_CODE_PREFIX_DX;

    @Override
    public String getCode(String... params) {
        if (params.length != 1) {
            throw new IllegalArgumentException("参数数量为1个,参数是对象类型");
        }
        String type = params[0];
        if ("data".equals(type)) {
            return Constants.DATA_MODEL_JSON_PREFIX_DM + "." + threeCode();
        }
        StringBuilder sb = new StringBuilder(oneCode()).append(".");
        sb.append(twoCode(type)).append(".");
        sb.append(threeCode());
        return sb.toString();
    }

    /**
     * 获取一级编码
     * <p>
     * 一级编码:DX
     */
    private String oneCode() {
        return ONE_CODE;
    }

    /**
     * 获取二级编码
     * <p>
     * 二级编码:R,J,L,F,H,V,D其中一个
     */
    private String twoCode(String type) {
        return EnumUtil.fromString(ObjectEnums.class, type).getValue();
    }

    /**
     * 获取三级编码
     * <p>
     * 三级编码:四位随机字母
     */
    private String threeCode() {
        return RandomUtil.randomString(ProjectConstants.CAPITAL_LETTER_26, 4);
    }
}
