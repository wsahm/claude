package com.sunsheen.mom.generate.strategy.impl.code;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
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


    private final static String ONE_CODE = ProjectConstants.SCENE_UNIT_CODE_PREFIX_DY;

    private final static String BASESTRING = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private final static int SCENE_CODE_LENGTH = 43;

    /**
     * @param params 第一次参数是父节点的fullPath,第二个参数是主业务对象的物质编码
     * @return
     */
    @Override
    public String getCode(String... params) {
        if (params.length != 2) {
            throw new IllegalArgumentException("参数数量为2个,第一次参数是父节点的fullPath,第二个参数是主业务对象的物质编码.");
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
        if (code.length() == SCENE_CODE_LENGTH) {
            //长度43,表示这是场景,获取二级之后的全部编码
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
        return RandomUtil.randomString(BASESTRING, 4);
    }
}
