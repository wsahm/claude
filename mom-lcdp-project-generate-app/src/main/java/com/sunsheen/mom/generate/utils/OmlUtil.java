package com.sunsheen.mom.generate.utils;

import java.io.File;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.sunsheen.mom.common.exception.DasException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference.DataObject;
import com.sunsheen.mom.generate.strategy.CompileStrategy;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.CharsetUtil;

@Slf4j
@Service
public class OmlUtil {
	/**
	 * 添加oml索引信息
	 *
	 * @param rootPath    根目录
	 * @param projectName 工程名字
	 * @param code        物质编码
	 * @param name        汉语名字
	 * @param belong      上级物质编码
	 */
	public static void add(String rootPath, String projectName, String code, String name, String belong) {
		add(rootPath, projectName, code, name, belong, System.currentTimeMillis());
	}

	public static void add(String rootPath, String projectName, String code, String name, String belong,
			long createTime) {
		add(rootPath, projectName, code, name, belong, OriginalEnums.create.name(), createTime);
	}

	/**
	 * 添加oml索引信息
	 *
	 * @param rootPath    根目录
	 * @param projectName 工程名字
	 * @param code        物质编码
	 * @param name        汉语名字
	 * @param belong      上级物质编码
	 * @param original    来源
	 */
	public static void add(String rootPath, String projectName, String code, String name, String belong,
			String original) {
		add(rootPath, projectName, code, name, belong, original, System.currentTimeMillis());
	}

	public static void add(String rootPath, String projectName, String code, String name, String belong,
			String original, long createTime) {
		add(rootPath, projectName, code, name, belong, original, createTime, new ArrayList<>(), new ArrayList<>());
	}

	/**
	 * 添加oml索引信息
	 *
	 * @param rootPath    根目录
	 * @param projectName 工程名字
	 * @param code        物质编码
	 * @param name        汉语名字
	 * @param belong      上级物质编码
	 * @param original    来源
	 * @param pageFlow    页面逻辑流
	 * @param service     虚服务
	 */
	public static void add(String rootPath, String projectName, String code, String name, String belong,
			String original, List<String> pageFlow, List<String> service) {
		add(rootPath, projectName, code, name, belong, original, System.currentTimeMillis(), pageFlow, service);
	}

	/**
	 * 添加oml索引信息
	 *
	 * @param rootPath    根目录
	 * @param projectName 工程名字
	 * @param code        物质编码
	 * @param name        汉语名字
	 * @param belong      上级物质编码
	 * @param original    来源
	 * @param createTime  创建时间
	 * @param pageFlow    页面逻辑流
	 * @param service     虚服务
	 */
	public static void add(String rootPath, String projectName, String code, String name, String belong,
			String original, long createTime, List<String> pageFlow, List<String> service) {
		OmlMetadata.Reference ref = new OmlMetadata.Reference();
		ref.setName(name);
		ref.setCode(code);
		ref.setBelong(belong);
		ref.setCreateTime(createTime);
		ref.setOriginal(original);
		ref.setPageFlow(pageFlow);
		ref.setService(service);

		add(rootPath, projectName, code, ref);
	}

	/**
	 * @param rootPath
	 * @param projectName
	 * @param code
	 * @param reference
	 */
	public static void add(String rootPath, String projectName, String code, OmlMetadata.Reference reference) {
		OmlMetadata metadata = readOml(rootPath, projectName);
		OmlMetadata.Reference oldReference = findReference(metadata.getReference(), code);
		if (oldReference != null) {
			reference.setCreateTime(oldReference.getCreateTime());
		}
		metadata.getReference().put(code, reference);
		writeOml(metadata, rootPath, projectName);
	}

	public static void copy(String rootPath, String projectName, String oldCode, String newCode) {
		if (oldCode.equals(newCode)) {
			return;
		}
		OmlMetadata metadata = readOml(rootPath, projectName);
		Map<String, OmlMetadata.Reference> map = metadata.getReference();
		OmlMetadata.Reference oldReference = map.get(oldCode);
		if (oldReference == null) {
			return;
		}
		OmlMetadata.Reference newReference = BeanUtil.copyProperties(oldReference, OmlMetadata.Reference.class);
		newReference.setCode(newCode);
		map.put(newCode, newReference);
		writeOml(null, rootPath, projectName);

	}

