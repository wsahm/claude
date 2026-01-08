package com.sunsheen.mom.base.source.service.impl;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.function.Function;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.excel.EasyExcel;
import com.sunsheen.jfids.das.spring.common.pojo.dto.iam.Account;
import com.sunsheen.mom.base.source.api.ComponentLibApi;
import com.sunsheen.mom.base.source.pojo.dto.BusinessComponentDto;
import com.sunsheen.mom.base.source.pojo.dto.BusinessComponentItem;
import com.sunsheen.mom.base.source.pojo.dto.MomResourceComponentExcelDTO;
import com.sunsheen.mom.base.source.pojo.entity.*;
import com.sunsheen.mom.base.source.pojo.enums.ResourceComponentEnums;
import com.sunsheen.mom.base.source.repository.*;
import com.sunsheen.mom.base.source.service.*;
import com.sunsheen.mom.base.source.utils.ComponentUtil;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.FileSystemResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.sunsheen.jfids.das.spring.common.pojo.dto.iam.Account;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.dto.ResourceReviewLimitDto;
import com.sunsheen.mom.base.source.pojo.dto.ResourceUploadDto;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceOriginEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.pojo.vo.Params;
import com.sunsheen.mom.base.source.pojo.vo.ResourceReviewVo;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.strategy.AnalyzeStrategy;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.ExcelStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.metadata.factory.DomainMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;

