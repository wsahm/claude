/**
 *
 */
package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.JSONUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.UploadException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ProjectReferenceRecordDto;
import com.sunsheen.mom.common.pojo.dto.das.DasServiceProviderDto;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.ServiceAssembleMetadata;
import com.sunsheen.mom.common.pojo.metadata.ServiceAssembleMetadata.Maven;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.HearkenComponentItem;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.ServiceAssembleDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.ResourceUploadDto;
import com.sunsheen.mom.generate.pojo.enums.DeployEnums;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.vo.HearkenComponentTreeVo;
import com.sunsheen.mom.generate.pojo.vo.RepeatBaseResourceVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ServiceAssembleService;
import com.sunsheen.mom.generate.service.ServiceService;
import com.sunsheen.mom.generate.service.VcsCodeService;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.system.SystemUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * @author zhengfan
 * @date 2025年5月16日
 */
@Slf4j
@Service
public class ServiceAssembleServiceImpl implements ServiceAssembleService {
	private final String rootPath;

	private final VcsCodeService vcsCodeService;

	private final ServiceService serviceService;

	private final BaseSourceApi baseSourceApi;

	private final MaterialCodeStrategy materialCodeStrategy;

	public ServiceAssembleServiceImpl(GlobalProperties globalProperties, ServiceService serviceService,
			BaseSourceApi baseSourceApi, VcsCodeService vcsCodeService,
			@Qualifier("service-assemble") MaterialCodeStrategy materialCodeStrategy) {
		this.rootPath = globalProperties.getProject().getRootPath();
		this.vcsCodeService = vcsCodeService;
		this.serviceService = serviceService;
		this.baseSourceApi = baseSourceApi;
		this.materialCodeStrategy = materialCodeStrategy;
	}

	@Override
	public Restful get(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String unitCode = OmlUtil.findBelong(frontWork, frontName, code);
		String infoPath = PathFactory.getProjectSceneUnitAssembleInfoPath(rootPath, projectName, unitCode, code);
		File file = new File(infoPath);
		if (!file.exists()) {
			return Restful.<PageMetadata.Source>builder().msg("[" + code + "]此服务装配文件不存在").code(Restful.CODE_ERROR)
					.data(null).build();
		}
		ServiceAssembleMetadata metadata = FileUtil.readJsonToBean(file, ServiceAssembleMetadata.class);
		ServiceAssembleMetadata.Source source = metadata.getSource();
		source.setOriginal(Optional.ofNullable(metadata.getSource().getOriginal()).orElse(OriginalEnums.create.name()));
		return Restful.<ServiceAssembleMetadata.Source>builder().msg("服务装配[" + code + "]读取成功").data(source).build();
	}

	@Override
	public Restful create(AddDto addDto) {
		String projectName = addDto.getProjectName();
		String code = addDto.getCode();
		String name = addDto.getName();
		String sceneUnitCode = addDto.getParentCode();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String infoPath = PathFactory.getProjectSceneUnitAssembleInfoPath(rootPath, projectName, sceneUnitCode, code);
		File file = new File(infoPath);

		BaseMetadata.Meta meta = BeanUtil.copyProperties(addDto, BaseMetadata.Meta.class);
		long dateTime = DateUtil.current();
		meta.setVersion("1.0");
		meta.setCreateTime(dateTime);
		meta.setUpdateTime(dateTime);
		ServiceAssembleMetadata.Reference reference = new ServiceAssembleMetadata.Reference();
		reference.setBelong(addDto.getParentCode());
		ServiceAssembleMetadata metadata = new ServiceAssembleMetadata();
		metadata.setMeta(meta);
		metadata.setReference(reference);
		metadata.setSource(new ServiceAssembleMetadata.Source());
		metadata.getSource().setOriginal(OriginalEnums.create.name());
		FileUtil.writeString(JSON.toJSONString(metadata), file, CharsetUtil.CHARSET_UTF_8);
		// 写入.oml文件
		OmlUtil.add(frontWork, frontName, code, name, addDto.getParentCode());

		return Restful.builder().msg("服务装配文件新建[" + name + "]成功").build();
	}

