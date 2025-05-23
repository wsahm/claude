package com.sunsheen.mom.generate.strategy.impl.factory;

import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.momrc.MrcSceneDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.strategy.FactoryCreateStrategy;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 *
 * @author wensong
 */
@Component("mrc-scene")
public class SceneCreateStrategy implements FactoryCreateStrategy {
    @Resource
    private String rootPath;
    @Resource(name = "scene")
    private MaterialCodeStrategy strategy;

    @Override
    public Restful create(String projectName, MrcSceneDto mrcSceneDto, Map<Long, String> mrcSceneIdMap) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        String belong = mrcSceneIdMap.get(mrcSceneDto.getPid());
        // 获取物质编码
        String code = strategy.getCode();
        OmlMetadata.Reference oldReference = OmlUtil.findReferenceByNameAndCodePre(frontWork, frontName, mrcSceneDto.getName(), Constants.SCENE_CODE_PREFIX_CJ);
        if (Objects.nonNull(oldReference)) {
            code = oldReference.getCode();
        }

        mrcSceneIdMap.put(mrcSceneDto.getId(), code);
        // 创建保存信息文件
        SceneMetadata.Meta meta = new SceneMetadata.Meta();
        meta.setCode(code);
        meta.setName(mrcSceneDto.getName());
        meta.setCreateTime(System.currentTimeMillis());
        meta.setUpdateTime(System.currentTimeMillis());
        meta.setVersion("1.0");
        SceneMetadata.Reference reference = new SceneMetadata.Reference();
        reference.setBelong(belong);
        reference.setReqId(mrcSceneDto.getId());
        reference.setReqName(mrcSceneDto.getName());
        SceneMetadata metadata = new SceneMetadata();
        metadata.setMeta(meta);
        metadata.setReference(reference);
        metadata.setSource(new SceneMetadata.Source());
        // 保存信息文件
        String factoryWork = PathFactory.getProjectFactoryFilePath(rootPath, projectName, code, mrcSceneDto.getType());
        FileUtil.writeString(JSON.toJSONString(metadata), factoryWork, CharsetUtil.CHARSET_UTF_8);
        // 写入.oml文件中
        OmlMetadata.Reference omlReference = new OmlMetadata.Reference();
        omlReference.setCode(code);
        omlReference.setBelong(reference.getBelong());
        omlReference.setName(meta.getName());
        omlReference.setDomain(reference.getBelong());
        OmlUtil.add(frontWork, frontName, code, omlReference);
        return Restful.ok("创建成功");
    }
}
