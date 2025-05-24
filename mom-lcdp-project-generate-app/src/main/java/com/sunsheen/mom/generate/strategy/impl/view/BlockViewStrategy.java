/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.view;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.factory.DomainMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.view.BlockViewDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

/**
 * @author zhengfan
 * @date 2023年11月16日
 */
@Service(ProjectConstants.BLOCK_VIEW)
public class BlockViewStrategy implements ViewStrategy<BlockViewDto> {

    @Override
    public BlockViewDto view(String rootPath, String projectName, String nodeCode) {
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        BlockViewDto blockViewDto = new BlockViewDto();
        OmlMetadata oml = OmlUtil.readOml(workPath, frontName);
        Map<String, OmlMetadata.Reference> ref = oml.getReference();

        // 组装域部分
        File file = Paths.get(workPath, frontName, ProjectConstants.DOMAIN_BIZ_PARENT_FOLDER_PATH).toFile();
        if (!file.exists()) {
            return null;
        }
        String domainData = FileUtil.readUtf8String(file);
        Map<String, DomainMetadata> domainMap = JSONUtil.toBean(domainData, Map.class);
        // 组装域部分
        assembleBlockViewDtoWithDomain(blockViewDto, domainMap, ref);


        return blockViewDto;
    }

    /**
     * @param domainMap
     * @return
     */
    private void assembleBlockViewDtoWithDomain(BlockViewDto node, Map<String, DomainMetadata> domainMap, Map<String, OmlMetadata.Reference> ref) {

        if (CharSequenceUtil.isEmpty(node.getCode())) {
            for (Map.Entry<String, DomainMetadata> entry : domainMap.entrySet()) {
                String key = entry.getKey();
                if (key.startsWith(Constants.DOMAIN_CODE_PREFIX_YW)) {

                    DomainMetadata metadata = convertDomainMetadataMapToDomainMetadata(entry.getValue());
                    BlockViewDto child = convertDomainMetadataToBlockViewDto(metadata);
                    List<BlockViewDto> children = Optional.ofNullable(node.getChildren()).orElse(new ArrayList<>());
                    children.add(child);
                    node.setChildren(children);
                    // 继续组装child后的
                    assembleBlockViewDtoWithDomain(child, domainMap, ref);
                }
            }
            return;
        }
        boolean isDomain = false;
        for (Map.Entry<String, DomainMetadata> entry : domainMap.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith(Constants.DOMAIN_CODE_PREFIX_YW)) {
                continue;
            }
            DomainMetadata metadata = convertDomainMetadataMapToDomainMetadata(entry.getValue());

            String belong = metadata.getReference().getBelong();

            if (node.getCode().equals(belong)) {
                isDomain = true;
                BlockViewDto child = convertDomainMetadataToBlockViewDto(metadata);
                List<BlockViewDto> children = Optional.ofNullable(node.getChildren()).orElse(new ArrayList<>());
                children.add(child);
                node.setChildren(children);
                assembleBlockViewDtoWithDomain(child, domainMap, ref);
            }
        }
        // 从oml文件获取信息
        if (!isDomain) {
            assembleBlockViewDtoWithOml(node, ref);
        }
    }

    private DomainMetadata convertDomainMetadataMapToDomainMetadata(Object value) {
        JSONObject jsonObject = JSONUtil.parseObj(value);
        jsonObject.remove("source");
        String json = JSONUtil.toJsonStr(jsonObject);
        DomainMetadata domainMetadata = JSONUtil.toBean(json, DomainMetadata.class);

        return domainMetadata;
    }

    /**
     * @param node
     * @param ref
     * @return
     */
    private void assembleBlockViewDtoWithOml(BlockViewDto node, Map<String, Reference> ref) {
        for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
            String key = entry.getKey();
            if (!key.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
                continue;
            }
            OmlMetadata.Reference reference = entry.getValue();
            String belong = reference.getBelong();
            // 对belong增加判断
            while (CharSequenceUtil.isNotEmpty(belong) && !belong.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
                OmlMetadata.Reference parentReference = ref.get(belong);
                // 不加有时为空，但不清楚原因
                if (parentReference == null) {
                	return ;
                } 
                belong = parentReference.getBelong();
            }
            // 通过belong确定
            if (node.getCode().equals(belong)) {
                List<BlockViewDto> children = Optional.ofNullable(node.getChildren()).orElse(new ArrayList<>());
                children.add(convertReferenceToBlockViewDto(reference));
                node.setChildren(children);
            }
        }
    }

    /**
     * @param metadata
     * @return
     */
    private BlockViewDto convertDomainMetadataToBlockViewDto(DomainMetadata metadata) {
        BlockViewDto blockViewDto = new BlockViewDto();
        DomainMetadata.Meta meta = metadata.getMeta();
        blockViewDto.setCode(meta.getCode());
        blockViewDto.setName(meta.getName());
        return blockViewDto;
    }

    /**
     * reference转化为
     *
     * @param reference
     * @return
     */
    private BlockViewDto convertReferenceToBlockViewDto(OmlMetadata.Reference reference) {
        BlockViewDto blockViewDto = new BlockViewDto();
        blockViewDto.setCode(reference.getCode());
        blockViewDto.setName(reference.getName());
        return blockViewDto;
    }

}