	@Override
	public Restful save(ServiceAssembleDto saveDto) {
		String projectName = saveDto.getProjectName();
		String code = saveDto.getCode();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		ServiceAssembleMetadata.Source source = saveDto.getSource();
		OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
		String sceneUnitCode = metadata.getReference().get(code).getBelong();
		String infoPath = PathFactory.getProjectSceneUnitAssembleInfoPath(rootPath, projectName, sceneUnitCode, code);
		File file = new File(infoPath);
		if (!file.exists()) {
			return Restful.builder().msg("[" + code + "]此服务装配文件不存在").code(Restful.CODE_ERROR).data(code).build();
		}
		String content = saveDto.getSource().getContent();
		String className = saveDto.getSource().getClassName();
		if (StrUtil.isEmpty(content) || StrUtil.isEmpty(className)) {
			return Restful.builder().msg("缺少参数").code(Restful.CODE_ERROR).data(code).build();
		}

		ServiceAssembleMetadata serviceAssembleMetadata = FileUtil.readJsonToBean(file, ServiceAssembleMetadata.class);
		List<Maven> oldDependencies = Optional.ofNullable(serviceAssembleMetadata.getSource())
				.orElse(new ServiceAssembleMetadata.Source()).getDependencies();
		String oldClassName = Optional.ofNullable(serviceAssembleMetadata.getSource())
				.orElse(new ServiceAssembleMetadata.Source()).getClassName();

		// 校验新的类名是否重复
		if (!className.equals(oldClassName)) {
			String classPath = PathFactory.getProjectBackendCodeFilePath(rootPath, projectName, className);
			if (FileUtil.exist(classPath)) {
				return Restful.error("类名重复");
			}
		}

		serviceAssembleMetadata.setSource(source);
		long now = System.currentTimeMillis();
		serviceAssembleMetadata.getMeta().setUpdateTime(now);
		// 写入文件
		FileUtil.writeString(JSON.toJSONString(serviceAssembleMetadata), file, CharsetUtil.CHARSET_UTF_8);

		// 保存文件至后端工程
		ProjectUtil.updJavaFile(projectName, className, oldClassName, content, rootPath);
		ProjectUtil.updPomFile(saveDto.getSource().getDependencies(), oldDependencies, projectName, rootPath);
		commitAndPushBackendProject(projectName, "服务装配代码推送");
		// 推送代码另外写一个接口
//		pushBackendProject(projectName, "服务装配代码推送");

		return Restful.builder().msg("服务装配[" + code + "]保存成功").build();
	}

	private void commitAndPushBackendProject(String projectName, String msg) {
		vcsCodeService.commitAndPush(projectName, msg, DeployEnums.BACKEND.getCode());
	}

	@Override
	public Restful delete(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
		String sceneUnitCode = metadata.getReference().get(code).getBelong();
		String infoPath = PathFactory.getProjectSceneUnitAssembleInfoPath(rootPath, projectName, sceneUnitCode, code);
		File file = new File(infoPath);
		ServiceAssembleMetadata serviceAssembleMetadata = FileUtil.readJsonToBean(file, ServiceAssembleMetadata.class);
		// 删文件
		FileUtil.del(file.getParent());
		// 删除.oml文件内容
		List<String> codes = OmlUtil.delete(frontWork, frontName, code);
		// 删除后端工程中对应文件
		String className = serviceAssembleMetadata.getSource().getClassName();
		if (StrUtil.isNotEmpty(className)) {
			FileUtil.del(PathFactory.getProjectBackendCodeFilePath(rootPath, projectName, className));
			commitAndPushBackendProject(projectName, "服务装配文件删除");
		}
		// 如果删除的服务装配中的引用版本不为空代表该服务装配是下载基础资源库中的，需要删除引用关系
		if (StrUtil.isNotBlank(serviceAssembleMetadata.getReference().getBaseResourceVersion())) {
			baseSourceApi.deleteProjectReferenceRecord(projectName, codes);
		}
		// 删除component中对应的组件
		String componentInfoPath = PathFactory.getProjectComponentInfoPath(rootPath, projectName);
		if (!FileUtil.exist(componentInfoPath)) {
			return Restful.ok("服务装配文件[" + code + "]删除成功");
		}
		List<HearkenComponentItem> componentItemList = FileUtil.readJsonToList(new File(componentInfoPath),
				HearkenComponentItem.class);
		List<HearkenComponentItem> list = componentItemList.stream().filter(item -> !item.getComponentName().equals(className)).toList();
		FileUtil.writeString(list, componentInfoPath);
		return Restful.ok("服务装配文件[" + code + "]删除成功");
	}

	@Override
	public Restful rename(String projectName, String code, String name) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
		String sceneUnitCode = metadata.getReference().get(code).getBelong();

