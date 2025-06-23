package com.sunsheen.mom.generate.strategy.impl.copy;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.CopyResourceDto;
import com.sunsheen.mom.generate.strategy.CopyResourceStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import jakarta.annotation.Resource;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;

/**
 * 复制页面逻辑流
 * @author ws
 */
@Component
public class CopyPageFlowStrategy implements CopyResourceStrategy {
    @Resource(name = ProjectConstants.ROOT_PATH)
    private String rootPath;
    @Override
    public Restful<?> copy(CopyResourceDto copyResourceDto) {
        // 校验待复制的code是否为页面逻辑流
        if (StrUtil.isBlank(copyResourceDto.getCopyCode()) ||
                !copyResourceDto.getCopyCode().startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)) {
            // 不是页面逻辑流则报错
            return Restful.error("待复制的资源不是页面逻辑流");
        }
        String workPath = PathFactory.getProjectWorkPath(rootPath, copyResourceDto.getProjectName());
        String frontName = StringFactory.getProjectFrontName(copyResourceDto.getProjectName());
        // 获取待复制页面逻辑流的父级
        String pageCode = OmlUtil.findBelong(workPath, frontName, copyResourceDto.getCopyCode());
        String unitCode = OmlUtil.findBelong(workPath, frontName, pageCode);
        // 读取待复制的页面逻辑流信息
        String pageFlowInfoPath = PathFactory.getWebProjectPageFlowInfoPath(rootPath, copyResourceDto.getProjectName(), pageCode, copyResourceDto.getCopyCode(), unitCode);
        PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(new File(pageFlowInfoPath), PageFlowMetadata.class);
        // 修改页面逻辑流基础信息
        BaseMetadata.Meta meta = pageFlowMetadata.getMeta();
        meta.setCode(copyResourceDto.getCode());
        meta.setName(copyResourceDto.getName());
        meta.setCreator(copyResourceDto.getCreator());
        meta.setDescribe(copyResourceDto.getDescribe());
        meta.setCreateTime(System.currentTimeMillis());
        meta.setUpdateTime(System.currentTimeMillis());
        // 写到新的页面逻辑流信息文件
        String newUnitCode = OmlUtil.findBelong(workPath, frontName, copyResourceDto.getParentCode());
        String newPath = PathFactory.getWebProjectPageFlowInfoPath(rootPath, copyResourceDto.getProjectName(), copyResourceDto.getParentCode(), copyResourceDto.getCode(), newUnitCode);
        FileUtil.writeString(JSON.toJSONString(pageFlowMetadata), newPath);
        // 保存到oml文件中
        OmlUtil.add(workPath, frontName, copyResourceDto.getCode(), copyResourceDto.getName(), copyResourceDto.getParentCode());
        return Restful.ok("复制成功");
    }
}
