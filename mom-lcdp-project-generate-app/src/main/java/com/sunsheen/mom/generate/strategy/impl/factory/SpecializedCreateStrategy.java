package com.sunsheen.mom.generate.strategy.impl.factory;

import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.SpecializedMetadata;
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
@Component("mrc-specialized")
public class SpecializedCreateStrategy implements FactoryCreateStrategy {
    @Resource
    private String rootPath;
    @Resource(name = ProjectConstants.FACTORY_SPECIALIZED_CODE_BEAN_NAME)
    private MaterialCodeStrategy strategy;

    @Override
    public Restful create(String projectName, MrcSceneDto mrcSceneDto, Map<Long, String> mrcSceneIdMap) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        // 获取物质编码
        String code = strategy.getCode();
        OmlMetadata.Reference oldReference = OmlUtil.findReferenceByNameAndCodePre(frontWork, frontName, mrcSceneDto.getName(), Constants.PROFESSIONAL_CODE_PREFIX_PRO);
        if (Objects.nonNull(oldReference)) {
            code = oldReference.getCode();
        }

        mrcSceneIdMap.put(mrcSceneDto.getId(), code);
        // 创建保存信息文件
        SpecializedMetadata.Meta meta = new SpecializedMetadata.Meta();
        meta.setCode(code);
        meta.setName(mrcSceneDto.getName());
        meta.setCreateTime(System.currentTimeMillis());
        meta.setUpdateTime(System.currentTimeMillis());
        meta.setVersion("1.0");
        SpecializedMetadata.Reference reference = new SpecializedMetadata.Reference();
        reference.setBelong(ProjectConstants.FACTORY_OPERATIONS);
        reference.setReqId(mrcSceneDto.getId());
        reference.setReqName(mrcSceneDto.getName());
        SpecializedMetadata metadata = new SpecializedMetadata();
        metadata.setMeta(meta);
        metadata.setReference(reference);
        metadata.setSource(new SpecializedMetadata.Source());
        // 保存信息文件
        String factoryWork = PathFactory.getProjectFactoryFilePath(rootPath, projectName, code, mrcSceneDto.getType());
        FileUtil.writeString(JSON.toJSONString(metadata), factoryWork, CharsetUtil.CHARSET_UTF_8);
        // 写入.oml文件中
        OmlUtil.add(frontWork, frontName, code, meta.getName(), reference.getBelong());
        return Restful.ok("创建成功");
    }
}
