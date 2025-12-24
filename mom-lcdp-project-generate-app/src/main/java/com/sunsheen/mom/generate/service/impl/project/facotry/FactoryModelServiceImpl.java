package com.sunsheen.mom.generate.service.impl.project.facotry;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.factory.FactoryModelMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.FactoryModelDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.generate.service.FactoryModelService;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

/**
 * @author ws
 * @date 2024.11.28
 */
@Service
public class FactoryModelServiceImpl implements FactoryModelService {
	private final String rootPath;

	public FactoryModelServiceImpl(@Qualifier(ProjectConstants.ROOT_PATH) String rootPath) {
		this.rootPath = rootPath;
	}

	@Override
	public Restful get(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String parentCode = OmlUtil.findBelong(frontWork, frontName, code);
		File file = Paths.get(PathFactory.getProjectFactoryModelInfoPath(frontWork, frontName, parentCode, code)).toFile();
		if (!file.exists()) {
			return Restful.builder().msg("[" + code + "]此工厂模型文件不存在").code(Restful.CODE_ERROR).data(null).build();
		}
		FactoryModelMetadata metadata = FileUtil.readJsonToBean(file, FactoryModelMetadata.class);
		FactoryModelMetadata.Source source = metadata.getSource();
		source.setOriginal(Optional.ofNullable(metadata.getSource().getOriginal()).orElse(OriginalEnums.create.name()));
		return Restful.builder().msg("工厂模型[" + code + "]读取成功").data(metadata).build();
	}

	@Override
	public Restful create(AddDto addDto) {
		String projectName = addDto.getProjectName();
		String code = addDto.getCode();
		String name = addDto.getName();
		String parentCode = addDto.getParentCode();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		File file = FileUtil.touch(PathFactory.getProjectFactoryModelInfoPath(frontWork, frontName, parentCode, code));
		FactoryModelMetadata.Meta meta = BeanUtil.copyProperties(addDto, FactoryModelMetadata.Meta.class);
		long dateTime = DateUtil.current();
		meta.setVersion("1.0");
		meta.setCreateTime(dateTime);
		meta.setUpdateTime(dateTime);
		FactoryModelMetadata.Reference reference = new FactoryModelMetadata.Reference();
		reference.setBelong(addDto.getParentCode());
		FactoryModelMetadata metadata = new FactoryModelMetadata();
		metadata.setMeta(meta);
		metadata.setReference(reference);
		metadata.setSource(new FactoryModelMetadata.Source());
		metadata.getSource().setOriginal(OriginalEnums.create.name());
		FileUtil.writeString(JSON.toJSONString(metadata), file, CharsetUtil.CHARSET_UTF_8);
		// 写入.oml文件
		OmlUtil.add(frontWork, frontName, code, name, addDto.getParentCode());

		return Restful.builder().msg("工厂模型文件新建[" + name + "]成功").build();
	}

	@Override
	public Restful save(FactoryModelDto saveDto, MultipartFile contentFile) throws IOException {
		String projectName = saveDto.getProjectName();
		String code = saveDto.getCode();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String parentCode = OmlUtil.findBelong(frontWork, frontName, code);
		File file = FileUtil.touch(PathFactory.getProjectFactoryModelInfoPath(frontWork, frontName, parentCode, code));
		if (!file.exists()) {
			return Restful.builder().msg("[" + code + "]此工厂模型文件不存在").code(Restful.CODE_ERROR).data(code).build();
		}
		FactoryModelMetadata metadata = FileUtil.readJsonToBean(file, FactoryModelMetadata.class);
		long now = System.currentTimeMillis();
		metadata.getMeta().setUpdateTime(now);
		// 写入文件
		FileUtil.writeString(JSON.toJSONString(metadata), file, CharsetUtil.CHARSET_UTF_8);
		// 保存工厂模型内容
		String contentPath = PathFactory.getProjectFactoryModelContentPath(frontWork, frontName, parentCode, code);
		FileUtil.writeFromStream(contentFile.getInputStream(), contentPath);

		return Restful.builder().msg("工厂模型[" + code + "]保存成功").build();
	}

	@Override
	public Restful delete(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String parentCode = OmlUtil.findBelong(frontWork, frontName, code);
		File file = FileUtil.touch(PathFactory.getProjectFactoryModelInfoPath(frontWork, frontName, parentCode, code));
		// 删文件
		FileUtil.del(file);
		// 删除.oml文件内容
		OmlUtil.delete(frontWork, frontName, code);
		return Restful.builder().msg("工厂模型文件[" + code + "]删除成功").build();
	}

	@Override
	public Restful rename(String projectName, String code, String name) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String parentCode = OmlUtil.findBelong(frontWork, frontName, code);
		Path path = Paths.get(PathFactory.getProjectFactoryModelInfoPath(frontWork, frontName, parentCode, code));
		// 更改名字
		ProjectUtil.rename(frontWork, frontName, code, path, name);

		return Restful.builder().msg("工厂模型重命名成功[" + code + "]").build();
	}

	@Override
	public String getContent(String projectName, String code) {
		return FileUtil.readString(getContentFile(projectName, code));
	}

	@Override
	public File getContentFile(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String parentCode = OmlUtil.findBelong(frontWork, frontName, code);
		String contentPath = PathFactory.getProjectFactoryModelContentPath(frontWork, frontName, parentCode, code);
		return new File(contentPath);
	}

	@Override
	public Restful list(String projectName) {
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		List<OmlMetadata.Reference> list = OmlUtil.findReferencesStartsWith(workPath, frontName, Constants.PRO_FACTORY_MODEL_CODE_PREFIX_PFR);
		return Restful.okWithData(list);
	}

    @Override
    public Restful save(FactoryModelDto saveDto) {
        String projectName = saveDto.getProjectName();
        String code = saveDto.getCode();
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        String parentCode = OmlUtil.findBelong(workPath, frontName, code);
        File file = FileUtil.touch(PathFactory.getProjectFactoryModelInfoPath(workPath, frontName, parentCode, code));
        if (!file.exists()) {
            return Restful.builder().msg("[" + code + "]此工厂模型文件不存在").code(Restful.CODE_ERROR).data(code).build();
        }
        FactoryModelMetadata metadata = FileUtil.readJsonToBean(file, FactoryModelMetadata.class);
        long now = System.currentTimeMillis();
        metadata.getMeta().setUpdateTime(now);
        if (saveDto.getCamera() != null) {
            metadata.getSource().setCamera(saveDto.getCamera());
        }
        // 写入文件
        FileUtil.writeString(JSON.toJSONString(metadata), file, CharsetUtil.CHARSET_UTF_8);

        return Restful.ok("工厂模型[" + code + "]保存成功");
    }
}