	/**
	 * 删除物质编码引用关系
	 *
	 * @param rootPath    跟目录
	 * @param projectName 工程名字
	 * @param code        删除的物质编码
	 * @return 删除的物质编码集合
	 */
	public static List<String> delete(String rootPath, String projectName, String code) {
		OmlMetadata metadata = readOml(rootPath, projectName);
		Map<String, OmlMetadata.Reference> referenceMap = metadata.getReference();
		List<String> keys = findChildren(referenceMap, code);
		keys.add(code);
		for (String key : keys) {
			metadata.getReference().remove(key);
		}
		writeOml(metadata, rootPath, projectName);
		return keys;
	}

    /**
     * 删除物质编码引用关系
     *
     * @param referenceMap    数据
     * @param code        删除的物质编码
     * @return 删除的物质编码集合
     */
    public static List<String> delete(Map<String, OmlMetadata.Reference> referenceMap, String code) {
        List<String> keys = findChildren(referenceMap, code);
        keys.add(code);
        for (String key : keys) {
            referenceMap.remove(key);
        }
        return keys;
    }

	/**
	 * 查询指定前缀对应的Reference
	 * 
	 * @param rootPath
	 * @param projectName
	 * @param prefix
	 * @return
	 */
	public static List<OmlMetadata.Reference> findReferencesStartsWith(String rootPath, String projectName,
			String prefix) {
		OmlMetadata omlMetadata = readOml(rootPath, projectName);
		Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
		return findReferencesStartsWith(referenceMap, prefix);
	}

	public static Map<String, OmlMetadata.Reference> findReferenceMapStartsWith(String rootPath, String projectName,
			String prefix) {
		OmlMetadata omlMetadata = readOml(rootPath, projectName);
		Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
		return findReferenceMapStartsWith(referenceMap, prefix);
	}

	public static Map<String, OmlMetadata.Reference> findReferenceMapStartsWith(
			Map<String, OmlMetadata.Reference> referenceMap, String prefix) {
		if (StrUtil.isEmpty(prefix)) {
			return new HashMap<>();
		}
		return referenceMap.entrySet().stream().filter(entry -> entry.getKey().startsWith(prefix))
				.collect(Collectors.toMap(key -> key.getKey(), key -> key.getValue()));
	}

	public static List<OmlMetadata.Reference> findReferencesStartsWith(Map<String, OmlMetadata.Reference> referenceMap,
			String prefix) {
		if (StrUtil.isEmpty(prefix)) {
			return new ArrayList<>();
		}
		return referenceMap.entrySet().stream().filter(entry -> entry.getKey().startsWith(prefix))
				.map(item -> item.getValue()).toList();
	}

	/**
	 * 根据父节点和文件名查询Reference
	 * 
	 * @param referenceMap
	 * @param parentCode
	 * @param fileName
	 * @return
	 */
	public static OmlMetadata.Reference findReferenceByParentCodeAndFileName(
			Map<String, OmlMetadata.Reference> referenceMap, String parentCode, String fileName) {
		return referenceMap.values().stream().filter(
				item -> Objects.nonNull(item.getBelong()) && item.getBelong().equals(parentCode)
						&& fileName.equals(item.getDataModelMeta().getFileName()))
				.findFirst().orElse(null);
	}

	/**
	 * 查询子节点
	 *
	 * @param rootPath    根目录
	 * @param projectName 项目名
	 * @param code        物质编码
	 * @return
	 */
	public static List<String> findChild(String rootPath, String projectName, String code) {
		OmlMetadata omlMetadata = readOml(rootPath, projectName);
		Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
		return findChild(referenceMap, code);
	}

