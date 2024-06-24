package com.sunsheen.mom.generate.strategy.impl.code;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.MaterialCodeException;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 场景单元的物质编码
 */
@Service("scene-unit")
public class SceneUnitCodeStrategy implements MaterialCodeStrategy {


    private final static String ONE_CODE = Constants.SCENE_UNIT_CODE_PREFIX_DY;


    /**
     * @param params 第一次参数是父节点的fullPath,第二个参数是主业务对象的物质编码
     * @return
     */
    @Override
    public String getCode(String... params) {
        if (params.length != 2) {
            throw new IllegalArgumentException("参数数量为2个,第一次参数是父级物质编码,第二个参数是主业务对象的物质编码.");
        }
        String fullPath = params[0];
        String bizCode = params[1];
        StringBuilder sb = new StringBuilder(oneCode()).append(".");
        sb.append(twoCode(fullPath)).append(".");
        sb.append(threeCode(bizCode)).append(".");
        sb.append(fourCode());
        return sb.toString();
    }


    /**
     * 更新场景单元的物质编码
     *
     * @param oldCode 原始的物质编码
     * @param params  params[0] 主业务域,params[1]主业务对象
     * @return
     */
    @Override
    public String update(String oldCode, String... params) {
        StringBuilder sb = new StringBuilder(oneCode()).append(".");
        sb.append(twoCode(params[0])).append(".");
        sb.append(threeCode(Constants.OBJECT_CODE_PREFIX_DX +
                "." + params[0].substring(32, 38))).append(".");
        sb.append(oldCode.substring(oldCode.lastIndexOf(".") + 1));
        return sb.toString();
    }


    /**
     * 获取一级编码
     * <p>
     * 一级编码:DY
     */
    private String oneCode() {
        return ONE_CODE;
    }

    /**
     * 获取二级编码
     * <p>
     * 二级编码:场景编码二级之后的部分
     */
    private String twoCode(String fullPath) {
        String resultCode;
        Path filePath = Paths.get(fullPath);
        String code = filePath.getFileName().toString();
        if (code.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
            //长度43,获取二级之后的全部编码
            resultCode = code.substring(3);
        } else {
            throw new MaterialCodeException("物质编码参数异常");
        }
        return resultCode;
    }

    /**
     * 获取三级编码
     * <p>
     * 三级编码:主业务对象的编码
     */
    private String threeCode(String bizCode) {
        if (StrUtil.isEmpty(bizCode)) {
            throw new MaterialCodeException("物质编码参数异常");
        }
        return bizCode;
    }

    /**
     * 获取四级编码
     * <p>
     * 四级编码:四位随机字母
     */
    private String fourCode() {
        return RandomUtil.randomString(ProjectConstants.CAPITAL_LETTER_26, 4);
    }
}
