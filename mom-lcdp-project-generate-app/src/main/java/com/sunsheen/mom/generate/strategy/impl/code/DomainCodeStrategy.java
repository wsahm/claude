package com.sunsheen.mom.generate.strategy.impl.code;

import cn.hutool.core.util.EnumUtil;
import cn.hutool.core.util.RandomUtil;
import com.sunsheen.mom.common.exception.MaterialCodeException;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.enums.code.DomainEnums;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import org.springframework.stereotype.Service;


@Service("domain")
public class DomainCodeStrategy implements MaterialCodeStrategy {


    private final static String ONE_CODE = ProjectConstants.DOMAIN_CODE_PREFIX_YW;

    private final static String BASESTRING = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private final static String PLACEHOLDER = "0000";

    @Override
    public String getCode(String... params) {
        if (params.length != 2) {
            throw new IllegalArgumentException("参数数量为2个,第一次参数是域类型,第二个参数为标准域的英文名称,如果不是标准域,则可随机提供也可为空");
        }
        String type = params[0];
        String standard = params[1];
        StringBuilder sb = new StringBuilder(oneCode()).append(".");
        String twoCode = twoCode(type);
        sb.append(twoCode).append(".");
        sb.append(threeCode(twoCode)).append(".");
        sb.append(fourCode(standard));
        return sb.toString();
    }

    /**
     * 获取1级编码
     * <p>
     * 一级编码:YW
     */
    private String oneCode() {
        return ONE_CODE;
    }

    /**
     * 获取2级编码
     * <p>
     * 二级编码有三种:标准-S,行业-I,专业-P
     */
    private String twoCode(String type) {
        return EnumUtil.fromString(DomainEnums.class, type).getValue();
    }

    /**
     * 获取3级编码
     * <p>
     * 三级编码根据二级编码的形式来判断,如果2级编码是标准级别的三级则使用"0000"占位符.反之使用四位任意字符
     */
    private String threeCode(String twoCode) {
        if (DomainEnums.standard.getValue().equals(twoCode)) {
            return PLACEHOLDER;
        } else if (DomainEnums.industry.getValue().equals(twoCode)) {
            return getRandomCode();
        } else if (DomainEnums.profession.getValue().equals(twoCode)) {
            return getRandomCode();
        } else {
            throw new MaterialCodeException("物质编码异常,无法识别域的二级物质编码");
        }
    }

    /**
     * 获取4级编码
     * <p>
     * 四级编码有五个固定的标准域,有统一的编码,五个标准域外的其他的域采用4位随机字母
     */
    private String fourCode(String type) {
        if (EnumUtil.contains(DomainEnums.class, type)) {
            return EnumUtil.fromString(DomainEnums.class, type).getValue();
        } else {
            return getRandomCode();
        }
    }


    private String getRandomCode() {
        return RandomUtil.randomString(BASESTRING, 4);
    }
}
