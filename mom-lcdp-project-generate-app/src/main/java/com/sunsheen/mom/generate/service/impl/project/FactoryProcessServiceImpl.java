/**
 *
 */
package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.FactoryProcessMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.FactoryProcessDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.service.FactoryProcessService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;

/**
 * 
 * @author zhengfan
 * @date 2025年5月25日
 */
@Service
public class FactoryProcessServiceImpl implements FactoryProcessService {
	private final String rootPath;

	public FactoryProcessServiceImpl(@Qualifier(ProjectConstants.ROOT_PATH) String rootPath) {
		this.rootPath = rootPath;
	}

	@Override
	public Restful get(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String parentCode = OmlUtil.findBelong(frontWork, frontName, code);
		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FACTORY, ProjectConstants.FACTORY_DIR,
				parentCode, code + Constants.SUFFIX_PRO_FAC_PROC_INFO).toFile();
		if (!file.exists()) {
			return Restful.builder().msg("[" + code + "]此工厂业务流程文件不存在").code(Restful.CODE_ERROR).data(null).build();
		}
		FactoryProcessMetadata metadata = FileUtil.readJsonToBean(file, FactoryProcessMetadata.class);
		FactoryProcessMetadata.Source source = metadata.getSource();
		source.setOriginal(Optional.ofNullable(metadata.getSource().getOriginal()).orElse(OriginalEnums.create.name()));
		return Restful.builder().msg("工厂业务流程[" + code + "]读取成功").data(source).build();
	}

	@Override
	public Restful create(AddDto addDto) {
		String projectName = addDto.getProjectName();
		String code = addDto.getCode();
		String name = addDto.getName();
		String parentCode = addDto.getParentCode();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		File file = FileUtil.touch(Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FACTORY,
				ProjectConstants.FACTORY_DIR, parentCode, code + Constants.SUFFIX_PRO_FAC_PROC_INFO).toFile());
		BaseMetadata.Meta meta = BeanUtil.copyProperties(addDto, BaseMetadata.Meta.class);
		long dateTime = DateUtil.current();
		meta.setVersion("1.0");
		meta.setCreateTime(dateTime);
		meta.setUpdateTime(dateTime);
		FactoryProcessMetadata.Reference reference = new FactoryProcessMetadata.Reference();
		reference.setBelong(addDto.getParentCode());
		FactoryProcessMetadata metadata = new FactoryProcessMetadata();
		metadata.setMeta(meta);
		metadata.setReference(reference);
		metadata.setSource(new FactoryProcessMetadata.Source());
		metadata.getSource().setOriginal(OriginalEnums.create.name());
		FileUtil.writeString(JSON.toJSONString(metadata), file, CharsetUtil.CHARSET_UTF_8);
		// 写入.oml文件
		OmlUtil.add(frontWork, frontName, code, name, addDto.getParentCode());

		return Restful.builder().msg("工厂业务流程文件新建[" + name + "]成功").build();
	}

	@Override
	public Restful save(FactoryProcessDto saveDto) {
		String projectName = saveDto.getProjectName();
		String code = saveDto.getCode();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String parentCode = OmlUtil.findBelong(frontWork, frontName, code);
		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FACTORY, ProjectConstants.FACTORY_DIR,
				parentCode, code + Constants.SUFFIX_PRO_FAC_PROC_INFO).toFile();
		if (!file.exists()) {
			return Restful.builder().msg("[" + code + "]此工厂业务流程文件不存在").code(Restful.CODE_ERROR).data(code).build();
		}
		FactoryProcessMetadata.Source source = saveDto.getSource();
		FactoryProcessMetadata metadata = FileUtil.readJsonToBean(file, FactoryProcessMetadata.class);
		metadata.setSource(source);
		long now = System.currentTimeMillis();
		metadata.getMeta().setUpdateTime(now);
		// 写入文件
		FileUtil.writeString(JSON.toJSONString(metadata), file, CharsetUtil.CHARSET_UTF_8);
		// 更新oml文件中该文件的时间戳
		OmlUtil.updateTimestamp(frontWork, frontName, code, now);

		return Restful.builder().msg("工厂业务流程[" + code + "]保存成功").build();
	}

	@Override
	public Restful delete(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String parentCode = OmlUtil.findBelong(frontWork, frontName, code);
		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FACTORY, ProjectConstants.FACTORY_DIR,
				parentCode, code + Constants.SUFFIX_PRO_FAC_PROC_INFO).toFile();
		FactoryProcessMetadata metadata = FileUtil.readJsonToBean(file, FactoryProcessMetadata.class);
		if ("PFP.XRQE".equals(metadata.getMeta().getCode())) {
			return Restful.error("测试业务流程为默认流程，不允许操作");
		}
		// 删文件
		FileUtil.del(file);
		// 删除.oml文件内容
		OmlUtil.delete(frontWork, frontName, code);
		// TODO删除对应场景？

		return Restful.builder().msg("工厂业务流程文件[" + code + "]删除成功").build();
	}

	@Override
	public Restful rename(String projectName, String code, String name) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String parentCode = OmlUtil.findBelong(frontWork, frontName, code);
		Path path = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FACTORY, ProjectConstants.FACTORY_DIR,
				parentCode, code + Constants.SUFFIX_PRO_FAC_PROC_INFO);
		// 更改名字
		ProjectUtil.rename(frontWork, frontName, code, path, name);

		return Restful.builder().msg("工厂业务流程重命名成功[" + code + "]").build();
	}

}
