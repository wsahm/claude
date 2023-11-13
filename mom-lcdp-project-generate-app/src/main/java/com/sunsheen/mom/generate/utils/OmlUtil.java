package com.sunsheen.mom.generate.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import org.springframework.stereotype.Service;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class OmlUtil {
    /**
     * 添加oml索引信息
     *
     * @param rootPath    根目录
     * @param projectName 工程名字
     * @param code        物质编码
     * @param name        汉语名字
     * @param belong      上级物质编码
     */
    public static void add(String rootPath, String projectName, String code, String name, String belong) {
        OmlMetadata metadata = readOml(rootPath, projectName);
        OmlMetadata.Reference ref = new OmlMetadata.Reference();
        ref.setName(name);
        ref.setCode(code);
        ref.setBelong(belong);
        metadata.getReference().put(code, ref);
        writeOml(metadata, rootPath, projectName);
    }

    /**
     * 删除物质编码引用关系
     *
     * @param rootPath    跟目录
     * @param projectName 工程名字
     * @param code        删除的物质编码
     * @return 删除的物质编码集合
     */
    public static List<String> delete(String rootPath, String projectName, String code) {
        OmlMetadata metadata = readOml(rootPath, projectName);
        Map<String, OmlMetadata.Reference> referenceMap = metadata.getReference();
        OmlMetadata.Reference delete = referenceMap.get(code);
        metadata.getReference().remove(code);
        List<String> keys = delete(referenceMap, code);
        keys.add(code);
        for (String key : keys) {
            metadata.getReference().remove(key);
        }
        writeOml(metadata, rootPath, projectName);
        return keys;
    }

    /**
     * 查找需要同步删除的子集
     *
     * @param map  oml的map对象
     * @param code 要删除的物质编码
     * @return
     */
    public static List<String> delete(Map<String, OmlMetadata.Reference> map, String code) {
        List<String> keys = new ArrayList<>();
        for (String key : map.keySet()) {
            if (key.startsWith(ProjectConstants.SUB_DOMAIN_CODE_PREFIX_ZY) || key.startsWith(ProjectConstants.DOMAIN_CODE_PREFIX_YW)) {
                continue;
            }
            keys.addAll(delete(map, key, code));
        }
        return keys;
    }

    /**
     * 迭代查找需要同步删除的子集
     *
     * @param map    oml的map对象
     * @param code   当前得带的节点code
     * @param belong 父节点的物质编码
     * @return
     */
    public static List<String> delete(Map<String, OmlMetadata.Reference> map, String code, String belong) {
        List<String> keys = new ArrayList<>();
        if (map.get(code) == null) {
            return keys;
        }
        String bl = map.get(code).getBelong();
        if (bl.equals(belong)) {
            keys.add(code);
            keys.addAll(delete(map, bl, code));
        }
        return keys;
    }

    /**
     * 根据code获取其节点信息
     *
     * @param rootPath    根目录
     * @param projectName 工程名字
     * @param code        物质编码
     * @return
     */
    public static OmlMetadata.Reference get(String rootPath, String projectName, String code) {
        OmlMetadata metadata = readOml(rootPath, projectName);
        OmlMetadata.Reference ref = metadata.getReference().get(code);
        return ref;
    }

    /**
     * 根据code查找belong
     *
     * @param rootPath    根据带你
     * @param projectName 工程名字
     * @param code        物质编码
     * @return
     */
    public static String findBelong(String rootPath, String projectName, String code) {
        return Optional.ofNullable(get(rootPath, projectName, code)).map(OmlMetadata.Reference::getBelong).orElse("");
    }

    /**
     * 读取 oml文件
     *
     * @param rootPath    根目录
     * @param projectName 工程名字
     * @return
     */
    public static OmlMetadata readOml(String rootPath, String projectName) {
        String path = Paths.get(rootPath, projectName, ProjectConstants.DOT_OML_RELATIVE_PATH).toString();
        String text = FileUtil.readString(path, CharsetUtil.CHARSET_UTF_8);
        OmlMetadata metadata = JSON.parseObject(text, OmlMetadata.class);
        return Optional.ofNullable(metadata).orElse(new OmlMetadata());
    }

    /**
     * 写入oml文件
     *
     * @param metadata    写入的数据
     * @param rootPath    根目录
     * @param projectName 工程名字
     */
    public static void writeOml(OmlMetadata metadata, String rootPath, String projectName) {
        String path = Paths.get(rootPath, projectName, ProjectConstants.DOT_OML_RELATIVE_PATH).toString();
        FileUtil.writeString(JSON.toJSONString(metadata), path, CharsetUtil.CHARSET_UTF_8);
    }
}
