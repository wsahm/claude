/**
 *
 */
package com.sunsheen.mom.generate.service.impl.project.facotry;

import java.io.File;
import java.nio.file.Paths;

import com.sunsheen.mom.generate.pojo.dto.project.ResourceOperateDto;
import com.sunsheen.mom.generate.pojo.enums.ResourceOperateEnums;
import com.sunsheen.mom.generate.pojo.event.ResourceOperateEvent;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.FactoryMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.service.FactoryService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;

/**
 * @author zhengfan
 * @date 2025年5月29日
 */
@Service
public class FactoryServiceImpl implements FactoryService {

	private final String rootPath;

    private final ApplicationContext applicationContext;

	public FactoryServiceImpl(@Qualifier(ProjectConstants.ROOT_PATH) String rootPath, ApplicationContext applicationContext) {
		this.rootPath = rootPath;
        this.applicationContext = applicationContext;
    }

	@Override
	public Restful<?> create(AddDto addDto) {
		String projectName = addDto.getProjectName();
		String code = addDto.getCode();
		String name = addDto.getName();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		File file = FileUtil.touch(Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FACTORY,
				ProjectConstants.FACTORY_DIR, code, code + Constants.SUFFIX_PRO_FAC_INFO).toFile());
		BaseMetadata.Meta meta = BeanUtil.copyProperties(addDto, BaseMetadata.Meta.class);
		long dateTime = DateUtil.current();
		meta.setVersion("1.0");
		meta.setCreateTime(dateTime);
		meta.setUpdateTime(dateTime);
		FactoryMetadata.Reference reference = new FactoryMetadata.Reference();
		reference.setBelong(addDto.getParentCode());

		FactoryMetadata metadata = new FactoryMetadata();
		metadata.setMeta(meta);
		metadata.setReference(reference);
		metadata.setSource(new FactoryMetadata.Source());
		metadata.getSource().setOriginal(OriginalEnums.create.name());
		FileUtil.writeString(JSON.toJSONString(metadata), file, CharsetUtil.CHARSET_UTF_8);
		// 写入.oml文件
		OmlUtil.add(frontWork, frontName, code, name, addDto.getParentCode(), dateTime);

		return Restful.builder().msg("工厂新建[" + name + "]成功").build();
	}

	@Override
	public Restful rename(String projectName, String code, String name) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		File file = FileUtil.touch(Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FACTORY,
				ProjectConstants.FACTORY_DIR, code, code + Constants.SUFFIX_PRO_FAC_INFO).toFile());
		ProjectUtil.rename(frontWork, frontName, code, file.toPath(), name);
		return Restful.builder().msg("工厂重命名成功[" + code + "]").build();
	}

	
	
}
