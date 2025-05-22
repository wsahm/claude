package com.sunsheen.mom.generate.strategy.impl.factory;

import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.factory.RegionMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.momrc.MrcSceneDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.strategy.FactoryCreateStrategy;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 *
 * @author wensong
 */
@Component("mrc-region")
public class RegionCreateStrategy implements FactoryCreateStrategy {
    @Resource
    private String rootPath;
    @Resource(name = "domain-code")
    private MaterialCodeStrategy strategy;

    @Override
    public Restful create(String projectName, MrcSceneDto mrcSceneDto, Map<Long, String> mrcSceneIdMap) {
        // 获取物质编码
        String code = strategy.getCode("standard", "");
        OmlMetadata.Reference oldReference = OmlUtil.findReferenceByNameAndCodePre(rootPath, projectName, mrcSceneDto.getName(), Constants.DOMAIN_CODE_PREFIX_YW);
        if (Objects.nonNull(oldReference)) {
            code = oldReference.getCode();
        }

        mrcSceneIdMap.put(mrcSceneDto.getId(), code);
        // 创建保存信息文件
        RegionMetadata.Meta meta = new RegionMetadata.Meta();
        meta.setCode(code);
        meta.setName(mrcSceneDto.getName());
        meta.setCreateTime(System.currentTimeMillis());
        meta.setUpdateTime(System.currentTimeMillis());
        meta.setVersion("1.0");
        RegionMetadata.Reference reference = new RegionMetadata.Reference();
        reference.setBelong(mrcSceneIdMap.get(mrcSceneDto.getPid()));
        RegionMetadata.Source source = new RegionMetadata.Source();
        source.setRegionId(mrcSceneDto.getId());
        source.setRegionName(mrcSceneDto.getName());
        source.setSeq(mrcSceneDto.getSeq());
        RegionMetadata metadata = new RegionMetadata();
        metadata.setMeta(meta);
        metadata.setReference(reference);
        metadata.setSource(source);
        // 保存信息文件
        String factoryWork = PathFactory.getProjectFactoryFilePath(rootPath, projectName, code, mrcSceneDto.getType());
        FileUtil.writeString(JSON.toJSONString(metadata), factoryWork, CharsetUtil.CHARSET_UTF_8);
        // 写入.oml文件中
        OmlUtil.add(rootPath, projectName, code, meta.getName(), reference.getBelong());
        return Restful.ok("创建成功");
    }
}