		String infoPath = PathFactory.getProjectSceneUnitAssembleInfoPath(rootPath, projectName, sceneUnitCode, code);
		// 更改名字
		ProjectUtil.rename(frontWork, frontName, code, Paths.get(infoPath), name);

		return Restful.builder().msg("服务装配重命名成功[" + code + "]").build();
	}

	@Override
	public Restful push(String projectName, String code) {
		return null;
	}

	@Override
	public Restful saveAndPush(ServiceAssembleDto serviceAssembleDto) {
        Restful restful = save(serviceAssembleDto);
        if (!restful.isSuccess()) {
            return restful;
        }
        commitAndPushBackendProject(serviceAssembleDto.getProjectName(), "服务装配代码推送");
		// 推送后将类名和其下的节点构建树
		saveComponent(serviceAssembleDto);
		return Restful.ok("");
	}

	@Override
	public Restful componentList(String projectName) {
		// 获取之前的组件
		String componentInfoPath = PathFactory.getProjectComponentInfoPath(rootPath, projectName);
		// 不存在就初始化一下
		if (!FileUtil.exist(componentInfoPath)) {
			FileUtil.writeString("[]", componentInfoPath);
			return Restful.okWithData(new ArrayList<>());
		}
		// 存在就读取
		List<HearkenComponentItem> componentItemList = FileUtil.readJsonToList(new File(componentInfoPath),
				HearkenComponentItem.class);
		// 检查这些组件接口在hkdas中是否存在如果不存在则不显示
		Restful<List<DasServiceProviderDto>> restful = serviceService.getDasService(projectName);
		if (!restful.isSuccess()) {
			return Restful.error("服务接口不存在");
		}
		// 获取到组件名和组件的映射
		Map<String, DasServiceProviderDto.ApiInfo> map = new HashMap<>();
		Map<String, String> addressMap = new HashMap<>();
		for (DasServiceProviderDto providerDto : restful.getData()) {
			for (DasServiceProviderDto.ApiInfo apiInfo : providerDto.getComponent()) {
				int end = apiInfo.getInterfaceName().lastIndexOf(".");
				int start = apiInfo.getInterfaceName().lastIndexOf("/");
				String componentName = apiInfo.getInterfaceName().substring(start + 1, end);
				map.put(componentName, apiInfo);
				addressMap.put(componentName, "http://" + providerDto.getIp() + ":" + providerDto.getPort());
			}
		}
		// 判断对应的组件接口是否存在
		List<HearkenComponentTreeVo> list = componentItemList.stream()
				.filter(item -> {
					String componentName = item.getComponentName();
					int index = componentName.lastIndexOf("Component");
					if (index != -1) {
						componentName = componentName.substring(0, index);
					}
					return Objects.nonNull(map.get(componentName));
				}).map(item -> {
					String componentName = item.getComponentName();
					int index = componentName.lastIndexOf("Component");
					if (index != -1) {
						componentName = componentName.substring(0, index);
					}
					// 修改item中的组件地址
					String address = addressMap.get(componentName);
					String url = map.get(componentName).getInterfaceName();
					item.getComponent().setUrl(address + url);
					// 修改mom值
					item.getComponent().setMemo(map.get(componentName).getName());
					HearkenComponentTreeVo vo = new HearkenComponentTreeVo();
					vo.setData(item);
					vo.setName(componentName);
					return vo;
				}).toList();
		HearkenComponentTreeVo vo = new HearkenComponentTreeVo();
		vo.setName("服务构件");
		vo.setChildren(list);

		return Restful.okWithData(List.of(vo));
	}

	@Override
	public Restful packageAssemble(String projectName) {
		// 拿到后端工程目录
		String backendWork = PathFactory.getProjectBackendWork(rootPath, projectName);
		if (!FileUtil.exist(backendWork)) {
			return Restful.error("工程不存在");
		}
		// 创建 ProcessBuilder
		ProcessBuilder builder = new ProcessBuilder();
		builder.directory(new File(backendWork));
		// 判断运行环境
		if (SystemUtil.getOsInfo().isWindows()) {
			builder.command("cmd.exe", "/c", "mvn clean package");
		} else {
			builder.command("/bin/bash", "-c", "mvn clean package");
		}
		try {
			// 接收打包日志
			File file = new File(backendWork + "/build/package-err.log");
			FileUtil.writeString("", file);
			builder.redirectError(file);
			File infoFile = new File(backendWork + "/build/package-info.log");
			FileUtil.writeString("", infoFile);
			builder.redirectOutput(infoFile);
			// 开始执行
			Process process = builder.start();
			// 等待执行完成
			int result = process.waitFor();
			if (result != 0) {
				return Restful.error("打包失败，程序退出码为：" + result);
			}
		} catch (Exception e) {
			e.printStackTrace();
			log.error("打包失败", e);
			return Restful.error("打包失败", e.getMessage());
		}
		return Restful.ok("打包成功");
	}

	@Override
	public Restful uploadToResource(String projectName, String code) {
		// 校验服务装配是否存在
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
        OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
        String belong = OmlUtil.findBelong(omlMetadata.getReference(), code);
        String sceneCode = OmlUtil.findBelong(omlMetadata.getReference(), belong);
        String sceneInfoPath = PathFactory.getProjectSceneInfoPath(rootPath, projectName, sceneCode);
        SceneMetadata sceneMetadata = FileUtil.readJsonToBean(new File(sceneInfoPath), SceneMetadata.class);
		String infoPath = PathFactory.getProjectSceneUnitAssembleInfoPath(rootPath, projectName, belong, code);
		if (!FileUtil.exist(infoPath)) {
			return Restful.error("服务装配[" + code + "]不存在");
		}
		ServiceAssembleMetadata metadata = FileUtil.readJsonToBean(new File(infoPath), ServiceAssembleMetadata.class);
		metadata.getReference().setBelong("");
        metadata.getReference().setMainBizDomain(sceneMetadata.getReference().getMainBizDomain());
        metadata.getReference().setMainBizDomainType(sceneMetadata.getReference().getMainBizDomainType());
		// 组装模型信息
		File tmpFile = FileUtil.mkdir(PathFactory.getProjectTmpPath(rootPath, projectName, code));
		try {
			FileUtil.writeString(metadata,
					tmpFile.getAbsolutePath() + File.separator + code + Constants.SUFFIX_SA_INFO);
			File zip = ZipUtil.zip(tmpFile);
			ResourceUploadDto resourceUploadDto = new ResourceUploadDto();
			resourceUploadDto.setType("assemble");
			resourceUploadDto.setFile(zip);
			resourceUploadDto.setName(metadata.getMeta().getName());
			ResponseEntity<Restful<?>> baseSourceResponseResponse = baseSourceApi.uploadNoApprove(resourceUploadDto);
			Restful<?> baseSourceResponse = baseSourceResponseResponse.getBody();
			if (baseSourceResponse.getCode() == Restful.CODE_OK) {
                // 增加工程引用该页面的记录
                ProjectUtil.projectReferenceRecord(baseSourceApi, projectName, code, code);
				return Restful.ok("上传成功");
			}
			throw new UploadException("上传失败,基础资源库错误;返回值信息[" + JSONUtil.toJsonStr(baseSourceResponse) + "]");
		} finally {
			// 清空tmp目录
			FileUtil.clean(tmpFile.getAbsolutePath());
		}
	}

	@Override
	public Restful<?> listBaseSource() {
		return baseSourceApi.serviceAssembleList().getBody();
	}

	@Override
	public Restful<?> downloadBaseSource(String projectName, String serviceId, String parentCode) {
		// 下载数据模型
		Resource resource = baseSourceApi.downloadFile(serviceId);
		if (Objects.isNull(resource) || !resource.exists()) {
			return Restful.error("基础资源[" + serviceId + "]不存在", null);
		}
		// 生成新的模型代码
		String code = materialCodeStrategy.getCode();
		// 临时存放路径
		String tmpPath = PathFactory.getProjectTmpPath(rootPath, projectName, code);
		File tmpFile = FileUtil.mkdir(tmpPath);
		// 记录引用关系
		List<ProjectReferenceRecordDto.RefItem> refItems = new ArrayList<>();
		RepeatBaseResourceVo resourceVo = new RepeatBaseResourceVo();
		try {
			// 解压到临时路径中
			ZipUtil.unzip(resource.getInputStream(), tmpFile, StandardCharsets.UTF_8);
			Map<String, String> oldNewCodeMap = new HashMap<>();

			for (File file : FileUtil.ls(tmpFile)) {
				if (file.isDirectory() || !file.getName().startsWith(Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA)) {
					continue;
				}
				ServiceAssembleMetadata metadata = FileUtil.readJsonToBean(file, ServiceAssembleMetadata.class);
				// 设置引用关系
				ProjectReferenceRecordDto.RefItem refItem = ProjectReferenceRecordDto.RefItem.builder().refCode(code)
						.resourceCode(metadata.getMeta().getCode())
						.resourceVersion(metadata.getReference().getBaseResourceVersion()).build();
				refItems.add(refItem);
				// 复制
				ProjectUtil.copyTmpToAssemble(projectName, rootPath, metadata.getMeta().getCode(), parentCode, tmpPath,
						oldNewCodeMap);
			}
		} catch (Exception e) {
			log.error("下载基础资源[{}]失败", serviceId, e);
			return Restful.error("下载基础资源[" + serviceId + "]失败", null);
		} finally {
			FileUtil.del(tmpFile.getParent());
		}

		// 增加工程引用该数据模型的记录
		try {
			baseSourceApi.insertProjectReferenceRecord(new ProjectReferenceRecordDto(projectName, refItems));
		} catch (Exception e) {
			log.error("增加工程引用[{}]页面的记录失败", serviceId, e);
		}
		return Restful.ok("下载成功", resourceVo);
	}

	/**
	 * 保存工程下所以的服务装配
	 *
	 * @param serviceAssembleDto
	 */
	private void saveComponent(ServiceAssembleDto serviceAssembleDto) {
		// 获取之前的组件
		String componentInfoPath = PathFactory.getProjectComponentInfoPath(rootPath,
				serviceAssembleDto.getProjectName());
		// 不存在就初始化一下
		if (!FileUtil.exist(componentInfoPath)) {
			FileUtil.writeString("[]", componentInfoPath);
		}
		// 读取
		List<HearkenComponentItem> componentItemList = FileUtil.readJsonToList(new File(componentInfoPath),
				HearkenComponentItem.class);
		// 构建一个新的组件
		HearkenComponentItem componentItem = new HearkenComponentItem();
		componentItem.setDirname("服务构件");
		componentItem.setId(serviceAssembleDto.getCode());
		// 组件信息
		HearkenComponentItem.Component component = new HearkenComponentItem.Component();
		component.setName(serviceAssembleDto.getSource().getClassName());
		component.setDisplay(serviceAssembleDto.getSource().getDispaly());
		componentItem.setComponent(component);
		componentItem.setComponentName(component.getName());
		// 设置组件的参数与返回值
		List<HearkenComponentItem.Param> componentParams = new ArrayList<>();
		List<HearkenComponentItem.Return> componentReturns = new ArrayList<>();
		for (ServiceAssembleMetadata.Node node : serviceAssembleDto.getSource().getFlow().getNodes()) {
			// 是参数
			if (node.getType().equals(ServiceAssembleMetadata.NodeTypeEnum.PARAM.getType())) {
				Object param = node.getData().get("param");
				if (Objects.isNull(param)) {
					continue;
				}
				List<ServiceAssembleMetadata.Param> params = JSON.parseArray(JSON.toJSONString(param),
						ServiceAssembleMetadata.Param.class);
				for (ServiceAssembleMetadata.Param item : params) {
					HearkenComponentItem.Param saveParam = new HearkenComponentItem.Param();
					saveParam.setName(item.getName());
					saveParam.setType(item.getType());
					componentParams.add(saveParam);
				}
			}
			// 是返回值
			if (node.getType().equals(ServiceAssembleMetadata.NodeTypeEnum.RETURN.getType())) {
				Object param = node.getData().get("return");
				if (Objects.isNull(param)) {
					continue;
				}
				List<ServiceAssembleMetadata.Param> params = JSON.parseArray(JSON.toJSONString(param),
						ServiceAssembleMetadata.Param.class);
				for (ServiceAssembleMetadata.Param item : params) {
					HearkenComponentItem.Return saveParam = new HearkenComponentItem.Return();
					saveParam.setName(item.getName());
					saveParam.setType(item.getType());
					componentReturns.add(saveParam);
				}
			}
		}
		componentItem.setParams(componentParams);
		componentItem.setReturns(componentReturns);
		// 保存组件
		componentItemList = componentItemList.stream()
				.filter(item -> !item.getId().equals(serviceAssembleDto.getCode())).collect(Collectors.toList());
		componentItemList.add(componentItem);
		FileUtil.writeString(componentItemList, componentInfoPath);
	}

}
