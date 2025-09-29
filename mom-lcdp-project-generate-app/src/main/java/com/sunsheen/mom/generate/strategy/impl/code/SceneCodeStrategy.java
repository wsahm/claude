package com.sunsheen.mom.generate.strategy.impl.code;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.MaterialCodeException;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import org.springframework.stereotype.Service;

/**
 * 场景的物质编码
 */
@Service(ProjectConstants.SCENE)
public class SceneCodeStrategy implements MaterialCodeStrategy {

    private final static String ONE_CODE = Constants.SCENE_CODE_PREFIX_CJ;

    private final static String PLACEHOLDER1 = "0.0000";

    private final static String PLACEHOLDER2 = "0000";

    private final GlobalProperties globalProperties;

    private final String rootPath;

    public SceneCodeStrategy(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    /**
     * @param params params[0] 主业务域,params[1]主业务对象
     * @return
     */
    @Override
    public String getCode(String... params) {
        String parentCode = "";
        String bizCode = "";
        if (params.length > 0) {
            parentCode = params[0];
        }
        if (params.length > 1) {
            bizCode = params[1];
        }
        StringBuilder sb = new StringBuilder(oneCode()).append(".");
        sb.append(twoCode(parentCode)).append(".");
        sb.append(threeCode(parentCode)).append(".");
        sb.append(fourCode(parentCode)).append(".");
        sb.append(fiveCode(bizCode)).append(".");
        sb.append(sixCode());
        return sb.toString();
    }

    /**
     * 更新场景的物质编码
     *
     * @param oldCode 原始的物质编码
     * @param params  params[0] 主业务域,params[1]主业务对象
     * @return
     */
    @Override
    public String update(String oldCode, String... params) {
        String parentCode = "";
        String bizCode = "";
        if (params.length > 0) {
            parentCode = params[0];
        }
        if (params.length > 1) {
            bizCode = params[1];
        }
        StringBuilder sb = new StringBuilder(oneCode()).append(".");
        sb.append(twoCode(parentCode)).append(".");
        sb.append(threeCode(parentCode)).append(".");
        sb.append(fourCode(parentCode)).append(".");
        sb.append(fiveCode(bizCode)).append(".");
        String sixCode = oldCode.substring(oldCode.lastIndexOf(".") + 1);
        sb.append(sixCode);
        return sb.toString();
    }

    /**
     * 获取第一级的物质编码
     * <p>
     * 第一级编码为"CJ".
     *
     * @return
     */
    private String oneCode() {
        return ONE_CODE;
    }

    /**
     * 获取二级编码
     * <p>
     * 第二级编码:"子域编码二级之后的部分"
     *
     * @return
     */
    private String twoCode(String code) {
        String resultCode;
        if (StrUtil.isEmpty(code)) {
            resultCode = PLACEHOLDER1 + "." + PLACEHOLDER2 + "." + PLACEHOLDER2;
        } else if (code.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
            resultCode = code.substring(3);
        } else if (code.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
            resultCode = code.substring(3, 19);
        } else {
            throw new MaterialCodeException("物质编码参数异常");
        }
        return resultCode;
    }

    /**
     * 获取三级编码
     * <p>
     * 第三级编码:有父场景则使用父场景的主业务对象的物质编码,没有父场景则为"0.0000"站位符.
     *
     * @return
     */
    private String threeCode(String code) {
        String resultCode;
        if (StrUtil.isEmpty(code)) {
            resultCode = PLACEHOLDER1;
        } else if (code.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
            resultCode = code.substring(32, 38);
        } else {
            resultCode = PLACEHOLDER1;
        }
        return resultCode;
    }

    /**
     * 获取四级物质编码
     * <p>
     * 第四级编码:有父场景则使用四位随机编码,无父场景则使用"0000",场景下的场景单元直属子域时也是使用"0000"占位符.
     *
     * @return
     */
    private String fourCode(String code) {
        String resultCode;
        if (StrUtil.isEmpty(code)) {
            resultCode = PLACEHOLDER2;
        } else if (code.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
            resultCode = getRandomCode();
        } else {
            resultCode = PLACEHOLDER2;
        }
        return resultCode;
    }

    /**
     * 获取五级编码
     * <p>
     * 第五级编码:当场景单元直属子域时,参数为"0.0000",如果场景有父场景则使用父场景的物质编码,如果没有父场景则由用户新建场景的时候,指定主业务对象.
     *
     * @param bizCode 主业务对面的物质编码
     * @return
     */
    private String fiveCode(String bizCode) {
        String resultCode = PLACEHOLDER1;
        if (StrUtil.isNotEmpty(bizCode)) {
            resultCode = bizCode;
        }
        return resultCode;
    }

    /**
     * 获取六级物质编码
     * <p>
     * 第六级编码:当场景下的场景单元直属子域时,使用"0000"占位符.其余情况使用四位随机字符.
     *
     * @return
     */
    private String sixCode() {
        return getRandomCode();
    }

    private String getRandomCode() {
        return RandomUtil.randomString(ProjectConstants.CAPITAL_LETTER_26, 4);
    }
}
