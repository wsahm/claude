/**
 *
 */
package com.sunsheen.mom.generate.utils;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference.DataObject;
import com.sunsheen.mom.generate.pojo.vo.reference.DataModelReferVo;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.XmlUtil;

/**
 * @author zhengfan
 * @date 2025年4月16日
 */
public class DataModelUtil {
	private static final String SQL_MAP = "sqlMap";
	private static final String NAMESPACE = "namespace";

	public static String findNamespace(String xml) {
		Document document = XmlUtil.parseXml(xml);
		Element sqlMapElement = XmlUtil.getRootElement(document);
		if (sqlMapElement == null || !SQL_MAP.equals(sqlMapElement.getTagName())) {
			throw new RuntimeException("不是标准的数据模型");
		}
		return sqlMapElement.getAttribute(NAMESPACE);
	}

	public static String changeNamespace(String xml, String namespace) {
		Document document = XmlUtil.parseXml(xml);
		Element sqlMapElement = XmlUtil.getRootElement(document);
		if (sqlMapElement == null || !SQL_MAP.equals(sqlMapElement.getTagName())) {
			throw new RuntimeException("不是标准的数据模型");
		}
		sqlMapElement.setAttribute(NAMESPACE, namespace);
		return XmlUtil.toStr(document, false);

	}

	public static Set<DataObject> findAllDistinctDataId(String xml) {
		List<DataObject> data = findAllDataId(xml);
		return data.stream().collect(Collectors.toSet());
	}

	/**
	 * 获取指定数据中的dataId
	 * 
	 * @param xml
	 * @return
	 */
	public static List<DataObject> findAllDataId(String xml) {
		Document document = XmlUtil.parseXml(xml);
		Element sqlMapElement = XmlUtil.getRootElement(document);
		if (sqlMapElement == null || !SQL_MAP.equals(sqlMapElement.getTagName())) {
			throw new RuntimeException("不是标准的数据模型");
		}
		String namespace = sqlMapElement.getAttribute(NAMESPACE);
		List<Element> elements = XmlUtil.transElements(sqlMapElement.getChildNodes());
		return elements.stream().map(item -> {
			String id = item.getAttribute("id");
			String description = item.getAttribute("description");
			return new DataObject(namespace + "." + id, description);
		}).toList();
	}

	/**
	 * 文件自身是否有效
	 * 
	 * @param xml
	 * @return
	 */
	public static String isValid(String xml) {
		List<DataObject> data = findAllDataId(xml);
		if (CollUtil.isEmpty(data)) {
			return "";
		}
		Map<String, List<DataObject>> collect = data.stream().collect(Collectors.groupingBy(DataObject::getCode));
		List<String> err = new ArrayList<>();
		collect.forEach((key, value) -> {
			if (value.size() > 1) {
				err.add(key);
			}
		});
		if (err.isEmpty()) {
			return "";
		}
		return "dataId：" + err + "重复";
	}

	public static String isValid(String rootPath, String projectName, String code, String xml) {
		String isValid = isValid(xml);
		if (!isValid.isEmpty()) {
			return isValid;
		}
		String namespace = findNamespace(xml);
		Map<String, OmlMetadata.Reference> referenceMap = OmlUtil.findReferenceMapStartsWith(rootPath, projectName,
				Constants.DATA_MODEL_PREFIX_DM);
		referenceMap.remove(code);
		List<String> namespaces = referenceMap.values().stream()
				.map(reference -> reference.getDataModelMeta().getNamespace()).toList();
		return !namespaces.contains(namespace) ? "" : "命名空间重复";
	}

	public static List<DataModelReferVo> findReference(String rootPath, String projectName, String code) {
		Map<String, OmlMetadata.Reference> referMap = OmlUtil.findReferenceMapStartsWith(rootPath, projectName,
				Constants.SCENE_UNIT_CODE_PREFIX_DY);
		return referMap.values().stream().filter(item -> item.getModel().contains(code))
				.map(item -> new DataModelReferVo(item.getCode(), item.getName(), ProjectConstants.SCENE_UNIT))
				.toList();
	}

	public static void replaceSceneUnitModel(String rootPath, String projectName, String unitCode, String oldModeCode, String newModeCode) {
		File unitFile = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_UNIT, unitCode,
				unitCode + Constants.SUFFIX_UNIT_INFO).toFile();
		if (!unitFile.exists()) {
			return;
		}
		SceneUnitMetadata metadata = FileUtil.readJsonToBean(unitFile, SceneUnitMetadata.class);
		List<String> models = Optional.ofNullable(metadata.getReference().getDataModels()).orElse(new ArrayList<>());
		models.remove(oldModeCode);
		models.add(newModeCode);
		metadata.getReference().setDataModels(models);
		FileUtil.writeString(metadata, unitFile);
		OmlUtil.replaceReferenceValueByModel(rootPath, projectName, unitCode, oldModeCode, newModeCode);
	}
	
	public static void addSceneUnitModel(String rootPath, String projectName, String unitCode, String modelCode) {
		File unitFile = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_UNIT, unitCode,
				unitCode + Constants.SUFFIX_UNIT_INFO).toFile();
		if (!unitFile.exists()) {
			return;
		}
		SceneUnitMetadata metadata = FileUtil.readJsonToBean(unitFile, SceneUnitMetadata.class);
		List<String> models = Optional.ofNullable(metadata.getReference().getDataModels()).orElse(new ArrayList<>());
		if (!models.contains(modelCode)) {
			models.add(modelCode);
		}
		metadata.getReference().setDataModels(models);
		FileUtil.writeString(metadata, unitFile);
		OmlUtil.addReferenceValueByModel(rootPath, projectName, unitCode, modelCode);
	}

	/**
	 * 删除场景单元中对unit的引用
	 * 
	 * @param rootPath
	 * @param projectName
	 * @param code
	 * @param reference
	 */
	public static void delModelByReference(String rootPath, String projectName, String code, List<String> reference) {
		if (CollUtil.isEmpty(reference)) {
			return ;
		}
		for (String ref : reference) {
			if (!ref.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
				continue;
			}
			Path unit = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_UNIT, ref,
					ref + Constants.SUFFIX_UNIT_INFO);
			SceneUnitMetadata sceneUnitMetadata = FileUtil.readJsonToBean(unit, SceneUnitMetadata.class);
			List<String> dataModels = Optional.ofNullable(sceneUnitMetadata.getReference().getDataModels())
					.orElse(new ArrayList<>());
			dataModels.remove(code);
			sceneUnitMetadata.getReference().setDataModels(dataModels);
			FileUtil.writeString(sceneUnitMetadata, unit);
			OmlMetadata.Reference omlReference = OmlUtil.findReference(rootPath, projectName, ref);
			if (omlReference != null) {
				omlReference.getModel().remove(code);
				OmlUtil.add(rootPath, projectName, code, omlReference);
			}
		}

	}
}
