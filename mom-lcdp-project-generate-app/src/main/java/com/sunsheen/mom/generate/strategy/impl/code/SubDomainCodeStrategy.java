package com.sunsheen.mom.generate.strategy.impl.code;

import cn.hutool.core.util.EnumUtil;
import cn.hutool.core.util.RandomUtil;
import com.sunsheen.mom.common.exception.MaterialCodeException;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.enums.code.SubDomainEnums;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 子域物质编码
 */
@Service("sub-domain")
public class SubDomainCodeStrategy implements MaterialCodeStrategy {

    private final static String ONE_CODE = ProjectConstants.SUB_DOMAIN_CODE_PREFIX_ZY;

    private final static int SUB_DOMAIN_CODE_LENGTH = 14;

    private final static String BASESTRING = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private final static String PLACEHOLDER = "0000";

    @Override
    public String getCode(String... params) {
        if (params.length != 3) {
            throw new IllegalArgumentException("参数数量为3个,第一次参数是域的fullPath,第二个参数为标准资源的英文名称,第三个为是否使用占位符(场景直属域时使用)");
        }
        String fullPath = params[0];
        String type = params[1];
        boolean isPlaceholder = Boolean.parseBoolean(params[2]);
        StringBuilder sb = new StringBuilder(oneCode()).append(".");
        sb.append(twoCode(fullPath)).append(".");
        sb.append(threeCode(type, isPlaceholder));
        return sb.toString();
    }

    /**
     * 获取一级编码
     * <p>
     * 一级编码:ZY
     */
    private String oneCode() {
        return ONE_CODE;
    }

    /**
     * 获取二级编码
     * <p>
     * 二级编码:域的二级之后的编码.
     */
    private String twoCode(String fullPath) {
        Path filePath = Paths.get(fullPath);
        String code = filePath.getFileName().toString();
        if (code.length() == SUB_DOMAIN_CODE_LENGTH) {
            return code.substring(3);
        } else {
            throw new MaterialCodeException("物质编码参数异常");
        }
    }

    /**
     * 获取三级编码
     * <p>
     * 三级编码,如果场景直属子域的是使用"0000"站位,如果是标准的八个子域,使用对应的名称,如果是其他的自定义子域使用随机的四位字符.
     */
    private String threeCode(String type, boolean isPlaceholder) {
        String code = PLACEHOLDER;
        if (EnumUtil.contains(SubDomainEnums.class, type)) {
            code = EnumUtil.fromString(SubDomainEnums.class, type).getValue();
        } else if (!isPlaceholder) {
            code = getRandomCode();
        }
        return code;
    }

    private String getRandomCode() {
        return RandomUtil.randomString(BASESTRING, 4);
    }
}
