package com.sunsheen.mom.generate.utils;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.FactoryMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.FactoryProcessMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.SpecializedMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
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
}
