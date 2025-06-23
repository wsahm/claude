package com.sunsheen.mom.generate.strategy.impl.copy;

import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.CopyResourceDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.strategy.CopyResourceStrategy;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import com.sunsheen.mom.generate.strategy.impl.code.PageFlowCodeStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import jakarta.annotation.Resource;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;

/**
 * 复制页面
 * @author ws
 */
@Component
public class CopyPageStrategy implements CopyResourceStrategy {
    @Resource(name = ProjectConstants.ROOT_PATH)
    private String rootPath;
    @Resource
    private ApplicationContext applicationContext;
    @Override
    public Restful<?> copy(CopyResourceDto copyResourceDto) {
        // 校验待复制的code是否为页面
        if (StrUtil.isBlank(copyResourceDto.getCopyCode()) ||
                !copyResourceDto.getCopyCode().startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
            // 不是页面则报错
            return Restful.error("待复制的资源不是页面");
        }
        String workPath = PathFactory.getProjectWorkPath(rootPath, copyResourceDto.getProjectName());
        String frontName = StringFactory.getProjectFrontName(copyResourceDto.getProjectName());
        // 获取待复制页面的父级
        String belong = OmlUtil.findBelong(workPath, frontName, copyResourceDto.getCopyCode());
        // 读取待复制的页面信息
        String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, copyResourceDto.getProjectName(), belong, copyResourceDto.getCopyCode());
        PageMetadata pageMetadata = FileUtil.readJsonToBean(new File(pageInfoPath), PageMetadata.class);
        // 修改页面基础信息
        BaseMetadata.Meta meta = pageMetadata.getMeta();
        meta.setCode(copyResourceDto.getCode());
        meta.setName(copyResourceDto.getName());
        meta.setCreator(copyResourceDto.getCreator());
        meta.setDescribe(copyResourceDto.getDescribe());
        meta.setCreateTime(System.currentTimeMillis());
        meta.setUpdateTime(System.currentTimeMillis());
        // 写到新的页面信息文件
        String newPath = PathFactory.getWebProjectPageInfoPath(rootPath, copyResourceDto.getProjectName(), copyResourceDto.getParentCode(), copyResourceDto.getCode());
        FileUtil.writeString(JSON.toJSONString(pageMetadata), newPath);
        // 保存到oml文件中
        OmlUtil.add(workPath, frontName, copyResourceDto.getCode(), copyResourceDto.getName(), copyResourceDto.getParentCode());
        // 复制原来页面下的页面逻辑流
        List<String> child = OmlUtil.findChild(workPath, frontName, copyResourceDto.getCopyCode());
        for (String childCode : child) {
            CopyResourceStrategy strategy = applicationContext.getBean(CopyPageFlowStrategy.class);
            // 获取新的页面逻辑流code
            MaterialCodeStrategy codeStrategy = applicationContext.getBean(ProjectConstants.PAGE_FLOW, MaterialCodeStrategy.class);
            String code = codeStrategy.getCode();
            OmlMetadata.Reference reference = OmlUtil.findReference(workPath, frontName, childCode);
            // 组装复制页面逻辑流参数
            CopyResourceDto pageFlowDto = CopyResourceDto.builder().copyCode(childCode)
                    .code(code)
                    .projectName(copyResourceDto.getProjectName())
                    .parentCode(copyResourceDto.getCode())
                    .name(reference.getName())
                    .describe("")
                    .creator(copyResourceDto.getCreator())
                    .build();
            strategy.copy(pageFlowDto);
        }
        return Restful.ok("复制成功");
    }
}
