package com.sunsheen.mom.generate.utils;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.*;
import com.sunsheen.mom.common.pojo.metadata.enterprise.EnterpriseViewMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.*;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneDto;
import com.sunsheen.mom.generate.pojo.dto.view.TreeViewDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import org.jetbrains.annotations.NotNull;

public class ProjectUtil {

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
		return FileUtil.readJsonToBean(path, BaseProjectMetadata.class);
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
		List<TreeViewDto> children = new ArrayList<>();
		for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
			String key = entry.getKey();
			Reference value = entry.getValue();
			String belong = value.getBelong();
			if (code.equals(belong)) {
				TreeViewDto treeViewDto = new TreeViewDto();
				treeViewDto.setCode(key);
				treeViewDto.setName(value.getName());
				treeViewDto.addAttachment(ProjectConstants.CREATE_TIME, value.getCreateTime());
				treeViewDto.setChildren(buildChildrenNode(key, ref));
				children.add(treeViewDto);
			}

		}
		return children;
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
	 * @param code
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
			children.removeIf(flowChildren -> flowChildren.getId().equals(code));
			// 删除连线
			List<SceneUnitMetadata.Edge> edges = metadata.getSource().getFlow().getEdges();
			if (Objects.isNull(edges)) {
				FileUtil.writeString(JSON.toJSONString(metadata), infoPathStr);
				return;
			}
			edges.removeIf(edge -> edge.getSource().equals(code) || edge.getTarget().equals(code));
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
}