	/**
	 * 查询子节点
	 *
	 * @param referenceMap    数据
	 * @param code        物质编码
	 * @return
	 */
	public static List<String> findChild(Map<String, OmlMetadata.Reference> referenceMap, String code) {
		List<String> keys = new ArrayList<>();
		for (String key : referenceMap.keySet()) {
			if (key.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY)
					|| key.startsWith(Constants.DOMAIN_CODE_PREFIX_YW)) {
				continue;
			}
			String bl = referenceMap.get(key).getBelong();
			if (code.equals(bl)) {
				keys.add(key);
			}
		}
		return keys;
	}

	/**
	 * 查询子场景
	 *
	 * @param rootPath    根目录
	 * @param projectName 项目名
	 * @param code        场景物质编码
	 * @return
	 */
	public static List<String> findSubScene(String rootPath, String projectName, String code) {
		OmlMetadata omlMetadata = readOml(rootPath, projectName);
		Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
		List<String> keys = findSubScene(referenceMap, code);
		return keys;
	}

	/**
	 * 查询子场景
	 *
	 * @param referenceMap oml文件内容
	 * @param code         场景物质编码
	 * @return
	 */
	public static List<String> findSubScene(Map<String, OmlMetadata.Reference> referenceMap, String code) {
		List<String> keys = new ArrayList<>();
		for (String key : referenceMap.keySet()) {
			if (!key.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
				continue;
			}
			String bl = referenceMap.get(key).getBelong();
			if (code.equals(bl)) {
				keys.add(key);
				keys.addAll(findSubScene(referenceMap, key));
			}
		}
		return keys;
	}

	/**
	 * 查找指定编码的其所有的子集
	 *
	 * @param rootPath    根目录
	 * @param projectName 项目名
	 * @param code        物质编码
	 * @return
	 */
	public static List<String> findChildren(String rootPath, String projectName, String code) {
		OmlMetadata omlMetadata = readOml(rootPath, projectName);
		return findChildren(omlMetadata.getReference(), code);
	}

	/**
	 * 查找指定编码的其所有的子集
	 *
	 * @param map  oml的map对象
	 * @param code 物质编码
	 * @return
	 */
	public static List<String> findChildren(Map<String, OmlMetadata.Reference> map, String code) {
		List<String> keys = new ArrayList<>();
		for (String key : map.keySet()) {
			if (key.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY)
					|| key.startsWith(Constants.DOMAIN_CODE_PREFIX_YW)) {
				continue;
			}
			String bl = map.get(key).getBelong();
			if (code.equals(bl)) {
				keys.add(key);
				keys.addAll(findChildren(map, key));
			}
		}
		return keys;
	}

	/**
	 * 根据code获取其节点信息
	 *
	 * @param rootPath    根目录
	 * @param projectName 工程名字
	 * @param code        物质编码
	 * @return
	 */
	public static OmlMetadata.Reference findReference(String rootPath, String projectName, String code) {
		OmlMetadata metadata = readOml(rootPath, projectName);
		return findReference(metadata.getReference(), code);
	}

	public static OmlMetadata.Reference findReference(Map<String, OmlMetadata.Reference> referenceMap, String code) {
		return referenceMap.get(code);
	}

	/**
	 * 根据code盘点节点是否存在
	 *
	 * @param rootPath    根目录
	 * @param projectName 工程名字
	 * @param code        物质编码
	 * @return
	 */
	public static boolean exist(String rootPath, String projectName, String code) {
		OmlMetadata metadata = readOml(rootPath, projectName);
		return exist(metadata, code);
	}

	public static boolean exist(OmlMetadata metadata, String code) {
		return metadata.getReference().containsKey(code);
	}

	/**
	 * 根据code查找belong
	 *
	 * @param rootPath    根目录
	 * @param projectName 工程名字
	 * @param code        物质编码
	 * @return
	 */
	public static String findBelong(String rootPath, String projectName, String code) {
		return Optional.ofNullable(findReference(rootPath, projectName, code)).map(OmlMetadata.Reference::getBelong)
				.orElse("");
	}

	/**
	 * 根据code查找belong
	 *
	 * @param referenceMap Oml对象数据
	 * @param code         物质编码
	 * @return
	 */
	public static String findBelong(Map<String, OmlMetadata.Reference> referenceMap, String code) {
		return referenceMap.get(code).getBelong();
	}

	/**
	 * 根据code查找belong
	 *
	 * @param rootPath    根目录
	 * @param projectName 工程名字
	 * @param code        物质编码
	 * @return
	 */
	public static OmlMetadata.Reference findParent(String rootPath, String projectName, String code) {
		return findReference(rootPath, projectName, code);
	}

	/**
	 * 根据父级code找到子级的Reference
	 * 
	 * @param rootPath
	 * @param projectName
	 * @param parentCode
	 * @return
	 */
	public static List<OmlMetadata.Reference> findListByParentCode(String rootPath, String projectName,
			String parentCode) {
		OmlMetadata omlMetadata = readOml(rootPath, projectName);
		return omlMetadata.getReference().values().stream().filter(item -> item.getBelong().equals(parentCode))
				.collect(Collectors.toList());
	}

	/**
	 * 读取 oml文件
	 *
	 * @param rootPath    根目录
	 * @param projectName 工程名字
	 * @return
	 */
	public static OmlMetadata readOml(String rootPath, String projectName) {
		String path = Paths.get(rootPath, projectName, ProjectConstants.DOT_OML_RELATIVE_PATH).toString();
        try (RandomAccessFile raf = new RandomAccessFile(path, "r");
             FileChannel channel = raf.getChannel();
             FileLock lock = channel.lock(0L, Long.MAX_VALUE, true)) {
            try {
                ByteBuffer buffer = ByteBuffer.allocate((int) channel.size());
                channel.read(buffer);
                buffer.flip();
                String text = StandardCharsets.UTF_8.decode(buffer).toString();
                OmlMetadata metadata = JSON.parseObject(text, OmlMetadata.class);
                return Optional.ofNullable(metadata).orElse(new OmlMetadata());
            }finally {
                lock.release();
            }
        }catch (OverlappingFileLockException e) {
            log.error("文件被占用，请稍后再试！");
            throw new DasException("文件被占用，请稍后再试！");
        }catch (Exception e) {
            log.error("读取Oml文件失败，原因：{}", e.getMessage(), e);
            throw new DasException(e.getMessage());
        }
	}

	/**
	 * 根据物质编码查找直属域
	 *
	 * @param rootPath    根目录
	 * @param projectName 工程名字
	 * @param code        物质编码
	 * @return
	 */
	public static String getDomain(String rootPath, String projectName, String code) {
		OmlMetadata omlMetadata = readOml(rootPath, projectName);
		Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
		while (code.startsWith(Constants.SCENE_CODE_PREFIX_CJ)
				|| code.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
			code = referenceMap.get(code).getBelong();
		}
		return code;
	}

	/**
	 * 读取omlReference数据
	 *
	 * @param omlMetadata
	 * @param code
	 * @return
	 */
	public static OmlMetadata.Reference readOmlReferenceByCode(OmlMetadata omlMetadata, String code) {
		omlMetadata = Optional.ofNullable(omlMetadata).orElse(new OmlMetadata());
		return omlMetadata.getReference().get(code);
	}

	/**
	 * 写入oml文件
	 *
	 * @param metadata    写入的数据
	 * @param rootPath    根目录
	 * @param projectName 工程名字
	 */
	public static void writeOml(OmlMetadata metadata, String rootPath, String projectName) {
		String path = Paths.get(rootPath, projectName, ProjectConstants.DOT_OML_RELATIVE_PATH).toString();
        try (RandomAccessFile raf = new RandomAccessFile(path, "rw");
             FileChannel channel = raf.getChannel()) {
            String content = JSON.toJSONString(metadata);
            // 独占写锁
            FileLock lock = channel.lock();
            try {
                // 清空文件
                channel.truncate(0);
                // 覆盖写入 UTF-8 内容
                byte[] data = content.getBytes(StandardCharsets.UTF_8);
                channel.write(ByteBuffer.wrap(data), 0);
                channel.force(true);
            } finally {
                lock.release();
            }
        }catch (OverlappingFileLockException e) {
            log.error("文件被占用，请稍后再试！");
            throw new DasException("文件被占用，请稍后再试！");
        }catch (Exception e) {
            log.error("写入Oml文件失败，原因：{}", e.getMessage(), e);
            throw new DasException(e.getMessage());
        }
	}

	public static OmlMetadata updateOml(ApplicationContext applicationContext, String rootPath, String projectName,
			String type) {
		OmlMetadata omlMetadata = OmlUtil.readOml(rootPath, projectName);
		if (type.equals("dataModel")) {
			Path modelPath = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_MODEL);
			File[] modelFiles = FileUtil.ls(modelPath);
			for (File modelFile : modelFiles) {
				String fileName = modelFile.getName();
				if (fileName.endsWith(Constants.SUFFIX_DM_INFO)) {
					String suffix = fileName.substring(StrUtil.invertedIndexOf(fileName, ".", 2));
					CompileStrategy<?> compileStrategy = applicationContext.getBean(suffix, CompileStrategy.class);
					compileStrategy.update(omlMetadata, modelFile.getAbsolutePath());
				}
			}
			OmlUtil.writeOml(omlMetadata, rootPath, projectName);
		}
		return omlMetadata;
	}

	/**
	 * 构建oml文件，工程下所有
	 *
	 * @param applicationContext springboot上下文
	 * @param rootPath           根目录
	 * @param projectName        工程名字
	 * @return
	 */
	public static OmlMetadata buildOml(ApplicationContext applicationContext, String rootPath, String projectName) {
		String path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER).toString();
		Map<String, OmlMetadata.Reference> result = new HashMap<>();
        if (FileUtil.exist(path)) {
            for (File file : FileUtil.ls(path)) {
                if (file.isDirectory()) {
                    result.putAll(buildOml(applicationContext, file.getAbsolutePath()));
                }
            }
        }
		OmlMetadata omlMetadata = new OmlMetadata();
		omlMetadata.setReference(result);
        writeOml(omlMetadata, rootPath, projectName);
		return omlMetadata;
	}

	/**
	 * 构建oml文件， 指定路径下
	 *
	 * @param applicationContext Springboot上下文
	 * @param path               文件路径或目录路径
	 * @return
	 */
	public static Map<String, OmlMetadata.Reference> buildOml(ApplicationContext applicationContext, String path) {
		Map<String, OmlMetadata.Reference> result = new HashMap<>();
		File directoryFile = new File(path);
		if (!directoryFile.exists()) {
			return result;
		}
		if (directoryFile.isFile()) {
			OmlMetadata.Reference reference = buildOml(applicationContext, directoryFile);
			if (reference != null) {
				result.put(reference.getCode(), reference);
			}
			return result;
		}
		File[] files = FileUtil.ls(path);

		for (File file : files) {
			if (file.isFile()) {
				// 文件
				OmlMetadata.Reference reference = buildOml(applicationContext, file);
				if (reference != null) {
					result.put(reference.getCode(), reference);
				}
			} else {
				result.putAll(buildOml(applicationContext, file.getAbsolutePath()));
			}
		}
		return result;
	}

	/**
	 * 构建文件
	 *
	 * @param applicationContext springboot上下文
	 * @param file               要编译的文件
	 * @return
	 */
	public static OmlMetadata.Reference buildOml(ApplicationContext applicationContext, File file) {
		String fileName = file.getName();
		if (!fileName.endsWith(".info") || fileName.endsWith(".domn.info") || fileName.endsWith("login.page.info")
				|| fileName.endsWith("main.page.info") || fileName.startsWith("DX.") || fileName.endsWith(Constants.SUFFIX_PRO_FAC_MODEL_CONTENT_INFO)
                || fileName.endsWith(".content.info") || fileName.endsWith(Constants.SUFFIX_SERVICE_INFO) || fileName.endsWith(Constants.SUFFIX_ROLE_INFO)) {
			return null;
		}
		String suffix = fileName.substring(StrUtil.invertedIndexOf(fileName, ".", 2));
//		String suffix = fileName.substring(fileName.length() - 10);
        try {
            CompileStrategy<?> compileStrategy = applicationContext.getBean(suffix, CompileStrategy.class);
            return compileStrategy.compile(file.getPath());
        }catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
	}

	/**
	 * 更新物质编码
	 *
	 * @param rootPath    根目录
	 * @param projectName 工程名字
	 * @param oldCode     老的物质编码
	 * @param newCode     新的物质编码
	 * @param parentCode  父级物质编码
	 * @return 该物质编码的子
	 */
	public static List<String> updCode(String rootPath, String projectName, String oldCode, String newCode,
			String parentCode) {
		OmlMetadata omlMetadata = readOml(rootPath, projectName);
		Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
		List<String> keys = new ArrayList<>();
		for (String key : referenceMap.keySet()) {
			OmlMetadata.Reference reference = referenceMap.get(key);
			String belong = reference.getBelong();
			if (oldCode.equals(belong)) {
				keys.add(key);
				reference.setBelong(newCode);
			}
		}
		// 修改该物资编码在oml中的信息
		OmlMetadata.Reference reference = referenceMap.get(oldCode);
		reference.setCode(newCode);
		reference.setBelong(parentCode);
		referenceMap.put(newCode, reference);
		referenceMap.remove(oldCode);
		writeOml(omlMetadata, rootPath, projectName);
		return keys;
	}

	/**
	 * 更新引用关系:页面逻辑流和虚服务引用 仅用于页面和页面逻辑流
	 *
	 * @param rootPath    根目录
	 * @param projectName 工程名
	 * @param code        物质编码
	 * @param pageFlow    页面逻辑流
	 * @param service     虚服务
	 */
	public static void updReferenceByPageAndPageFlow(String rootPath, String projectName, String code,
			Set<String> pageFlow, Set<String> service) {
		if (!code.startsWith(Constants.PAGE_CODE_PREFIX_PG) && !code.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)) {
			throw new IllegalArgumentException("此方法为页面和页面逻辑流服务");
		}
		OmlMetadata omlMetadata = readOml(rootPath, projectName);
		if (CollUtil.isNotEmpty(pageFlow)) {
			omlMetadata.getReference().get(code).setPageFlow(new ArrayList<>(pageFlow));
		}
		if (CollUtil.isNotEmpty(service)) {
			omlMetadata.getReference().get(code).setService(new ArrayList<>(service));
		}
		writeOml(omlMetadata, rootPath, projectName);
	}

	public static void updReferenceByDataIds(String rootPath, String projectName, String code,
			Set<DataObject> dataObjects) {
		updReferenceByDataIdsAndNamespace(rootPath, projectName, code, dataObjects, "");
	}

	public static void updReferenceByDataIdsAndNamespace(String rootPath, String projectName, String code,
			Set<DataObject> dataObjects, String namespace) {
		OmlMetadata omlMetadata = readOml(rootPath, projectName);
		OmlMetadata.Reference.DataModelMeta dataModelMeta = omlMetadata.getReference().get(code).getDataModelMeta();
		dataModelMeta.setDataIds(dataObjects);
		if (StrUtil.isNotEmpty(namespace)) {
			dataModelMeta.setNamespace(namespace);
		}
		writeOml(omlMetadata, rootPath, projectName);
	}

	public static void rename(String rootPath, String projectName, String code, String name) {
		OmlMetadata omlMetadata = readOml(rootPath, projectName);
		Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
		OmlMetadata.Reference reference = referenceMap.get(code);
		reference.setName(name);
		referenceMap.put(code, reference);
		writeOml(omlMetadata, rootPath, projectName);
	}

	public static void rename(String rootPath, String projectName, String code, String oldName, String newName) {
		if (StrUtil.isNotEmpty(newName) && !oldName.equals(newName)) {
			rename(rootPath, projectName, code, newName);
		}
	}

	public static void replaceReferenceValueByModel(String rootPath, String projectName, String unitCode,
			String oldCode, String newCode) {
		if (StrUtil.isEmpty(unitCode)) {
			return;
		}

		OmlMetadata omlMetadata = readOml(rootPath, projectName);
		Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
		OmlMetadata.Reference reference = OmlUtil.findReference(rootPath, projectName, unitCode);
		Set<String> modelSet = Optional.ofNullable(reference.getModel()).orElse(new LinkedHashSet<>());
		modelSet.remove(oldCode);
		modelSet.add(newCode);
		reference.setModel(modelSet);
		referenceMap.put(unitCode, reference);
		writeOml(omlMetadata, rootPath, projectName);
	}

	/**
	 * 向unitCode中添加code
	 * 
	 * @param rootPath
	 * @param projectName
	 * @param unitCode
	 * @param code
	 */
	public static void addReferenceValueByModel(String rootPath, String projectName, String unitCode, String code) {
		if (StrUtil.isEmpty(unitCode)) {
			return;
		}

		OmlMetadata omlMetadata = readOml(rootPath, projectName);
		Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
		OmlMetadata.Reference reference = OmlUtil.findReference(rootPath, projectName, unitCode);
		Set<String> modelSet = Optional.ofNullable(reference.getModel()).orElse(new LinkedHashSet<>());
		modelSet.add(code);
		reference.setModel(modelSet);
		referenceMap.put(unitCode, reference);
		writeOml(omlMetadata, rootPath, projectName);
	}

	/**
	 * @param rootPath
	 * @param projectName
	 * @param unitCodes
	 * @param code
	 */
	public static void removeReferenceValueByModel(String rootPath, String projectName, List<String> unitCodes,
			String code) {
		if (CollUtil.isEmpty(unitCodes)) {
			return;
		}
		OmlMetadata omlMetadata = readOml(rootPath, projectName);
		Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
		for (String unitCode : unitCodes) {
			OmlMetadata.Reference reference = OmlUtil.findReference(rootPath, projectName, unitCode);
			if (reference == null) {
				continue;
			}
			Set<String> modelSet = Optional.ofNullable(reference.getModel()).orElse(new LinkedHashSet<>());
			modelSet.remove(code);
			reference.setModel(modelSet);
			referenceMap.put(unitCode, reference);
		}

		writeOml(omlMetadata, rootPath, projectName);
	}

	public static OmlMetadata.Reference findReferenceByNameAndCodePre(String rootPath, String projectName, String name,
			String codePre) {
		OmlMetadata omlMetadata = readOml(rootPath, projectName);
		return omlMetadata.getReference().values().stream()
				.filter(item -> item.getName().equals(name) && item.getCode().startsWith(codePre)).findFirst()
				.orElse(null);

	}
}
