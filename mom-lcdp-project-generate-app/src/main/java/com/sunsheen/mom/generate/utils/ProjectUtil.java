package com.sunsheen.mom.generate.utils;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.*;
import com.sunsheen.jfids.das.spring.registry.client.pojo.JWTPayload;
import com.sunsheen.jfids.das.spring.registry.client.util.JWTUtil;
import com.sunsheen.mom.common.exception.ProjectException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ProjectReferenceRecordDto;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.pojo.dto.BaseSourceDto;
import com.sunsheen.mom.generate.pojo.dto.momrc.DeviseProjectDataDto;
import com.sunsheen.mom.generate.pojo.enums.ResourceTypeEnums;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.env.Environment;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.alibaba.fastjson.JSON;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.metadata.DataModelMetadata;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.PmMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneFlowMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.common.pojo.metadata.ServiceAssembleMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.enterprise.EnterpriseViewMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.FactoryMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.FactoryModelMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.FactoryProcessMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.FactoryViewMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.SpecializedMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.DataModelJsonMetadata;
import com.sunsheen.mom.generate.api.PmApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.dto.pm.ChangeProcessDefinitionTypeDto;
import com.sunsheen.mom.generate.pojo.dto.pm.DefinitionDto;
import com.sunsheen.mom.generate.pojo.dto.pm.PmResponse;
import com.sunsheen.mom.generate.pojo.dto.pm.ProcessDefinitionDto;
import com.sunsheen.mom.generate.pojo.dto.pm.ProcessDefinitionTypeDto;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.view.TreeViewDto;
import com.sunsheen.mom.generate.pojo.enums.ProjectTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.ServiceVersionEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import com.sunsheen.mom.tj.client.utils.SpringContextUtils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ProjectUtil {
    private static final Cache<String, ProjectTypeEnums> PROJECT_TYPE_CACHE = CacheBuilder.newBuilder()
            // 设置缓存的最大容量
            .maximumSize(100)
            // 设置缓存在写入一分钟后失效
            .expireAfterWrite(1, TimeUnit.MINUTES)
            // 设置并发级别为10
            .concurrencyLevel(10)
            // 开启缓存统计
            .recordStats()
            .build();

	/**
	 * 复制页面逻辑流 迭代复制页面逻辑流所引用的页面逻辑流
	 *
	 * @param pageFlowCodeStrategy 获取页面逻辑流流物质编码的策略类
	 * @param rootPath             根目录
	 * @param projectName          项目名字
	 * @param sourceParentPath     被复制的页面逻辑流所在的文件夹(场景单元)
	 * @param targetParentPath     复制到的页面逻辑流所在的文件夹(场景单元)
	 * @param flow                 被复制的页面逻辑流的物质编码集合
	 * @return 复制后的页面逻辑流, 物质编码会更改;返回更改后的最新的物质编码
	 */
	public static List<String> copyPageFlow(MaterialCodeStrategy pageFlowCodeStrategy, String rootPath,
			String projectName, String sourceParentPath, String targetParentPath, List<String> flow) {
		if (CollUtil.isEmpty(flow)) {
			return new ArrayList<>();
		}
		List<String> newFlowCode = new ArrayList<>();
//        for (String s : flow) {
//            Path sourcePageFlow = Paths.get(sourceParentPath, s + Constants.SUFFIX_PFLO_INFO);
//            String newPageFlowCode = pageFlowCodeStrategy.getCode();
//            Path targetPageFlow = Paths.get(targetParentPath, newPageFlowCode + Constants.SUFFIX_PFLO_INFO);
//            FileUtil.copy(sourcePageFlow, targetPageFlow);
//            PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(targetPageFlow, PageFlowMetadata.class);
//            //修改元数据
//            pageFlowMetadata.getMeta().setCode(newPageFlowCode);
//            pageFlowMetadata.getMeta().setName(pageFlowMetadata.getMeta().getName() + "_副本");
//            //修改引用管理
//            pageFlowMetadata.getReference().setBelong(Paths.get(targetParentPath).toFile().getName());
//            List<String> pageFlows = pageFlowMetadata.getSource().getPageFlows();
//            pageFlowMetadata.getSource().setPageFlows(copyPageFlow(pageFlowCodeStrategy, rootPath, projectName, sourceParentPath, targetParentPath, pageFlows));
//            //更新数据,并写入文件
//            FileUtil.writeString(pageFlowMetadata, targetPageFlow);
//            //写入关系到oml;
//            List<PageFlowCompMetadata> pageFlowCompMetadataList = pageFlowMetadata.getComponent();
//            Set<String> service = new HashSet<>();
//            for (PageFlowCompMetadata plcm : pageFlowCompMetadataList) {
//                service.addAll(Optional.ofNullable(plcm.getReference().getService()).orElse(new ArrayList<>()));
//            }
//            //将逻辑流加入oml内
//            OmlUtil.add(rootPath, projectName, newPageFlowCode, pageFlowMetadata.getMeta().getName(), targetPageFlow.getParent().toFile().getName(), OriginalEnums.create.name(), pageFlowMetadata.getSource().getPageFlows(), new ArrayList<>(service));
//            newFlowCode.add(newPageFlowCode);
//        }
		return newFlowCode;
	}

	/**
	 * 新建创建文件
	 *
	 * @param rootPath    工作空间地址
	 * @param projectName 工程名字
	 * @param codes       文件地址,相对于biz目录的地址
	 * @return
	 */
	public static File createFile(String rootPath, String projectName, String... codes) {
		Path path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER);
		for (String code : codes) {
			path = Paths.get(path.toString(), code);
		}
		File file = path.toFile();
		FileUtil.mkParentDirs(file);
		try {
			file.createNewFile();
			return file;
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	/**
	 * 获取工作空间的所有工程数据
	 *
	 * @param rootPath 根目录
	 * @return
	 */
	public static List<BaseProjectMetadata> getWorkspaceProject(String rootPath) {
		List<BaseProjectMetadata> projects = new ArrayList<>();
		// 获取所有数据
		File[] workSpaces = FileUtil.ls(rootPath);
		for (File project : workSpaces) {
			if (project.isFile()) {
				continue;
			}
			File dotProjectFile = Paths.get(project.getAbsolutePath(), ProjectConstants.DOT_PROJECT).toFile();
			if (dotProjectFile.exists()) {
				String contents = FileUtil.readString(dotProjectFile, CharsetUtil.CHARSET_UTF_8);
				projects.add(JSON.parseObject(contents, BaseProjectMetadata.class));
			}
		}
		return projects;
	}

	public static List<ProjectListVo> sort(List<ProjectListVo> list, String order, String sort) {
		// 排序
		boolean ascendingOrder = PageProjectDto.SORT_DESC_VALUE.equals(sort) ? false : true;
		Collections.sort(list, new Comparator<ProjectListVo>() {
			@Override
			public int compare(ProjectListVo o1, ProjectListVo o2) {
				if (PageProjectDto.ORDER_PROJECT_NAME_VALUE.equals(order)) {
					String name1 = o1.getProjectAsName();
					String name2 = o2.getProjectAsName();
					int comparisonResult = name1.compareTo(name2);
					return ascendingOrder ? comparisonResult : -comparisonResult;
				} else {
					long updateTime1 = o1.getUpdateTime();
					long updateTime2 = o2.getUpdateTime();
					int comparisonResult = Long.compare(updateTime1, updateTime2);
					return ascendingOrder ? comparisonResult : -comparisonResult; // 控制升序或降序
				}
			}
		});
		return list;
	}

	/**
	 * 写入工程信息
	 *
	 * @param rootPath    根目录
	 * @param baseProject 工程信息实体
	 * @param <T>
	 */
	public static <T extends BaseProjectMetadata> void writeDotProject(String rootPath, T baseProject,
			String projectName) {
		Path path = Paths.get(rootPath, projectName, ProjectConstants.DOT_PROJECT);
		FileUtil.writeString(baseProject, path);
	}

	/**
	 * 读取工程基础信息
	 *
	 * @param rootPath    根目录
	 * @param projectName 项目名
	 * @return
	 */
	public static BaseProjectMetadata readDotProject(String rootPath, String projectName) {
		Path path = Paths.get(rootPath, projectName, ProjectConstants.DOT_PROJECT);
        if (!path.toFile().exists()) {
            throw new RuntimeException("项目不存在");
        }
		return FileUtil.readJsonToBean(path, BaseProjectMetadata.class);
	}

    /**
     * 获取项目类型
     * @param projectName
     * @return
     */
    public static ProjectTypeEnums getProjectType(String projectName) {
        if (Objects.nonNull(PROJECT_TYPE_CACHE.getIfPresent(projectName))) {
            return PROJECT_TYPE_CACHE.getIfPresent(projectName);
        }
        GlobalProperties properties = SpringContextUtils.getBean(GlobalProperties.class);
        BaseProjectMetadata baseProjectMetadata = readDotProject(properties.getProject().getRootPath(), projectName);

        ProjectTypeEnums typeEnums = ProjectTypeEnums.fromCode(baseProjectMetadata.getType());
        PROJECT_TYPE_CACHE.put(projectName, typeEnums);
		return typeEnums;
	}

	/**
	 * 在项目的描述文件中找到使用低代码平台的版本
	 * @param rootPath
	 * @param projectName
	 * @return
	 */
	public static ServiceVersionEnums getProjectServiceVersion(String rootPath, String projectName) {
		BaseProjectMetadata projectInfo = ProjectUtil.readDotProject(rootPath, projectName);
		return ServiceVersionEnums.fromCode(projectInfo.getLowCodePlatformVersion());
	}

	/**
	 * 获取IAM的URI
	 *
	 * @param rootPath
	 * @param projectName
	 * @return
	 */
	public static URI findIamUri(GlobalProperties globalProperties, String rootPath, String projectName) {
		BaseProjectMetadata baseProjectMetadata = readDotProject(rootPath, projectName);
		String iamUl = baseProjectMetadata.getIamUrl();
		if (StrUtil.isEmpty(iamUl)) {
			iamUl = globalProperties.getIam().getUrl();
		}
		return URI.create(iamUl);
	}

	/**
	 * 修改场景单元内子集的名字
	 *
	 * @param rootPath      根路径
	 * @param projectName   项目名字
	 * @param sceneCode     场景code
	 * @param sceneUnitCode 场景单元code
	 * @param code          页面或页面逻辑流的code
	 * @param name          修改后的名字
	 */
	public static void updUnitSourceFlow(String rootPath, String projectName, String sceneCode, String sceneUnitCode,
			String code, String name) {
		Path path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneUnitCode,
				sceneUnitCode + Constants.SUFFIX_UNIT_INFO);
		SceneUnitMetadata sceneUnitMetadata = FileUtil.readJsonToBean(path, SceneUnitMetadata.class);
		Optional.ofNullable(sceneUnitMetadata.getSource().getFlow().getChildren()).orElse(new ArrayList<>()).stream()
				.filter(flowChildren -> flowChildren.getId().equals(code)).forEach(flowChildren -> {
					flowChildren.setAsName(name);
					flowChildren.setLabel(name);
				});
		FileUtil.writeString(sceneUnitMetadata, path);
	}

	/**
	 * 修改场景内子集的名字
	 *
	 * @param rootPath    根目录
	 * @param projectName 项目名
	 * @param sceneCode   场景code
	 * @param code        场景单元的code
	 * @param name        修改后的名字
	 */
	public static void updSceneBizFlow(String rootPath, String projectName, String sceneCode, String code,
			String name) {
		if (StrUtil.isEmpty(sceneCode) || !sceneCode.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
			return;
		}
		Path path = Paths.get(rootPath, projectName, ProjectConstants.FACTORY_SCENE_PARENT_FOLDER, sceneCode,
				sceneCode + Constants.SUFFIX_SCEN_INFO);
		if (!FileUtil.exist(path.toFile())) {
			return;
		}
		SceneMetadata sceneMetadata = FileUtil.readJsonToBean(path, SceneMetadata.class);
		// TODO 恢复场景单元重命名
//		Optional.ofNullable(sceneMetadata.getSource().getBizFlow().getNodes()).ifPresent(nodes -> {
//			nodes.entrySet().stream().filter(entry -> entry.getKey().equals(code)).forEach(entry -> {
//				SceneFlowMetadata.Node node = entry.getValue();
//				node.setName(name);
//				entry.setValue(node);
//			});
//			// 将修改后的节点集合重新放回 Optional 对象中
//			sceneMetadata.getSource().getBizFlow().setNodes(nodes);
//		});
		FileUtil.writeString(sceneMetadata, path);
	}

	/**
	 * 修改汉语名称
	 *
	 * @param path 文件地址
	 * @param name 改后的名字
	 */
	public static void rename(String rootPath, String projectName, String code, Path path, String name) {
		String content = FileUtil.readUtf8String(path.toFile());
		if (code.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
			// 场景
			SceneMetadata sceneMetadata = JSON.parseObject(content, SceneMetadata.class);
			// 重命名
			sceneMetadata.getMeta().setName(name);
			content = JSONUtil.toJsonStr(sceneMetadata);
		} else if (code.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
			// 场景单元
			SceneUnitMetadata sceneUnitMetadata = JSON.parseObject(content, SceneUnitMetadata.class);
			// 重命名
			sceneUnitMetadata.getMeta().setName(name);
			content = JSONUtil.toJsonStr(sceneUnitMetadata);
		} else if (code.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
			// 场景单元
			PageMetadata pageMetadata = JSON.parseObject(content, PageMetadata.class);
			// 重命名
			pageMetadata.getMeta().setName(name);
			content = JSONUtil.toJsonStr(pageMetadata);
		} else if (code.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)) {
			// 场景单元
			PageFlowMetadata pageFlowMetadata = JSON.parseObject(content, PageFlowMetadata.class);
			// 重命名
			pageFlowMetadata.getMeta().setName(name);
			content = JSONUtil.toJsonStr(pageFlowMetadata);
		} else if (code.startsWith(Constants.PRO_FACTORY_PROCESS_CODE_PREFIX_PFR)) {
			// 工厂业务模型
			FactoryProcessMetadata metadata = JSON.parseObject(content, FactoryProcessMetadata.class);
			// 重命名
			metadata.getMeta().setName(name);
			content = JSONUtil.toJsonStr(metadata);
		} else if (code.startsWith(Constants.PRO_FACTORY_CODE_PREFIX_PROF)) {
			// 工厂模型
			FactoryMetadata metadata = JSON.parseObject(content, FactoryMetadata.class);
			// 重命名
			metadata.getMeta().setName(name);
			content = JSONUtil.toJsonStr(metadata);
		} else if (code.startsWith(Constants.PROFESSIONAL_CODE_PREFIX_PRO)) {
			// 专业模型
			SpecializedMetadata metadata = JSON.parseObject(content, SpecializedMetadata.class);
			// 重命名
			metadata.getMeta().setName(name);
			content = JSONUtil.toJsonStr(metadata);
		} else if (code.startsWith(Constants.PRO_FACTORY_VIEW_CODE_PREFIX_PFR)) {
			// 工厂视图
			FactoryViewMetadata metadata = JSON.parseObject(content, FactoryViewMetadata.class);
			// 重命名
			metadata.getMeta().setName(name);
			content = JSONUtil.toJsonStr(metadata);
		} else if (code.startsWith(Constants.PRO_FACTORY_MODEL_CODE_PREFIX_PFR)) {
			// 工厂模型
			FactoryModelMetadata metadata = JSON.parseObject(content, FactoryModelMetadata.class);
			// 重命名
			metadata.getMeta().setName(name);
			content = JSONUtil.toJsonStr(metadata);
		} else if (code.startsWith(Constants.PRO_ENTERPRISE_VIEW_CODE_PREFIX_PFR)) {
			// 企业运营管控视图
			EnterpriseViewMetadata metadata = JSON.parseObject(content, EnterpriseViewMetadata.class);
			// 重命名
			metadata.getMeta().setName(name);
			content = JSONUtil.toJsonStr(metadata);
		} else if (code.startsWith(Constants.DATA_MODEL_PREFIX_DM)) {
			// 企业运营管控视图
			DataModelMetadata metadata = JSON.parseObject(content, DataModelMetadata.class);
			// 重命名
			metadata.getMeta().setName(name);
			content = JSONUtil.toJsonStr(metadata);
		}
		// 回写文件
		FileUtil.writeString(content, path);
		// 修改oml文件
		OmlUtil.rename(rootPath, projectName, code, name);
	}

	public static final String getUnitCodeByType(String rootPath, String projectName, String type, String code) {
		if (StrUtil.isEmpty(type) || StrUtil.isEmpty(code)) {
			return "";
		}
		Map<String, Reference> reference = OmlUtil.readOml(rootPath, projectName).getReference();
		switch (type) {

		case ProjectConstants.PAGE: {
			return OmlUtil.findBelong(reference, code);
		}
		case ProjectConstants.PAGE_FLOW: {
			String pageCode = OmlUtil.findBelong(reference, code);
			return OmlUtil.findBelong(reference, pageCode);
		}
		default:
			throw new IllegalArgumentException("Unexpected value: " + type);
		}
	}

	/**
	 * 获取传入节点及其所有子节点
	 * 
	 * @param code
	 * @param ref
	 * @return
	 */
	public static List<TreeViewDto> buildChildrenNode(String code, Map<String, OmlMetadata.Reference> ref) {
        return ref.entrySet().parallelStream().filter(entry -> {
            String belong = entry.getValue().getBelong();
            return code.equals(belong);
        }).map(entry -> {
            String key = entry.getKey();
            Reference value = entry.getValue();
            TreeViewDto treeViewDto = new TreeViewDto();
            treeViewDto.setCode(key);
            treeViewDto.setName(value.getName());
            treeViewDto.addAttachment(ProjectConstants.CREATE_TIME, value.getCreateTime());
            treeViewDto.setChildren(buildChildrenNode(key, ref));
            return treeViewDto;
        }).collect(Collectors.toList());
	}

	/**
	 * 删除场景在父级中的引用
	 * @param frontWork
	 * @param frontName
	 * @param code
	 */
	public static void removeSceneBelongReference(String frontWork, String frontName, String code) {
		// 删除工厂业务流程中的引用
		removeFactoryProcessTaskNode(frontWork, frontName, code);
	}

	/**
	 * 删除工厂业务流程中的任务节点
	 * @param frontWork
	 * @param frontName
	 * @param sceneCode
	 */
	private static void removeFactoryProcessTaskNode(String frontWork, String frontName, String sceneCode) {
		// 找到全部工厂流程
		List<OmlMetadata.Reference> references = OmlUtil.findReferencesStartsWith(frontWork, frontName, Constants.PRO_FACTORY_PROCESS_CODE_PREFIX_PFR);
		for (OmlMetadata.Reference reference : references) {
			File file = Paths.get(PathFactory.getProjectFactoryProcessInfoPath(frontWork, frontName, reference.getBelong(), reference.getCode())).toFile();
			if (!file.exists()) {
				continue;
			}
			FactoryProcessMetadata metadata = FileUtil.readJsonToBean(file, FactoryProcessMetadata.class);
			if (Objects.isNull(metadata) || Objects.isNull(metadata.getSource()) || Objects.isNull(metadata.getSource().getFlow())) {
				continue;
			}
			Object o = metadata.getSource().getFlow().get("cells");
			if (Objects.isNull(o) || !(o instanceof List)) {
				continue;
			}
			List<Map<String, Object>> list = (List) o;
			Iterator<Map<String, Object>> iterator = list.iterator();
			// 记录删除掉的节点的id
			List<String> removeIds = new ArrayList<>();
			while (iterator.hasNext()) {
				Map<String, Object> map = iterator.next();
				String shape = map.get("shape").toString();
				// task-node表示为有个节点
				if (!"task-node".equals(shape)) {
					continue;
				}
				if (Objects.isNull(map.get("data")) || !(map.get("data") instanceof Map)) {
					continue;
				}
				Map<String, Object> data = (Map<String, Object>) map.get("data");
				// 如果该节点的code和当前场景一致，则删除该节点
				if (sceneCode.equals(data.get("sceneCode"))) {
					iterator.remove();
					removeIds.add(map.get("id").toString());
				}
			}
			// 删除与节点的连线
			iterator = list.iterator();
			while (iterator.hasNext()) {
				Map<String, Object> map = iterator.next();
				String shape = map.get("shape").toString();
				// 是否为线
				if (!"edge".equals(shape)) {
					continue;
				}
				// 判断该节点的source和target是否在删除的节点中
				if (Objects.isNull(map.get("source")) || !(map.get("source") instanceof Map)) {
					continue;
				}
				Map<String, Object> source = (Map<String, Object>) map.get("source");
				if (removeIds.contains(source.get("cell").toString())) {
					iterator.remove();
					continue;
				}
				if (Objects.isNull(map.get("target")) || !(map.get("target") instanceof Map)) {
					continue;
				}
				Map<String, Object> target = (Map<String, Object>) map.get("target");
				if (removeIds.contains(target.get("cell").toString())) {
					iterator.remove();
				}
			}
			FileUtil.writeString(JSON.toJSONString(metadata), file);
		}
	}

	/**
	 * 找到其上一级，在上一级的结构图中加入该页面节点
	 * @param rootPath
	 * @param projectName
	 * @param addDto
	 */
	public static void addSceneUnitPageNode(String rootPath, String projectName, AddDto addDto) {
		String parentCode = addDto.getParentCode();
		if (parentCode.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
			// 读场景单元的info文件
			String infoPathStr = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, parentCode);
			SceneUnitMetadata metadata = FileUtil.readJsonToBean(new File(infoPathStr), SceneUnitMetadata.class);
			addPageChildren(addDto, metadata);
			// 回写文件
			FileUtil.writeString(JSON.toJSONString(metadata), infoPathStr);
		}
	}

	/**
	 * 添加一个节点
	 * @param addDto
	 * @param metadata
	 */
	@NotNull
	private static void addPageChildren(AddDto addDto, SceneUnitMetadata metadata) {
		List<SceneUnitMetadata.FlowChildren> children = metadata.getSource().getFlow().getChildren();
		if (Objects.isNull(children)) {
			children = new ArrayList<>();
		}
		SceneUnitMetadata.FlowChildren flowChildren = new SceneUnitMetadata.FlowChildren();
		flowChildren.setId(addDto.getCode());
		flowChildren.setHeight(140);
		flowChildren.setWidth(160);
		flowChildren.setLabel(addDto.getName());
		flowChildren.setAsName(addDto.getName());
		flowChildren.setShape("page");
		children.add(flowChildren);
		metadata.getSource().getFlow().setChildren(children);
	}

	/**
	 * 删除页面则删除父级中的结构图中的节点
	 * @param rootPath
	 * @param projectName
	 * @param sceneUnitCode 父级场景单元code
	 * @param code
	 */
	public static void delSceneUnitNode(String rootPath, String projectName, String sceneUnitCode, String code) {
		if (sceneUnitCode.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
			// 读场景单元的info文件
			String infoPathStr = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, sceneUnitCode);
			SceneUnitMetadata metadata = FileUtil.readJsonToBean(new File(infoPathStr), SceneUnitMetadata.class);
			List<SceneUnitMetadata.FlowChildren> children = metadata.getSource().getFlow().getChildren();
			if (Objects.isNull(children)) {
				return;
			}
			// 删除节点
			children.removeIf(flowChildren -> code.equals(flowChildren.getId()));
			// 删除连线
			List<SceneUnitMetadata.Edge> edges = metadata.getSource().getFlow().getEdges();
			if (Objects.isNull(edges)) {
				FileUtil.writeString(JSON.toJSONString(metadata), infoPathStr);
				return;
			}
			edges.removeIf(edge -> code.equals(edge.getSource()) || code.equals(edge.getTarget()));
			FileUtil.writeString(JSON.toJSONString(metadata), infoPathStr);
		}
	}
	/**
	 * 批量删除页面则删除父级中的结构图中的节点
	 * @param rootPath
	 * @param projectName
	 * @param sceneUnitCode 父级场景单元code
	 * @param codes
	 */
	public static void delSceneUnitNode(String rootPath, String projectName, String sceneUnitCode, List<String> codes) {
		if (sceneUnitCode.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
			// 读场景单元的info文件
			String infoPathStr = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, sceneUnitCode);
			SceneUnitMetadata metadata = FileUtil.readJsonToBean(new File(infoPathStr), SceneUnitMetadata.class);
			List<SceneUnitMetadata.FlowChildren> children = metadata.getSource().getFlow().getChildren();
			if (Objects.isNull(children)) {
				return;
			}
			// 删除节点
			children.removeIf(flowChildren -> codes.contains(flowChildren.getId()));
			// 删除连线
			List<SceneUnitMetadata.Edge> edges = metadata.getSource().getFlow().getEdges();
			if (Objects.isNull(edges)) {
				FileUtil.writeString(JSON.toJSONString(metadata), infoPathStr);
				return;
			}
			edges.removeIf(edge -> codes.contains(edge.getSource()) || codes.contains(edge.getTarget()));
			FileUtil.writeString(JSON.toJSONString(metadata), infoPathStr);
		}
	}

	public static void renameSceneUnitNode(String rootPath, String projectName, String sceneUnitCode, String code, String name) {
		if (sceneUnitCode.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
			// 读场景单元的info文件
			String infoPathStr = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, sceneUnitCode);
			SceneUnitMetadata metadata = FileUtil.readJsonToBean(new File(infoPathStr), SceneUnitMetadata.class);
			List<SceneUnitMetadata.FlowChildren> children = metadata.getSource().getFlow().getChildren();
			if (Objects.isNull(children)) {
				return;
			}
			// 找到对应节点修改名称
			for (SceneUnitMetadata.FlowChildren child : children) {
				if (child.getId().equals(code)) {
					child.setAsName(name);
					child.setLabel(name);
				}
			}
			FileUtil.writeString(JSON.toJSONString(metadata), infoPathStr);
		}
	}

	/**
	 * 将页面逻辑流写到场景单元的结构图中
	 * @param rootPath
	 * @param projectName
	 * @param addDto
	 * @param unitCode
	 */
	public static void addSceneUnitPageFlowNode(String rootPath, String projectName, AddDto addDto, String unitCode) {
		if (unitCode.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
			String infoPathStr = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, unitCode);
			// 读取场景单元内容
			SceneUnitMetadata metadata = FileUtil.readJsonToBean(new File(infoPathStr), SceneUnitMetadata.class);
			if (Objects.isNull(metadata)) {
				return;
			}
			List<SceneUnitMetadata.FlowChildren> children = metadata.getSource().getFlow().getChildren();
			if (Objects.isNull(children)) {
				return;
			}
			// 添加节点
			SceneUnitMetadata.FlowChildren flowChildren = new SceneUnitMetadata.FlowChildren();
			flowChildren.setId(addDto.getCode());
			flowChildren.setHeight(32);
			flowChildren.setWidth(180);
			flowChildren.setLabel(addDto.getName());
			flowChildren.setAsName(addDto.getName());
			flowChildren.setShape("page-flow");
			children.add(flowChildren);
			// 添加连线
			List<SceneUnitMetadata.Edge> edges = metadata.getSource().getFlow().getEdges();
			if (Objects.isNull(edges)) {
				edges = new ArrayList<>();
			}
			SceneUnitMetadata.Edge edge = new SceneUnitMetadata.Edge();
			edge.setSource(addDto.getParentCode());
			edge.setTarget(addDto.getCode());
			edge.setShape("bpmn-edge");
			edge.setId(addDto.getParentCode() + "_" + addDto.getCode());
			edge.setContainer("n0");
			edges.add(edge);
			metadata.getSource().getFlow().setEdges(edges);
			metadata.getSource().getFlow().setChildren(children);
			// 回写文件
			FileUtil.writeString(JSON.toJSONString(metadata), infoPathStr);
		}
	}

	/**
	 * 删除场景状态图中的单元节点
	 * @param rootPath
	 * @param projectName
	 * @param sceneCode
	 * @param code
	 */
	public static void delSceneNode(String rootPath, String projectName, String sceneCode, String code) {
		if (code.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY) && sceneCode.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
			// 获取场景信息
			String infoPathStr = PathFactory.getProjectSceneInfoPath(rootPath, projectName, sceneCode);
			if (!FileUtil.exist(infoPathStr)) {
				return;
			}
			SceneMetadata metadata = FileUtil.readJsonToBean(new File(infoPathStr), SceneMetadata.class);
			SceneMetadata.Source source = Optional.ofNullable(metadata.getSource()).orElse(new SceneMetadata.Source());
			//场景状态图
			SceneFlowMetadata flow = source.getFlow();
			if (Objects.isNull(flow) || Objects.isNull(flow.getNodes()) || Objects.isNull(flow.getLines())) {
				return;
			}
			Iterator<Map.Entry<String, SceneFlowMetadata.Node>> iterator = flow.getNodes().entrySet().iterator();
			List<String> removeIds = new ArrayList<>();
			// 删除场景状态图中code为转入的节点的节点
			while (iterator.hasNext()) {
				Map.Entry<String, SceneFlowMetadata.Node> entry = iterator.next();
				if (code.equals(entry.getValue().getData().getCode())) {
					iterator.remove();
					removeIds.add(entry.getKey());
				}
			}
			// 删除场景状态图中与被删除节点相连的线
            flow.getLines().entrySet().removeIf(entry -> removeIds.contains(entry.getValue().getFrom().getCell()) || removeIds.contains(entry.getValue().getTo().getCell()));
			metadata.setSource(source);
			FileUtil.writeString(JSON.toJSONString(metadata), infoPathStr);
		}
	}

	/**
	 * 修改场景的状态图中的节点名称
	 * @param rootPath
	 * @param projectName
	 * @param sceneCode
	 * @param code
	 * @param name
	 */
	public static void renameSceneNode(String rootPath, String projectName, String sceneCode, String code, String name) {
		if (code.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY) && sceneCode.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
			// 获取场景信息
			String infoPathStr = PathFactory.getProjectSceneInfoPath(rootPath, projectName, sceneCode);
			if (!FileUtil.exist(infoPathStr)) {
				return;
			}
			SceneMetadata metadata = FileUtil.readJsonToBean(new File(infoPathStr), SceneMetadata.class);
			SceneMetadata.Source source = Optional.ofNullable(metadata.getSource()).orElse(new SceneMetadata.Source());
			//场景状态图
			SceneFlowMetadata flow = source.getFlow();
			if (Objects.isNull(flow) || Objects.isNull(flow.getNodes()) || Objects.isNull(flow.getLines())) {
				return;
			}
			// 修改场景状态图中code为code的节点名称
			source.getFlow().getNodes().forEach((key, node) -> {
				if (code.equals(node.getData().getCode())) {
					node.getData().setName(name);
				}
			});
			metadata.setSource(source);
			FileUtil.writeString(JSON.toJSONString(metadata), infoPathStr);
		}
	}

    public static void addSceneNode(String rootPath, String projectName, String sceneCode, String code, String name) {
        if (!code.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY) || !sceneCode.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
            return;
        }
        // 获取场景信息
        String infoPathStr = PathFactory.getProjectSceneInfoPath(rootPath, projectName, sceneCode);
        if (!FileUtil.exist(infoPathStr)) {
            return;
        }
        SceneMetadata metadata = FileUtil.readJsonToBean(new File(infoPathStr), SceneMetadata.class);
        SceneMetadata.Source source = Optional.ofNullable(metadata.getSource()).orElse(new SceneMetadata.Source());
        //场景状态图
        SceneFlowMetadata flow = source.getFlow();
        if (Objects.isNull(flow)) {
            flow = new SceneFlowMetadata();
        }
        if (Objects.isNull(flow.getNodes())) {
            flow.setNodes(new HashMap<>());
        }
		if (Objects.isNull(flow.getLines())) {
			flow.setLines(new HashMap<>());
		}
        boolean empty = flow.getNodes().values().stream().anyMatch(item -> Objects.nonNull(item.getData()) && code.equals(item.getData().getCode()));
        if (empty) {
            // 存在则重命名即可
            renameSceneNode(rootPath, projectName, sceneCode, code, name);
            return;
        }
        // 添加节点
        SceneFlowMetadata.Node node = new SceneFlowMetadata.Node();
        node.setNodeType("unit-node");
        // 坐标怎么生成
        SceneFlowMetadata.Position position = new SceneFlowMetadata.Position();
        // 随机0 - 890为x
        position.setX(RandomUtil.randomInt(0, 890));
        // 随机0 - 190为Y
        position.setY(RandomUtil.randomInt(0, 190));
        node.setPosition(position);
        // 参数
        SceneFlowMetadata.Parameter parameter = new SceneFlowMetadata.Parameter();
        parameter.setCode(code);
        parameter.setName(name);
        parameter.setContextMenu(Map.of("open", false, "align", Map.of()));
        node.setData(parameter);
        flow.getNodes().put(UUID.fastUUID().toString(), node);
        metadata.setSource(source);
        FileUtil.writeString(JSON.toJSONString(metadata), infoPathStr);
    }
	/**
     * 场景压缩
     *
     * @param temp
     * @param projectName
     * @param code
     * @param mainBizDomain
     * @param type
     * @return
     */
	public static File sceneUnitZipFile(File temp, String projectName, String code, String rootPath, PmApi pmApi, String mainBizDomain, String type) {
        Set<String> codeSet = new HashSet<>();
        SceneUnitMetadata metadata = copyUnitToTarget(rootPath, projectName, code, temp, pmApi, mainBizDomain, codeSet);
        // 如果type 是重构候选模板则重新设置其后缀
        if ("reconstitutionTemplate".equals(type)) {
            File unitFile = Paths.get(temp.getAbsolutePath(), code + Constants.SUFFIX_UNIT_INFO).toFile();
            // 重命名文件
            FileUtil.rename(unitFile, code + Constants.SUFFIX_RECON_TEMPLATE_INFO, true);
        }
        if (Objects.isNull(metadata)) {
            return ZipUtil.zip(temp);
        }
        // copy页面逻辑流中引用的页面和逻辑流
        copyPageFlowPageRef(rootPath, projectName, code, temp, codeSet,
                metadata.getReference().getMainBizDomain(), metadata.getReference().getMainBizDomainType());
        copyPageFlowRef(rootPath, projectName, code, temp, codeSet,
                metadata.getReference().getMainBizDomain(), metadata.getReference().getMainBizDomainType());
		return ZipUtil.zip(temp);
	}

    /**
     * copy页面逻辑流引用的页面逻辑流
     * @param rootPath
     * @param projectName
     * @param unitCode
     * @param temp
     * @param codeSet
     */
    public static void copyPageFlowRef(String rootPath, String projectName, String unitCode, File temp,
                                       Set<String> codeSet, String mainBizDomain, String domainType) {
        // 找全部页面逻辑流
        List<PageFlowMetadata> list = findPageFlowInDir(temp.getAbsolutePath());
        OmlMetadata omlMetadata = OmlUtil.readOml(PathFactory.getProjectWorkPath(rootPath, projectName), StringFactory.getProjectFrontName(projectName));

        boolean flag = false;
        for (PageFlowMetadata pageFlowMetadata : list) {
            if (Objects.isNull(pageFlowMetadata.getSource()) || Objects.isNull(pageFlowMetadata.getSource().getPageFlows())) {
                continue;
            }
            List<PageFlowMetadata.RefFlow> pageFlows = pageFlowMetadata.getSource().getPageFlows();
            String belong = pageFlowMetadata.getReference().getBelong();
            for (PageFlowMetadata.RefFlow pageFlow : pageFlows) {
                // 之前写过就不重新写了
                if (codeSet.contains(pageFlow.getPflow())) {
                    continue;
                }
                flag = true;
                codeSet.add(pageFlow.getPflow());
                copyPageFlowToTmp(omlMetadata, pageFlow.getPflow(), belong, rootPath, projectName, temp.getAbsolutePath(), mainBizDomain, domainType, codeSet);
            }
        }
        // 有新增的页面逻辑流则需要重新扫描页面和逻辑流
        if (flag) {
            copyPageFlowPageRef(rootPath, projectName, unitCode, temp, codeSet, mainBizDomain, domainType);
            copyPageFlowRef(rootPath, projectName, unitCode, temp, codeSet, mainBizDomain, domainType);
        }
    }

    /**
     * 找指定目录下的全部页面逻辑流
     * @return
     */
    public static List<PageFlowMetadata> findPageFlowInDir(String dir) {
        if (!FileUtil.exist(dir)) {
            return Collections.emptyList();
        }
        List<PageFlowMetadata> pageFlowList = new ArrayList<>();
        for (File file : FileUtil.ls(dir)) {
            if (file.isDirectory()) {
                pageFlowList.addAll(findPageFlowInDir(file.getAbsolutePath()));
            }
            String name = file.getName();
            if (!name.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)) {
                continue;
            }
            try {
                PageFlowMetadata metadata = FileUtil.readJsonToBean(file, PageFlowMetadata.class);
                pageFlowList.add(metadata);
            }catch (Exception e) {
                log.error("读取[{}]文件失败", file.getAbsolutePath(), e);
            }
        }
        return pageFlowList;
    }


    /**
     * copy页面逻辑流中引用的页面
     * @param rootPath
     * @param projectName
     * @param unitCode
     * @param temp
     * @param codeSet
     */
    public static void copyPageFlowPageRef(String rootPath, String projectName, String unitCode, File temp,
                                           Set<String> codeSet, String mainBizDomain, String domainType) {
        // 找全部页面逻辑流
        List<PageFlowMetadata> list = findPageFlowInDir(temp.getAbsolutePath());
        OmlMetadata omlMetadata = OmlUtil.readOml(PathFactory.getProjectWorkPath(rootPath, projectName), StringFactory.getProjectFrontName(projectName));

        boolean flag = false;
        for (PageFlowMetadata pageFlowMetadata : list) {
            if (Objects.isNull(pageFlowMetadata.getReference()) || Objects.isNull(pageFlowMetadata.getReference().getRefPages())) {
                continue;
            }
            Set<String> refPages = pageFlowMetadata.getReference().getRefPages();
            for (String pageCode : refPages) {
                // 之前写过就不重新写了
                if (codeSet.contains(pageCode)) {
                    continue;
                }
                flag = true;
                copyPageToTmp(rootPath, projectName, unitCode, pageCode, temp.getAbsolutePath(), omlMetadata, mainBizDomain, domainType, codeSet);
            }
        }
        // 有新的逻辑流就需要重新扫描一次逻辑流
        if (flag) {
            copyPageFlowRef(rootPath, projectName, unitCode, temp, codeSet, mainBizDomain, domainType);
        }
    }


    public static SceneUnitMetadata copyUnitToTarget(String rootPath, String projectName, String code, File temp,
                                                     PmApi pmApi, String mainBizDomain, Set<String> codeSet) {
        // 场景单元的目录
        String tmpPath = PathFactory.getProjectSceneUnitTmpPath(rootPath, projectName, code);
        FileUtil.mkdir(tmpPath);
        try {
            // copy场景单元的info文件
            SceneUnitMetadata metadata = copyUnitInfo(rootPath, projectName, code, tmpPath);
            codeSet.add(code);
            if (Objects.isNull(metadata)) {
                return null;
            }
            if (StrUtil.isNotBlank(mainBizDomain)) {
                metadata.getReference().setMainBizDomain(mainBizDomain);
            }
            // copy场景单元下的页面
            copySceneUnitPageToTmp(projectName, code, rootPath, metadata, codeSet);
            // copy场景单元下的数据模型文件
            copySceneUnitDataModelToTmp(projectName, code, rootPath, metadata, codeSet);
            // copy场景单元下的服务装配文件
            copySceneUnitAssembleToTmp(projectName, code, rootPath, metadata, codeSet);
            // copy场景单元下的作业流文件
            copySceneUnitTaskToTmp(projectName, code, rootPath, pmApi, metadata, codeSet);
            FileUtil.copy(FileUtil.ls(tmpPath), temp);
            return metadata;
        }catch (Exception e) {
            log.error("场景单元压缩失败", e);
            throw new DasException("场景单元压缩失败，原因：" + e.getMessage());
        }finally {
            FileUtil.del(tmpPath);
        }
    }

    private static SceneUnitMetadata copyUnitInfo(String rootPath, String projectName, String code, String tmpPath) {
        String unitInfoPath = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, code);
        if (!FileUtil.exist(unitInfoPath)) {
            return null;
        }
        SceneUnitMetadata metadata = FileUtil.readJsonToBean(Paths.get(unitInfoPath), SceneUnitMetadata.class);
        String scene = metadata.getReference().getBelong();
        String infoPath = PathFactory.getProjectSceneInfoPath(rootPath, projectName, scene);
        SceneMetadata sceneMetadata = FileUtil.readJsonToBean(new File(infoPath), SceneMetadata.class);
        // 如果场景单元的业务域不是空则就用场景单元的
        if (StrUtil.isBlank(metadata.getReference().getMainBizDomain())) {
            metadata.getReference().setMainBizDomain(sceneMetadata.getReference().getMainBizDomain());
        }
        metadata.getReference().setMainBizDomainType(sceneMetadata.getReference().getMainBizDomainType());
        // 校验引用的数据模型是否存在
        if (Objects.nonNull(metadata.getReference()) && Objects.nonNull(metadata.getReference().getDataModels())) {
            // 不存在的过滤掉
            List<String> list = metadata.getReference().getDataModels().stream().filter(dataModel -> {
                String modelInfoPath = PathFactory.getProjectDataModelInfoPath(rootPath, projectName, dataModel);
                return FileUtil.exist(modelInfoPath);
            }).collect(Collectors.toList());
            metadata.getReference().setDataModels(list);
        }
        FileUtil.writeString(metadata, Paths.get(tmpPath, code + Constants.SUFFIX_UNIT_INFO));
        return metadata;
    }

    /**
     * copy场景单元下的作业流到临时路径下
     *
     * @param projectName
     * @param code
     * @param metadata
     */
	public static void copySceneUnitTaskToTmp(String projectName, String code, String rootPath, PmApi pmApi, SceneUnitMetadata metadata, Set<String> codeSet) throws IOException {
		// 存放路径
		String tmpPath = PathFactory.getProjectSceneUnitTaskTmpPath(rootPath, projectName, code);
		// 从pm中获取到该场景单元下的作业流
		ResponseEntity<PmResponse> response = pmApi.getDefinitionByType(code);
		PmResponse body = response.getBody();
		if (Objects.isNull(body) || body.getStatus() != 1) {
			throw new DasException("获取作业流信息失败，原因：" + body.getMsg());
		}
		List<ProcessDefinitionDto> dtos = JSON.parseArray(JSON.toJSONString(body.getData()),
				ProcessDefinitionDto.class);
		for (ProcessDefinitionDto dto : dtos) {
			copyPmToTarget(pmApi, dto, code, tmpPath, metadata.getReference().getMainBizDomain(),
                    metadata.getReference().getMainBizDomainType(), codeSet);
		}
	}

	public static void copyPmToTarget(PmApi pmApi, ProcessDefinitionDto dto, String code, String tmpPath,
                                      String domainCode, String domainType, Set<String> codeSet) throws IOException {
        if (codeSet.contains(dto.getId())) {
            return;
        }
        codeSet.add(dto.getId());
		// 下载作业流的配置
		Resource resource = pmApi.downloadDefinition(dto.getId());
		PmMetadata metadata = new PmMetadata();
		BaseMetadata.Meta meta = new BaseMetadata.Meta();
		meta.setCode(dto.getId());
		meta.setName(dto.getName());
		meta.setVersion(dto.getVersion().toString());
		metadata.setMeta(meta);
		PmMetadata.Source source = new PmMetadata.Source();
		source.setContent(resource.getContentAsString(StandardCharsets.UTF_8));
		metadata.setSource(source);
		PmMetadata.Reference reference = new PmMetadata.Reference();
		reference.setBelong(code);
        reference.setMainBizDomain(domainCode);
        reference.setMainBizDomainType(domainType);
		metadata.setReference(reference);
		// 保存到临时路径
		FileUtil.writeString(metadata, new File(tmpPath + dto.getId() + Constants.SUFFIX_PM_JSON));
	}

	/**
     * copy场景单元下的服务装配到临时路径下
     *
     * @param projectName
     * @param code
     * @param metadata
     */
	public static void copySceneUnitAssembleToTmp(String projectName, String code, String rootPath, SceneUnitMetadata metadata, Set<String> codeSet) {
		// 存放路径
		String tmpPath = PathFactory.getProjectSceneUnitAssembleTmpPath(rootPath, projectName, code);
		// 场景单元路径
		String unitPath = PathFactory.getProjectSceneUnitPath(rootPath, projectName, code);
		// 遍历场景单元下的页面
		for (File file : FileUtil.ls(unitPath)) {
			// 不是目录则跳过
			if (!file.isDirectory()) {
				continue;
			}
			// 目录名称是否为SA开头
			if (!file.getName().startsWith(Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA)) {
				// 不是代表不是页面
				continue;
			}
			// copy到临时目录下
            String assembleCode = file.getName();
            if (codeSet.contains(assembleCode)) {
                continue;
            }
            codeSet.add(assembleCode);
            String infoPath = PathFactory.getProjectSceneUnitAssembleInfoPath(rootPath, projectName, code, assembleCode);
            ServiceAssembleMetadata assembleMetadata = FileUtil.readJsonToBean(new File(infoPath), ServiceAssembleMetadata.class);
            assembleMetadata.getReference().setBelong(code);
            assembleMetadata.getReference().setMainBizDomain(metadata.getReference().getMainBizDomain());
            assembleMetadata.getReference().setMainBizDomainType(metadata.getReference().getMainBizDomainType());
            FileUtil.writeString(assembleMetadata, Paths.get(tmpPath, assembleCode + Constants.SUFFIX_SA_INFO));
		}
	}

	/**
     * copy场景单元下的数据模型文件
     *
     * @param projectName
     * @param code
     * @param metadata
     */
	public static void copySceneUnitDataModelToTmp(String projectName, String code, String rootPath, SceneUnitMetadata metadata, Set<String> codeSet) {
		// 存放路径
		String tmpPath = PathFactory.getProjectSceneUnitDataModelTmpPath(rootPath, projectName, code);
		// 读取场景单元的oml内容
		OmlMetadata omlMetadata = OmlUtil.readOml(PathFactory.getProjectWorkPath(rootPath, projectName), StringFactory.getProjectFrontName(projectName));
        Set<String> dataModels = new HashSet<>();
        if (Objects.nonNull(metadata.getReference()) && Objects.nonNull(metadata.getReference().getDataModels())) {
            dataModels.addAll(metadata.getReference().getDataModels());
        }
		// 遍历引用的数据模型
		copyDataModelToTarget(projectName, code, dataModels, tmpPath, rootPath, omlMetadata,
                metadata.getReference().getMainBizDomain(), metadata.getReference().getMainBizDomainType(), codeSet);
	}

	public static void copyDataModelToTarget(String projectName, String code, Collection<String> dataModels,
                                             String targetPath, String rootPath, OmlMetadata omlMetadata,
                                             String domainCode, String domainType, Set<String> codeSet) {
		for (String dataModel : dataModels) {
            if (codeSet.contains(dataModel)) {
                continue;
            }
            codeSet.add(dataModel);
			String dataModelTmp = targetPath + File.separator + dataModel + File.separator;
			// 创建目录
			FileUtil.mkdir(dataModelTmp);
			DataModelMetadata modelMetadata = FileUtil.readJsonToBean(new File(PathFactory.getProjectDataModelInfoPath(rootPath, projectName, dataModel)), DataModelMetadata.class);
			modelMetadata.getReference().setBelong(code);
            modelMetadata.getReference().setMainBizDomain(domainCode);
            modelMetadata.getReference().setMainBizDomainType(domainType);
			// copy数据模型到临时目录下
			FileUtil.writeString(modelMetadata, dataModelTmp + dataModel + Constants.SUFFIX_DM_INFO);
			// 找到该模型下的json
			List<String> child = OmlUtil.findChild(omlMetadata.getReference(), dataModel);
			for (String json : child) {
                if (codeSet.contains(json)) {
                    continue;
                }
                codeSet.add(json);
				// copy到临时目录下
				FileUtil.copy(PathFactory.getProjectDataModelJsonInfoPath(rootPath, projectName, json), dataModelTmp, true);
			}
		}
	}

    public static List<String> getPageFlowRefs(List<String> pageFlows, OmlMetadata omlMetadata) {
        return pageFlows.stream().flatMap(item -> {
            OmlMetadata.Reference reference = omlMetadata.getReference().get(item);
            Set<String> pageFlow = new HashSet<>(reference.getPageFlow());
            List<OmlMetadata.Reference> list = new ArrayList<>();
            list.add(reference);
            for (int i = 0; i < list.size(); i++) {
                OmlMetadata.Reference el = list.get(i);
                pageFlow.addAll(el.getPageFlow());
                for (String refCode : el.getPageFlow()) {
                    OmlMetadata.Reference ref = omlMetadata.getReference().get(refCode);
                    if (Objects.isNull(ref)) {
                        continue;
                    }
                    list.add(ref);
                }
            }
            return pageFlow.stream();
        }).toList();
    }

    public static void main(String[] args) {
//        OmlMetadata omlMetadata = OmlUtil.readOml("E:\\sx\\code\\mom-workspace\\mom_project_workspace\\demo", "demo-front");
//        getPageFlowRefs(List.of("PL"), omlMetadata);

        createFromDeviseProjectData("E:\\sx\\code\\mom-workspace\\mom_project_workspace", "test", "E:\\sx\\code\\mom-workspace\\mom_project_workspace\\tmp\\test");

    }

	/**
     * copy场景单元下的页面到临时路径下
     *
     * @param projectName
     * @param code
     * @param metadata
     */
	public static void copySceneUnitPageToTmp(String projectName, String code, String rootPath, SceneUnitMetadata metadata, Set<String> codeSet) {
		// 存放路径
		String tmpPath = PathFactory.getProjectSceneUnitPageTmpPath(rootPath, projectName, code);
        // 场景单元路径
        String unitPath = PathFactory.getProjectSceneUnitPath(rootPath, projectName, code);
        OmlMetadata omlMetadata = OmlUtil.readOml(PathFactory.getProjectWorkPath(rootPath, projectName), StringFactory.getProjectFrontName(projectName));
        // 遍历场景单元下的页面
        for (File file : FileUtil.ls(unitPath)) {
            // 不是目录则跳过
            if (!file.isDirectory()) {
                continue;
            }
            // 目录名称是否为PG开头
            if (!file.getName().startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
                // 不是代表不是页面
                continue;
            }
            // copy其下页面逻辑流的引用
            String pageCode = file.getName();
            copyPageToTmp(rootPath, projectName, code, pageCode, tmpPath, omlMetadata,
                    metadata.getReference().getMainBizDomain(), metadata.getReference().getMainBizDomainType(), codeSet);
        }
	}

    public static void copyPageToTmp(String rootPath, String projectName, String parentCode, String code, String tmpPath,
                                     OmlMetadata omlMetadata, String domainCode, String domainType, Set<String> codeSet) {
        // 解决循环依赖问题
        if (codeSet.contains(code)) {
            return;
        }
        codeSet.add(code);
        File pageTmpInfo = Paths.get(tmpPath, code + Constants.SUFFIX_PAGE_INFO).toFile();
        if (pageTmpInfo.exists()) {
            return;
        }
        Reference reference = OmlUtil.findReference(omlMetadata.getReference(), code);
        if (Objects.isNull(reference)) {
            return;
        }
        File file = new File(PathFactory.getWebProjectPageDirPath(rootPath, projectName, reference.getBelong(), code));
        String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, reference.getBelong(), code);
        PageMetadata pageMetadata = FileUtil.readJsonToBean(new File(pageInfoPath), PageMetadata.class);
        pageMetadata.getReference().setBelong(parentCode);
        pageMetadata.getReference().setMainBizDomain(domainCode);
        pageMetadata.getReference().setMainBizDomainType(domainType);
        FileUtil.writeString(pageMetadata, Paths.get(tmpPath, code, code + Constants.SUFFIX_PAGE_INFO));
        // copy其下页面逻辑流的引用
        String pageCode = file.getName();
        List<String> pageFlows = OmlUtil.findChildren(omlMetadata.getReference(), pageCode);
        pageFlows.addAll(getPageFlowRefs(pageFlows, omlMetadata));
        pageFlows.stream().distinct().forEach(item -> {
            copyPageFlowToTmp(omlMetadata, item, pageCode, rootPath, projectName, tmpPath, domainCode, domainType, codeSet);
        });
    }

    /**
     * copy页面逻辑流到指定的路径下
     * @param omlMetadata
     * @param pageFlowCode
     * @param pageCode
     * @param rootPath
     * @param projectName
     * @param tmpPath
     */
    public static void copyPageFlowToTmp(OmlMetadata omlMetadata, String pageFlowCode, String pageCode,
                                         String rootPath, String projectName, String tmpPath, String domainCode,
                                         String domainType, Set<String> codeSet) {
        if (codeSet.contains(pageFlowCode)) {
            return;
        }
        codeSet.add(pageFlowCode);
        OmlMetadata.Reference reference = omlMetadata.getReference().get(pageFlowCode);
        if (Objects.isNull(reference)) {
            return;
        }
        String flowPageCode = reference.getBelong();
        OmlMetadata.Reference pageReference = omlMetadata.getReference().get(flowPageCode);
        if (Objects.isNull(pageReference)) {
            return;
        }
        String flowUnitCode = pageReference.getBelong();
        String flowInfoPath = PathFactory.getWebProjectPageFlowInfoPath(rootPath, projectName, flowPageCode, pageFlowCode, flowUnitCode);
        PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(new File(flowInfoPath), PageFlowMetadata.class);
        pageFlowMetadata.getReference().setBelong(pageCode);
		pageFlowMetadata.getReference().setMainBizDomain(domainCode);
		pageFlowMetadata.getReference().setMainBizDomainType("");
        String content = JSON.toJSONString(pageFlowMetadata);
        // 解析逻辑流中的会调用的页面
        List<String> pageCodes = parsePageFlowInPageCode(content);
        pageCodes.remove(pageCode);
        pageFlowMetadata.getReference().setRefPages(new HashSet<>(pageCodes));
        FileUtil.writeString(pageFlowMetadata, Path.of(tmpPath, pageCode, pageFlowCode + Constants.SUFFIX_PFLO_INFO));
    }

    /**
     * 解析逻辑流中的会调用的页面
     * @return
     */
    public static List<String> parsePageFlowInPageCode(String content) {
        Pattern pattern = Pattern.compile("PG\\.[A-Z]{4}");
        Set<String> codes = new HashSet<>();
        Matcher matcher = pattern.matcher(content);
        while (matcher.find()) {
            codes.add(matcher.group());
        }
        return new ArrayList<>(codes);
    }

	/**
	 * 处理解压场景单元中的页面
	 *
	 * @param projectName
	 * @param unitCode
	 * @param rootPath
	 * @param metadata
	 */
	public static void copyTmpToSceneUnitPage(String projectName, String unitCode, String rootPath, SceneUnitMetadata metadata, Map<String, String> oldNewCodeMap) {
		// 存放临时页面的目录
		String tmpPath = PathFactory.getProjectSceneUnitPageTmpPath(rootPath, projectName, unitCode);
        copyTmpToSceneUnitPage(projectName, unitCode, rootPath, metadata, tmpPath, oldNewCodeMap);
	}
    public static void copyTmpToSceneUnitPage(String projectName, String unitCode, String rootPath, SceneUnitMetadata metadata, String tmpPath, Map<String, String> oldNewCodeMap) {
        // 存放临时页面的目录
        if (!FileUtil.exist(tmpPath)) {
            return;
        }
        for (File file : FileUtil.ls(tmpPath)) {
            //  不是目录则跳过 不是页面目录跳过
            if (!file.isDirectory() || !file.getName().startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
                continue;
            }
            // 目录的名称是页面的code
            String oldPageCode = file.getName();
            // 处理其页面
            copyTmpToPage(projectName, oldPageCode, rootPath, unitCode, file.getAbsolutePath(), oldNewCodeMap);
        }
        // 处理替换场景单元中结构图节点的id
//        replaceSceneUnitNode(metadata, oldNewCodeMap);
    }

    /**
     * 替换场景单元中结构图节点的id
     * @param metadata
     * @param oldNewCodeMap
     */
    public static void replaceSceneUnitNode(SceneUnitMetadata metadata, Map<String, String> oldNewCodeMap) {
		if (Objects.nonNull(metadata.getSource().getFlow()) && Objects.nonNull(metadata.getSource().getFlow().getChildren())) {
			for (SceneUnitMetadata.FlowChildren child : metadata.getSource().getFlow().getChildren()) {
				child.setId(oldNewCodeMap.get(child.getId()));
			}
		}
        if (Objects.nonNull(metadata.getSource().getFlow()) && Objects.nonNull(metadata.getSource().getFlow().getEdges())) {
			for (SceneUnitMetadata.Edge edge : metadata.getSource().getFlow().getEdges()) {
				edge.setSource(oldNewCodeMap.get(edge.getSource()));
				edge.setTarget(oldNewCodeMap.get(edge.getTarget()));
			}
		}
    }

    /**
	 * 拷贝页面
	 *
	 * @param projectName
	 * @param code
	 * @param rootPath
	 * @param parentCode
	 * @param oldFileDir
	 * @param oldNewCodeMap
	 */
	public static void copyTmpToPage(String projectName, String code, String rootPath, String parentCode,
									 String oldFileDir, Map<String, String> oldNewCodeMap) {
        MaterialCodeStrategy strategy = SpringContextUtils.getBean(ProjectConstants.PAGE, MaterialCodeStrategy.class);

        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		// 修改文件内容
		String pageInfoPath = oldFileDir + File.separator + code + Constants.SUFFIX_PAGE_INFO;
		PageMetadata pageMetadata = FileUtil.readJsonToBean(new File(pageInfoPath), PageMetadata.class);
		//获取新的页面code
		String newCode = strategy.getCode();
		pageMetadata.getMeta().setCode(newCode);
        pageMetadata.getReference().setBelong(parentCode);
		oldNewCodeMap.put(code, newCode);
		// 保存到oml中
        try {
            OmlUtil.add(workPath, frontName, newCode, pageMetadata.getMeta().getName(), parentCode);
        }catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
        ProjectUtil.delSceneUnitNode(rootPath, projectName, parentCode, code);
		// 添加到父级的结构图中
		AddDto addDto = AddDto.builder().projectName(projectName).name(pageMetadata.getMeta()
				.getName()).code(newCode).parentCode(parentCode).build();
		ProjectUtil.addSceneUnitPageNode(rootPath, projectName, addDto);
		// 保存页面逻辑流
		List<PageMetadata.Script> scripts = new ArrayList<>();
		for (File file : FileUtil.ls(oldFileDir)) {
			if (file.isFile() && file.getName().startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)) {
				String name = file.getName().replace(Constants.SUFFIX_PFLO_INFO, "");
				scripts.add(new PageMetadata.Script(name.replace(".", "_"), name));
			}
		}
		copyTmpToPageFlow(scripts, rootPath, projectName, newCode, parentCode,
				oldFileDir, oldNewCodeMap);
        String infoJson = ProjectUtil.replacementOldCode(JSON.toJSONString(pageMetadata), oldNewCodeMap);
		// 保存页面信息
		String infoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, parentCode, newCode);
		FileUtil.writeString(infoJson, infoPath);
		// 删除临时文件
		FileUtil.del(oldFileDir);
	}

    /**
	 * 拷贝页面逻辑流
	 *
	 * @param scripts
	 * @param rootPath
	 * @param projectName
	 * @param parentCode
	 * @param unitCode
	 * @param oldFileDir
	 * @param oldNewCodeMap
	 */
	public static void copyTmpToPageFlow(List<PageMetadata.Script> scripts, String rootPath, String projectName, String parentCode,
										 String unitCode, String oldFileDir, Map<String, String> oldNewCodeMap) {
        MaterialCodeStrategy pageFlowCodeStrategy = SpringContextUtils.getBean(ProjectConstants.PAGE_FLOW, MaterialCodeStrategy.class);

		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		for (PageMetadata.Script script : scripts) {
            String oldCode = script.getPath();
			// 获取到页面逻辑流的内容
			String flowInfoPath = oldFileDir + File.separator + script.getPath() + Constants.SUFFIX_PFLO_INFO;
			// 生成新的页面逻辑流code
			String flowCode = pageFlowCodeStrategy.getCode();
			oldNewCodeMap.put(script.getFunctionName(), flowCode.replace(".", "_"));
			oldNewCodeMap.put(script.getPath(), flowCode);
			// 修改script的信息
			String infoJson = ProjectUtil.replacementOldCode(FileUtil.readString(flowInfoPath), oldNewCodeMap);
			PageFlowMetadata flowMetadata = JSON.parseObject(infoJson, PageFlowMetadata.class);
			flowMetadata.getReference().setBelong(parentCode);
			flowMetadata.getMeta().setCode(flowCode);
			// 写到新的目录下
			String newFlowPath = PathFactory.getWebProjectPageFlowInfoPath(rootPath, projectName, parentCode, flowCode, unitCode);
			FileUtil.writeString(flowMetadata, newFlowPath);
			// 删除原来的
			FileUtil.del(flowInfoPath);
			// 添加到oml中
			OmlUtil.add(workPath, frontName, flowCode, flowMetadata.getMeta().getName(), parentCode);

			script.setPath(flowCode);
			script.setFunctionName(flowCode.replace(".", "_"));

            ProjectUtil.delSceneUnitNode(rootPath, projectName, unitCode, oldCode);
			// 添加到场景的结构图中
			AddDto flowAddDto = AddDto.builder().projectName(projectName).name(flowMetadata.getMeta()
					.getName()).code(flowCode).parentCode(parentCode).build();
			ProjectUtil.addSceneUnitPageFlowNode(rootPath, projectName, flowAddDto, unitCode);
		}
	}

    /**
	 * 处理解压场景单元中的服务装配
	 *
	 * @param projectName
	 * @param unitCode
	 * @param rootPath
	 */
    public static void copyTmpToSceneUnitAssemble(String projectName, String unitCode, String rootPath, Map<String, String> oldNewCodeMap) {
        // 存放临时页面的目录
        String tmpPath = PathFactory.getProjectSceneUnitAssembleTmpPath(rootPath, projectName, unitCode);
        copyTmpToSceneUnitAssemble(projectName, unitCode, rootPath, tmpPath, oldNewCodeMap);
    }

    public static void copyTmpToSceneUnitAssemble(String projectName, String unitCode, String rootPath, String tmpPath, Map<String, String> oldNewCodeMap) {
        // 存放临时页面的目录
        if (!FileUtil.exist(tmpPath)) {
            return;
        }
        for (File file : FileUtil.ls(tmpPath)) {
            // 不是目录跳过
            if (!file.isDirectory()) {
                continue;
            }
            String oldAssembleCode = file.getName();
            // 不是服务装配跳过
            if (!oldAssembleCode.startsWith(Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA)) {
                continue;
            }
            copyTmpToAssemble(projectName, rootPath, oldAssembleCode, unitCode, file.getPath(), oldNewCodeMap);
        }
    }

	/**
	 * 拷贝服务装配
	 *
	 * @param projectName
	 * @param rootPath
	 * @param oldCode
	 * @param unitCode
	 * @param oldFileDir
	 * @param oldNewCodeMap
	 */
    public static void copyTmpToAssemble(String projectName, String rootPath, String oldCode, String unitCode,
										 String oldFileDir, Map<String, String> oldNewCodeMap) {
        MaterialCodeStrategy codeStrategy = SpringContextUtils.getBean(ProjectConstants.SERVICE_ASSEMBLE, MaterialCodeStrategy.class);

        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        //读原来的文件内容
        String oldAssembleInfoPath = oldFileDir + File.separator + oldCode + Constants.SUFFIX_SA_INFO;
		String infoJson = FileUtil.readString(oldAssembleInfoPath);
		// 生成新的code
		String newCode = codeStrategy.getCode();
		oldNewCodeMap.put(oldCode, newCode);
		// 替换掉oldNewCodeMap中涉及到的全部旧key
		infoJson = replacementOldCode(infoJson, oldNewCodeMap);
		ServiceAssembleMetadata metadata = JSON.parseObject(infoJson, ServiceAssembleMetadata.class);
        metadata.getMeta().setCode(newCode);
        // 保存到oml中
        OmlUtil.add(workPath, frontName, newCode, metadata.getMeta().getName(), unitCode);
		// 检查后端文件中是否存在该服务装配的classname
        if (Objects.isNull(metadata.getSource()) || StrUtil.isBlank(metadata.getSource().getClassName())) {
            return;
        }
		String className = metadata.getSource().getClassName();
		String backendAssemblePath = PathFactory.getProjectBackendCodeFilePath(rootPath, projectName, className);
		if (FileUtil.exist(backendAssemblePath)) {
			// 存在则classname随机生成一个
			String newClassName = StringFactory.getRandomClassName("SA");
			metadata.getSource().setClassName(newClassName);
			String content = metadata.getSource().getContent().replace(className, newClassName);
			// 将第一行设置为package ${packageName}
			int index = content.indexOf("\n");
			if (index != -1) {
				content = "package ${packageName};\n" + content.substring(index + 1);
			}
			metadata.getSource().setContent(content);
		}
		// 写到对应的文件中
		String infoPath = PathFactory.getProjectSceneUnitAssembleInfoPath(rootPath, projectName, unitCode, newCode);
		FileUtil.writeString(metadata, infoPath);
		className = metadata.getSource().getClassName();
		// 写到后端文件中
		ProjectUtil.updJavaFile(projectName, className, className, metadata.getSource().getContent(), rootPath);
		ProjectUtil.updPomFile(metadata.getSource().getDependencies(), null, projectName, rootPath);
    }

	public static String replacementOldCode(String infoJson, Map<String, String> oldNewCodeMap) {
		for (String oldCode : oldNewCodeMap.keySet()) {
			infoJson = infoJson.replace(oldCode, oldNewCodeMap.get(oldCode));
		}
		return infoJson;
	}

	/**
	 * 处理解压场景单元中的数据模型
	 *
	 * @param projectName
	 * @param unitCode
	 * @param rootPath
	 */
	public static void copyTmpToSceneUnitDataModel(String projectName, String unitCode, String rootPath, SceneUnitMetadata metadata, Map<String, String> oldNewCodeMap) {
		// 存放临时页面的目录
		String tmpPath = PathFactory.getProjectSceneUnitDataModelTmpPath(rootPath, projectName, unitCode);
        copyTmpToSceneUnitDataModel(projectName, unitCode, rootPath, metadata, tmpPath, oldNewCodeMap);
	}
    public static void copyTmpToSceneUnitDataModel(String projectName, String unitCode, String rootPath,
                                                   SceneUnitMetadata metadata, String tmpPath, Map<String, String> oldNewCodeMap) {
        // 存放临时页面的目录
        if (!FileUtil.exist(tmpPath)) {
            return;
        }
        for (File file : FileUtil.ls(tmpPath)) {
            // 不是目录跳过
            if (!file.isDirectory()) {
                continue;
            }
            String oldCode = file.getName();
            // 不是数据模型跳过
            if (!oldCode.startsWith(Constants.DATA_MODEL_PREFIX_DM)) {
                continue;
            }
            copyTmpToDataModel(projectName, rootPath, oldCode, unitCode, file.getAbsolutePath(), oldNewCodeMap);
        }
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        // 修改其oml文件的引用
        OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
        Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
        Set<String> modelSet = new LinkedHashSet<>();
        OmlMetadata.Reference reference = OmlUtil.findReference(referenceMap, unitCode);
        // 修改场景单元中对数据模型的引用
        List<String> newDataModels = new ArrayList<>();
        for (String dataModel : metadata.getReference().getDataModels()) {
            if (!oldNewCodeMap.containsKey(dataModel)) {
                continue;
            }
            newDataModels.add(oldNewCodeMap.get(dataModel));
            modelSet.add(oldNewCodeMap.get(dataModel));
        }
        metadata.getReference().setDataModels(newDataModels);
        reference.setModel(modelSet);
        referenceMap.put(unitCode, reference);
        OmlUtil.writeOml(omlMetadata, workPath, frontName);
    }
	/**
	 * 拷贝数据模型
	 *
	 * @param projectName
	 * @param rootPath
	 * @param oldCode
	 * @param unitCode
	 * @param oldFileDir
	 * @param oldNewCodeMap
	 */
	public static void copyTmpToDataModel(String projectName, String rootPath, String oldCode, String unitCode,
										  String oldFileDir, Map<String, String> oldNewCodeMap) {
		MaterialCodeStrategy codeStrategy = SpringContextUtils.getBean(ProjectConstants.DATA_MODEL, MaterialCodeStrategy.class);

		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		// 生成新的code
		String newCode = codeStrategy.getCode();
		oldNewCodeMap.put(oldCode, newCode);
		//读原来的文件内容
		String oldAssembleInfoPath = oldFileDir + File.separator + oldCode + Constants.SUFFIX_DM_INFO;
		DataModelMetadata metadata = FileUtil.readJsonToBean(new File(oldAssembleInfoPath), DataModelMetadata.class);
		metadata.getMeta().setCode(newCode);
		metadata.getReference().setBelong(Constants.MODEL_CODE);
		if (StrUtil.isBlank(metadata.getMeta().getName())) {
			metadata.getMeta().setName(newCode + ".dm");
		}

		// 保存文件
		String infoPath = PathFactory.getProjectDataModelInfoPath(rootPath, projectName, newCode);

		// 拷贝数据模型json结构
		MaterialCodeStrategy modelJsonCodeStrategy = SpringContextUtils.getBean(ProjectConstants.DATA_MODEL_JSON, MaterialCodeStrategy.class);
		for (File file : FileUtil.ls(oldFileDir)) {
			// 不是文件跳过
			if (file.isDirectory()) {
				continue;
			}
			// 不是DT开头跳过
			if (!file.getName().startsWith(Constants.DATA_MODEL_JSON_PREFIX_DM)) {
				continue;
			}
			DataModelJsonMetadata jsonMetadata = FileUtil.readJsonToBean(file, DataModelJsonMetadata.class);
			String jsonCode = modelJsonCodeStrategy.getCode();
			oldNewCodeMap.put(jsonMetadata.getMeta().getCode(), jsonCode);

			jsonMetadata.getMeta().setCode(jsonCode);
			OmlUtil.add(workPath, frontName, jsonCode, jsonMetadata.getMeta().getName(), newCode);
			FileUtil.writeString(jsonMetadata, PathFactory.getProjectDataModelJsonInfoPath(rootPath, projectName, jsonCode));
		}

		// 保存到后端配置中
		String backendDmPath = PathFactory.getProjectBackendDataModelPath(rootPath, projectName, metadata.getMeta().getPath(), metadata.getMeta().getFileName());
		String valid = DataModelUtil.isValid(workPath, frontName, newCode, metadata.getSource().getContent());
		if (FileUtil.exist(backendDmPath) || !valid.isEmpty()) {
			// 存在则随机生成一个
			String tableName = StringFactory.getRandomTableName("dm");
			metadata.getMeta().setFileName(tableName + ".dm");
			metadata.getMeta().setName(tableName + ".dm");
			backendDmPath = PathFactory.getProjectBackendDataModelPath(rootPath, projectName, metadata.getMeta().getPath(), metadata.getMeta().getFileName());
			// 替换命名空间
			if (StrUtil.isNotBlank(metadata.getSource().getContent())) {
				String namespace = DataModelUtil.findNamespace(metadata.getSource().getContent());
				oldNewCodeMap.put(namespace, tableName);
				String content = DataModelUtil.changeNamespace(metadata.getSource().getContent(), tableName);
				metadata.getSource().setContent(content);
			}
		}
		if (StrUtil.isNotBlank(metadata.getSource().getContent())) {
			FileUtil.writeString(metadata.getSource().getContent(), backendDmPath);
		}
		// 保存info文件
		FileUtil.writeString(metadata, infoPath);
		// 保存到oml中
		String xml = metadata.getSource().getContent();
		Set<Reference.DataObject> dataObjects = DataModelUtil.findAllDistinctDataId(xml);
		String namespace = DataModelUtil.findNamespace(xml);

		OmlMetadata.Reference reference = new OmlMetadata.Reference();
		reference.setBelong(Constants.MODEL_CODE);
		reference.setName(metadata.getMeta().getName());
		reference.setCode(newCode);
		Reference.DataModelMeta dataModelMeta = new Reference.DataModelMeta();
		dataModelMeta.setNamespace(namespace);
		dataModelMeta.setDataIds(dataObjects);
		dataModelMeta.setFileName(metadata.getMeta().getFileName());
		dataModelMeta.setPath(metadata.getMeta().getPath());
		reference.setDataModelMeta(dataModelMeta);
		OmlUtil.add(workPath, frontName, newCode, reference);
	}

	/**
	 * @param dependencies
	 * @param projectName
	 */
	public static void updPomFile(List<ServiceAssembleMetadata.Maven> dependencies, List<ServiceAssembleMetadata.Maven> oldDependencies, String projectName, String rootPath) {
		String pomPath = PathFactory.getProjectBackendPomFile(rootPath, projectName);
		File pomFile = new File(pomPath);
		if (!pomFile.exists()) {
			throw new RuntimeException("pom文件不存在");
		}
		removeDenpendencies(pomFile, oldDependencies);
		addDependencies(pomFile, dependencies);

	}

	/**
	 * @param pomFile
	 * @param dependencies
	 */
	public static void addDependencies(File pomFile, List<ServiceAssembleMetadata.Maven> dependencies) {
		for (ServiceAssembleMetadata.Maven maven : dependencies) {
			String groupId = maven.getGroupId();
			String artifactId = maven.getArtifactId();
			String version = maven.getVersion();
			if (StrUtil.isBlank(groupId) || StrUtil.isBlank(artifactId) || StrUtil.isBlank(version)) {
				continue;
			}
			if (MavenUtil.hasCoordinate(pomFile, groupId, artifactId, version)) {
				continue;
			}
			String dependencyStr = "<dependency>\n" + "	<groupId>" + groupId + "</groupId>\n" + "	<artifactId>"
					+ artifactId + "</artifactId>\n" + "	<version>" + version + "</version>\n" + "</dependency>";
			String pomStr = FileUtil.readString(pomFile);
			pomStr = pomStr.replace("<dependencies>", "<dependencies>\n" + dependencyStr);
			FileUtil.writeString(pomStr, pomFile);
		}

	}

	public static void removeDenpendencies(File pomFile, List<ServiceAssembleMetadata.Maven> depencies) {
		if (CollUtil.isEmpty(depencies)) {
			return;
		}
		try {
			Document doc = XmlUtil.readXML(pomFile);
			Element docuElement = doc.getDocumentElement();
			// 2. 获取dependencies元素及其所有dependency子元素
			Element dependenciesElement = XmlUtil.getElement(docuElement, "dependencies");
			if (dependenciesElement == null) {
				return; // 如果没有dependencies节点，直接返回
			}
			List<Element> dependencyElements = XmlUtil.getElements(dependenciesElement, "dependency");
			for (ServiceAssembleMetadata.Maven maven : depencies) {
				String groupId = maven.getGroupId();
				String artifactId = maven.getArtifactId();
				String version = maven.getVersion();
				Element removeElement = MavenUtil.findMatchingDependency(docuElement, dependencyElements, groupId,
						artifactId, version);
				if (removeElement != null) {
					dependenciesElement.removeChild(removeElement);
				}
			}
			MavenUtil.writeDocumentToFile(doc, pomFile);
		} catch (Exception e) {
			throw new RuntimeException("解析 pom.xml 失败", e);
		}
	}

	/**
	 * @param projectName
	 * @param className
	 */
	public static void updJavaFile(String projectName, String className,String oldClassName,  String content, String rootPath) {
		if (!className.equals(oldClassName)) {
			// 重命名文件
			String oldFilePath = PathFactory.getProjectBackendCodeFilePath(rootPath, projectName, oldClassName);
			if (FileUtil.exist(oldFilePath)) {
				FileUtil.rename(oldFilePath, StringFactory.getJavaFileName(className), true);
			}
		}

		String packageName = "com.sunsheen.mom." + PackageUtil.sanitizePackageName(StringFactory.getProjectBackendName(projectName)) + ".component";
		content = content.replace("${packageName}", packageName).replace("${projectName}", packageName);
		if (StrUtil.isNotBlank(content)) {
			FileUtil.writeString(content, PathFactory.getProjectBackendCodeFilePath(rootPath, projectName, className));
		}
	}

	/**
	 * 处理解压场景单元中的作业流
	 *
	 * @param pmApi
	 * @param projectName
	 * @param unitCode
	 * @param rootPath
	 */
	public static void copyTmpToSceneUnitTask(PmApi pmApi, String projectName, String unitCode, String rootPath, SceneUnitMetadata unitMetadata) {
		// 存放临时页面的目录
		String tmpPath = PathFactory.getProjectSceneUnitTaskTmpPath(rootPath, projectName, unitCode);
        copyTmpToSceneUnitTask(pmApi, projectName, unitCode, rootPath, unitMetadata, tmpPath);
	}
    public static void copyTmpToSceneUnitTask(PmApi pmApi, String projectName, String unitCode, String rootPath, SceneUnitMetadata unitMetadata, String tmpPath) {
        // 存放临时页面的目录
        if (!FileUtil.exist(tmpPath)) {
            return;
        }
        for (File file : FileUtil.ls(tmpPath)) {
            // 跳过非作业流文件
            if (!file.isFile() || !file.getName().endsWith(Constants.SUFFIX_PM_JSON)) {
                continue;
            }
            // 读取文件
            PmMetadata metadata = FileUtil.readJsonToBean(file, PmMetadata.class);
            DefinitionDto.DefinitionContentDto processModel = JSON.parseObject(metadata.getSource().getContent(), DefinitionDto.DefinitionContentDto.class);
            // 新建一个流程类型
            ProcessDefinitionTypeDto typeDto = new ProcessDefinitionTypeDto();
            typeDto.setId(unitCode);
            typeDto.setText(unitMetadata.getMeta().getName());
            typeDto.setSequence(0);
            typeDto.setGrade(0);
            pmApi.addDefinitionType(typeDto);
            // 生成新的code
            processModel.setUniquekey("newProcess_" + System.currentTimeMillis());
            // 组装参数
            DefinitionDto definitionDto = new DefinitionDto();
            definitionDto.setContent(JSON.toJSONString(processModel));
            definitionDto.setType(unitCode);
            definitionDto.setName(processModel.getName());
            definitionDto.setVersion(1);
            definitionDto.setState(1);
            definitionDto.setUniquekey(processModel.getUniquekey());
            // 创建作业流
            ResponseEntity<PmResponse> definition = pmApi.createDefinition(definitionDto);
            Object id = definition.getBody().getData();

            // 修改类型
            ChangeProcessDefinitionTypeDto dto = new ChangeProcessDefinitionTypeDto();
            dto.setDefId(id.toString());
            dto.setTypeId(unitCode);
            dto.setTypeName(unitMetadata.getMeta().getName());
            pmApi.changeType(dto);
        }
    }

    /**
     * 创建工程结构数据
     * @param rootPath
     * @param projectName
     * @param tmpPath
     */
    public static void createFromDeviseProjectData(String rootPath, String projectName, String tmpPath) {
        Map<String, String> newOldCodeMap = new HashMap<>();
        // 读目录中的工程结构文件
        File projectStructureFile = FileUtil.file(tmpPath, "structure.json");
        if (!projectStructureFile.exists()) {
            throw new RuntimeException("工程结构文件不存在");
        }
        // 读取工程结构文件
        List<DeviseProjectDataDto> references = FileUtil.readJsonToList(projectStructureFile, DeviseProjectDataDto.class);
        Map<String, DeviseProjectDataDto> map = references.stream().collect(Collectors.toMap(DeviseProjectDataDto::getCode, Function.identity(), (k1, k2) -> k1));
        OmlMetadata omlMetadata = new OmlMetadata();
        // 处理其中的每个数据
        for (DeviseProjectDataDto reference : references) {
            buildReference(rootPath, projectName, reference, omlMetadata, newOldCodeMap, references, map, tmpPath);
        }
        // 处理场景的状态图 http://portal.das.sunsheen.cn/hearken_lowcode/project-manager-vue/project/create-from-devise?taskId=e958e0e7-feb2-4101-bcab-56daf134fa62&projectId=491179427&taskId=e958e0e7-feb2-4101-bcab-56daf134fa62
        for (File file : FileUtil.ls(tmpPath)) {
            if (!file.getName().endsWith(".flow") || file.isDirectory()) {
                continue;
            }
            SceneFlowMetadata flowMetadata = FileUtil.readJsonToBean(file, SceneFlowMetadata.class);
            // 替换其中的场景单元的旧值
            if (Objects.isNull(flowMetadata.getNodes())) {
                continue;
            }
            for (SceneFlowMetadata.Node node : flowMetadata.getNodes().values()) {
                if (Objects.isNull(node.getData())) {
                    continue;
                }
                node.getData().setCode(newOldCodeMap.get(node.getData().getCode()));
            }
            // 设置到场景中
            String sceneCode = file.getName().split("\\.")[0];
            String code = newOldCodeMap.get(sceneCode);
            String infoPath = PathFactory.getProjectSceneInfoPath(rootPath, projectName, code);
            if (!FileUtil.exist(infoPath)) {
                continue;
            }
            SceneMetadata sceneMetadata = FileUtil.readJsonToBean(new File(infoPath), SceneMetadata.class);
            sceneMetadata.getSource().setFlow(flowMetadata);
            FileUtil.writeString(sceneMetadata, infoPath);
        }
    }

    private static void buildReference(String rootPath, String projectName,DeviseProjectDataDto reference,
                                       OmlMetadata omlMetadata, Map<String, String> newOldCodeMap,
                                       List<DeviseProjectDataDto> references, Map<String, DeviseProjectDataDto> map, String tmp) {
        if (Objects.isNull(reference)) {
            return;
        }
        if (newOldCodeMap.containsKey(reference.getCode())) {
            return;
        }
        // 如果父级资源没有创建则先创建
        if (!newOldCodeMap.containsKey(reference.getBelong())) {
            buildReference(rootPath, projectName, map.get(reference.getBelong()), omlMetadata, newOldCodeMap, references, map, tmp);
        }
        ResourceTypeEnums typeEnums = ResourceTypeEnums.findByCodePrefix(reference.getType());
        MaterialCodeStrategy codeStrategy = SpringContextUtils.getBean(typeEnums.getCodeStrategy(), MaterialCodeStrategy.class);
        String belong = newOldCodeMap.get(reference.getBelong());
        String code = "";
		if (typeEnums.equals(ResourceTypeEnums.SCENE_UNIT)) {
			code = codeStrategy.getCode(belong, "");
		}else if (Objects.nonNull(typeEnums.getCodeParams())) {
			code = codeStrategy.getCode(typeEnums.getCodeParams());
		}else {
			code = codeStrategy.getCode();
		}
        newOldCodeMap.put(reference.getCode(), code);
        // 填入基础信息
        BaseMetadata baseMetadata = initMetadata(typeEnums, reference, tmp);
        baseMetadata.getReference().setBelong(belong);
        if (typeEnums.equals(ResourceTypeEnums.SPECIALIZED)) {
            baseMetadata.getReference().setBelong(ProjectConstants.FACTORY_OPERATIONS);
        }
        BaseMetadata.Meta meta = baseMetadata.getMeta();
        meta.setCode(code);
        meta.setName(reference.getName());
        meta.setCreateTime(System.currentTimeMillis());
        JWTPayload jwtPayload = JWTUtil.getJwtPayload();
        meta.setCreator(jwtPayload.getAccount());
        DeviseProjectDataDto parent = map.get(reference.getBelong());
        String ext = "";
        if (Objects.nonNull(parent)) {
            ext = newOldCodeMap.get(parent.getBelong());
        }
		String path = ResourceTypeEnums.getMetadataPath(typeEnums, rootPath, projectName, code, baseMetadata.getReference().getBelong(), ext);
        FileUtil.writeString(baseMetadata, path);
		// 如果是页面则需要反写到场景单元的逻辑试图中
		if (typeEnums.equals(ResourceTypeEnums.PAGE)) {
			AddDto dto = AddDto.builder().parentCode(baseMetadata.getReference().getBelong())
					.code(code).name(baseMetadata.getMeta().getName()).build();
			ProjectUtil.addSceneUnitPageNode(rootPath, projectName, dto);
		}
		if (typeEnums.equals(ResourceTypeEnums.PAGE_FLOW)) {
			AddDto dto = AddDto.builder().parentCode(baseMetadata.getReference().getBelong())
					.code(code).name(baseMetadata.getMeta().getName()).build();
			ProjectUtil.addSceneUnitPageFlowNode(rootPath, projectName, dto, ext);
		}
		// 如果是数据对象或者角色则反写到场景单元的数据模型中
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		if (typeEnums.equals(ResourceTypeEnums.DATA_MODEL_JSON) || typeEnums.equals(ResourceTypeEnums.ROLE)) {
			ObjectDataUtil.addSceneObject(workPath, frontName, List.of(code), null, baseMetadata.getReference().getBelong(), null);
			// 场景单元的父级
			ObjectDataUtil.addSceneObject(workPath, frontName, List.of(code), null, ext, baseMetadata.getReference().getBelong());
		}
		// 如果是场景单元反写到场景中
		if (typeEnums.equals(ResourceTypeEnums.SCENE_UNIT)) {
			// 如果场景的状态图存在就不添加
			File file = Paths.get(tmp, reference.getBelong() + ".flow").toFile();
			if (file.exists()) {
				return;
			}
			ProjectUtil.addSceneNode(rootPath, projectName, baseMetadata.getReference().getBelong(), code, baseMetadata.getMeta().getName());
		}
    }

    private static BaseMetadata initMetadata(ResourceTypeEnums typeEnums, DeviseProjectDataDto reference, String tmp) {
        File file = Paths.get(tmp, reference.getCode()).toFile();
        if (!file.exists()) {
            try {
                BaseMetadata metadata = typeEnums.getMetadataClass().getDeclaredConstructor().newInstance();
                metadata.setReference(new BaseMetadata.Reference());
                metadata.setMeta(new BaseMetadata.Meta());
                metadata.setSource(new BaseMetadata.Source());
                return metadata;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        BaseMetadata baseMetadata = FileUtil.readJsonToBean(file, typeEnums.getMetadataClass());
        if (Objects.isNull(baseMetadata)) {
            try {
                baseMetadata = typeEnums.getMetadataClass().getDeclaredConstructor().newInstance();
                baseMetadata.setReference(new BaseMetadata.Reference());
                baseMetadata.setMeta(new BaseMetadata.Meta());
                baseMetadata.setSource(new BaseMetadata.Source());
                return baseMetadata;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        if (Objects.isNull(baseMetadata.getMeta())) {
            log.error("{}的基础数据字段为空，请检查", reference.getCode());
            throw new ProjectException(reference.getCode() + "的数据结构错误，请检查");
        }
        if (Objects.isNull(baseMetadata.getSource())) {
            log.error("{}的源数据字段为空，请检查", reference.getCode());
            throw new ProjectException(reference.getCode() + "的数据结构错误，请检查");
        }
        if (Objects.isNull(baseMetadata.getReference())) {
            log.error("{}的引用关系字段为空，请检查", reference.getCode());
            throw new ProjectException(reference.getCode() + "的数据结构错误，请检查");
        }
        return baseMetadata;
    }

    /**
     * 扫描本次下载的资源替换其中旧的code
     * @param rootPath
     * @param projectName
     * @param oldNewCodeMap
     */
    public static void replaceResourceCode(String rootPath, String projectName, Map<String, String> oldNewCodeMap) {
        OmlMetadata omlMetadata = OmlUtil.readOml(PathFactory.getProjectWorkPath(rootPath, projectName), StringFactory.getProjectFrontName(projectName));
        oldNewCodeMap.forEach((oldCode, newCode) -> {
            ResourceTypeEnums typeEnums = null;
            try {
                typeEnums = ResourceTypeEnums.startsWithCodePrefix(oldCode);
            }catch (Exception e) {
                return;
            }
            Reference reference = omlMetadata.getReference().get(newCode);
            String belong = "";
            String ext = "";
            if (Objects.nonNull(reference)) {
                belong = reference.getBelong();
                Reference ref = omlMetadata.getReference().get(belong);
                if (Objects.nonNull(ref)) {
                    ext = ref.getBelong();
                }
            }
            // 获取元数据
            String metadataPath = "";
            try {
                metadataPath = ResourceTypeEnums.getMetadataPath(typeEnums, rootPath, projectName, newCode, belong, ext);
            }catch (Exception e) {
                return;
            }
            if (!FileUtil.exist(metadataPath)) {
                return;
            }
            String content = FileUtil.readString(metadataPath);
            content = replacementOldCode(content, oldNewCodeMap);
            FileUtil.writeString(content, metadataPath);
        });
    }

    /**
     * 上传时记录使用追溯
     * @param baseSourceApi
     * @param projectName
     * @param resourceCode
     * @param code
     */
    public static void projectReferenceRecord(BaseSourceApi baseSourceApi, String projectName, String resourceCode, String code) {
        Environment environment = SpringContextUtils.getBean(Environment.class);
        Boolean recordTrace = environment.getProperty("mom.base-source.record-trace", Boolean.class, false);
        if (!recordTrace) {
            return;
        }
        try{
            Restful<BaseSourceDto> restful = baseSourceApi.findLatestByCode(resourceCode);
            if (!restful.isSuccess()) {
                log.error("查询资源[{}]失败", resourceCode);
                return;
            }
            BaseSourceDto dto = restful.getData();
            ProjectReferenceRecordDto.RefItem item = new ProjectReferenceRecordDto.RefItem();
            item.setRefCode(code);
            item.setResourceCode(dto.getCode());
            item.setResourceVersion(dto.getVersion());
            List<ProjectReferenceRecordDto.RefItem> refItems = List.of(item);
            baseSourceApi.insertProjectReferenceRecord(new ProjectReferenceRecordDto(projectName, refItems));
        }catch (Exception e) {
            log.error("增加工程引用[{}]页面逻辑流的记录失败", code, e);
        }
    }
}
