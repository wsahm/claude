package com.sunsheen.mom.generate.strategy.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.common.exception.MaterialCodeException;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 场景的物质编码
 */
@Service("scene")
public class SceneCodeStrategy implements MaterialCodeStrategy {

    private final static String ONE_CODE = "CJ";

    private final static String BASESTRING = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private final static int SUB_DOMAIN_CODE_LENGTH = 19;

    private final static int SCENE_CODE_LENGTH = 43;

    private final static String PLACEHOLDER1 = "0.0000";

    private final static String PLACEHOLDER2 = "0000";

    /**
     * @param params:第一次参数是父节点的fullPath,第二个参数是主业务对象的物质编码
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
        sb.append(threeCode(fullPath)).append(".");
        sb.append(fourCode(fullPath)).append(".");
        sb.append(fiveCode(bizCode)).append(".");
        sb.append(sixCode(bizCode));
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
    private String twoCode(String fullPath) {
        String resultCode;
        Path filePath = Paths.get(fullPath);
        String code = filePath.getFileName().toString();
        code = code.substring(0, code.indexOf("_"));
        if (code.length() == SUB_DOMAIN_CODE_LENGTH) {
            //长度19,表示这是子域
            resultCode = code.substring(3);
        } else if (code.length() == SCENE_CODE_LENGTH) {
            //长度43,表示这是场景,场景的3~19为是子域的二级后面的编码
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
    private String threeCode(String fullPath) {
        Path filePath = Paths.get(fullPath);
        String code = filePath.getFileName().toString();
        code = code.substring(0, code.indexOf("_"));
        if (code.length() != SUB_DOMAIN_CODE_LENGTH && code.length() != SCENE_CODE_LENGTH) {
            throw new MaterialCodeException("物质编码参数异常");
        }
        String resultCode = PLACEHOLDER1;
        if (code.length() == SCENE_CODE_LENGTH) {
            //长度43,表示这是创建子场景,场景中的第32到38为是场景的主业务对象物质编码
            resultCode = code.substring(32, 38);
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
    private String fourCode(String fullPath) {
        Path filePath = Paths.get(fullPath);
        String code = filePath.getFileName().toString();
        code = code.substring(0, code.indexOf("_"));
        if (code.length() != SUB_DOMAIN_CODE_LENGTH && code.length() != SCENE_CODE_LENGTH) {
            throw new MaterialCodeException("物质编码参数异常");
        }
        String resultCode = PLACEHOLDER2;
        if (code.length() == SCENE_CODE_LENGTH) {
            //长度43,表示这是创建子场景,场景中的第32到38为是场景的主业务对象物质编码
            resultCode = getRandomCode();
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
    private String sixCode(String bizCode) {
        String resultCode = PLACEHOLDER2;
        if (StrUtil.isNotEmpty(bizCode)) {
            resultCode = getRandomCode();
        }
        return resultCode;
    }

    private String getRandomCode() {
        return RandomUtil.randomString(BASESTRING, 4);
    }
}