import cn.hutool.core.collection.CollUtil;
import com.sunsheen.jfids.das.spring.common.utils.ObjectUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.json.JSONUtil;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResourceReviewServiceImpl implements ResourceReviewService {

	public final ResourceReviewRepository resourceReviewRepository;

	public final PageFlowComponentRepository pageFlowComponentRepository;

	public final ReferenceService referenceService;

	public final ResourceRepository resourceRepository;

	private final BaseSourceProperties baseSourceProperties;

	private final ResourceTypeService resourceTypeService;

	private final ApplicationContext applicationContext;

	public final StorageStrategy storageStrategy;

	private final BusinessComponentRepository businessComponentRepository;

	public final IamService iamService;

	private final BusinessComponentService businessComponentService;

	private final ComponentLibApi componentLibApi;

	private final RecommendService recommendService;
	private final ResourceComponentRepository resourceComponentRepository;

	@Override
	public Restful find(ResourceReviewLimitDto resourceReviewLimitDto) {
		List<String> state = resourceReviewLimitDto.getState();
		String fileName = resourceReviewLimitDto.getFileName();
		int page = resourceReviewLimitDto.getPage();
		int limit = resourceReviewLimitDto.getLimit();
		String order = resourceReviewLimitDto.getOrder();
		if (StrUtil.isEmpty(order)) {
			order = "createTime";
		}
		String sort = resourceReviewLimitDto.getSort();
		if (StrUtil.isEmpty(sort)) {
			sort = "DESC";
		}
		Sort.Direction direction = Sort.Direction.valueOf(sort);
		Specification<ResourceReview> specification = (root, criteriaQuery, criteriaBuilder) -> {
			// 查询条件的集合
			List<Predicate> list = new ArrayList<>();
			if (StrUtil.isNotEmpty(fileName)) {
				list.add(criteriaBuilder.equal(root.get("fileName"), fileName));
			}
			if (CollUtil.isNotEmpty(state)) {
				list.add(criteriaBuilder.in(root.get("state")).value(state));
			}
			// 转数组
			return criteriaBuilder.and(list.toArray(new Predicate[list.size()]));
		};
		Pageable pageable = PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(direction, order));
		Page<ResourceReview> resourceReviews = resourceReviewRepository.findAll(specification, pageable);
		List<ResourceReview> result = resourceReviews.getContent();
		List<ResourceReviewVo> resourceReviewVos = result.stream().map(resourceReview -> {
			String creator = resourceReview.getCreator();
			String approver = resourceReview.getApprover();

			ResourceReviewVo resourceReviewVo = new ResourceReviewVo();
			BeanUtils.copyProperties(resourceReview, resourceReviewVo);
			resourceReviewVo.setCreator(findUser(creator));
			resourceReviewVo.setApprover(findUser(approver));
			return resourceReviewVo;
		}).toList();
		return Restful.builder().count((int) resourceReviews.getTotalElements()).msg("数据查询成功").data(resourceReviewVos)
				.build();
	}

	private IamAccountDto findUser(String userId) {
		IamAccountDto iamAccountDto = null;
		if (StrUtil.isNotEmpty(userId)) {
			if (BaseSourceConstants.DEFAULT_USER.equals(userId)) {
				iamAccountDto = new IamAccountDto();
				iamAccountDto.setAccount(BaseSourceConstants.DEFAULT_USER);
				iamAccountDto.setName(BaseSourceConstants.DEFAULT_USER);
			} else {
				iamAccountDto = iamService.getUserById(userId);
			}
		}
		return iamAccountDto;
	}

	@Override
	@Transactional
	public Restful<ResourceReview> upload(ResourceUploadDto resourceUploadDto, Account user) {
		MultipartFile file = resourceUploadDto.getFile();
		String fileName = file.getOriginalFilename();
		String type = resourceUploadDto.getType();
		String origin = StrUtil.isEmpty(resourceUploadDto.getStatus()) ? ResourceOriginEnums.WEB.getValue()
				: resourceUploadDto.getStatus();
		String userId = user.getId();
		if (StrUtil.isEmpty(userId)) {
			userId = BaseSourceConstants.DEFAULT_USER;
		}
		String account = user.getAccount();
		if (StrUtil.isEmpty(account)) {
			account = BaseSourceConstants.DEFAULT_USER;
		}
		boolean exists = resourceReviewRepository.existsByFileNameAndCreator(fileName, userId);
		if (exists) {
			Restful.builder().code(Restful.CODE_ERROR).msg("上传失败,同名文件已被上传过").build();
		}

		String suffix = StrUtil.getSuffix(fileName, ".json");
		String newFileName = fileName.replace(suffix, "_" + account + suffix);
		try {
			storageStrategy.uploadFile(file.getInputStream(), BucketEnums.TEMP_BUCKET.toString(), type, newFileName);
		} catch (IOException e) {
			e.printStackTrace();
		}
		ResourceType resourceType = resourceTypeService.findByCode(type);
		ResourceReview resourceReview = new ResourceReview();
		resourceReview.setId(StrUtil.getPrimaryKey());
		resourceReview
				.setName(StrUtil.isEmpty(resourceUploadDto.getName()) ? "newFileName" : resourceUploadDto.getName());
		resourceReview.setFileName(newFileName);
		resourceReview.setType(resourceType);
		resourceReview.setBucket(BucketEnums.TEMP_BUCKET.toString());
		resourceReview.setState(ResourceReview.STATE_APPLY);
		resourceReview.setCreator(userId);
		long now = System.currentTimeMillis();
		resourceReview.setCreateTime(now);
		resourceReview.setUpdateTime(now);
		resourceReview.setOrigin(origin);
		resourceReview = resourceReviewRepository.save(resourceReview);
		return Restful.<ResourceReview>builder().data(resourceReview).msg("上传成功").build();
	}
	
	@Override
	@Transactional
	public Restful uploadNoApprove(ResourceUploadDto resourceUploadDto, Account user) throws IOException {
		Restful<ResourceReview> uploadRestful = upload(resourceUploadDto, user);
		if (!uploadRestful.isSuccess()) {
			return uploadRestful;
		}
		ResourceReview resourceReview = uploadRestful.getData();
		return approve(resourceReview.getId(),ResourceReview.STATE_AGREE , user);
	}

	@Transactional
	@Override
	public Restful approve(String id, String state, Account user) throws IOException {
		ResourceReview resourceReview = resourceReviewRepository.findById(id).get();
		if (!ResourceReview.STATE_APPLY.equals(resourceReview.getState())) {
			return Restful.builder().msg("该模块已被审核过！").build();
		}
		// 入库
		String resourceCode = resourceReview.getType().getCode();
		if (ResourceReview.STATE_AGREE.equals(state)) {
			if (ResourceTypeEnums.serviceAssemble.name().equals(resourceCode)) {
				storageBusinessComponent(resourceReview.getBucket(), resourceCode, resourceReview.getFileName(),
						resourceReview.getOrigin(), user);
			} else {
				storage(resourceReview.getBucket(), resourceCode, resourceReview.getFileName(), user,
						resourceReview.getOrigin());
			}
			String approver = user.getId();
			if (StrUtil.isEmpty(approver)) {
				approver = BaseSourceConstants.DEFAULT_USER;
			}
			resourceReview.setApprover(approver);
			long now = System.currentTimeMillis();
			resourceReview.setApproveTime(now);
			resourceReview.setUpdateTime(now);
			resourceReview.setState(state);
			resourceReview = resourceReviewRepository.save(resourceReview);
			return Restful.builder().data(resourceReview).msg("审核成功").build();
		} else if (ResourceReview.STATE_REFUSE.equals(state)) {
			resourceReview.setState(ResourceReview.STATE_REFUSE);
			resourceReviewRepository.save(resourceReview);
			return Restful.builder().msg("审核拒绝！").build();
		} else {
			return Restful.builder().msg("审核失败！").build();
		}

	}

	private void storageServiceFontComponent(File file, String name, String resourceCode, String fileName,
			String origin, String creator, ResourceType type) throws IOException {
		Resource resource = new Resource();
		String jsonContent = convertFileToJarAndExtractJson(file);
		if (!jsonContent.isEmpty()) {
//			Map<String, String> result = JSON.parseObject(jsonContent, Map.class);
//			System.out.println(result);
//			String repositoryUrl = "maven.hearker.com";
//			String deployCommand = String.format(
//					"cmd /c mvn deploy:deploy-file -Dfile=%s -DgroupId=%s -DartifactId=%s -Dversion=%s -Dpackaging=jar -DrepositoryId=repo-id -Durl=%s",
//					"C:"+file.getPath(), result.get("groupId"),  result.get("artifactId"), result.get("version"), repositoryUrl
//			);
//			System.out.println(deployCommand);
//			try {
//				Runtime r = Runtime.getRuntime();
//				r.exec(deployCommand);
//			} catch (IOException e) {
//				e.printStackTrace();
//			}
//			resource.setServiceTree(jsonContent);
		}
		resource.setOrigin(origin);
		resource.setBucket(resourceCode);
		resource.setEnabled("Y");
		resource.setFileName(fileName);
		resource.setVersion("1.00");
		resource.setCreator("Default");
		resource.setId(StrUtil.getPrimaryKey());
		resource.setCode(StrUtil.getPrimaryKey().substring(8));
		resource.setName(name);
		resource.setCreateTime(System.currentTimeMillis());
		resource.setUpdateTime(System.currentTimeMillis());
		resource.setCreator(creator);
		resource.setResourceType(type);
		resource.setEnabled("Y");
		resourceRepository.save(resource);
	}

	public static void runCommand(String command, String workingDir) throws IOException, InterruptedException {
		// 创建 ProcessBuilder 实例
		ProcessBuilder builder = new ProcessBuilder(command.split(" "));
		builder.directory(new File(workingDir)); // 设置工作目录
		builder.inheritIO(); // 继承父进程的输入输出流

		Process process = builder.start(); // 启动进程
		int exitCode = process.waitFor(); // 等待命令执行完成

		if (exitCode == 0) {
			System.out.println("Command executed successfully");
		} else {
			System.out.println("Command execution failed");
		}
	}

	public static String convertFileToJarAndExtractJson(File file) throws IOException {
		// 将文件后缀更改为.jar
		File jarFile = renameFileExtensionToJar(file);

		// 从Jar包中查找并读取JSON文件
		try (JarFile jar = new JarFile(jarFile)) {
			Enumeration<JarEntry> entries = jar.entries();

			while (entries.hasMoreElements()) {
				JarEntry entry = entries.nextElement();
				if (entry.getName().toLowerCase().endsWith(".json")) { // 查找JSON文件
					try (InputStream is = jar.getInputStream(entry)) {
						return new String(is.readAllBytes(), StandardCharsets.UTF_8); // 转换为字符串
					}
				}
			}
			return "";
		}
	}

	private static File renameFileExtensionToJar(File originalFile) throws IOException {
		String originalPath = originalFile.getAbsolutePath();
		int lastDotIndex = originalPath.lastIndexOf('.');
		String newPath = (lastDotIndex == -1) ? originalPath + ".jar"
				: originalPath.substring(0, lastDotIndex) + ".jar";

		File newFile = new File(newPath);
		if (!originalFile.renameTo(newFile)) {
			throw new IOException("Failed to rename file to JAR: " + originalPath);
		}
		return newFile;
	}

	private void storageBusinessFlowComponent(String bucket, String type, String fileName, String origin) {
		File storagePath = storageStrategy.getFile(bucket, type, fileName);
		String tmpPath = baseSourceProperties.getTmpPath();
		File tempFile = Paths.get(tmpPath).toFile();
		File outFile = ZipUtil.unzip(storagePath, tempFile);
		storageStrategy.uploadFile(FileUtil.getInputStream(storagePath),
				BucketEnums.BUSINESS_FLOW_COMPONENT_BUCKET.toString(), origin, storagePath.getName());
		File lib = Arrays.stream(outFile.listFiles(f -> "lib.xml".equals(f.getName()))).toList().getFirst();
		readLibXml(lib, origin, fileName);
		FileUtil.del(outFile);
	}

	private void readLibXml(File file, String origin, String originFileName) {
		Resource resource = new Resource();
		resource.setOrigin(origin);
//		resource.setBucket(ResourceTypeEnums.businessFlowComponent.name());
		resource.setEnabled("Y");
		resource.setFileName(originFileName);
		resource.setVersion("1.00");
		resource.setCreator("Default");
		try {
			SAXReader reader = new SAXReader();
			Document document = reader.read(file);
			Element parentElement = document.getRootElement().element("dir").element("dir");
			List<Element> elements = parentElement.elements();
			for (Element e : elements) {
				resource.setId(StrUtil.getPrimaryKey());
				resource.setCode(StrUtil.getPrimaryKey().substring(8));
				resource.setName(e.attributeValue("memo"));
				resource.setCreateTime(System.currentTimeMillis());
				resource.setUpdateTime(System.currentTimeMillis());
				List<Element> elements2 = e.elements();
				List<Params> paramsList = elements2.stream()
						.filter(e2 -> "param".equals(e2.getName()) || "ret".equals(e2.getName())).map(e2 -> {
							Params params = new Params();
							params.setName(e2.attributeValue("name"));
							params.setDataType(e2.attributeValue("type"));
							params.setComment(e2.attributeValue("comment"));
							params.setType(e2.getName());
							return params;
						}).toList();
//				resource.setParameterAndReturn(JSON.toJSONString(paramsList));
				resourceRepository.save(resource);
			}

		} catch (DocumentException e) {
			throw new RuntimeException(e);
		}
	}

	public void storageBusinessComponent(String bucket, String type, String fileName, String origin, Account user) {
		File storagePath = storageStrategy.getFile(bucket, type, fileName);
		try {
			componentLibApi.save(storagePath);
		}catch (Exception e) {
			log.error("上传构件到组件库失败，原因：{}", e.getMessage());
		}

		// 解析jar包得到全部的接口
		BusinessComponentDto data = ComponentUtil.analyze(storagePath);
		// 接口类型入库
		Map<String, String> typeIdMap = handlerBusinessComponentType(data, user, origin);
		// jar包入库
		storageStrategy.uploadFile(FileUtil.getInputStream(storagePath), type, fileName);
		// 获取全部类型
		ResourceType resourceType = resourceTypeService.findByCode(type);
		// 获取全部type类型的资源
		List<Resource> list = resourceRepository.findAllByResourceType_code(type);
		Map<String, String> classnameMap = list.stream().collect(Collectors.toMap(r -> {
			Object maven = r.getAttachment("Maven");
			Object classname = r.getAttachment("classname");
			if (Objects.isNull(classname) || Objects.isNull(maven)) {
				return "";
			}
			BusinessComponentItem.Maven mavenConfig = JSON.parseObject(maven.toString(), BusinessComponentItem.Maven.class);
			return mavenConfig.getGroupId() + ":" + mavenConfig.getArtifactId() + ":" + mavenConfig.getVersion() + ":" + classname.toString();
		}, Resource::getId, (first, second) -> first));
		// 需要删除绑定关系的
		List<String> deleteRefIds = new ArrayList<>();
		// 组装保存参数
		List<Resource> resources = new ArrayList<>();
		for (BusinessComponentItem item : data.getComponents()) {
			BusinessComponentItem.Component component = item.getComponent();

			Resource resource = new Resource();
			resource.setId(StrUtil.getPrimaryKey());
			String key = data.getGroupId() + ":" + data.getArtifactId() + ":" + data.getVersion() + ":" + item.getClassname();
			if (classnameMap.containsKey(key)) {
				resource.setId(classnameMap.get(key));
				// 如果存在需要将原来所在类型删除重新绑定类型
				deleteRefIds.add(resource.getId());
			}
			// 类名
			resource.setCode(BaseSourceConstants.SERVICE_ASSEMBLE_CODE_PREFIX + "-" + ComponentUtil.getCode(item.getClassname()));
			resource.setName(ObjectUtil.defaultIfBlank(component.getDisplay(), component.getMemo(), component.getName()));
			resource.setDescription(item.getComponent().getMemo());
			resource.setFileName(fileName);
			resource.setBucket(type);
			resource.setCreateTime(System.currentTimeMillis());
			resource.setUpdateTime(System.currentTimeMillis());
			resource.setOrigin(origin);
			if (StrUtil.isBlank(item.getDirname())) {
				throw new DasException(item.getClassname() + "分类为空");
			}

			resource.setBelong(typeIdMap.get(item.getDirname()));
			// 版本
			resource.setVersion(data.getVersion());
			// 类型
			resource.setResourceType(resourceType);
			// 所有者
			resource.setCreator(user.getId());
			resource.setEnabled("Y");
			// 设置接口所在项目坐标
			item.getMaven().setGroupId(data.getGroupId());
			item.getMaven().setArtifactId(data.getArtifactId());
			item.getMaven().setVersion(data.getVersion());
			// 额外参数
			resource.setAttachment("Qualifier", JSON.toJSONString(item.getQualifier()));
			resource.setAttachment("Component", JSON.toJSONString(item.getComponent()));
			resource.setAttachment("Params", JSON.toJSONString(item.getParams()));
			resource.setAttachment("Returns", JSON.toJSONString(item.getReturns()));
			resource.setAttachment("Maven", JSON.toJSONString(item.getMaven()));
			resource.setAttachment("classname", item.getClassname());
			resource.setAttachmentsValue(JSON.toJSONString(resource.getAttachments()));

			resources.add(resource);
		}
		// 删除绑定关系
		referenceService.deleteByResourceIds(deleteRefIds);
		// 保存
		resourceRepository.saveAll(resources);
		// 存储资源元数据的关系
		addReference(resources);
	}

	/**
	 * 接口类型入库
	 * @param data
	 * @param user
	 */
	private Map<String, String> handlerBusinessComponentType(BusinessComponentDto data, Account user, String origin) {
		// 获取所有域和子域信息
		List<ResourceType> resourceType = resourceTypeService.findByCodeIn(Arrays.asList(ResourceTypeEnums.domain.name(), ResourceTypeEnums.subDomain.name(), ResourceTypeEnums.componentType.name()));
		List<Resource> domain = resourceRepository.findAllByResourceTypeIn(resourceType);
		Map<String, Resource> domainMap = domain.stream().filter(item -> !item.getResourceType().getCode().equals(ResourceTypeEnums.componentType.name())).collect(Collectors.toMap(Resource::getName, Function.identity(), (k1, k2) -> k1));
		Map<String, Resource> resourceMap = domain.stream()
				.filter(item -> item.getResourceType().getCode().equals(ResourceTypeEnums.componentType.name()))
				.collect(Collectors.toMap(item -> {
					Object path = item.getAttachment("path");
					if (Objects.isNull(path)) {
						return "";
					}
					return path.toString();
				}, Function.identity(), (k1, k2) -> k1));

		Map<String, String> idMap = new HashMap<>();
		List<String> err = new ArrayList<>();
		List<Resource> resources = new ArrayList<>();
		// 需要删除绑定关系的
		List<String> deleteRefIds = new ArrayList<>();
		for (BusinessComponentItem component : data.getComponents()) {
			String[] types = component.getDirname().split("/");
			for (int i = 0; i < types.length; i++) {
				String type = types[i];
				String path = type;
				String parentPath = "";
				for (int j = i - 1; j >= 0; j--) {
					path = types[j] + "/" + path;
					parentPath = types[j] + "/" + parentPath;
				}
				if (!parentPath.isEmpty()) {
					parentPath = parentPath.substring(0, parentPath.length() - 1);
				}
				// 之前处理了就不在处理
				if (idMap.containsKey(path)) {
					continue;
				}
				/*// 第一个分类为域
				if (i == 0 && !validateDomain(resourceMap, type, ResourceTypeEnums.domain.name(), err, idMap)) {
					continue;
				}
				// 第二个分类为子域
				if (i == 1 && !validateDomain(resourceMap, type, ResourceTypeEnums.subDomain.name(), err, idMap)) {
					continue;
				}*/
				if (domainMap.containsKey(type)) {
					idMap.put(path, domainMap.get(type).getCode());
					continue;
				}
				if (resourceMap.containsKey(path)) {
					Resource resource = resourceMap.get(path);
					resource.setBelong(idMap.get(parentPath));
					// 如果存在需要将原来所在类型删除重新绑定类型
					deleteRefIds.add(resource.getId());
					resource.setUpdateTime(System.currentTimeMillis());
					resources.add(resource);
					idMap.put(path, resource.getCode());
					continue;
				}
				Resource resource = new Resource();
				resource.setId(StrUtil.getPrimaryKey());
				resource.setCode(ComponentUtil.getCode(BaseSourceConstants.COMPONENT_TYPE_CODE_PREFIX));
				resource.setName(type);
				resource.setCreateTime(System.currentTimeMillis());
				resource.setUpdateTime(System.currentTimeMillis());
				resource.setVersion("1.0");
				resource.setBelong(idMap.get(parentPath));
				idMap.put(path, resource.getCode());

				ResourceType resourceType1 = new ResourceType();
				resourceType1.setCode(ResourceTypeEnums.componentType.name());
				resource.setResourceType(resourceType1);
				resource.setAttachment("path", path);
				resource.setAttachmentsValue(JSON.toJSONString(resource.getAttachments()));

				resource.setEnabled("Y");
				resource.setCreator(user.getId());
				resource.setOrigin(origin);
				resources.add(resource);
			}
		}
		// 存在错误则报错
		if (!err.isEmpty()) {
			throw new DasException("域 [" + String.join(",", err) + "] 不存在");
		}
		// 删除绑定关系
		referenceService.deleteByResourceIds(deleteRefIds);
		// 没有错误就保存
		addResource(user, resources, origin);
		addReference(resources);
		return idMap;
	}
	private boolean validateDomain(Map<String, Resource> resourceMap, String type, String resourceType, List<String> err, Map<String, String> idMap) {
		Resource resource = resourceMap.get(type);
		// 不存在或者不是域则报错
		if (Objects.isNull(resource) || !resourceType.equals(resource.getResourceType().getCode())) {
			err.add(type);
			idMap.put(type, "");
			return false;
		}
		if (idMap.containsKey(type)) {
			return false;
		}
		// 存在则记录id
		idMap.put(type, resource.getCode());
		return true;
	}


	private String readBusinessTxt(Path path, String origin) {
		try {
			Random random = new Random();
			String metaData = Files.readString(path);
			BusinessComponent businessComponent = new BusinessComponent();
			int index1 = metaData.indexOf("构件名称：");
			int index11 = findLastBlank(index1, metaData);
			int index2 = metaData.indexOf("构件类型：");
			int index22 = findLastBlank(index2, metaData);
			int index3 = metaData.indexOf("构件执行功能：");
			int index33 = findLastBlank(index3, metaData);
			int index4 = metaData.indexOf("构件编码：");
			int index44 = findLastBlank(index4, metaData);
			int index5 = metaData.indexOf("被操作的数据：");
			int index55 = findLastBlank(index5, metaData);
			int index6 = metaData.indexOf("构件应用语境：");
			int index66 = findLastBlank(index6, metaData);
			businessComponent.setId(StrUtil.getPrimaryKey());
			businessComponent.setName(Math.min(index1, index11) != -1 ? metaData.substring(index1 + 5, index11).trim()
					: index1 != -1 ? metaData.substring(index1).trim() : "构件");
			businessComponent.setType(Math.min(index2, index22) != -1 ? metaData.substring(index2 + 5, index22).trim()
					: index2 != -1 ? metaData.substring(index2).trim() : "业务基础构件");
			businessComponent
					.setComFunction(Math.min(index3, index33) != -1 ? metaData.substring(index3 + 7, index33).trim()
							: index3 != -1 ? metaData.substring(index3).trim() : "");
			businessComponent.setCode(Math.min(index4, index44) != -1 ? metaData.substring(index4 + 5, index44).trim()
					: index4 != -1 ? metaData.substring(index4).trim() : "tc-ct-test-" + random.nextInt(10000));
			businessComponent
					.setOperatedData(Math.min(index5, index55) != -1 ? metaData.substring(index5 + 7, index55).trim()
							: index5 != -1 ? metaData.substring(index5).trim() : "");
			businessComponent
					.setComContext(Math.min(index6, index66) != -1 ? metaData.substring(index6 + 7, index66).trim()
							: index6 != -1 ? metaData.substring(index6).trim() : "构件");
			businessComponent.setCreateTime(System.currentTimeMillis());
			businessComponent.setUpdateTime(System.currentTimeMillis());
			businessComponent.setVersion("1.00");
			businessComponent.setOrigin(origin);
			businessComponentRepository.save(businessComponent);
			return businessComponent.getCode();
		} catch (IOException e) {
			log.error("读取异常!");
			throw new RuntimeException(e);
		}
	}

	private int findLastBlank(int index, String str) {
		for (int i = index + 1; i < str.length(); ++i) {
			if (isBlankChar(str.charAt(i))) {
				return i;
			}
		}
		return -1;
	}

	private boolean isBlankChar(int c) {
		return Character.isWhitespace(c) || Character.isSpaceChar(c) || c == '\ufeff' || c == '\u202a' || c == '\u0000'
		// issue#I5UGSQ，Hangul Filler
				|| c == '\u3164'
				// Braille Pattern Blank
				|| c == '\u2800'
				// MONGOLIAN VOWEL SEPARATOR
				|| c == '\u180e';
	}

	@Override
	public Restful<?> updateComponentDescriptions(List<MomResourceComponentExcelDTO> excelDataList) {
		if (excelDataList == null || excelDataList.isEmpty()) {
			return Restful.error("Excel数据为空");
		}

		// 提取所有componentName
		List<String> componentNames = excelDataList.stream()
				.map(MomResourceComponentExcelDTO::getComponentName)
				.filter(Objects::nonNull)
				.distinct()
				.toList();

		if (componentNames.isEmpty()) {
			return Restful.error("Excel中没有有效的构件名称");
		}

		// 批量查ResourceComponent
		List<ResourceComponent> components = resourceComponentRepository.findAllByNameIn(componentNames);
		Map<String, ResourceComponent> componentMap = components.stream()
				.collect(Collectors.toMap(ResourceComponent::getName, component -> component));

		// 遍历Excel数据
		List<ResourceComponent> componentsToUpdate = new ArrayList<>();
		for (MomResourceComponentExcelDTO excelData : excelDataList) {
			if (excelData.getComponentName() != null) {
				ResourceComponent component = componentMap.get(excelData.getComponentName());
				if (component != null) {
					// 将description更新为componentName
					component.setDescription(excelData.getInstruction());
					componentsToUpdate.add(component);
				}
			}
		}

		// 更新
		if (!componentsToUpdate.isEmpty()) {
			resourceComponentRepository.saveAll(componentsToUpdate);
		}

		return Restful.ok("成功更新了 " + componentsToUpdate.size() + " 个resourceComponent的描述信息");
	}

	@Override
	public Restful<DownloadVo> zipHpk(String id) {
		ResourceReview resourceReview = resourceReviewRepository.findById(id).get();
		DownloadStrategy downloadStrategy = applicationContext.getBean(resourceReview.getBucket(),
				DownloadStrategy.class);
		DownloadVo downloadVo = downloadStrategy.download(id);
		return Restful.<DownloadVo>builder().msg("打包成功").data(downloadVo).build();
	}

	@Override
	public Restful delete(String id) {
		ResourceReview resourceReview = resourceReviewRepository.findById(id).get();
		String bucket = resourceReview.getBucket();
		String type = resourceReview.getType().getCode();
		String fileName = resourceReview.getFileName();
		// 删除
		storageStrategy.removeFile(bucket, type, fileName);
		resourceReviewRepository.delete(resourceReview);
		return Restful.builder().msg("删除成功!").build();
	}

	@Override
	public Restful<?> uploadExcel(ResourceUploadDto resourceUploadDto) {
		MultipartFile file = resourceUploadDto.getFile();
		String originalFilename = file.getOriginalFilename();
		String suffix = Objects.requireNonNull(originalFilename).substring(originalFilename.lastIndexOf(".") + 1)
				.toLowerCase();
		if (!("xls".equals(suffix) || "xlsx".equals(suffix))) {
			Restful.builder().code(Restful.CODE_ERROR).msg("该文件不是excel文件！").build();
		}
		ExcelStrategy excelStrategy = applicationContext.getBean("Excel_" + suffix.toUpperCase(), ExcelStrategy.class);
		excelStrategy.analyze(file);
		return Restful.builder().msg("添加成功!").build();
	}

	/**
	 * 入库操作
	 */
	private void storage(String bucket, String type, String fileName, Account user, String origin) {
		File storagePath = storageStrategy.getFile(bucket, type, fileName);
		String tmpPath = baseSourceProperties.getTmpPath();
		String code = fileName.substring(0, fileName.indexOf("_"));
		File tempFile = Paths.get(tmpPath, code).toFile();
		File outFile = ZipUtil.unzip(storagePath, tempFile);
		// 组装数据,并且将解压的数据入库
		List<Resource> resources = storage(outFile);
		// 检查resource元素
		checkAndInsertResource(resources);
		// 检查域信息是否存在与数据库,不再则添加
		domainNotExistOrAdd(outFile.getAbsolutePath(), user, origin);
		// 删除临时数据
		FileUtil.del(outFile);
		// 存储资源元数据
		addResource(user, resources, origin);
		// 存储资源元数据的关系
		addReference(resources);
		// 处理数据对象与场景,场景单元,页面的关系
		storageObjectData(resources);
	}

	private void checkAndInsertResource(List<Resource> resources) {
		boolean isbusinessComponent = false;
		for(Resource resource : resources){
			if (resource.getResourceType().getCode().equals(ResourceTypeEnums.businessComponent.getValue())){
				isbusinessComponent = true;
				resourceComponentRepository.save(new ResourceComponent(resource.getName()+ ResourceComponentEnums.businessComponentSuffix,resource.getId(),ResourceComponentEnums.businessComponentType.getValue()));
			} else if (resource.getResourceType().getCode().equals(ResourceTypeEnums.pageFlowSystemComponent.getValue()) && isbusinessComponent) {
				resourceComponentRepository.save(new ResourceComponent(resource.getName()+ResourceComponentEnums.pageFlowSystemComponentSuffix,resource.getId(),ResourceComponentEnums.pageFlowSystemComponentType.getValue()));
			} else if (resource.getResourceType().getCode().equals(ResourceTypeEnums.serviceAssemble.getValue()) && isbusinessComponent) {
				resourceComponentRepository.save(new ResourceComponent(resource.getName()+ResourceComponentEnums.serviceAssembleSuffix,resource.getId(),ResourceComponentEnums.serviceAssembleType.getValue()));
			}
		}
	}

	/**
	 * 页面逻辑流入库操作
	 */
	private void storagePageFlowComponent(String bucket, String type, String fileName, String origin) {
		File storagePath = storageStrategy.getFile(bucket, type, fileName);
		String tmpPath = baseSourceProperties.getTmpPath();
		File tempFile = Paths.get(tmpPath).toFile();
		File outFile = ZipUtil.unzip(storagePath, tempFile);
		try (Stream<Path> paths1 = Files.walk(Paths.get(outFile.toURI()));
				Stream<Path> paths2 = Files.walk(Paths.get(outFile.toURI()))) {
			List<Path> jsonList = paths1.filter(Files::isRegularFile).filter(path -> path.toString().endsWith(".json"))
					.toList();
			addResourcePageFlowComponent(jsonList, origin);
			List<Path> jsList = paths2.filter(Files::isRegularFile).filter(path -> path.toString().endsWith("base.js"))
					.toList();
			if (!jsList.isEmpty()) {
				Path jsPath = jsList.getFirst();
				File oldFile = new File(Paths.get(FileUtil.getInputStream(jsPath).toString(),
						BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.toString(), "base.js").toUri());
				if (oldFile.exists()) {
					oldFile.delete();
				}
				storageStrategy.uploadFile(FileUtil.getInputStream(jsPath),
						BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.toString(), "base.js");
			}
			FileUtil.del(outFile);
		} catch (IOException e) {
			log.info(e.getMessage(), e);
		}
	}

	private void addResourcePageFlowComponent(List<Path> jsonList, String origin) {
		Set<String> set = new HashSet<>();
		pageFlowComponentRepository.findAll().forEach(p -> set.add(p.getTitle() + p.getKey()));
		for (Path path : jsonList) {
			JSONArray jsonArray = JSON
					.parseArray(JSONUtil.readJSON(path.toFile(), StandardCharsets.UTF_8).toJSONString(0));
			List<PageFlowComponent> list = jsonArray.toJavaList(PageFlowComponent.class);
			for (PageFlowComponent p : list) {
				p.setId(StrUtil.getPrimaryKey());
				p.setParentId("-1");
				p.setUpdateTime(String.valueOf(System.currentTimeMillis()));
				p.setOrigin(origin);
				if (CollUtil.isNotEmpty(p.getChildren())) {
					p.getChildren().forEach(q -> handle(q, p.getId()));
				}
			}
			savePageFlowComponent(list, set);
		}

	}

	private void handle(PageFlowComponent p, String parentId) {
		p.setId(StrUtil.getPrimaryKey());
		p.setParentId(parentId);
		if (CollUtil.isNotEmpty(p.getChildren())) {
			p.getChildren().forEach(q -> handle(q, p.getId()));
		}
	}

	private void savePageFlowComponent(List<PageFlowComponent> list, Set<String> set) {
		for (PageFlowComponent p : list) {
			String key = p.getTitle() + p.getKey();
			if (!set.contains(key)) {
				set.add(key);
				pageFlowComponentRepository.save(p);
			}
			if (CollUtil.isNotEmpty(p.getChildren())) {
				savePageFlowComponent(p.getChildren(), set);
			}
		}
	}

	/**
	 * 元数据入库和关系表存储入库(此时关系表未设置关联表)
	 */
	private void addResource(Account user, List<Resource> resources, String origin) {
		Map<String, ResourceType> resourceTypeMap = resourceTypeService.findAllToMap();
		// 查询出所有的资源
		List<Resource> allResource = resourceRepository.findAll();
		List<Resource> saveResource = new ArrayList<>();
		for (Resource resource : resources) {
			boolean flag = true;
			resource.setEnabled("Y");
			ResourceType resourceType = resourceTypeMap.get(resource.getResourceType().getCode());
			resource.setResourceType(resourceType);
			resource.setOrigin(origin);
			for (Resource resource1 : allResource) {
                if (Objects.isNull(resource1.getCode()) || Objects.isNull(resource1.getVersion())) {
                    continue;
                }
				// 资源已经存在库中了
				if (resource1.getCode().equals(resource.getCode())
						&& Objects.equals(resource1.getVersion(), resource.getVersion())) {
					resource.setId(resource1.getId());
					flag = false;
					break;
				}
			}
            // 同一批入库的如果code和版本都相同就认为是同一个
            if (flag) {
                Optional<Resource> optional = saveResource.stream().filter(item -> item.getCode().equals(resource.getCode()) && item.getVersion().equals(resource.getVersion())).findFirst();
                optional.ifPresent(value -> resource.setId(value.getId()));
            }
			if (flag) {
				String account = user.getId();
				if (StrUtil.isEmpty(account)) {
					account = BaseSourceConstants.DEFAULT_USER;
				}
				resource.setCreator(account);
			}

            // 处理关联页面
            if (Objects.nonNull(resource.getAttachment("refPages"))) {
                List<String> pageCode = JSON.parseArray(resource.getAttachment("refPages").toString(), String.class);
                List<String> ids = resources.stream()
                        .filter(item -> pageCode.contains(item.getCode()))
                        .map(Resource::getId).toList();
                resource.setAttachment("refPages", JSON.toJSONString(ids));
            }
            // 处理关联页面逻辑流
            if (Objects.nonNull(resource.getAttachment("pageFlows"))) {
                List<PageFlowMetadata.RefFlow> pageFlowCode = JSON.parseArray(resource.getAttachment("pageFlows").toString(), PageFlowMetadata.RefFlow.class);
                List<String> refPageFlowCodes = pageFlowCode.stream().map(PageFlowMetadata.RefFlow::getPflow).toList();
                List<String> ids = resources.stream()
                        .filter(item -> refPageFlowCodes.contains(item.getCode()))
                        .map(Resource::getId).toList();
                resource.setAttachment("pageFlows", JSON.toJSONString(ids));
            }
            if (Objects.nonNull(resource.getAttachments())) {
                resource.setAttachmentsValue(JSON.toJSONString(resource.getAttachments()));
            }

			saveResource.add(resource);

		}
		// 持久化入库-源数据表
		resourceRepository.saveAll(saveResource);

		// 对资源关键字的处理
		for (Resource resource : resources) {
			// 现在只对场景单元进行关键字处理
			if (!resource.getResourceType().getCode().equals(ResourceTypeEnums.sceneUnit.name())) {
				continue;
			}
			recommendService.saveKeyword(resource.getDescription(), resource.getId());
		}
	}

	/**
	 * 存储资源元数据之间的关系
	 */
	private void addReference(List<Resource> resources) {
		List<String> types = new ArrayList<>();
		types.add(ResourceTypeEnums.domain.name());
		types.add(ResourceTypeEnums.subDomain.name());
		types.add(ResourceTypeEnums.componentType.name());
		List<ResourceType> resourceType = resourceTypeService.findByCodeIn(types);
		// 域和子域列表
		List<Resource> parentResource = resourceRepository.findAllByResourceTypeIn(resourceType);
		List<Reference> saveRef = new ArrayList<>();
		parentResource.addAll(resources);
		for (Resource resource : resources) {
			if (ObjectUtil.isNotEmpty(resource.getResourceType().getParent())
					&& !ResourceTypeEnums.data.name().equals(resource.getResourceType().getCode())
					&& ResourceTypeEnums.object.name().equals(resource.getResourceType().getParent().getCode())) {
				continue;
			}
			Reference reference = new Reference();
			reference.setId(StrUtil.getPrimaryKey());
			reference.setResource(resource);
			String belong = resource.getBelong();
			if (StrUtil.isNotEmpty(belong)) {
				for (Resource parent : parentResource) {
					if (parent.getCode().equals(belong)) {
						reference.setParent(parent);
						break;
					}
				}
			}
			saveRef.add(reference);
		}
		referenceService.save(saveRef);
	}

	private List<Resource> storage(File directory) {
		List<Resource> resources = new ArrayList<>();
		File[] children = FileUtil.ls(directory.toString());
		for (File child : children) {
			if (child.isDirectory()) {
				resources.addAll(storage(child));
			} else {
				// 组装数据和挪移文件入库
				Resource resource = storageFile(child);
				if (ObjectUtil.isNotEmpty(resource)) {
					resources.add(resource);
				}
			}
		}
		// FileUtil.clean(directory);
		return resources;
	}

	private Resource storageFile(File file) {
		String fileName = file.getName();
		int index = StrUtil.invertedIndexOf(fileName, ".", 2);
		
		// 11是固定后缀的长度
		if (index == -1) {
			return null;
		}
		String suffix = fileName.substring(index);
		// String suffix = fileName.substring(fileName.length() - 10);
		if (!applicationContext.containsBean(suffix)) {
			return null;
		}
		AnalyzeStrategy analyzeStrategy = applicationContext.getBean(suffix, AnalyzeStrategy.class);
		if (ObjectUtil.isEmpty(analyzeStrategy)) {
			return null;
		}
		return analyzeStrategy.putStorage(file);
	}

	/**
	 * 检查上传的文件内域信息是否存在数据库 如果不存在就加入数据库,并加入到关系表中
	 *
	 * @return
	 */
	private void domainNotExistOrAdd(String outPah, Account user, String origin) {
		File domainFile = Paths.get(outPah, Constants.DOMAIN_FILENAME).toFile();
		if (!domainFile.exists()) {
			return;
		}
		List<String> types = new ArrayList<>();
		types.add(ResourceTypeEnums.domain.name());
		types.add(ResourceTypeEnums.subDomain.name());
		List<ResourceType> resourceType = resourceTypeService.findByCodeIn(types);
		List<Resource> domain = resourceRepository.findAllByResourceTypeIn(resourceType);

		Map<String, ResourceType> resourceTypeMap = new HashMap<>();
		for (ResourceType rt : resourceType) {
			resourceTypeMap.put(rt.getCode(), rt);
		}
		// 获取域类型数据的所有源数据
		List<Resource> notStorageResource = new ArrayList<>();
		Map<String, DomainMetadata> domainMetadataMap = FileUtil.readJsonToMap(domainFile, DomainMetadata.class);
		// 对比是否库中已存在
		for (String key : domainMetadataMap.keySet()) {
			boolean flag = true;
			for (Resource resource : domain) {
				String code = resource.getCode();
				if (code.equals(key)) {
					flag = false;
				}
			}
			if (flag) {
				DomainMetadata domainMetadata = domainMetadataMap.get(key);
				Resource notStorage = new Resource();
				notStorage.setId(StrUtil.getPrimaryKey());
				String domainCode = domainMetadata.getMeta().getCode();
				notStorage.setCode(domainCode);
				notStorage.setName(domainMetadata.getMeta().getName());
				notStorage.setDescription(domainMetadata.getMeta().getDescribe());
				if (domainCode.startsWith(Constants.DOMAIN_CODE_PREFIX_YW)) {
					notStorage.setResourceType(resourceTypeMap.get(ResourceTypeEnums.domain.name()));
				} else if (domainCode.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
					notStorage.setResourceType(resourceTypeMap.get(ResourceTypeEnums.subDomain.name()));
				}
				long now = System.currentTimeMillis();
				notStorage.setUpdateTime(now);
				notStorage.setCreateTime(now);
				String account = user.getId();
				if (StrUtil.isEmpty(account)) {
					account = BaseSourceConstants.DEFAULT_USER;
				}
				notStorage.setCreator(account);
				notStorage.setVersion(domainMetadata.getMeta().getVersion());
				notStorage.setOrigin(origin);
				notStorageResource.add(notStorage);
			}
		}
		// 将不在数据库的数据加入到数据库
		if (CollUtil.isNotEmpty(notStorageResource)) {
			resourceRepository.saveAll(notStorageResource);
			List<Reference> saveRef = new ArrayList<>();
			for (Resource resource : notStorageResource) {
				Reference reference = new Reference();
				reference.setResource(resource);
				saveRef.add(reference);
			}
			referenceService.save(saveRef);
		}
	}

	/**
	 * 处理数据对象与场景,场景单元,页面的关系
	 */
	private void storageObjectData(List<Resource> resources) {
		// 处理数据对象{
		List<Reference> objectReference = new ArrayList<>();
		for (Resource resource : resources) {
			ObjectDataMetadata objectDataMetadata = resource.getObjectDataMetadata();
			if (ObjectUtil.isEmpty(objectDataMetadata)) {
				continue;
			}
			List<ObjectDataMetadata.Service> services = objectDataMetadata.getService();
			List<String> dataList = objectDataMetadata.getData();
			List<String> roles = objectDataMetadata.getRole();

			List<String> objectData = new ArrayList<>();
			objectData.addAll(dataList);
			objectData.addAll(roles);
			objectData.addAll(services.stream().map(ObjectDataMetadata.Service::getCode).toList());

			List<Reference> dataRef = new ArrayList<>();
			for (String object : objectData) {
				for (Resource data : resources) {
					if (data.getCode().equals(object)) {
						Reference reference = new Reference();
						reference.setId(StrUtil.getPrimaryKey());
						reference.setResource(data);
						reference.setParent(resource);
						dataRef.add(reference);
					}
				}
			}
			objectReference.addAll(dataRef);
		}
		referenceService.save(objectReference);
	}

	

}
